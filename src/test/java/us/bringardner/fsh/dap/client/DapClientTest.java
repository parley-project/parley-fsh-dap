package us.bringardner.fsh.dap.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import us.bringardner.fsh.dap.base.BaseDapResponse;
import us.bringardner.fsh.dap.base.BaseEvent;
import us.bringardner.fsh.dap.request.Initialize;
import us.bringardner.fsh.dap.request.Launch;
import us.bringardner.fsh.dap.response.ErrorResponse;
import us.bringardner.fsh.dap.response.InitializeResponse;
import us.bringardner.fsh.dap.response.RunInTerminalResponse;
import us.bringardner.parley.dap.DapFraming;
import us.bringardner.parley.json.PlainJson;

/** The client against a scripted adapter: the test plays the adapter on the other end of a real connection. */
class DapClientTest {

	private ServerSocket listener;
	private Socket adapterSide;
	private DapClient client;
	private InputStream fromClient;
	private ExecutorService adapter;

	@BeforeEach
	void connect() throws IOException {
		listener = new ServerSocket(0, 1, InetAddress.getLoopbackAddress());
		client = DapClient.connect("127.0.0.1", listener.getLocalPort());
		adapterSide = listener.accept();
		adapterSide.setSoTimeout(10000);
		fromClient = adapterSide.getInputStream();
		adapter = Executors.newSingleThreadExecutor();
	}

	@AfterEach
	void close() throws Exception {
		adapter.shutdownNow();
		try {
			client.close();
		} finally {
			try {
				adapterSide.close();
			} finally {
				listener.close();
			}
		}
	}

	private <T> Future<T> adapter(Callable<T> script) {
		return adapter.submit(script);
	}

	@SuppressWarnings("unchecked")
	private Map<String, Object> adapterReads() throws IOException {
		String json = DapFraming.read(fromClient);
		assertNotNull(json, "the client closed the connection");
		return (Map<String, Object>) PlainJson.parseObject(json);
	}

	private void adapterSends(String json) throws IOException {
		DapFraming.write(adapterSide.getOutputStream(), json);
	}

	private static long seq(Map<String, Object> m) {
		return ((Number) m.get("seq")).longValue();
	}

	@Test
	void requestSendsTheNextSeqAndReturnsTheMatchingResponse() throws Exception {
		Future<Long> script = adapter(() -> {
			Map<String, Object> request = adapterReads();
			assertEquals("initialize", request.get("command"));
			adapterSends("{\"seq\":1,\"type\":\"response\",\"request_seq\":" + seq(request)
					+ ",\"success\":true,\"command\":\"initialize\"}");
			return seq(request);
		});
		BaseDapResponse response = client.request(new Initialize());
		assertTrue(response instanceof InitializeResponse);
		assertEquals(Long.valueOf(response.getRequestSeq()), script.get(10, TimeUnit.SECONDS));
		assertEquals(1L, response.getRequestSeq());
	}

	@Test
	void seqGoesUpWithEveryRequest() throws Exception {
		Future<Long> script = adapter(() -> {
			long first = seq(adapterReads());
			adapterSends("{\"seq\":1,\"type\":\"response\",\"request_seq\":" + first + ",\"success\":true,\"command\":\"initialize\"}");
			long second = seq(adapterReads());
			adapterSends("{\"seq\":2,\"type\":\"response\",\"request_seq\":" + second + ",\"success\":true,\"command\":\"initialize\"}");
			return second - first;
		});
		client.request(new Initialize());
		client.request(new Initialize());
		assertEquals(1L, script.get(10, TimeUnit.SECONDS).longValue());
	}

	@Test
	void eventsThatArriveWhileWaitingAreKeptInOrder() throws Exception {
		adapter(() -> {
			Map<String, Object> request = adapterReads();
			adapterSends("{\"seq\":1,\"type\":\"event\",\"event\":\"initialized\"}");
			adapterSends("{\"seq\":2,\"type\":\"event\",\"event\":\"output\",\"body\":{\"output\":\"hi\"}}");
			adapterSends("{\"seq\":3,\"type\":\"response\",\"request_seq\":" + seq(request)
					+ ",\"success\":true,\"command\":\"initialize\"}");
			return null;
		});
		client.request(new Initialize());
		assertEquals(2, client.pendingEvents());
		assertEquals("initialized", client.nextEvent(1000).getEvent());
		assertEquals("output", client.nextEvent(1000).getEvent());
		assertEquals(0, client.pendingEvents());
	}

	@Test
	void nextEventWaitsForAnEventThatArrivesLater() throws Exception {
		adapter(() -> {
			Thread.sleep(200);
			adapterSends("{\"seq\":1,\"type\":\"event\",\"event\":\"stopped\",\"body\":{\"reason\":\"pause\"}}");
			return null;
		});
		BaseEvent event = client.nextEvent(5000);
		assertNotNull(event);
		assertEquals("stopped", event.getEvent());
	}

	@Test
	void nextEventIsNullWhenNothingComes() throws IOException {
		assertNull(client.nextEvent(100));
	}

