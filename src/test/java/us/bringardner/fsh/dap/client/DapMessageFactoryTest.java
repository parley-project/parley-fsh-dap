package us.bringardner.fsh.dap.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

import us.bringardner.fsh.dap.base.AbstractDapRequest;
import us.bringardner.fsh.dap.base.BaseDapResponse;
import us.bringardner.fsh.dap.base.BaseEvent;
import us.bringardner.fsh.dap.base.BaseMessage;
import us.bringardner.fsh.dap.event.OutputEvent;
import us.bringardner.fsh.dap.event.StoppedEvent;
import us.bringardner.fsh.dap.server.DapCommandFactory;
import us.bringardner.fsh.dap.request.Initialize;
import us.bringardner.fsh.dap.request.RunInTerminal;
import us.bringardner.fsh.dap.response.ContinueResponse;
import us.bringardner.fsh.dap.response.ErrorResponse;
import us.bringardner.fsh.dap.response.InitializeResponse;
import us.bringardner.parley.dap.json.JsonException;

class DapMessageFactoryTest {

	private final DapMessageFactory factory = new DapMessageFactory();

	@Test
	void aResponseIsTheClassOfItsCommand() throws JsonException {
		BaseMessage m = factory.parse("{\"seq\":5,\"type\":\"response\",\"request_seq\":2,\"success\":true,\"command\":\"initialize\"}");
		assertTrue(m instanceof InitializeResponse, m.getClass().getName());
		assertEquals(2L, ((BaseDapResponse) m).getRequestSeq());
		assertEquals(5L, m.getSeq());
	}

	@Test
	void aResponseBodyIsRead() throws JsonException {
		BaseMessage m = factory.parse("{\"seq\":5,\"type\":\"response\",\"request_seq\":2,\"success\":true,\"command\":\"continue\",\"body\":{\"allThreadsContinued\":true}}");
		assertEquals(Boolean.TRUE, ((ContinueResponse) m).getAllThreadsContinued());
	}

	@Test
	void aFailedResponseIsAnErrorResponseWhateverTheCommand() throws JsonException {
		BaseMessage m = factory.parse("{\"seq\":5,\"type\":\"response\",\"request_seq\":2,\"success\":false,\"command\":\"launch\","
				+ "\"message\":\"failed\",\"body\":{\"error\":{\"id\":500,\"format\":\"No\"}}}");
		assertTrue(m instanceof ErrorResponse, m.getClass().getName());
		assertEquals("No", ((ErrorResponse) m).getError().getFormat());
	}

	@Test
	void aFailedResponseWithoutABodyIsStillAnErrorResponse() throws JsonException {
		BaseMessage m = factory.parse("{\"seq\":5,\"type\":\"response\",\"request_seq\":2,\"success\":false,\"command\":\"next\",\"message\":\"cancelled\"}");
		assertTrue(m instanceof ErrorResponse);
		assertEquals("cancelled", ((ErrorResponse) m).getMessage());
	}

	@Test
	void anUnknownResponseIsKeptAsAPlainResponse() throws JsonException {
		BaseMessage m = factory.parse("{\"seq\":5,\"type\":\"response\",\"request_seq\":2,\"success\":true,\"command\":\"newThing\",\"body\":{\"x\":1}}");
		assertSame(BaseDapResponse.class, m.getClass());
		assertEquals("newThing", ((BaseDapResponse) m).getCommand());
	}

	@Test
	void anEventIsTheClassOfItsName() throws JsonException {
		BaseMessage m = factory.parse("{\"seq\":6,\"type\":\"event\",\"event\":\"stopped\",\"body\":{\"reason\":\"breakpoint\",\"threadId\":1}}");
		assertTrue(m instanceof StoppedEvent, m.getClass().getName());
		assertEquals("stopped", ((BaseEvent) m).getEvent());
	}

	@Test
	void anEventBodyIsRead() throws JsonException {
		BaseMessage m = factory.parse("{\"seq\":6,\"type\":\"event\",\"event\":\"output\",\"body\":{\"category\":\"stdout\",\"output\":\"hi\\n\"}}");
		assertEquals("hi\n", ((OutputEvent) m).getOutput());
	}

	@Test
	void anUnknownEventIsKeptAsAPlainEvent() throws JsonException {
		BaseMessage m = factory.parse("{\"seq\":6,\"type\":\"event\",\"event\":\"newThing\"}");
		assertSame(BaseEvent.class, m.getClass());
		assertEquals("newThing", ((BaseEvent) m).getEvent());
	}

	@Test
	void aRequestOfTheAdapterIsTheClassOfItsCommand() throws JsonException {
		BaseMessage m = factory.parse("{\"seq\":7,\"type\":\"request\",\"command\":\"runInTerminal\",\"arguments\":{\"cwd\":\"/tmp\",\"args\":[\"a\"]}}");
		assertTrue(m instanceof RunInTerminal, m.getClass().getName());
		assertEquals("/tmp", ((RunInTerminal) m).getCwd());
	}

	@Test
	void anUnknownRequestIsAnError() {
		assertThrows(JsonException.class, () -> factory.parse("{\"seq\":7,\"type\":\"request\",\"command\":\"nothing\"}"));
	}

	@Test
	void whatIsNotAMessageIsAnError() {
		assertThrows(JsonException.class, () -> factory.parse("{\"seq\":7}"));
		assertThrows(JsonException.class, () -> factory.parse("[1,2]"));
		assertThrows(JsonException.class, () -> factory.parse("not json"));
	}

	@Test
	void everyRequestHasAResponseAndEveryEventClassIsRegistered() throws Exception {
		DapCommandFactory requests = new DapCommandFactory();
		Path src = Paths.get("src/main/java/us/bringardner/fsh/dap");
		List<String> names;
		try (Stream<Path> s = Files.list(src.resolve("request"))) {
			names = s.map(p -> p.getFileName().toString().replace(".java", "")).sorted().collect(Collectors.toList());
		}
		assertEquals(45, names.size());
		for (String name : names) {
			String command = (String) Class.forName("us.bringardner.fsh.dap.request." + name).getField("NAME").get(null);
			assertTrue(requests.getCommand(command) instanceof AbstractDapRequest, command);
			BaseMessage m = factory.parse("{\"seq\":1,\"type\":\"response\",\"request_seq\":1,\"success\":true,\"command\":\"" + command + "\"}");
			assertEquals(name + "Response", m.getClass().getSimpleName(), command);
		}
		try (Stream<Path> s = Files.list(src.resolve("event"))) {
			for (Path p : s.collect(Collectors.toList())) {
				String cls = p.getFileName().toString().replace(".java", "");
				String base = cls.substring(0, cls.length() - "Event".length());
				String event = Character.toLowerCase(base.charAt(0)) + base.substring(1);
				assertEquals(event, Class.forName("us.bringardner.fsh.dap.event." + cls).getField("NAME").get(null), cls);
				BaseMessage m = factory.parse("{\"seq\":1,\"type\":\"event\",\"event\":\"" + event + "\"}");
				assertEquals(cls, m.getClass().getSimpleName(), event);
			}
		}
		assertTrue(new Initialize().getCommand().equals("initialize"));
	}
}
