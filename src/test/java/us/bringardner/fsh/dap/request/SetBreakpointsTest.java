package us.bringardner.fsh.dap.request;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import us.bringardner.fsh.dap.base.BaseEvent;
import us.bringardner.fsh.dap.event.StoppedEvent;
import us.bringardner.fsh.dap.response.ContinueResponse;
import us.bringardner.fsh.dap.response.SetBreakpointsResponse;
import us.bringardner.fsh.dap.server.DapProcessor;
import us.bringardner.fsh.dap.type.Breakpoint;

/** `setBreakpoints`, with real fsh scripts stopped by parley-fsh-debug's engine. */
class SetBreakpointsTest extends DebugRequestTestBase {

	private static final String FOUR_LINES = "x=1\nx=2\nx=3\necho done\n";
	private static final String LOOP = "for i in 1 2 3 4 5; do\n  echo $i\ndone\n";

	private void resume() throws IOException {
		Continue request = new Continue();
		request.setThreadId(1);
		ok(request, ContinueResponse.class);
	}

	@Test
	void breakpointsBeforeALaunchAreAnError() throws IOException {
		assertError(session.client.request(setBreakpointsRequest(script(FOUR_LINES), at(1))),
				"setBreakpoints", DapProcessor.ERROR_NOT_LAUNCHED, "notLaunched");
	}

	@Test
	void aSourceNeedsAPath() throws IOException {
		launch(script(FOUR_LINES));
		SetBreakpoints request = new SetBreakpoints();
		request.setSource(new us.bringardner.fsh.dap.type.Source());
		request.setBreakpoints(List.of(at(1)));
		assertError(session.client.request(request), "setBreakpoints", DapProcessor.ERROR_INVALID_ARGUMENTS, "invalidArguments");
	}

	@Test
	void aBreakpointOnAStatementIsVerifiedAndAnswersWhatWasAsked() throws IOException {
		String path = script(FOUR_LINES);
		launch(path);
		SetBreakpointsResponse response = ok(setBreakpointsRequest(path, at(2), at(4)), SetBreakpointsResponse.class);
		assertEquals(2, response.getBreakpoints().size());
		Breakpoint first = response.getBreakpoints().get(0);
		assertTrue(first.isVerified());
		assertNotNull(first.getId());
		assertEquals(2L, first.getLine());
		assertEquals(path, first.getSource().getPath());
		Breakpoint second = response.getBreakpoints().get(1);
		assertEquals(4L, second.getLine());
		assertFalse(first.getId().equals(second.getId()));
	}

	@Test
	void aLineWithNoStatementIsNotVerified() throws IOException {
		String path = script("# a comment\n\necho hi\n");
		launch(path);
		SetBreakpointsResponse response = ok(setBreakpointsRequest(path, at(1), at(2), at(3), at(99)), SetBreakpointsResponse.class);
		List<Breakpoint> answers = response.getBreakpoints();
		assertFalse(answers.get(0).isVerified());
		assertEquals("There is no statement on line 1.", answers.get(0).getMessage());
		assertFalse(answers.get(1).isVerified());
		assertTrue(answers.get(2).isVerified());
		assertFalse(answers.get(3).isVerified());
		assertEquals("There is no statement on line 99.", answers.get(3).getMessage());
	}

	@Test
	void anotherSourceIsNotTheProgram() throws IOException {
		launch(script(FOUR_LINES));
		SetBreakpointsResponse response = ok(setBreakpointsRequest(script(FOUR_LINES), at(2)), SetBreakpointsResponse.class);
		assertFalse(response.getBreakpoints().get(0).isVerified());
		assertEquals("This is not the program that runs.", response.getBreakpoints().get(0).getMessage());
	}

	@Test
	void theOldLinesListWorksToo() throws IOException {
		String path = script(FOUR_LINES);
		launch(path);
		SetBreakpoints request = new SetBreakpoints();
		request.setSource(source(path));
		request.setLines(List.of(3L));
		SetBreakpointsResponse response = ok(request, SetBreakpointsResponse.class);
		assertEquals(1, response.getBreakpoints().size());
		assertTrue(response.getBreakpoints().get(0).isVerified());
		configurationDone();
		assertEquals(3, topLineAtStop());
	}

