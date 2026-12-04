package us.bringardner.fsh.dap.request;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.List;

import org.junit.jupiter.api.Test;

import us.bringardner.fsh.dap.event.StoppedEvent;
import us.bringardner.fsh.dap.response.ContinueResponse;
import us.bringardner.fsh.dap.response.InitializeResponse;
import us.bringardner.fsh.dap.response.DataBreakpointInfoResponse;
import us.bringardner.fsh.dap.response.ScopesResponse;
import us.bringardner.fsh.dap.response.SetDataBreakpointsResponse;
import us.bringardner.fsh.dap.response.VariablesResponse;
import us.bringardner.fsh.dap.server.DapProcessor;
import us.bringardner.fsh.dap.type.Breakpoint;
import us.bringardner.fsh.dap.type.DataBreakpoint;
import us.bringardner.fsh.dap.type.Variable;

/** `dataBreakpointInfo` and `setDataBreakpoints`, with real fsh scripts. */
class DataBreakpointsTest extends DebugRequestTestBase {

	// x is set on lines 1 and 3, read on lines 2 and 4; a is an array
	private static final String SCRIPT = "x=1\necho $x\nx=2\ny=$x\na=(p q)\necho done\n";

	private static DataBreakpoint watch(String dataId, String access) {
		DataBreakpoint ret = new DataBreakpoint();
		ret.setDataId(dataId);
		ret.setAccessType(access);
		return ret;
	}

	private SetDataBreakpointsResponse set(DataBreakpoint... asked) throws IOException {
		SetDataBreakpoints request = new SetDataBreakpoints();
		request.setBreakpoints(new java.util.ArrayList<>(List.of(asked)));
		return ok(request, SetDataBreakpointsResponse.class);
	}

	private DataBreakpointInfoResponse info(String name, Long reference) throws IOException {
		DataBreakpointInfo request = new DataBreakpointInfo();
		request.setArgName(name);
		request.setVariablesReference(reference);
		return ok(request, DataBreakpointInfoResponse.class);
	}

	private void resume() throws IOException {
		Continue request = new Continue();
		request.setThreadId(1);
		ok(request, ContinueResponse.class);
	}

	@Test
	void theCapabilityIsOn() throws IOException {
		Initialize request = new Initialize();
		request.setClientID("test");
		request.setAdapterID("fsh");
		assertEquals(Boolean.TRUE, ok(request, InitializeResponse.class).getCapabilities().getSupportsDataBreakpoints());
	}

	@Test
	void notBeforeALaunch() throws IOException {
		DataBreakpointInfo request = new DataBreakpointInfo();
		request.setArgName("x");
		assertError(session.client.request(request), "dataBreakpointInfo", DapProcessor.ERROR_NOT_LAUNCHED, "notLaunched");
		SetDataBreakpoints set = new SetDataBreakpoints();
		set.setBreakpoints(new java.util.ArrayList<>());
		assertError(session.client.request(set), "setDataBreakpoints", DapProcessor.ERROR_NOT_LAUNCHED, "notLaunched");
	}

	@Test
	void aNameThatIsAVariableCanBeWatched() throws IOException {
		launch(script(SCRIPT));
		for(String name : new String[] { "x", "$x", "${x}", "x[1]" }) {
			DataBreakpointInfoResponse response = info(name, null);
			assertEquals("x", response.getDataId(), name);
			assertEquals(List.of("read", "write", "readWrite"), response.getAccessTypes());
			assertEquals(Boolean.FALSE, response.getCanPersist());
		}
		DataBreakpointInfoResponse not = info("1 + 2", null);
		assertNull(not.getDataId());
		assertNotNull(not.getDescription());
	}

	@Test
	void anElementOfAnArrayWatchesTheArray() throws IOException {
		String path = script(SCRIPT);
		launch(path, "stopOnEntry", true);
		// run to line 6, after a is set
		setBreakpoints(path, 6);
		configurationDone();
		nextStop();
		resume();
		nextStop();
		ScopesResponse scopes = ok(scopesRequest(), ScopesResponse.class);
		VariablesResponse script = ok(variablesRequest(scopes.getScopes().get(0).getVariablesReference()), VariablesResponse.class);
		Variable a = null;
		for(Variable v : script.getVariables()) {
			if( v.getName().equals("a") ) {
				a = v;
			}
		}
		assertNotNull(a);
		assertTrue(a.getVariablesReference() > 0);
		// a variable of the scope
		DataBreakpointInfoResponse top = info("a", scopes.getScopes().get(0).getVariablesReference());
		assertEquals("a", top.getDataId());
		// an element of it
		DataBreakpointInfoResponse element = info("0", a.getVariablesReference());
		assertEquals("a", element.getDataId());
	}