	@Test
	void aFailedResponseIsAnErrorResponse() throws Exception {
		adapter(() -> {
			Map<String, Object> request = adapterReads();
			adapterSends("{\"seq\":1,\"type\":\"response\",\"request_seq\":" + seq(request)
					+ ",\"success\":false,\"command\":\"launch\",\"message\":\"failed\",\"body\":{\"error\":{\"id\":500,\"format\":\"No\"}}}");
			return null;
		});
		BaseDapResponse response = client.request(new Launch());
		assertTrue(response instanceof ErrorResponse);
		assertEquals(500L, ((ErrorResponse) response).getError().getId());
	}

	@Test
	void requestWithAClassFailsWhenTheResponseIsAnotherClass() throws Exception {
		adapter(() -> {
			Map<String, Object> request = adapterReads();
			adapterSends("{\"seq\":1,\"type\":\"response\",\"request_seq\":" + seq(request)
					+ ",\"success\":false,\"command\":\"initialize\",\"message\":\"nope\"}");
			return null;
		});
		IOException e = assertThrows(IOException.class, () -> client.request(new Initialize(), InitializeResponse.class));
		assertTrue(e.getMessage().contains("nope"), e.getMessage());
	}

	@Test
	void aRequestOfTheAdapterGoesToTheHandler() throws Exception {
		client.setRequestHandler(request -> {
			assertEquals("runInTerminal", request.getCommand());
			RunInTerminalResponse r = new RunInTerminalResponse();
			r.setSuccess(true);
			return r;
		});
		Future<Map<String, Object>> script = adapter(() -> {
			Map<String, Object> request = adapterReads();
			adapterSends("{\"seq\":50,\"type\":\"request\",\"command\":\"runInTerminal\",\"arguments\":{\"cwd\":\"/tmp\",\"args\":[\"a\"]}}");
			Map<String, Object> answer = adapterReads();
			adapterSends("{\"seq\":51,\"type\":\"response\",\"request_seq\":" + seq(request)
					+ ",\"success\":true,\"command\":\"initialize\"}");
			return answer;
		});
		client.request(new Initialize());
		Map<String, Object> answer = script.get(10, TimeUnit.SECONDS);
		assertEquals("response", answer.get("type"));
		assertEquals(50L, ((Number) answer.get("request_seq")).longValue());
		assertEquals("runInTerminal", answer.get("command"));
		assertEquals(Boolean.TRUE, answer.get("success"));
	}

	@Test
	void withoutAHandlerTheClientAnswersAnAdapterRequestWithAnError() throws Exception {
		Future<Map<String, Object>> script = adapter(() -> {
			Map<String, Object> request = adapterReads();
			adapterSends("{\"seq\":50,\"type\":\"request\",\"command\":\"runInTerminal\",\"arguments\":{\"cwd\":\"/tmp\",\"args\":[\"a\"]}}");
			Map<String, Object> answer = adapterReads();
			adapterSends("{\"seq\":51,\"type\":\"response\",\"request_seq\":" + seq(request)
					+ ",\"success\":true,\"command\":\"initialize\"}");
			return answer;
		});
		client.request(new Initialize());
		Map<String, Object> answer = script.get(10, TimeUnit.SECONDS);
		assertEquals(50L, ((Number) answer.get("request_seq")).longValue());
		assertEquals(Boolean.FALSE, answer.get("success"));
	}

	@Test
	void aRequestTimesOut() throws Exception {
		adapter(() -> adapterReads());
		assertThrows(SocketTimeoutException.class, () -> client.request(new Initialize(), 200));
	}

	@Test
	void aTimeOutInTheMiddleOfAMessageDoesNotLoseIt() throws Exception {
		String json = "{\"seq\":1,\"type\":\"event\",\"event\":\"initialized\"}";
		byte [] all = DapFraming.frame(json);
		adapterSide.getOutputStream().write(all, 0, all.length - 10);
		adapterSide.getOutputStream().flush();
		assertThrows(SocketTimeoutException.class, () -> client.receive(100));
		adapterSide.getOutputStream().write(all, all.length - 10, 10);
		adapterSide.getOutputStream().flush();
		assertEquals("initialized", client.nextEvent(5000).getEvent());
	}

	@Test
	void aClosedConnectionIsAnError() throws Exception {
		adapter(() -> {
			adapterReads();
			adapterSide.close();
			return null;
		});
		IOException e = assertThrows(IOException.class, () -> client.request(new Initialize()));
		assertTrue(e.getMessage().contains("closed"), e.getMessage());
	}

	@Test
	void aResponseToAnotherRequestIsAnError() throws Exception {
		adapter(() -> {
			Map<String, Object> request = adapterReads();
			adapterSends("{\"seq\":1,\"type\":\"response\",\"request_seq\":" + (seq(request) + 5)
					+ ",\"success\":true,\"command\":\"initialize\"}");
			return null;
		});
		assertThrows(IOException.class, () -> client.request(new Initialize()));
	}

	@Test
	void sendRawSendsTheTextAsOneMessage() throws Exception {
		client.sendRaw("not json");
		assertEquals("not json", DapFraming.read(fromClient));
	}
}
