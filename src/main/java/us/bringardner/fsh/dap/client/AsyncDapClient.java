package us.bringardner.fsh.dap.client;

import java.io.IOException;
import java.net.SocketTimeoutException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import us.bringardner.fsh.dap.base.AbstractDapRequest;
import us.bringardner.fsh.dap.base.BaseDapResponse;
import us.bringardner.fsh.dap.base.BaseEvent;
import us.bringardner.fsh.dap.base.BaseMessage;
import us.bringardner.fsh.dap.response.ErrorResponse;

/**
 * A DAP client for a UI: it reads the connection on a thread of its own, so an event (the script
 * stopped, it printed something, it ended) arrives when it happens and not only while a request
 * waits, and a request is a {@link CompletableFuture} so the UI never blocks on it.
 * <p>
 * It uses a {@link DapClient} for the connection, the framing and the messages; the DapClient must
 * not be used on its own once it is given to this class. What a caller can rely on:
 * <ul>
 * <li>Requests can be made from any thread. Each is answered by its own future, with the response
 * (an {@link ErrorResponse} is a response too, as it is for DapClient).
 * {@link #request(AbstractDapRequest, Class)} instead fails its future with a
 * {@link DapErrorException} for an error response, or with an IOException if the response is of
 * another class.</li>
 * <li>Events go to the {@link Listener} one at a time, in the order they arrived, on the reader
 * thread. A response is completed before the events that came after it are delivered, and events
 * that came before a response are delivered before it completes. The listener must not wait for
 * a response (that thread is the one that reads it); a UI hands the event on to its own thread.
 * What the listener throws is logged and does not stop the client.</li>
 * <li>The connection ending, for whatever reason, completes every request still waiting
 * exceptionally and calls {@link Listener#closed} once. A request made after that fails at once.</li>
 * </ul>
 */
public class AsyncDapClient implements AutoCloseable {

	/** Who is told what the adapter sends. */
	public interface Listener {
		/** An event of the adapter. Called on the reader thread, in order. */
		void event(BaseEvent event);

		/**
		 * The connection has ended, and nothing more will come. Called once, on the reader thread.
		 * @param cause why, or null if {@link AsyncDapClient#close()} was called
		 */
		default void closed(Throwable cause) {
		}
	}

	private static final System.Logger LOG = System.getLogger(AsyncDapClient.class.getName());
	private static final AtomicInteger THREADS = new AtomicInteger();

	/** How long the reader waits for a message before it looks at whether it was closed. */
	private static final long POLL_MS = 250;

	private final DapClient client;
	private final Listener listener;
	private final Thread reader;
	private final Map<Long, CompletableFuture<BaseDapResponse>> pending = new ConcurrentHashMap<>();

	private volatile boolean closing;
	// set once, with the lock, when the reader ends: no request is accepted after it
	private boolean ended;
	private final Object lock = new Object();

	/** Starts reading the client's connection, which must be open. */
	public AsyncDapClient(DapClient client, Listener listener) {
		this.client = client;
		this.listener = listener;
		reader = new Thread(this::read, "dap-client-reader-"+THREADS.incrementAndGet());
		reader.setDaemon(true);
		reader.start();
	}

	/** Connects to an adapter and starts reading. */
	public static AsyncDapClient connect(String host, int port, Listener listener) throws IOException {
		return new AsyncDapClient(DapClient.connect(host, port), listener);
	}

	/** The underlying client, for its settings (a request handler for the adapter's requests, a time-out ...). */
	public DapClient getClient() {
		return client;
	}

	// ---- requests

