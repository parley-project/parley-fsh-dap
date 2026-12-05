package us.bringardner.fsh.dap.request;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.List;

import org.junit.jupiter.api.Test;

import us.bringardner.fsh.dap.base.AbstractDapRequest;
import us.bringardner.fsh.dap.base.BaseEvent;
import us.bringardner.fsh.dap.event.OutputEvent;
import us.bringardner.fsh.dap.event.StoppedEvent;
import us.bringardner.fsh.dap.response.ContinueResponse;
import us.bringardner.fsh.dap.response.NextResponse;
import us.bringardner.fsh.dap.response.PauseResponse;
import us.bringardner.fsh.dap.response.StepInResponse;
import us.bringardner.fsh.dap.response.StepOutResponse;
import us.bringardner.fsh.dap.response.TerminateResponse;
import us.bringardner.fsh.dap.server.DapProcessor;

/** `continue`, `next`, `stepIn`, `stepOut` and `pause`, with real fsh scripts. */
class ResumeRequestsTest extends DebugRequestTestBase {

	private static final String FOUR_LINES = "x=1\nx=2\nx=3\necho done\n";
	// the function's body is line 2; it is called on line 4
	private static final String FUNCTION = "f() {\n  echo in\n}\nf\necho after\n";

	private static Continue resumeRequest() {
		Continue ret = new Continue();
		ret.setThreadId(1);
		return ret;
	}

	private static Next next() {
		Next ret = new Next();
		ret.setThreadId(1);
		return ret;
	}

	private static StepIn stepIn() {
		StepIn ret = new StepIn();
		ret.setThreadId(1);
		return ret;
	}

	private static StepOut stepOut() {
		StepOut ret = new StepOut();
		ret.setThreadId(1);
		return ret;
	}

	private static Pause pause(long threadId) {
		Pause ret = new Pause();
		ret.setThreadId(threadId);
		return ret;
	}

	private AbstractDapRequest[] resumes() {
		return new AbstractDapRequest[] { resumeRequest(), next(), stepIn(), stepOut() };
	}

	@Test
	void nothingResumesBeforeALaunch() throws IOException {
		for(AbstractDapRequest request : resumes()) {
			assertError(session.client.request(request), request.getCommand(), DapProcessor.ERROR_NOT_LAUNCHED, "notLaunched");
		}
		assertError(session.client.request(pause(1)), "pause", DapProcessor.ERROR_NOT_LAUNCHED, "notLaunched");
	}

	@Test
	void nothingResumesWhileTheScriptIsNotStopped() throws IOException {
		launch(script(FOUR_LINES));
		// (it has not started)
		for(AbstractDapRequest request : resumes()) {
			assertError(session.client.request(request), request.getCommand(), DapProcessor.ERROR_NOT_STOPPED, "notStopped");
		}
		assertError(session.client.request(pause(1)), "pause", DapProcessor.ERROR_NOT_RUNNING, "notRunning");
	}

	@Test
	void theThreadMustBeTheScripts() throws IOException {
		launch(script(FOUR_LINES), "stopOnEntry", true);
		configurationDone();
		nextStop();
		Continue wrong = resumeRequest();
		wrong.setThreadId(7);
		assertError(session.client.request(wrong), "continue", DapProcessor.ERROR_INVALID_ARGUMENTS, "invalidArguments");
		assertError(session.client.request(pause(7)), "pause", DapProcessor.ERROR_INVALID_ARGUMENTS, "invalidArguments");
		// it is still stopped, where it was
		assertEquals(1, topLine());
	}

	@Test
	void noDebugCannotBeSteppedOrPaused() throws IOException {
		launch(script(FOUR_LINES), "noDebug", true);
		for(AbstractDapRequest request : resumes()) {
			assertError(session.client.request(request), request.getCommand(), DapProcessor.ERROR_NOT_DEBUGGING, "notDebugging");
		}
		assertError(session.client.request(pause(1)), "pause", DapProcessor.ERROR_NOT_DEBUGGING, "notDebugging");
	}

	@Test
	void continueRunsToTheEndAndAnswersFirst() throws IOException {
		launch(script(FOUR_LINES), "stopOnEntry", true);
		configurationDone();
		nextStop();

		ContinueResponse response = ok(resumeRequest(), ContinueResponse.class);
		assertEquals(Boolean.TRUE, response.getAllThreadsContinued());
		// no event came before the response: it is the first thing after the stop
		assertEquals("done\n", runToEnd());
	}

	@Test
	void nextStopsAtTheNextLine() throws IOException {
		launch(script(FOUR_LINES), "stopOnEntry", true);
		configurationDone();
		assertEquals("entry", nextStop().getReason());
		assertEquals(1, topLine());

		for(int line=2; line <= 4; line++) {
			ok(next(), NextResponse.class);
			StoppedEvent stop = nextStop();
			assertEquals("step", stop.getReason());
			assertEquals(1L, stop.getThreadId());
			assertEquals(line, topLine());
		}
		ok(next(), NextResponse.class);
		assertEquals("done\n", runToEnd());
	}

