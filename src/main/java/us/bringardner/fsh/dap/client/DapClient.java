package us.bringardner.fsh.dap.client;

import java.io.IOException;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Function;

import us.bringardner.fsh.dap.base.AbstractDapRequest;
import us.bringardner.fsh.dap.base.BaseDapResponse;
import us.bringardner.fsh.dap.base.BaseEvent;
import us.bringardner.fsh.dap.base.BaseMessage;
import us.bringardner.fsh.dap.server.DapFrameCodec;
import us.bringardner.fsh.dap.response.ErrorResponse;
import us.bringardner.fsh.dap.type.Message;
import us.bringardner.parley.json.PlainJson;
import us.bringardner.parley.json.JsonException;
import us.bringardner.parley.net.client.Client;

/**
 * The client side of DAP, for the data model in this project (a UI, or a test of the adapter). It is
 * a parley-net {@link Client}, so connecting (with a time-out), TLS, a socket factory and the read
 * time-out are the framework's; this class adds DAP's framing ({@link DapFrameCodec}) and the
 * requests.
 * <p>
 * It blocks: {@link #request} sends a request and waits, on the calling thread, for the response
 * with the same request_seq. It reads the connection only while one of its methods waits, so it
 * has no thread of its own. Events that arrive while a request waits are kept, in order, for
 * {@link #nextEvent}. A request the adapter sends meanwhile (runInTerminal, startDebugging) goes to
 * the {@link #setRequestHandler handler}; without a handler the client answers it with an error.
 * <p>
 * A time-out does not lose what was read: the next call carries on with the same message.
 * <p>
 * Not thread safe, except that messages can be sent from any thread (one at a time) while another
 * reads: use it from one thread, or through an {@link AsyncDapClient}.
 */
public class DapClient extends Client {

	/** How long {@link #request(AbstractDapRequest)} waits for a response. */
	public static final long DEFAULT_TIMEOUT_MS = 10_000;

	private final DapFrameCodec codec = new DapFrameCodec();
	private final DapMessageFactory factory = new DapMessageFactory();
	private final AtomicLong lastSeq = new AtomicLong();
	private final Object writeLock = new Object();
	private final Deque<BaseEvent> events = new ArrayDeque<>();
	private Function<AbstractDapRequest, BaseDapResponse> requestHandler;

	/** A client that is not connected yet: set the host and port, then {@link #connect()}. */
	public DapClient() {
		super(true);
	}

	public DapClient(String host, int port) {
		super(host, port, true);
	}

	/** Uses a connection that is already open; the client closes it. */
	public DapClient(Socket socket) throws IOException {
		super(true);
		setSocket(socket);
	}

	/** Connects to an adapter. */
	public static DapClient connect(String host, int port) throws IOException {
		DapClient ret = new DapClient(host, port);
		if( !ret.connect() ) {
			IOException why = ret.getLastConnectError();
			throw why != null ? why : new IOException("Can't connect to "+host+":"+port);
		}
		return ret;
	}

	/**
	 * Answers the requests the adapter sends. The handler returns the response (the client sets its
	 * seq, request_seq and command); it may throw a RuntimeException, which is answered with an error.
	 */
	public void setRequestHandler(Function<AbstractDapRequest, BaseDapResponse> handler) {
		this.requestHandler = handler;
	}

	public long nextSeq() {
		return lastSeq.incrementAndGet();
	}

	// ---- the framing: to the connection one DAP message is one "line"

	@Override
	public String readLine() throws IOException {
		return codec.read(openReader());
	}

	@Override
	public void writeLine(String json) throws IOException {
		write(DapFrameCodec.frame(json));
	}

	/** Sends a request or response; the caller has set its seq. */
	public void send(BaseMessage message) throws IOException {
		sendRaw(PlainJson.write(message));
	}

	/** Sends the text as one message, as it is. For tests of how an adapter answers bad input. */
	public void sendRaw(String json) throws IOException {
		// (a reader thread answers the adapter's requests while another thread sends its own)
		synchronized (writeLock) {
			writeLine(json);
			flush();
		}
	}

	// ---- requests