	/**
	 * Sends the request. The future completes with the adapter's response, whether it says the
	 * request succeeded or failed, and fails if the connection does.
	 */
	public CompletableFuture<BaseDapResponse> request(AbstractDapRequest request) {
		CompletableFuture<BaseDapResponse> ret = new CompletableFuture<>();
		long seq = client.nextSeq();
		request.setSeq(seq);
		synchronized (lock) {
			if( ended ) {
				ret.completeExceptionally(new IOException("The connection is closed"));
				return ret;
			}
			// (before it is sent: the response can't come first)
			pending.put(seq, ret);
		}
		try {
			client.send(request);
		} catch (IOException | RuntimeException e) {
			pending.remove(seq);
			ret.completeExceptionally(e);
		}
		return ret;
	}

	/**
	 * Sends the request; the future completes with the response if it is of the class, and fails
	 * with a {@link DapErrorException} if the adapter says the request failed.
	 */
	public <T extends BaseDapResponse> CompletableFuture<T> request(AbstractDapRequest request, Class<T> type) {
		return request(request).thenCompose(response -> {
			CompletableFuture<T> ret = new CompletableFuture<>();
			if( type.isInstance(response) ) {
				ret.complete(type.cast(response));
			} else if( response instanceof ErrorResponse ) {
				ret.completeExceptionally(new DapErrorException((ErrorResponse) response));
			} else {
				ret.completeExceptionally(new IOException("Expected "+type.getSimpleName()+" but got "
						+response.getClass().getSimpleName()+" for "+request.getCommand()));
			}
			return ret;
		});
	}

	// ---- the reader thread

	private void read() {
		Throwable cause = null;
		try {
			while( !closing ) {
				BaseMessage message;
				try {
					message = client.receive(POLL_MS);
				} catch (SocketTimeoutException e) {
					continue;
				}
				// events first as they arrived: the client kept those that came before this message
				if( message instanceof BaseDapResponse ) {
					deliverEvents();
					complete((BaseDapResponse) message);
				}
				deliverEvents();
			}
		} catch (IOException | RuntimeException e) {
			// (a close from this side ends the read with an exception too)
			cause = closing ? null : e;
		} finally {
			end(cause);
		}
	}

	// the events the client kept (the ones that came before the message just read, and it if it is one)
	private void deliverEvents() {
		BaseEvent event;
		try {
			while( (event = client.nextEvent(0)) != null ) {
				try {
					listener.event(event);
				} catch (RuntimeException e) {
					LOG.log(System.Logger.Level.WARNING, "The listener failed on "+event.getClass().getSimpleName(), e);
				}
			}
		} catch (IOException e) {
			// nextEvent(0) reads nothing
			LOG.log(System.Logger.Level.DEBUG, "Not expected: "+e);
		}
	}

	private void complete(BaseDapResponse response) {
		CompletableFuture<BaseDapResponse> future = pending.remove(response.getRequestSeq());
		if( future == null ) {
			LOG.log(System.Logger.Level.WARNING, "A response to request "+response.getRequestSeq()+" that is not waiting");
			return;
		}
		future.complete(response);
	}

	private void end(Throwable cause) {
		synchronized (lock) {
			ended = true;
		}
		Throwable why = cause != null ? cause : new IOException("The connection is closed");
		for(Long seq : List.copyOf(pending.keySet())) {
			CompletableFuture<BaseDapResponse> future = pending.remove(seq);
			if( future != null ) {
				future.completeExceptionally(why);
			}
		}
		try {
			listener.closed(cause);
		} catch (RuntimeException e) {
			LOG.log(System.Logger.Level.WARNING, "The listener failed on closed", e);
		}
	}

	/**
	 * Closes the connection and waits for the reader to end. The requests still waiting fail and
	 * the listener is told ({@link Listener#closed} with null). It does nothing if the connection
	 * has ended already.
	 */
	@Override
	public void close() throws IOException {
		closing = true;
		try {
			client.close();
		} finally {
			if( Thread.currentThread() != reader ) {
				try {
					reader.join(5000);
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
				}
			}
		}
	}

	/** True until the connection has ended. */
	public boolean isOpen() {
		synchronized (lock) {
			return !ended;
		}
	}
}
