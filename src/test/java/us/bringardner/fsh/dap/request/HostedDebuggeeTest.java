package us.bringardner.fsh.dap.request;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PipedInputStream;
import java.io.PipedOutputStream;
import java.io.PrintStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import us.bringardner.fsh.dap.base.BaseDapResponse;
import us.bringardner.fsh.dap.base.BaseEvent;
import us.bringardner.fsh.dap.client.DapClient;
import us.bringardner.fsh.dap.event.InitializedEvent;
import us.bringardner.fsh.dap.event.OutputEvent;
import us.bringardner.fsh.dap.event.StoppedEvent;
import us.bringardner.fsh.dap.event.TerminatedEvent;
import us.bringardner.fsh.dap.response.AttachResponse;
import us.bringardner.fsh.dap.response.ConfigurationDoneResponse;
import us.bringardner.fsh.dap.response.ContinueResponse;
import us.bringardner.fsh.dap.response.DisconnectResponse;
import us.bringardner.fsh.dap.response.RestartResponse;
import us.bringardner.fsh.dap.response.LoadedSourcesResponse;
import us.bringardner.fsh.dap.response.SourceResponse;
import us.bringardner.fsh.dap.response.ThreadsResponse;
import us.bringardner.fsh.dap.response.ErrorResponse;
import us.bringardner.fsh.dap.response.SetBreakpointsResponse;
import us.bringardner.fsh.dap.server.DapProcessor;
import us.bringardner.fsh.dap.server.Debuggee;
import us.bringardner.fsh.dap.server.DebuggeeHost;
import us.bringardner.fsh.dap.server.LaunchSettings;
import us.bringardner.fsh.dap.type.SourceBreakpoint;

/**
 * A script a host runs (fshdb --listen) with the host's console, and debuggers that attach to it
 * over real connections: one at a time, leaving it running when they go.
 */
class HostedDebuggeeTest {

	private static final long WAIT_MS = 10000;

	// a loop of three, so a breakpoint on the line that counts stops three times
	private static final String LOOP = "echo start\ni=0\nwhile [ $i -lt 3 ]; do\n  i=$((i+1))\n  echo line $i\ndone\necho done\n";

	@TempDir
	Path folder;

	private final ByteArrayOutputStream consoleOut = new ByteArrayOutputStream();
	private final ByteArrayOutputStream consoleErr = new ByteArrayOutputStream();
	private final List<DapClient> clients = new ArrayList<>();
	private final List<AutoCloseable> toClose = new ArrayList<>();
	private DebuggeeHost host;
	private Debuggee debuggee;

	@AfterEach
	void cleanUp() throws Exception {
		for(DapClient client : clients) {
			client.close();
		}
		if( host != null ) {
			// (a restart made another script)
			host.getDebuggee().close();
			host.close();
		}
		if( debuggee != null ) {
			debuggee.close();
		}
		for(AutoCloseable c : toClose) {
			c.close();
		}
		// no thread of the host is left behind
		for(Thread t : Thread.getAllStackTraces().keySet()) {
			assertFalse(t.isAlive() && t.getName().equals("dap-host-acceptor"), "the host's acceptor is still running");
		}
	}

