package us.bringardner.fsh.dap.request;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import us.bringardner.fsh.dap.base.BaseDapResponse;
import us.bringardner.fsh.dap.base.BaseEvent;
import us.bringardner.fsh.dap.client.DapClient;
import us.bringardner.fsh.dap.event.InitializedEvent;
import us.bringardner.fsh.dap.server.DapConnection2;
import us.bringardner.fsh.dap.server.DapProcessor;
import us.bringardner.fsh.dap.server.DapServer;

/**
 * A DapClient on a real connection to a running DapProcessor, for the tests of the requests that
 * need a session. Closing it ends the session and waits for it, so a test leaves no thread or
 * socket behind.
 */
final class DapTestSession implements AutoCloseable {

	static final long WAIT_MS = 10000;

	final DapClient client;
	final DapProcessor processor;
	private final ServerSocket listener;

	DapTestSession() throws IOException {
		listener = new ServerSocket(0, 1, InetAddress.getLoopbackAddress());
		DapClient c = null;
		DapProcessor p = null;
		try {
			c = new DapClient(new Socket(InetAddress.getLoopbackAddress(), listener.getLocalPort()));
			Socket accepted = listener.accept();
			p = new DapProcessor();
			p.setServer(new DapServer());
			p.setConnection(new DapConnection2(accepted));
			p.start();
		} catch (IOException | RuntimeException e) {
			if( c != null ) {
				c.close();
			}
			listener.close();
			throw e;
		}
		client = c;
		processor = p;
	}

	/** Sends `initialize` and takes the `initialized` event that follows. */
	void initialize() throws IOException {
		Initialize request = new Initialize();
		request.setClientID("test");
		request.setAdapterID("fsh");
		BaseDapResponse response = client.request(request);
		assertEquals(Boolean.TRUE, response.getSuccess());
		BaseEvent event = client.nextEvent(WAIT_MS);
		assertTrue(event instanceof InitializedEvent, String.valueOf(event));
	}

	/** A `launch` request with the arguments (program, args, stopOnEntry ...). */
	static Launch launch(Object... namesAndValues) {
		Map<String, Object> arguments = new LinkedHashMap<>();
		for(int idx=0; idx < namesAndValues.length; idx+=2) {
			arguments.put((String) namesAndValues[idx], namesAndValues[idx+1]);
		}
		Launch ret = new Launch();
		ret.setAdditionalProperties(arguments);
		return ret;
	}

	/** The events up to and including the first of the type. */
	List<BaseEvent> eventsUntil(Class<? extends BaseEvent> type) throws IOException {
		List<BaseEvent> ret = new ArrayList<>();
		while(true) {
			BaseEvent event = client.nextEvent(WAIT_MS);
			assertNotNull(event, "no "+type.getSimpleName()+" after "+ret);
			ret.add(event);
			if( type.isInstance(event) ) {
				return ret;
			}
		}
	}

	@Override
	public void close() throws IOException {
		try {
			client.close();
			try {
				processor.join(WAIT_MS);
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
			}
		} finally {
			try {
				processor.getConnection().close();
			} finally {
				listener.close();
			}
		}
	}
}
