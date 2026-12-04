package us.bringardner.fsh.dap.server;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

/**
 * Listens for debuggers that launch scripts: each connection is a {@link DapProcessor} session
 * whose `launch` runs a script that is on this machine (its `program` is a path here) and whose
 * `disconnect` (or a connection that goes) ends it. Any number of debuggers may be connected,
 * each with a script of its own. It is what Fsh Studio's Debug Remote > "A script file on that
 * machine" talks to; {@link DebuggeeHost} is the one for a script its host already runs.
 * <p>
 * The connection has no login and no encryption: listen on the loopback address (the default of
 * fshdb) unless the network is a trusted one.
 */
public class LaunchingServer implements AutoCloseable {

	private static final System.Logger LOG = System.getLogger(LaunchingServer.class.getName());

	private static final long CLOSE_WAIT_MS = 10000;

	private ServerSocket listener;
	private Thread acceptor;
	private final List<DapProcessor> sessions = new ArrayList<>();
	private volatile boolean closed;

	/**
	 * Starts listening.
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
		acceptor = new Thread(this::acceptLoop, "dap-launching-acceptor");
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

	/** Waits until the server is closed (or the thread is interrupted). */
	public void awaitClose() throws InterruptedException {
		Thread thread;
		synchronized (this) {
			thread = acceptor;
		}
		if( thread != null ) {
			thread.join();
		}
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
		processor.setConnection(new DapConnection2(accepted));
		synchronized (this) {
			sessions.removeIf(p -> !p.isAlive());
			sessions.add(processor);
		}
		processor.start();
	}

	/** Stops listening, ends every debugger's session and its script, and waits for them. */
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
			Debuggee script = p.getDebuggee();
			if( script != null ) {
				script.close();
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