	/** The hosted script (not started), listening on a free port. */
	private void host(String text, InputStream in, Object... more) throws Exception {
		Path file = Files.createTempFile(folder, "script", ".fsh");
		Files.write(file, text.getBytes(StandardCharsets.UTF_8));
		Object[] all = new Object[more.length+2];
		all[0] = "program";
		all[1] = file.toString();
		System.arraycopy(more, 0, all, 2, more.length);
		LaunchSettings settings = LaunchSettings.from(DapTestSession.launch(all));
		debuggee = new Debuggee(settings, in,
				new PrintStream(consoleOut, true, StandardCharsets.UTF_8),
				new PrintStream(consoleErr, true, StandardCharsets.UTF_8));
		host = new DebuggeeHost(debuggee);
		host.listen(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0));
	}

	private DapClient connect() throws IOException {
		DapClient client = new DapClient(new Socket(InetAddress.getLoopbackAddress(), host.getPort()));
		clients.add(client);
		Initialize request = new Initialize();
		request.setClientID("test");
		request.setAdapterID("fsh");
		assertEquals(Boolean.TRUE, client.request(request).getSuccess());
		assertTrue(client.nextEvent(WAIT_MS) instanceof InitializedEvent);
		return client;
	}

	private static Attach attach(Object... namesAndValues) {
		java.util.Map<String, Object> arguments = new java.util.LinkedHashMap<>();
		for(int idx=0; idx < namesAndValues.length; idx+=2) {
			arguments.put((String) namesAndValues[idx], namesAndValues[idx+1]);
		}
		Attach ret = new Attach();
		ret.setAdditionalProperties(arguments);
		return ret;
	}

	private static List<BaseEvent> eventsUntil(DapClient client, Class<? extends BaseEvent> type) throws IOException {
		List<BaseEvent> ret = new ArrayList<>();
		while(true) {
			BaseEvent event = client.nextEvent(WAIT_MS);
			assertNotNull(event, "no "+type.getSimpleName()+" after "+ret);
			ret.add(event);
			if( type.isInstance(event) ) {
				return ret;
			}
		}
	}

	private static String stdout(List<BaseEvent> events) {
		StringBuilder ret = new StringBuilder();
		for(BaseEvent event : events) {
			if( event instanceof OutputEvent && "stdout".equals(((OutputEvent) event).getCategory()) ) {
				ret.append(((OutputEvent) event).getOutput());
			}
		}
		return ret.toString();
	}

	private static void breakpointOn(DapClient client, String path, long line) throws IOException {
		SetBreakpoints request = new SetBreakpoints();
		us.bringardner.fsh.dap.type.Source source = new us.bringardner.fsh.dap.type.Source();
		source.setPath(path);
		request.setSource(source);
		SourceBreakpoint at = new SourceBreakpoint();
		at.setLine(line);
		request.setBreakpoints(new ArrayList<>(List.of(at)));
		SetBreakpointsResponse response = client.request(request, SetBreakpointsResponse.class);
		assertTrue(response.getBreakpoints().get(0).isVerified(), String.valueOf(response.getBreakpoints().get(0).getMessage()));
	}

	private static void disconnect(DapClient client, Boolean terminate) throws IOException {
		Disconnect request = new Disconnect();
		request.setTerminateDebuggee(terminate);
		assertEquals(Boolean.TRUE, client.request(request, DisconnectResponse.class).getSuccess());
	}

	private static void assertError(BaseDapResponse response, long id, String message) {
		assertTrue(response instanceof ErrorResponse, String.valueOf(response));
		assertEquals(message, response.getMessage());
		assertEquals(id, ((ErrorResponse) response).getError().getId());
	}

	@Test
	void aDebuggerThatGoesLeavesTheScriptRunning() throws Exception {
		host(LOOP, null);
		String program = debuggee.getSettings().getProgram();
		DapClient client = connect();
		assertEquals(Boolean.TRUE, client.request(attach(), AttachResponse.class).getSuccess());
		breakpointOn(client, program, 5);
		// (the host waits for the debugger: the script is started by its configurationDone)
		assertFalse(debuggee.isStarted());
		assertEquals(Boolean.TRUE, client.request(new ConfigurationDone(), ConfigurationDoneResponse.class).getSuccess());
		List<BaseEvent> before = eventsUntil(client, StoppedEvent.class);
		assertEquals("breakpoint", ((StoppedEvent) before.get(before.size()-1)).getReason());
		assertEquals("start\n", stdout(before));

		// no terminate: the script goes on, with no breakpoint left to stop it
		disconnect(client, null);
		assertTrue(debuggee.waitForEnd(WAIT_MS));
		assertEquals(0, debuggee.getExitCode());
		assertEquals("start\nline 1\nline 2\nline 3\ndone\n", consoleOut.toString(StandardCharsets.UTF_8));
		assertFalse(debuggee.isAttached());
	}

	@Test
	void aDebuggerCanRestartTheHostsScriptWhichRunsAgainOnTheSameConsole() throws Exception {
		host(LOOP, null);
		String program = debuggee.getSettings().getProgram();
		DapClient client = connect();
		client.request(attach(), AttachResponse.class);
		breakpointOn(client, program, 5);
		client.request(new ConfigurationDone(), ConfigurationDoneResponse.class);
		List<BaseEvent> before = eventsUntil(client, StoppedEvent.class);
		assertEquals("breakpoint", ((StoppedEvent) before.get(before.size()-1)).getReason());
		Debuggee first = host.getDebuggee();

		assertEquals(Boolean.TRUE, client.request(new Restart(), RestartResponse.class).getSuccess());
		// the new script stops before its first statement, with the breakpoint it was given
		List<BaseEvent> entry = eventsUntil(client, StoppedEvent.class);
		assertEquals("entry", ((StoppedEvent) entry.get(entry.size()-1)).getReason());
		assertNotSame(first, host.getDebuggee());
		assertTrue(host.getDebuggee().isAttached());
		assertTrue(first.waitForEnd(WAIT_MS));

		Continue resume = new Continue();
		resume.setThreadId(1);
		assertEquals(Boolean.TRUE, client.request(resume, ContinueResponse.class).getSuccess());
		List<BaseEvent> again = eventsUntil(client, StoppedEvent.class);
		assertEquals("breakpoint", ((StoppedEvent) again.get(again.size()-1)).getReason());
		assertEquals("start\nstart\n", consoleOut.toString(StandardCharsets.UTF_8));

		disconnect(client, true);
		assertTrue(host.getDebuggee().waitForEnd(WAIT_MS));
	}

	@Test
	void theScriptWritesToTheHostsConsoleAndTheDebuggerGetsACopy() throws Exception {
		host("echo out\necho oops >&2\n", null);
		DapClient client = connect();
		client.request(attach(), AttachResponse.class);
		client.request(new ConfigurationDone(), ConfigurationDoneResponse.class);
		List<BaseEvent> events = eventsUntil(client, TerminatedEvent.class);
		assertEquals("out\n", stdout(events));
		StringBuilder errors = new StringBuilder();
		for(BaseEvent event : events) {
			if( event instanceof OutputEvent && "stderr".equals(((OutputEvent) event).getCategory()) ) {
				errors.append(((OutputEvent) event).getOutput());
			}
		}
		assertEquals("oops\n", errors.toString());
		assertEquals("out\n", consoleOut.toString(StandardCharsets.UTF_8));
		assertEquals("oops\n", consoleErr.toString(StandardCharsets.UTF_8));
	}

	@Test
	void aDebuggerCanAttachToAScriptThatIsAlreadyRunning() throws Exception {
		PipedOutputStream keyboard = new PipedOutputStream();
		PipedInputStream in = new PipedInputStream(keyboard);
		toClose.add(keyboard);
		toClose.add(in);
		host("read word\necho got $word\n", in);
		// the host started it, and it waits for the console's input
		debuggee.start();
		DapClient client = connect();
		assertEquals(Boolean.TRUE, client.request(attach(), AttachResponse.class).getSuccess());
		// nothing to start: configurationDone is answered all the same
		assertEquals(Boolean.TRUE, client.request(new ConfigurationDone(), ConfigurationDoneResponse.class).getSuccess());

		keyboard.write("hello\n".getBytes(StandardCharsets.UTF_8));
		keyboard.flush();
		assertEquals("got hello\n", stdout(eventsUntil(client, TerminatedEvent.class)));
		assertTrue(debuggee.waitForEnd(WAIT_MS));
		assertEquals("got hello\n", consoleOut.toString(StandardCharsets.UTF_8));
	}

	@Test
	void stopOnEntryOfAttachStopsBeforeTheFirstStatement() throws Exception {
		host(LOOP, null);
		DapClient client = connect();
		client.request(attach("stopOnEntry", true), AttachResponse.class);
		client.request(new ConfigurationDone(), ConfigurationDoneResponse.class);
		List<BaseEvent> events = eventsUntil(client, StoppedEvent.class);
		assertEquals("entry", ((StoppedEvent) events.get(events.size()-1)).getReason());
		assertEquals("", stdout(events));
		disconnect(client, null);
		assertTrue(debuggee.waitForEnd(WAIT_MS));
		assertEquals("start\nline 1\nline 2\nline 3\ndone\n", consoleOut.toString(StandardCharsets.UTF_8));
	}

	@Test
	void oneDebuggerAtATimeAndTheNextOneCanAttachWhenItGoes() throws Exception {
		host(LOOP, null);
		DapClient first = connect();
		assertEquals(Boolean.TRUE, first.request(attach(), AttachResponse.class).getSuccess());

		DapClient second = connect();
		assertError(second.request(attach()), DapProcessor.ERROR_DEBUGGER_ATTACHED, "debuggerAttached");

		disconnect(first, null);
		// the script had not started, so it is still waiting for the next debugger
		assertFalse(debuggee.isStarted());
		// (the first session's end is seen by the host a moment after its response)
		BaseDapResponse retry = null;
		for(int tries=0; tries < 100; tries++) {
			retry = second.request(attach());
			if( retry instanceof AttachResponse ) {
				break;
			}
			Thread.sleep(50);
		}
		assertTrue(retry instanceof AttachResponse, String.valueOf(retry));
		second.request(new ConfigurationDone(), ConfigurationDoneResponse.class);
		assertEquals("start\nline 1\nline 2\nline 3\ndone\n", stdout(eventsUntil(second, TerminatedEvent.class)));
	}

	@Test
	void launchIsNotForAHostedScriptAndAttachNeedsOne() throws Exception {
		host(LOOP, null);
		DapClient client = connect();
		assertError(client.request(DapTestSession.launch("program", debuggee.getSettings().getProgram())),
				DapProcessor.ERROR_USE_ATTACH, "useAttach");

		// an adapter with nothing hosted has nothing to attach to
		try( DapTestSession plain = new DapTestSession() ) {
			plain.initialize();
			assertError(plain.client.request(attach()), DapProcessor.ERROR_NOTHING_TO_ATTACH, "nothingToAttach");
		}
	}

	@Test
	void disconnectThatTerminatesEndsTheScript() throws Exception {
		host(LOOP, null);
		String program = debuggee.getSettings().getProgram();
		DapClient client = connect();
		client.request(attach(), AttachResponse.class);
		breakpointOn(client, program, 5);
		client.request(new ConfigurationDone(), ConfigurationDoneResponse.class);
		eventsUntil(client, StoppedEvent.class);

		disconnect(client, true);
		assertTrue(debuggee.waitForEnd(WAIT_MS));
		assertFalse(consoleOut.toString(StandardCharsets.UTF_8).contains("done"));
	}

	@Test
	void aScriptThatEndedWhileTheDebuggerWasAwayStaysEnded() throws Exception {
		host("echo hi\n", null);
		debuggee.start();
		assertTrue(debuggee.waitForEnd(WAIT_MS));
		assertEquals(0, debuggee.getExitCode());
		assertEquals("hi\n", consoleOut.toString(StandardCharsets.UTF_8));
	}

	@Test
	void theScriptCanBeLookedAtBeforeAttaching() throws Exception {
		host(LOOP, null);
		DapClient client = connect();
		// (fshdb --attach asks which script it is before it attaches)
		LoadedSourcesResponse sources = client.request(new LoadedSources(), LoadedSourcesResponse.class);
		assertEquals(1, sources.getSources().size());
		us.bringardner.fsh.dap.type.Source source = sources.getSources().get(0);
		assertEquals(debuggee.getSettings().getProgram(), source.getPath());
		Source ask = new Source();
		ask.setSource(source);
		assertEquals(LOOP, client.request(ask, SourceResponse.class).getContent());
		// nothing runs yet, so there is no thread
		assertEquals(0, client.request(new Threads(), ThreadsResponse.class).getThreads().size());
		assertFalse(debuggee.isAttached());
	}

	@Test
	void aHostCanWaitForTheDebuggerToLetGo() throws Exception {
		host(LOOP, null);
		// nobody is attached: nothing to wait for
		assertTrue(host.waitForNoDebugger(10));
		DapClient client = connect();
		client.request(attach(), AttachResponse.class);
		assertFalse(host.waitForNoDebugger(50));
		disconnect(client, null);
		assertTrue(host.waitForNoDebugger(WAIT_MS));
	}
}
