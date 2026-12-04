package us.bringardner.fsh.dap.request;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import us.bringardner.fsh.dap.base.BaseEvent;
import us.bringardner.fsh.dap.client.DapClient;
import us.bringardner.fsh.dap.event.InitializedEvent;
import us.bringardner.fsh.dap.server.DapConnection2;
import us.bringardner.fsh.dap.server.DapProcessor;
import us.bringardner.fsh.dap.server.DapServer;
import us.bringardner.fsh.dap.response.InitializeResponse;

/** `initialize` through a running processor, asked by a DapClient on a real connection. */
class InitializeTest {

	private ServerSocket listener;
	private DapClient client;
	private DapProcessor processor;

	@BeforeEach
	void start() throws IOException {
		listener = new ServerSocket(0, 1, InetAddress.getLoopbackAddress());
		client = new DapClient(new Socket(InetAddress.getLoopbackAddress(), listener.getLocalPort()));
		Socket accepted = listener.accept();
		processor = new DapProcessor();
		processor.setServer(new DapServer());
		processor.setConnection(new DapConnection2(accepted));
		processor.start();
	}

	@AfterEach
	void stop() throws Exception {
		try {
			client.close();
			processor.join(10000);
		} finally {
			try {
				processor.getConnection().close();
			} finally {
				listener.close();
			}
		}
	}

	private static Initialize request() {
		Initialize ret = new Initialize();
		ret.setClientID("fshstudio");
		ret.setClientName("Fsh Studio");
		ret.setAdapterID("fsh");
		ret.setLinesStartAt1(true);
		ret.setColumnsStartAt1(true);
		ret.setPathFormat("path");
		return ret;
	}

	@Test
	void answersWithTheCapabilitiesItHasThenSendsInitialized() throws IOException {
		Initialize request = request();
		InitializeResponse response = client.request(request, InitializeResponse.class);
		assertEquals(Boolean.TRUE, response.getSuccess());
		assertEquals("initialize", response.getCommand());
		assertEquals(request.getSeq(), response.getRequestSeq());
		assertNotNull(response.getCapabilities());
		assertEquals(Boolean.TRUE, response.getCapabilities().getSupportsConfigurationDoneRequest());
		assertEquals(Boolean.TRUE, response.getCapabilities().getSupportsTerminateRequest());
		assertNull(response.getCapabilities().getSupportsStepBack(), "only what is implemented");
		assertEquals(Boolean.TRUE, response.getCapabilities().getSupportsSetExpression());
		assertEquals(Boolean.TRUE, response.getCapabilities().getSupportsCompletionsRequest());
		assertEquals(Boolean.TRUE, response.getCapabilities().getSupportsRestartRequest());
		assertEquals(Boolean.TRUE, response.getCapabilities().getSupportsLogPoints());

		BaseEvent event = client.nextEvent(5000);
		assertNotNull(event);
		assertTrue(event instanceof InitializedEvent, event.getClass().getName());
		assertEquals("initialized", event.getEvent());
		assertEquals(response.getSeq() + 1, event.getSeq());
	}

	@Test
	void recordsTheClientSettings() throws IOException {
		assertNull(processor.getInitialize());
		client.request(request());

		Initialize init = processor.getInitialize();
		assertNotNull(init);
		assertEquals("fshstudio", init.getClientID());
		assertEquals("Fsh Studio", init.getClientName());
		assertEquals(Boolean.TRUE, init.getLinesStartAt1());
		assertEquals("path", init.getPathFormat());
	}

	@Test
	void theRequestSeqIsTheRequestsSeq() throws IOException {
		client.nextSeq();
		client.nextSeq();
		Initialize request = request();
		InitializeResponse response = client.request(request, InitializeResponse.class);
		assertEquals(3L, request.getSeq());
		assertEquals(3L, response.getRequestSeq());
	}
}