	private long topLineAtStop() throws IOException {
		StoppedEvent stop = nextStop();
		assertEquals("breakpoint", stop.getReason());
		return topLine();
	}

	@Test
	void theScriptStopsAtTheBreakpoint() throws IOException {
		String path = script(FOUR_LINES);
		launch(path);
		Breakpoint bp = setBreakpoints(path, 3).get(0);
		configurationDone();

		StoppedEvent stop = nextStop();
		assertEquals("breakpoint", stop.getReason());
		assertEquals(1L, stop.getThreadId());
		assertEquals(Boolean.TRUE, stop.getAllThreadsStopped());
		assertEquals(List.of(bp.getId()), stop.getHitBreakpointIds());
		assertEquals(3, topLine());

		resume();
		assertEquals("done\n", runToEnd());
	}

	@Test
	void settingBreakpointsAgainReplacesThem() throws IOException {
		String path = script(FOUR_LINES);
		launch(path);
		setBreakpoints(path, 2);
		SetBreakpointsResponse none = ok(setBreakpointsRequest(path), SetBreakpointsResponse.class);
		assertTrue(none.getBreakpoints().isEmpty());
		configurationDone();

		// nothing stops it
		assertEquals("done\n", runToEnd());
	}

	@Test
	void breakpointsCanBeSetWhileTheScriptIsStopped() throws IOException {
		String path = script(FOUR_LINES);
		launch(path, "stopOnEntry", true);
		configurationDone();
		assertEquals("entry", nextStop().getReason());
		assertEquals(1, topLine());

		setBreakpoints(path, 4);
		resume();
		StoppedEvent stop = nextStop();
		assertEquals("breakpoint", stop.getReason());
		assertEquals(4, topLine());
	}

	@Test
	void aClientThatCountsLinesFrom0IsAnsweredFrom0() throws IOException {
		// a second session: this one's initialize already said lines start at 1
		try( DapTestSession zero = new DapTestSession() ) {
			Initialize init = new Initialize();
			init.setClientID("test");
			init.setAdapterID("fsh");
			init.setLinesStartAt1(false);
			init.setColumnsStartAt1(false);
			assertEquals(Boolean.TRUE, zero.client.request(init).getSuccess());
			assertNotNull(zero.client.nextEvent(DapTestSession.WAIT_MS));

			String path = script(FOUR_LINES);
			zero.client.request(DapTestSession.launch("program", path));
			SetBreakpointsResponse response = zero.client.request(setBreakpointsRequest(path, at(2)), SetBreakpointsResponse.class);
			assertTrue(response.getBreakpoints().get(0).isVerified());
			assertEquals(2L, response.getBreakpoints().get(0).getLine());
			zero.client.request(new ConfigurationDone());

			List<BaseEvent> events = zero.eventsUntil(StoppedEvent.class);
			assertEquals("breakpoint", ((StoppedEvent) events.get(events.size()-1)).getReason());
			StackTrace trace = new StackTrace();
			trace.setThreadId(1);
			us.bringardner.fsh.dap.response.StackTraceResponse stack =
					zero.client.request(trace, us.bringardner.fsh.dap.response.StackTraceResponse.class);
			// line 2 from 0 is the script's third line
			assertEquals(2L, stack.getStackFrames().get(0).getLine());
			assertEquals(0L, stack.getStackFrames().get(0).getColumn());
		}
	}

	@Test
	void aConditionStopsWhereItIsTrue() throws IOException {
		String path = script(LOOP);
		launch(path);
		SetBreakpointsResponse response = ok(setBreakpointsRequest(path, at(2, "[ $i -eq 3 ]", null)), SetBreakpointsResponse.class);
		assertTrue(response.getBreakpoints().get(0).isVerified());
		configurationDone();

		List<BaseEvent> before = new ArrayList<>();
		assertEquals("breakpoint", nextStop(before).getReason());
		assertEquals("1\n2\n", stdout(before));

		resume();
		assertEquals("3\n4\n5\n", runToEnd());
	}

