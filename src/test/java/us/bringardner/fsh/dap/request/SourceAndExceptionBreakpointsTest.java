package us.bringardner.fsh.dap.request;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.List;

import org.junit.jupiter.api.Test;

import us.bringardner.fsh.dap.response.SetExceptionBreakpointsResponse;
import us.bringardner.fsh.dap.response.SourceResponse;
import us.bringardner.fsh.dap.server.DapProcessor;
import us.bringardner.fsh.dap.server.Debuggee;

/** `source` and `setExceptionBreakpoints`. */
class SourceAndExceptionBreakpointsTest extends DebugRequestTestBase {

	private static final String TEXT = "echo one\n# two\necho three\n";

	private Source request(String path, long reference) {
		Source ret = new Source();
		if( path != null ) {
			ret.setSource(source(path));
		}
		ret.setSourceReference(reference);
		return ret;
	}

	@Test
	void sourceNeedsALaunch() throws IOException {
		assertError(session.client.request(request("/x", 0)), "source", DapProcessor.ERROR_NOT_LAUNCHED, "notLaunched");
	}

	@Test
	void sourceGivesTheScriptsTextByItsPath() throws IOException {
		String path = script(TEXT);
		launch(path);
		SourceResponse response = ok(request(path, 0), SourceResponse.class);
		assertEquals(TEXT, response.getContent());
	}

	@Test
	void sourceGivesTheScriptsTextByTheProgramsReference() throws IOException {
		launch(script(TEXT));
		assertEquals(TEXT, ok(request(null, Debuggee.PROGRAM_REFERENCE), SourceResponse.class).getContent());
	}

	@Test
	void sourceIsThereAfterTheScriptEnded() throws IOException {
		String path = script(TEXT);
		launch(path);
		configurationDone();
		runToEnd();
		assertEquals(TEXT, ok(request(path, 0), SourceResponse.class).getContent());
	}

	@Test
	void anotherSourceIsAnError() throws IOException {
		launch(script(TEXT));
		assertError(session.client.request(request(script("other\n"), 0)), "source", DapProcessor.ERROR_INVALID_ARGUMENTS, "invalidArguments");
		assertError(session.client.request(request(null, 42)), "source", DapProcessor.ERROR_INVALID_ARGUMENTS, "invalidArguments");
	}

	@Test
	void noExceptionBreakpointsIsAnAnswerNotAnError() throws IOException {
		launch(script(TEXT));
		SetExceptionBreakpoints request = new SetExceptionBreakpoints();
		request.setFilters(List.of());
		SetExceptionBreakpointsResponse response = ok(request, SetExceptionBreakpointsResponse.class);
		assertNotNull(response);
		// (before a launch too: it is a setting of the client's)
	}

	@Test
	void anExceptionFilterIsAnErrorBecauseThereAreNone() throws IOException {
		SetExceptionBreakpoints request = new SetExceptionBreakpoints();
		request.setFilters(List.of("all"));
		assertError(session.client.request(request), "setExceptionBreakpoints", DapProcessor.ERROR_INVALID_ARGUMENTS, "invalidArguments");
		assertTrue(session.client.request(emptyFilters()).getSuccess());
	}

	private SetExceptionBreakpoints emptyFilters() {
		SetExceptionBreakpoints ret = new SetExceptionBreakpoints();
		ret.setFilters(List.of());
		return ret;
	}
}
