package us.bringardner.fsh.dap.server;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

/**
 * Holds a script that its host (fshdb) runs, for debuggers to attach to, one at a time. The
 * script is started by the host, or by the first debugger's `configurationDone` if the host waits
 * for one. A debugger that disconnects leaves the script running.
 * <p>
 * It can also listen for debuggers: each connection is a {@link DapProcessor} session that
 * `attach` binds to the script, and a second debugger is told one is attached.
 */
public class DebuggeeHost implements AutoCloseable {

	private static final System.Logger LOG = System.getLogger(DebuggeeHost.class.getName());

	private static final long CLOSE_WAIT_MS = 10000;

	// (the script of the host: another one after a restart)
	private volatile Debuggee debuggee;
	// the session that is attached; null for none
	private DapProcessor attached;

	private ServerSocket listener;
	private Thread acceptor;
	private final List<DapProcessor> sessions = new ArrayList<>();
	private volatile boolean closed;

	public DebuggeeHost(Debuggee debuggee) {
		if( !debuggee.isHosted() ) {
			throw new IllegalArgumentException("The script was launched by a client, not made by a host");
		}
		this.debuggee = debuggee;
	}

	public Debuggee getDebuggee() {
		return debuggee;
	}

	/**
	 * The session takes the script.
	 * @return the script
	 * @throws IllegalStateException if another session has it
	 */
	public synchronized Debuggee attach(DapProcessor session) {
		if( attached != null ) {
			throw new IllegalStateException("A debugger is attached");
		}
		debuggee.attach(session);
		attached = session;
		notifyAll();
		return debuggee;
	}

	/**
	 * The attached session restarts the script: a new one, made as the host made the first (on the
	 * same console, with the breakpoints), stopped before its first statement, takes its place and
	 * the session. The old one is not ended here: the caller ends it ({@link Debuggee#close()}) once
	 * this has returned, so the host sees the new script and not the end of the old.
	 * @return the new script, not started
	 * @throws IllegalStateException if the session is not the one attached
	 * @throws LaunchSettings.Invalid if the script can't be read again
	 */
	public synchronized Debuggee restart(DapProcessor session) throws LaunchSettings.Invalid {
		if( attached != session ) {
			throw new IllegalStateException("The session is not attached");
		}
		Debuggee next = debuggee.forRestart();
		next.attach(session);
		debuggee = next;
		notifyAll();
		return next;
	}

	/** The session lets go of the script, which goes on. Does nothing if it didn't have it. */
	public synchronized void release(DapProcessor session) {
		if( attached == session ) {
			attached = null;
			debuggee.detach();
			notifyAll();
		}
	}

	/**
	 * Waits for the debugger that is attached to let go (it does after it was told the script
	 * ended, by `disconnect` or by closing its connection), so a host that closes the connections
	 * when the script has ended doesn't close one before its debugger has read the end.
	 * @param millis how long to wait at most
	 * @return true if no debugger is attached
	 */
	public synchronized boolean waitForNoDebugger(long millis) throws InterruptedException {
		long until = System.currentTimeMillis()+millis;
		while( attached != null ) {
			long left = until-System.currentTimeMillis();
			if( left <= 0 ) {
				return false;
			}
			wait(left);
		}
		return true;
	}

	/** The session that has the script, or null. */
	public synchronized DapProcessor getAttached() {
		return attached;
	}

	// ---- listening

	/**
	 * Starts listening for debuggers.
	 * @param address where to listen (port 0 for any free port, see {@link #getPort()})
	 */
	public synchronized void listen(InetSocketAddress address) throws IOException {
		if( listener != null ) {
			throw new IllegalStateException("Already listening");
		}
		ServerSocket socket = new ServerSocket();
		try {
			socket.setReuseAddress(true);
			socket.bind(address);
		} catch (IOException | RuntimeException e) {
			socket.close();
			throw e;
		}
		listener = socket;
		acceptor = new Thread(this::acceptLoop, "dap-host-acceptor");
		acceptor.setDaemon(true);
		acceptor.start();
	}

	/** The port that is listened on. */
	public synchronized int getPort() {
		if( listener == null ) {
			throw new IllegalStateException("Not listening");
		}
		return listener.getLocalPort();
	}

	private void acceptLoop() {
		ServerSocket socket;
		synchronized (this) {
			socket = listener;
		}
		while( !closed ) {
			Socket accepted;
			try {
				accepted = socket.accept();
			} catch (IOException e) {
				if( !closed ) {
					LOG.log(System.Logger.Level.WARNING, "No more debuggers are accepted: "+e);
				}
				return;
			}
			try {
				serve(accepted);
			} catch (IOException | RuntimeException e) {
				LOG.log(System.Logger.Level.WARNING, "A debugger's connection was refused: "+e);
				try {
					accepted.close();
				} catch (IOException e1) {
					// gone
				}
			}
		}
	}

	private void serve(Socket accepted) throws IOException {
		DapProcessor processor = new DapProcessor();
		processor.setServer(new DapServer());
		processor.setHost(this);
		processor.setConnection(new DapConnection2(accepted));
		synchronized (this) {
			sessions.removeIf(p -> !p.isAlive());
			sessions.add(processor);
		}
		processor.start();
	}

	/** Stops listening, ends the debuggers' sessions (the script goes on) and waits for them. */
	@Override
	public void close() {
		closed = true;
		ServerSocket socket;
		Thread thread;
		List<DapProcessor> open;
		synchronized (this) {
			socket = listener;
			thread = acceptor;
			open = new ArrayList<>(sessions);
			sessions.clear();
		}
		try {
			if( socket != null ) {
				socket.close();
			}
		} catch (IOException e) {
			// closed
		}
		for(DapProcessor p : open) {
			try {
				p.getConnection().close();
			} catch (IOException | RuntimeException e) {
				// gone
			}
		}
		try {
			if( thread != null ) {
				thread.join(CLOSE_WAIT_MS);
			}
			for(DapProcessor p : open) {
				p.join(CLOSE_WAIT_MS);
			}
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		}
	}
}
