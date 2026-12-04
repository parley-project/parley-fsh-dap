package us.bringardner.fsh.dap.request;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;

import org.junit.jupiter.api.Test;

import us.bringardner.fsh.dap.event.TerminatedEvent;
import us.bringardner.fsh.dap.response.ContinueResponse;

/**
 * Run to Line as a client does it (decided T54): a breakpoint on the line, `continue`, and the
 * breakpoint taken off at the stop. The adapter has no request of its own for it.
 */
class RunToLineTest extends DebugRequestTestBase {

	private static final String SCRIPT = "x=1\nx=2\nx=3\nx=4\necho done\n";

	private void resume() throws IOException {
		Continue request = new Continue();
		request.setThreadId(1);
		ok(request, ContinueResponse.class);
	}

	@Test
	void runsToTheLineAndStopsThere() throws IOException {
		String path = script(SCRIPT);
		launch(path, "stopOnEntry", true);
		configurationDone();
		assertEquals("entry", nextStop().getReason());
		assertEquals(1, topLine());

		setBreakpoints(path, 4);
		resume();
		assertEquals("breakpoint", nextStop().getReason());
		assertEquals(4, topLine());

		// (taken off again: the script runs to its end)
		ok(setBreakpointsRequest(path), us.bringardner.fsh.dap.response.SetBreakpointsResponse.class);
		resume();
		session.eventsUntil(TerminatedEvent.class);
	}

	@Test
	void stopsSoonerAtABreakpointOnTheWay() throws IOException {
		String path = script(SCRIPT);
		launch(path, "stopOnEntry", true);
		configurationDone();
		nextStop();

		// the user's breakpoint on line 2, and the run to line 4
		setBreakpoints(path, 2, 4);
		resume();
		nextStop();
		assertEquals(2, topLine());
		resume();
		nextStop();
		assertEquals(4, topLine());
		ok(setBreakpointsRequest(path), us.bringardner.fsh.dap.response.SetBreakpointsResponse.class);
		resume();
		session.eventsUntil(TerminatedEvent.class);
	}
}
