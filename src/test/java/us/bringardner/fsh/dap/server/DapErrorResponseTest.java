package us.bringardner.fsh.dap.server;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import us.bringardner.fsh.dap.base.BaseDapResponse;
import us.bringardner.fsh.dap.base.BaseMessage;
import us.bringardner.fsh.dap.client.DapClient;
import us.bringardner.fsh.dap.event.InitializedEvent;
import us.bringardner.fsh.dap.request.Initialize;
import us.bringardner.fsh.dap.request.ExceptionInfo;
import us.bringardner.fsh.dap.response.ErrorResponse;

/** What a client gets when a request fails: a response with success=false, never a line of text. */
class DapErrorResponseTest {

	private ServerSocket listener;
	private DapClient client;
	private DapProcessor processor;

	@BeforeEach
	void connect() throws IOException {
		listener = new ServerSocket(0, 1, InetAddress.getLoopbackAddress());
		client = new DapClient(new Socket(InetAddress.getLoopbackAddress(), listener.getLocalPort()));
		Socket accepted = listener.accept();
		processor = new DapProcessor();
		processor.setServer(new DapServer());
		processor.setConnection(new DapConnection2(accepted));
	}

	@AfterEach
	void close() throws Exception {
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

	private ErrorResponse receiveError() throws IOException {
		BaseMessage message = client.receive(10000);
		assertTrue(message instanceof ErrorResponse, message.getClass().getName());
		return (ErrorResponse) message;
	}

	private static void assertFailure(ErrorResponse response, long requestSeq, String command, long id) {
		assertEquals(Boolean.FALSE, response.getSuccess());
		assertEquals(requestSeq, response.getRequestSeq());
		assertEquals(command, response.getCommand());
		assertEquals(id, response.getError().getId());
	}

	@Test
	void anUnknownCommandIsAnErrorResponse() throws IOException {
		processor.start();
		client.sendRaw("{\"seq\":7,\"type\":\"request\",\"command\":\"frobnicate\"}");
		ErrorResponse response = receiveError();
		assertFailure(response, 7, "frobnicate", 500);
		assertEquals("Unknown request: frobnicate", response.getError().getFormat());
	}

	@Test
	void aRequestThatIsNotImplementedIsAnErrorResponse() throws IOException {
		processor.start();
		ExceptionInfo request = new ExceptionInfo();
		BaseDapResponse response = client.request(request);
		assertTrue(response instanceof ErrorResponse);
		assertFailure((ErrorResponse) response, request.getSeq(), "exceptionInfo", 500);
		assertEquals("The exceptionInfo request failed.", ((ErrorResponse) response).getError().getFormat());
	}

	@Test
	void aLineThatIsNotJsonIsAnErrorResponseWithRequestSeqZero() throws IOException {
		processor.start();
		client.sendRaw("this is not json");
		assertFailure(receiveError(), 0, "", 500);
	}

	@Test
	void theSessionGoesOnAfterAnError() throws IOException {
		processor.start();
		client.sendRaw("{\"seq\":1,\"type\":\"request\",\"command\":\"frobnicate\"}");
		assertFailure(receiveError(), 1, "frobnicate", 500);

		BaseDapResponse response = client.request(new Initialize());
		assertEquals(Boolean.TRUE, response.getSuccess());
		assertTrue(client.nextEvent(5000) instanceof InitializedEvent);
	}

	@Test
	void anErrorAfterARequestDoesNotNameTheOldRequest() throws IOException {
		processor.start();
		client.sendRaw("{\"seq\":3,\"type\":\"request\",\"command\":\"frobnicate\"}");
		assertFailure(receiveError(), 3, "frobnicate", 500);
		client.sendRaw("garbage");
		assertFailure(receiveError(), 0, "", 500);
	}

	@Test
	void seqsOfTheMessagesGoUp() throws IOException {
		processor.start();
		client.sendRaw("{\"seq\":1,\"type\":\"request\",\"command\":\"frobnicate\"}");
		long a = receiveError().getSeq();
		client.sendRaw("{\"seq\":2,\"type\":\"request\",\"command\":\"frobnicate\"}");
		long b = receiveError().getSeq();
		assertEquals(a + 1, b);
	}

	@Test
	void aLineThatIsTooLongIsAnErrorResponse() throws IOException {
		// the processor's thread is not running: the methods are called here
		processor.replyLineTooLong(10);
		ErrorResponse response = receiveError();
		assertFailure(response, 0, "", 500);
		assertEquals(Boolean.TRUE, response.getError().getShowUser());
	}

	@Test
	void aRefusedCommandIsAnErrorResponseTheUserSees() throws IOException {
		processor.replyNotAuthorized(new Initialize(), "missing permission");
		ErrorResponse response = receiveError();
		assertFailure(response, 0, "", 500);
		assertEquals("initialize refused: missing permission", response.getError().getFormat());
		assertEquals(Boolean.TRUE, response.getError().getShowUser());
	}

	@Test
	void aPermissionThatCantBeCheckedIsATemporaryError() throws IOException {
		processor.replyPermissionUnavailable(new Initialize());
		assertFailure(receiveError(), 0, "", 400);
	}

	@Test
	void aReplyOutsideARequestIsNotSent() throws IOException {
		processor.reply(500, "nothing to answer");
		// the next message the client gets is this one, not the reply above
		processor.send(new InitializedEvent());
		BaseMessage event = client.receive(10000);
		assertTrue(event instanceof InitializedEvent, event.getClass().getName());
		assertEquals(1L, event.getSeq());
	}
}