	@Test
	void nextRunsTheFunctionItCalls() throws IOException {
		launch(script(FUNCTION), "stopOnEntry", true);
		configurationDone();
		nextStop();
		// the definition on line 1; the next statement is the call on line 4
		ok(next(), NextResponse.class);
		nextStop();
		assertEquals(4, topLine());

		ok(next(), NextResponse.class);
		List<BaseEvent> before = new java.util.ArrayList<>();
		assertEquals("step", nextStop(before).getReason());
		assertEquals(5, topLine());
		assertEquals("in\n", stdout(before));
		assertEquals(1, stackDepth());
	}

	private int stackDepth() throws IOException {
		StackTrace request = new StackTrace();
		request.setThreadId(1);
		return ok(request, us.bringardner.fsh.dap.response.StackTraceResponse.class).getStackFrames().size();
	}

	@Test
	void stepInGoesIntoTheFunctionAndStepOutComesBack() throws IOException {
		launch(script(FUNCTION), "stopOnEntry", true);
		configurationDone();
		nextStop();
		ok(next(), NextResponse.class);
		nextStop();
		assertEquals(4, topLine());

		// it stops on the line that opens the function's body (the same one as its definition), then runs it
		ok(stepIn(), StepInResponse.class);
		assertEquals("step", nextStop().getReason());
		assertEquals(1, topLine());
		assertEquals(2, stackDepth());
		ok(next(), NextResponse.class);
		nextStop();
		assertEquals(2, topLine());

		ok(stepOut(), StepOutResponse.class);
		assertEquals("step", nextStop().getReason());
		assertEquals(5, topLine());
		assertEquals(1, stackDepth());
	}

	@Test
	void stepInStopsAtOneStatementOfALineThatHasSeveral() throws IOException {
		launch(script("x=1; y=2; z=3\necho done\n"), "stopOnEntry", true);
		configurationDone();
		nextStop();
		// (the entry, and any stop that isn't a Step Into: the whole line)
		assertEquals(null, topFrame().getEndColumn());

		// the second statement, y=2: columns start at 1 and the end is just past it
		ok(stepIn(), StepInResponse.class);
		assertEquals("step", nextStop().getReason());
		us.bringardner.fsh.dap.type.StackFrame frame = topFrame();
		assertEquals(1, frame.getLine());
		assertEquals(6, frame.getColumn());
		assertEquals(Long.valueOf(1), frame.getEndLine());
		assertEquals(Long.valueOf(9), frame.getEndColumn());

		// the line's last statement, then the next line: the whole of it
		ok(stepIn(), StepInResponse.class);
		nextStop();
		assertEquals(11, topFrame().getColumn());
		ok(stepIn(), StepInResponse.class);
		nextStop();
		assertEquals(2, topFrame().getLine());
		assertEquals(null, topFrame().getEndColumn());
	}

	@Test
	void theEntryStopsOnlyOnce() throws IOException {
		// line 1 comes round again, in a loop
		launch(script("for i in 1 2; do\n  echo $i\ndone\n"), "stopOnEntry", true);
		configurationDone();
		assertEquals("entry", nextStop().getReason());
		ok(resumeRequest(), ContinueResponse.class);
		assertEquals("1\n2\n", runToEnd());
	}

	@Test
	void aStepThatEndsOnABreakpointIsABreakpointStop() throws IOException {
		String path = script(FOUR_LINES);
		launch(path, "stopOnEntry", true);
		setBreakpoints(path, 3);
		configurationDone();
		nextStop();

		ok(next(), NextResponse.class);
		assertEquals("step", nextStop().getReason());
		ok(next(), NextResponse.class);
		StoppedEvent stop = nextStop();
		assertEquals("breakpoint", stop.getReason());
		assertEquals(3, topLine());
		assertNotNull(stop.getHitBreakpointIds());
	}

	@Test
	void pauseStopsARunningScript() throws IOException {
		launch(script("echo ready\nwhile true; do :; done\n"));
		configurationDone();
		// it is running once it has printed
		BaseEvent first = session.client.nextEvent(DapTestSession.WAIT_MS);
		assertTrue(first instanceof OutputEvent, String.valueOf(first));

		ok(pause(1), PauseResponse.class);
		StoppedEvent stop = nextStop();
		assertEquals("pause", stop.getReason());
		assertEquals(1L, stop.getThreadId());
		assertEquals(2, topLine());

		// it is stopped now, so it can't be paused again
		assertError(session.client.request(pause(1)), "pause", DapProcessor.ERROR_ALREADY_STOPPED, "alreadyStopped");

		ok(resumeRequest(), ContinueResponse.class);
		ok(new Terminate(), TerminateResponse.class);
		runToEnd();
	}

	@Test
	void aStoppedScriptCanBeTerminated() throws IOException {
		launch(script(FOUR_LINES), "stopOnEntry", true);
		configurationDone();
		nextStop();
		ok(new Terminate(), TerminateResponse.class);
		runToEnd();
	}

	@Test
	void afterTheEndNothingResumes() throws IOException {
		launch(script(FOUR_LINES));
		configurationDone();
		runToEnd();
		for(AbstractDapRequest request : resumes()) {
			assertError(session.client.request(request), request.getCommand(), DapProcessor.ERROR_NOT_STOPPED, "notStopped");
		}
		assertError(session.client.request(pause(1)), "pause", DapProcessor.ERROR_NOT_RUNNING, "notRunning");
	}
}