	@Test
	void aWriteStopsTheScriptWithTheDataBreakpointReason() throws IOException {
		String path = script(SCRIPT);
		launch(path);
		SetDataBreakpointsResponse response = set(watch("x", "write"));
		assertEquals(1, response.getBreakpoints().size());
		Breakpoint bp = response.getBreakpoints().get(0);
		assertTrue(bp.isVerified(), String.valueOf(bp.getMessage()));
		assertNotNull(bp.getId());
		configurationDone();

		StoppedEvent first = nextStop();
		assertEquals("data breakpoint", first.getReason());
		assertEquals(List.of(bp.getId()), first.getHitBreakpointIds());
		assertTrue(first.getDescription().startsWith("x written"), first.getDescription());
		assertEquals(1, topLine());

		resume();
		StoppedEvent second = nextStop();
		assertEquals("data breakpoint", second.getReason());
		// (the read on line 2 did not stop it)
		assertEquals(3, topLine());
		assertTrue(second.getDescription().contains("2"), second.getDescription());
	}

	@Test
	void aReadStopsTheScript() throws IOException {
		launch(script(SCRIPT));
		set(watch("x", "read"));
		configurationDone();
		StoppedEvent first = nextStop();
		assertEquals("data breakpoint", first.getReason());
		assertEquals("x read", first.getDescription());
		assertEquals(2, topLine());
	}

	@Test
	void readWriteStopsAtBoth() throws IOException {
		launch(script(SCRIPT));
		set(watch("x", "readWrite"));
		configurationDone();
		long[] expected = { 1, 2, 3, 4 };
		for(int idx=0; idx < expected.length; idx++) {
			assertEquals("data breakpoint", nextStop().getReason());
			assertEquals(expected[idx], topLine());
			resume();
		}
	}

	@Test
	void settingThemAgainReplacesThem() throws IOException {
		String path = script(SCRIPT);
		launch(path);
		set(watch("x", "write"));
		SetDataBreakpointsResponse none = set();
		assertTrue(none.getBreakpoints().isEmpty());
		setBreakpoints(path, 6);
		configurationDone();
		// (only the line breakpoint stops it)
		StoppedEvent stop = nextStop();
		assertEquals("breakpoint", stop.getReason());
		assertEquals(6, topLine());
	}

	@Test
	void whatCannotBeWatchedIsNotVerified() throws IOException {
		launch(script(SCRIPT));
		DataBreakpoint withCondition = watch("x", "write");
		withCondition.setCondition("x > 1");
		DataBreakpoint withHits = watch("x", "write");
		withHits.setHitCondition("2");
		SetDataBreakpointsResponse response = set(watch("1 + 2", "write"), watch("x", "execute"), withCondition, withHits, watch("y", null));
		List<Breakpoint> answers = response.getBreakpoints();
		assertEquals(5, answers.size());
		for(int idx=0; idx < 4; idx++) {
			assertFalse(answers.get(idx).isVerified(), "answer "+idx);
			assertNotNull(answers.get(idx).getMessage(), "answer "+idx);
		}
		// (no access type is a write)
		assertTrue(answers.get(4).isVerified());
	}

	@Test
	void notWithNoDebug() throws IOException {
		launch(script(SCRIPT), "noDebug", true);
		DataBreakpointInfo request = new DataBreakpointInfo();
		request.setArgName("x");
		assertError(session.client.request(request), "dataBreakpointInfo", DapProcessor.ERROR_NOT_DEBUGGING, "notDebugging");
		SetDataBreakpointsResponse response = set(watch("x", "write"));
		assertFalse(response.getBreakpoints().get(0).isVerified());
	}

	private static Scopes scopesRequest() {
		Scopes ret = new Scopes();
		ret.setFrameId(1);
		return ret;
	}

	private static Variables variablesRequest(long reference) {
		Variables ret = new Variables();
		ret.setVariablesReference(reference);
		return ret;
	}
}