	@Test
	void aHitConditionStopsFromThatHitOn() throws IOException {
		String path = script(LOOP);
		launch(path);
		ok(setBreakpointsRequest(path, at(2, null, ">= 3")), SetBreakpointsResponse.class);
		configurationDone();

		List<BaseEvent> before = new ArrayList<>();
		nextStop(before);
		assertEquals("1\n2\n", stdout(before));
		resume();
		// every hit after the third stops too
		before.clear();
		nextStop(before);
		assertEquals("3\n", stdout(before));
		resume();
	}

	@Test
	void aPlainNumberIsTheSameHitCondition() throws IOException {
		String path = script(LOOP);
		launch(path);
		ok(setBreakpointsRequest(path, at(2, null, "4")), SetBreakpointsResponse.class);
		configurationDone();

		List<BaseEvent> before = new ArrayList<>();
		nextStop(before);
		assertEquals("1\n2\n3\n", stdout(before));
	}

	@Test
	void aHitConditionOfAnotherKindIsNotVerified() throws IOException {
		String path = script(LOOP);
		launch(path);
		SetBreakpointsResponse response = ok(setBreakpointsRequest(path, at(2, null, "% 2")), SetBreakpointsResponse.class);
		Breakpoint bp = response.getBreakpoints().get(0);
		assertFalse(bp.isVerified());
		assertTrue(bp.getMessage().contains("% 2"), bp.getMessage());
		configurationDone();
		// it can't stop the script
		assertEquals("1\n2\n3\n4\n5\n", runToEnd());
	}

	@Test
	void aLogPointSaysItsMessageAndTheScriptDoesNotStop() throws IOException {
		String path = script("for i in 1 2 3; do\n  echo $i\ndone\n");
		launch(path);
		us.bringardner.fsh.dap.type.SourceBreakpoint sb = at(2);
		sb.setLogMessage("i is {i}, and ${i} again");
		Breakpoint bp = ok(setBreakpointsRequest(path, sb), SetBreakpointsResponse.class).getBreakpoints().get(0);
		assertTrue(bp.isVerified(), String.valueOf(bp.getMessage()));
		configurationDone();
		List<us.bringardner.fsh.dap.base.BaseEvent> events = session.eventsUntil(us.bringardner.fsh.dap.event.TerminatedEvent.class);
		StringBuilder console = new StringBuilder();
		for(us.bringardner.fsh.dap.base.BaseEvent event : events) {
			if( event instanceof us.bringardner.fsh.dap.event.OutputEvent && "console".equals(((us.bringardner.fsh.dap.event.OutputEvent) event).getCategory()) ) {
				console.append(((us.bringardner.fsh.dap.event.OutputEvent) event).getOutput());
			}
			assertFalse(event instanceof us.bringardner.fsh.dap.event.StoppedEvent, "a log point doesn't stop");
		}
		assertEquals("i is 1, and 1 again\ni is 2, and 2 again\ni is 3, and 3 again\n", console.toString());
	}

	@Test
	void noDebugHasNoBreakpoints() throws IOException {
		String path = script(FOUR_LINES);
		launch(path, "noDebug", true);
		Breakpoint bp = ok(setBreakpointsRequest(path, at(2)), SetBreakpointsResponse.class).getBreakpoints().get(0);
		assertFalse(bp.isVerified());
		assertEquals("The script runs with noDebug.", bp.getMessage());
		configurationDone();
		assertEquals("done\n", runToEnd());
	}

	@Test
	void theCapabilitiesSayConditionsAndLogPointsAreSupported() throws IOException {
		try( DapTestSession other = new DapTestSession() ) {
			Initialize init = new Initialize();
			init.setClientID("test");
			init.setAdapterID("fsh");
			us.bringardner.fsh.dap.response.InitializeResponse response =
					other.client.request(init, us.bringardner.fsh.dap.response.InitializeResponse.class);
			assertEquals(Boolean.TRUE, response.getCapabilities().getSupportsConditionalBreakpoints());
			assertEquals(Boolean.TRUE, response.getCapabilities().getSupportsHitConditionalBreakpoints());
			assertEquals(Boolean.TRUE, response.getCapabilities().getSupportsLogPoints());
		}
	}
}
