package us.bringardner.fsh.dap.request;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.io.TempDir;

import us.bringardner.fsh.dap.base.AbstractDapRequest;
import us.bringardner.fsh.dap.base.BaseDapResponse;
import us.bringardner.fsh.dap.base.BaseEvent;
import us.bringardner.fsh.dap.event.OutputEvent;
import us.bringardner.fsh.dap.event.StoppedEvent;
import us.bringardner.fsh.dap.event.TerminatedEvent;
import us.bringardner.fsh.dap.response.ConfigurationDoneResponse;
import us.bringardner.fsh.dap.response.ErrorResponse;
import us.bringardner.fsh.dap.response.SetBreakpointsResponse;
import us.bringardner.fsh.dap.response.StackTraceResponse;
import us.bringardner.fsh.dap.type.Breakpoint;
import us.bringardner.fsh.dap.type.Source;
import us.bringardner.fsh.dap.type.SourceBreakpoint;

/**
 * What the tests of the requests that debug a script share: a DapClient on a real connection to a
 * DapProcessor, scripts in a temporary folder, and the small steps (launch, set breakpoints, wait
 * for the stop, read the top line) written once.
 */
abstract class DebugRequestTestBase {

	@TempDir
	Path folder;

	DapTestSession session;

	@BeforeEach
	void start() throws IOException {
		session = new DapTestSession();
		session.initialize();
	}

	@AfterEach
	void stop() throws IOException {
		session.close();
	}

	/** A script file with the text; its path. */
	String script(String text) throws IOException {
		Path file = Files.createTempFile(folder, "script", ".fsh");
		Files.write(file, text.getBytes(StandardCharsets.UTF_8));
		return file.toString();
	}

	void assertError(BaseDapResponse response, String command, long id, String message) {
		assertTrue(response instanceof ErrorResponse, String.valueOf(response));
		assertEquals(Boolean.FALSE, response.getSuccess());
		assertEquals(command, response.getCommand());
		assertEquals(message, response.getMessage());
		assertEquals(id, ((ErrorResponse) response).getError().getId());
	}

	<T extends BaseDapResponse> T ok(AbstractDapRequest request, Class<T> type) throws IOException {
		T ret = session.client.request(request, type);
		assertEquals(Boolean.TRUE, ret.getSuccess());
		return ret;
	}

	void launch(String program, Object... more) throws IOException {
		Object[] all = new Object[more.length+2];
		all[0] = "program";
		all[1] = program;
		System.arraycopy(more, 0, all, 2, more.length);
		session.client.request(DapTestSession.launch(all), us.bringardner.fsh.dap.response.LaunchResponse.class);
	}

	void configurationDone() throws IOException {
		ok(new ConfigurationDone(), ConfigurationDoneResponse.class);
	}

	static Source source(String path) {
		Source ret = new Source();
		ret.setPath(path);
		return ret;
	}

	static SourceBreakpoint at(long line) {
		SourceBreakpoint ret = new SourceBreakpoint();
		ret.setLine(line);
		return ret;
	}

	static SourceBreakpoint at(long line, String condition, String hitCondition) {
		SourceBreakpoint ret = at(line);
		ret.setCondition(condition);
		ret.setHitCondition(hitCondition);
		return ret;
	}

	SetBreakpoints setBreakpointsRequest(String path, SourceBreakpoint... breakpoints) {
		SetBreakpoints ret = new SetBreakpoints();
		ret.setSource(source(path));
		ret.setBreakpoints(new ArrayList<>(List.of(breakpoints)));
		return ret;
	}

	/** Sets the breakpoints on the lines (the client's numbers) and checks each is verified. */
	List<Breakpoint> setBreakpoints(String path, long... lines) throws IOException {
		SourceBreakpoint[] asked = new SourceBreakpoint[lines.length];
		for(int idx=0; idx < lines.length; idx++) {
			asked[idx] = at(lines[idx]);
		}
		SetBreakpointsResponse response = ok(setBreakpointsRequest(path, asked), SetBreakpointsResponse.class);
		for(Breakpoint bp : response.getBreakpoints()) {
			assertTrue(bp.isVerified(), String.valueOf(bp.getMessage()));
		}
		return response.getBreakpoints();
	}

	/** The events up to the next `stopped` (the output before it is returned in `before`). */
	StoppedEvent nextStop(List<BaseEvent> before) throws IOException {
		List<BaseEvent> events = session.eventsUntil(StoppedEvent.class);
		BaseEvent last = events.remove(events.size()-1);
		if( before != null ) {
			before.addAll(events);
		}
		return (StoppedEvent) last;
	}

	StoppedEvent nextStop() throws IOException {
		return nextStop(null);
	}

	/** The line (the client's number) of the top frame. */
	long topLine() throws IOException {
		StackTrace request = new StackTrace();
		request.setThreadId(1);
		StackTraceResponse response = ok(request, StackTraceResponse.class);
		return response.getStackFrames().get(0).getLine();
	}

	/** The top frame of the stopped script. */
	us.bringardner.fsh.dap.type.StackFrame topFrame() throws IOException {
		StackTrace request = new StackTrace();
		request.setThreadId(1);
		return ok(request, StackTraceResponse.class).getStackFrames().get(0);
	}

	/** What the script printed in the events: the text of the `stdout` output events. */
	static String stdout(List<BaseEvent> events) {
		StringBuilder ret = new StringBuilder();
		for(BaseEvent event : events) {
			if( event instanceof OutputEvent && "stdout".equals(((OutputEvent) event).getCategory()) ) {
				ret.append(((OutputEvent) event).getOutput());
			}
		}
		return ret.toString();
	}

	/** Takes events up to `terminated` and returns what the script printed. */
	String runToEnd() throws IOException {
		return stdout(session.eventsUntil(TerminatedEvent.class));
	}
}