	/** Sends the request and waits up to {@link #DEFAULT_TIMEOUT_MS} for its response. */
	public BaseDapResponse request(AbstractDapRequest request) throws IOException {
		return request(request, DEFAULT_TIMEOUT_MS);
	}

	/**
	 * Sends the request and waits for its response.
	 * @return the response; an {@link ErrorResponse} if the adapter says it failed
	 * @throws SocketTimeoutException if there was no response in time
	 * @throws IOException if the connection fails, or the adapter closed it
	 */
	public BaseDapResponse request(AbstractDapRequest request, long timeoutMs) throws IOException {
		request.setSeq(nextSeq());
		send(request);
		long deadline = System.currentTimeMillis() + timeoutMs;
		while( true ) {
			BaseMessage message = receive(Math.max(1, deadline - System.currentTimeMillis()));
			if( message instanceof BaseDapResponse ) {
				BaseDapResponse response = (BaseDapResponse) message;
				if( response.getRequestSeq() == request.getSeq() ) {
					return response;
				}
				throw new IOException("A response to request "+response.getRequestSeq()
						+" arrived while waiting for request "+request.getSeq());
			}
		}
	}

	/** {@link #request(AbstractDapRequest)}, checked to be a response of the given class. */
	public <T extends BaseDapResponse> T request(AbstractDapRequest request, Class<T> type) throws IOException {
		BaseDapResponse response = request(request);
		if( !type.isInstance(response) ) {
			throw new IOException("Expected "+type.getSimpleName()+" but got "+response.getClass().getSimpleName()
					+" for "+request.getCommand()+": "+response.getMessage());
		}
		return type.cast(response);
	}

	/**
	 * The next event: one kept while a request waited, or one that arrives within the time.
	 * @return the event, or null if none came in time
	 */
	public BaseEvent nextEvent(long timeoutMs) throws IOException {
		long deadline = System.currentTimeMillis() + timeoutMs;
		while( events.isEmpty() ) {
			long left = deadline - System.currentTimeMillis();
			if( left <= 0 ) {
				return null;
			}
			try {
				BaseMessage message = receive(left);
				if( message instanceof BaseDapResponse ) {
					throw new IOException("A response to request "+((BaseDapResponse) message).getRequestSeq()
							+" arrived and no request is waiting");
				}
			} catch (SocketTimeoutException e) {
				return null;
			}
		}
		return events.poll();
	}

	/** Events kept so far, not yet taken by {@link #nextEvent}. */
	public int pendingEvents() {
		return events.size();
	}

	/**
	 * Reads one message from the connection, whatever it is. An event is also kept for
	 * {@link #nextEvent}; a request of the adapter is answered first.
	 * @throws SocketTimeoutException if no complete message arrived in time
	 */
	public BaseMessage receive(long timeoutMs) throws IOException {
		int before = getTimeout();
		setTimeout((int) Math.min(Integer.MAX_VALUE, Math.max(1, timeoutMs)));
		String json;
		try {
			json = readLine();
		} finally {
			setTimeout(before);
		}
		if( json == null ) {
			throw new IOException("The adapter closed the connection");
		}
		BaseMessage message;
		try {
			message = factory.parse(json);
		} catch (JsonException e) {
			throw new IOException("Not a DAP message: "+json, e);
		}
		if( message instanceof BaseEvent ) {
			events.add((BaseEvent) message);
		} else if( message instanceof AbstractDapRequest ) {
			answer((AbstractDapRequest) message);
		}
		return message;
	}

	private void answer(AbstractDapRequest request) throws IOException {
		BaseDapResponse response;
		Function<AbstractDapRequest, BaseDapResponse> handler = requestHandler;
		try {
			response = handler == null ? failure("The client does not handle "+request.getCommand())
					: handler.apply(request);
		} catch (RuntimeException e) {
			response = failure("The client failed to handle "+request.getCommand()+": "+e);
		}
		response.setRequest(request);
		response.setSeq(nextSeq());
		send(response);
	}

	private static BaseDapResponse failure(String text) {
		Message error = new Message();
		error.setId(500);
		error.setFormat(text);
		ErrorResponse response = new ErrorResponse();
		response.setSuccess(false);
		response.setMessage(text);
		response.setError(error);
		return response;
	}

}
