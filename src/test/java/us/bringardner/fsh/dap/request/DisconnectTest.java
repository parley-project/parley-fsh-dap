package us.bringardner.fsh.dap.request;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import us.bringardner.fsh.dap.client.DapClient;
import us.bringardner.fsh.dap.server.DapConnection2;
import us.bringardner.fsh.dap.server.DapProcessor;
import us.bringardner.fsh.dap.server.DapServer;
import us.bringardner.fsh.dap.response.DisconnectResponse;
import us.bringardner.fsh.dap.response.InitializeResponse;
import us.bringardner.parley.net.server.SessionLog;

/** `disconnect` through a running processor, asked by a DapClient on a real connection. */
class DisconnectTest {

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

	@Test
	void answersThenEndsTheSession() throws Exception {
		Disconnect request = new Disconnect();
		DisconnectResponse response = client.request(request, DisconnectResponse.class);
		assertEquals(Boolean.TRUE, response.getSuccess());
		assertEquals("disconnect", response.getCommand());
		assertEquals(request.getSeq(), response.getRequestSeq());

		// the adapter closes the connection after the answer
		IOException closed = assertThrows(IOException.class, () -> client.receive(10000));
		assertTrue(closed.getMessage().contains("closed"), closed.getMessage());

		processor.join(10000);
		assertFalse(processor.isAlive(), "the session's thread ended");
		assertEquals(SessionLog.REASON_CLIENT_QUIT, processor.getCloseReason());
	}

	@Test
	void worksAfterInitialize() throws Exception {
		client.request(new Initialize(), InitializeResponse.class);
		client.request(new Disconnect(), DisconnectResponse.class);
		processor.join(10000);
		assertFalse(processor.isAlive());
	}

	@Test
	void theArgumentsAreAccepted() throws Exception {
		Disconnect request = new Disconnect();
		request.setRestart(true);
		request.setTerminateDebuggee(true);
		request.setSuspendDebuggee(false);
		assertEquals(Boolean.TRUE, client.request(request, DisconnectResponse.class).getSuccess());
	}
}
