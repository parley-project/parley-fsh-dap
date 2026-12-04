package us.bringardner.fsh.dap.request;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import us.bringardner.fsh.dap.base.BaseEvent;
import us.bringardner.fsh.dap.client.DapClient;
import us.bringardner.fsh.dap.event.InitializedEvent;
import us.bringardner.fsh.dap.event.OutputEvent;
import us.bringardner.fsh.dap.event.StoppedEvent;
import us.bringardner.fsh.dap.event.TerminatedEvent;
import us.bringardner.fsh.dap.response.ConfigurationDoneResponse;
import us.bringardner.fsh.dap.response.LaunchResponse;
import us.bringardner.fsh.dap.server.LaunchingServer;

/** A server that launches the scripts debuggers ask for, on a real socket. */
class LaunchingServerTest {

	private static final long WAIT_MS = 10000;

	@TempDir
	Path folder;

	private LaunchingServer server;
	private final List<DapClient> clients = new ArrayList<>();

	@AfterEach
	void cleanUp() throws Exception {
		for(DapClient client : clients) {
			client.close();
		}
		if( server != null ) {
			server.close();
		}
	}

	private int serve() throws IOException {
		server = new LaunchingServer();
		server.listen(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0));
		return server.getPort();
	}

	private String script(String text) throws IOException {
		Path file = Files.createTempFile(folder, "script", ".fsh");
		Files.write(file, text.getBytes(StandardCharsets.UTF_8));
		return file.toString();
	}

	/** A client that has initialized and asked for the script to be launched (not started yet). */
	private DapClient launched(int port, String program, boolean stopOnEntry) throws IOException {
		DapClient client = new DapClient(new Socket(InetAddress.getLoopbackAddress(), port));
		clients.add(client);
		Initialize init = new Initialize();
		init.setClientID("test");
		init.setAdapterID("fsh");
		assertEquals(Boolean.TRUE, client.request(init).getSuccess());
		assertTrue(client.nextEvent(WAIT_MS) instanceof InitializedEvent);
		client.request(DapTestSession.launch("program", program, "stopOnEntry", stopOnEntry), LaunchResponse.class);
		return client;
	}

	private static String stdout(List<BaseEvent> events) {
		StringBuilder ret = new StringBuilder();
		for(BaseEvent event : events) {
			if( event instanceof OutputEvent && "stdout".equals(((OutputEvent) event).getCategory()) ) {
				ret.append(((OutputEvent) event).getOutput());
			}
		}
		return ret.toString();
	}

	private static List<BaseEvent> eventsUntil(DapClient client, Class<? extends BaseEvent> type) throws IOException {
		List<BaseEvent> ret = new ArrayList<>();
		for(;;) {
			BaseEvent event = client.nextEvent(WAIT_MS);
			assertNotNull(event, "no "+type.getSimpleName()+" after "+ret);
			ret.add(event);
			if( type.isInstance(event) ) {
				return ret;
			}
		}
	}

	@Test
	void everyDebuggerRunsItsOwnScript() throws Exception {
		int port = serve();
		DapClient one = launched(port, script("echo from one\n"), false);
		DapClient two = launched(port, script("echo from two\n"), false);
		assertEquals(Boolean.TRUE, one.request(new ConfigurationDone(), ConfigurationDoneResponse.class).getSuccess());
		assertEquals(Boolean.TRUE, two.request(new ConfigurationDone(), ConfigurationDoneResponse.class).getSuccess());
		assertEquals("from one\n", stdout(eventsUntil(one, TerminatedEvent.class)));
		assertEquals("from two\n", stdout(eventsUntil(two, TerminatedEvent.class)));
	}

	@Test
	void closingTheServerEndsTheScriptsItLaunched() throws Exception {
		int port = serve();
		DapClient client = launched(port, script("echo start\nread x\necho end\n"), true);
		client.request(new ConfigurationDone(), ConfigurationDoneResponse.class);
		assertTrue(eventsUntil(client, StoppedEvent.class).size() > 0);
		long begin = System.currentTimeMillis();
		server.close();
		assertTrue(System.currentTimeMillis()-begin < WAIT_MS, "close took too long");
		for(Thread t : Thread.getAllStackTraces().keySet()) {
			assertFalse(t.isAlive() && t.getName().equals("dap-launching-acceptor"), "the acceptor is still running");
		}
	}
}
