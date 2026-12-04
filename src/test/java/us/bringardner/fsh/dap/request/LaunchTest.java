package us.bringardner.fsh.dap.request;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import us.bringardner.fsh.dap.base.BaseDapResponse;
import us.bringardner.fsh.dap.base.BaseEvent;
import us.bringardner.fsh.dap.event.ExitedEvent;
import us.bringardner.fsh.dap.event.OutputEvent;
import us.bringardner.fsh.dap.event.StoppedEvent;
import us.bringardner.fsh.dap.event.TerminatedEvent;
import us.bringardner.fsh.dap.response.ConfigurationDoneResponse;
import us.bringardner.fsh.dap.response.ErrorResponse;
import us.bringardner.fsh.dap.response.LaunchResponse;
import us.bringardner.fsh.dap.response.TerminateResponse;
import us.bringardner.fsh.dap.server.DapProcessor;
import us.bringardner.fsh.dap.server.Debuggee;

/**
 * `launch`, `configurationDone`, `terminate` and `disconnect` with real fsh scripts, run by
 * parley-fsh-debug's engine, asked by a DapClient on a real connection.
 */
class LaunchTest {

	/** A script that never ends by itself (fsh stops it at its next statement when it is cancelled). */
	private static final String FOREVER = "while true; do :; done\n";

	@TempDir
	Path folder;

	private DapTestSession session;

	@BeforeEach
	void start() throws IOException {
		session = new DapTestSession();
		session.initialize();
	}

	@AfterEach
	void stop() throws IOException {
		session.close();
	}

	private String script(String text) throws IOException {
		Path file = Files.createTempFile(folder, "script", ".fsh");
		Files.write(file, text.getBytes(StandardCharsets.UTF_8));
		return file.toString();
	}

	private void assertError(BaseDapResponse response, String command, long id, String message, String textPart) {
		assertTrue(response instanceof ErrorResponse, String.valueOf(response));
		assertEquals(Boolean.FALSE, response.getSuccess());
		assertEquals(command, response.getCommand());
		assertEquals(message, response.getMessage());
		ErrorResponse error = (ErrorResponse) response;
		assertEquals(id, error.getError().getId());
		assertTrue(error.getError().getFormat().contains(textPart), error.getError().getFormat());
	}

	private LaunchResponse launchOk(Object... arguments) throws IOException {
		return session.client.request(DapTestSession.launch(arguments), LaunchResponse.class);
	}

	private void configurationDone() throws IOException {
		session.client.request(new ConfigurationDone(), ConfigurationDoneResponse.class);
	}

	private List<BaseEvent> run(String text, Object... more) throws IOException {
		Object[] arguments = new Object[more.length+2];
		arguments[0] = "program";
		arguments[1] = script(text);
		System.arraycopy(more, 0, arguments, 2, more.length);
		launchOk(arguments);
		configurationDone();
		return session.eventsUntil(TerminatedEvent.class);
	}

	private void waitUntilRunning() throws InterruptedException {
		Debuggee debuggee = session.processor.getDebuggee();
		long end = System.currentTimeMillis()+DapTestSession.WAIT_MS;
		while( !debuggee.isRunning() && System.currentTimeMillis() < end ) {
			Thread.sleep(10);
		}
		assertTrue(debuggee.isRunning());
	}

	// ---- launch checks its arguments

	@Test
	void programIsRequired() throws IOException {
		assertError(session.client.request(new Launch()), "launch", DapProcessor.ERROR_INVALID_ARGUMENTS,
				"invalidArguments", "'program'");
		assertError(session.client.request(DapTestSession.launch("args", List.of("a"))), "launch",
				DapProcessor.ERROR_INVALID_ARGUMENTS, "invalidArguments", "'program'");
		assertNull(session.processor.getDebuggee());
	}

	@Test
	void programMustBeAFile() throws IOException {
		assertError(session.client.request(DapTestSession.launch("program", folder.resolve("nothing.fsh").toString())),
				"launch", DapProcessor.ERROR_INVALID_ARGUMENTS, "invalidArguments", "does not exist");
		assertError(session.client.request(DapTestSession.launch("program", folder.toString())),
				"launch", DapProcessor.ERROR_INVALID_ARGUMENTS, "invalidArguments", "not a file");
		assertError(session.client.request(DapTestSession.launch("program", 5)),
				"launch", DapProcessor.ERROR_INVALID_ARGUMENTS, "invalidArguments", "'program'");
	}

	@Test
	void otherArgumentsAreChecked() throws IOException {
		String program = script("exit 0\n");
		assertError(session.client.request(DapTestSession.launch("program", program, "args", "a b")),
				"launch", DapProcessor.ERROR_INVALID_ARGUMENTS, "invalidArguments", "'args'");
		assertError(session.client.request(DapTestSession.launch("program", program, "args", List.of(1))),
				"launch", DapProcessor.ERROR_INVALID_ARGUMENTS, "invalidArguments", "'args'");
		assertError(session.client.request(DapTestSession.launch("program", program, "args", List.of("a b"))),
				"launch", DapProcessor.ERROR_INVALID_ARGUMENTS, "invalidArguments", "white space");
		assertError(session.client.request(DapTestSession.launch("program", program, "stopOnEntry", "yes")),
				"launch", DapProcessor.ERROR_INVALID_ARGUMENTS, "invalidArguments", "'stopOnEntry'");
		assertError(session.client.request(DapTestSession.launch("program", program, "cwd", folder.resolve("nothing").toString())),
				"launch", DapProcessor.ERROR_INVALID_ARGUMENTS, "invalidArguments", "'cwd'");
		assertError(session.client.request(DapTestSession.launch("program", program, "cwd", program)),
				"launch", DapProcessor.ERROR_INVALID_ARGUMENTS, "invalidArguments", "'cwd'");
		assertError(session.client.request(DapTestSession.launch("program", program, "cwd", 7)),
				"launch", DapProcessor.ERROR_INVALID_ARGUMENTS, "invalidArguments", "'cwd'");
		assertNull(session.processor.getDebuggee(), "nothing was launched");
	}

	@Test
	void aFailedLaunchCanBeAskedAgain() throws IOException {
		assertError(session.client.request(new Launch()), "launch", DapProcessor.ERROR_INVALID_ARGUMENTS,
				"invalidArguments", "'program'");
		LaunchResponse response = launchOk("program", script("exit 0\n"));
		assertEquals(Boolean.TRUE, response.getSuccess());
	}

	@Test
	void launchAnswersAndRunsNothing() throws Exception {
		LaunchResponse response = launchOk("program", script("echo hello\n"));
		assertEquals(Boolean.TRUE, response.getSuccess());
		assertEquals("launch", response.getCommand());

		Debuggee debuggee = session.processor.getDebuggee();
		assertNotNull(debuggee);
		assertFalse(debuggee.isStarted());
		assertNull(session.client.nextEvent(500), "the script waits for configurationDone");
	}

	@Test
	void onlyOneLaunchASession() throws IOException {
		launchOk("program", script("exit 0\n"));
		assertError(session.client.request(DapTestSession.launch("program", script("exit 0\n"))), "launch",
				DapProcessor.ERROR_ALREADY_LAUNCHED, "alreadyLaunched", "already launched");
	}

	// ---- configurationDone starts the script

	@Test
	void configurationDoneNeedsALaunch() throws IOException {
		assertError(session.client.request(new ConfigurationDone()), "configurationDone",
				DapProcessor.ERROR_NOT_LAUNCHED, "notLaunched", "launch");
	}

	@Test
	void configurationDoneStartsTheScriptOnce() throws IOException {
		run("exit 0\n");
		assertError(session.client.request(new ConfigurationDone()), "configurationDone",
				DapProcessor.ERROR_ALREADY_STARTED, "alreadyStarted", "already started");
	}

	@Test
	void outputExitAndTerminatedComeInThatOrder() throws IOException {
		List<BaseEvent> events = run("echo \"hello $1 $2\"\necho oops 1>&2\nexit 3\n", "args", List.of("a", "b"));

		assertEquals(4, events.size(), String.valueOf(events));
		OutputEvent out = (OutputEvent) events.get(0);
		assertEquals("stdout", out.getCategory());
		assertEquals("hello a b\n", out.getOutput());
		OutputEvent err = (OutputEvent) events.get(1);
		assertEquals("stderr", err.getCategory());
		assertEquals("oops\n", err.getOutput());
		assertEquals(3L, ((ExitedEvent) events.get(2)).getExitCode());
		assertTrue(events.get(3) instanceof TerminatedEvent);
		for(int idx=1; idx < events.size(); idx++) {
			assertTrue(events.get(idx).getSeq() > events.get(idx-1).getSeq(), "events are in seq order");
		}
	}

	@Test
	void theResponseComesBeforeTheScriptsEvents() throws IOException {
		launchOk("program", script("echo hello\n"));
		ConfigurationDone request = new ConfigurationDone();
		BaseDapResponse response = session.client.request(request);
		assertEquals(Boolean.TRUE, response.getSuccess());
		List<BaseEvent> events = session.eventsUntil(TerminatedEvent.class);
		assertTrue(events.get(0).getSeq() > response.getSeq(), "the response was sent first");
	}

	@Test
	void theLastLineIsSentWithoutALineEnd() throws IOException {
		List<BaseEvent> events = run("echo -n tail\n");
		OutputEvent out = (OutputEvent) events.get(0);
		assertEquals("tail", out.getOutput());
		assertEquals(0L, ((ExitedEvent) events.get(1)).getExitCode());
	}

	@Test
	void theScriptsInputIsEmpty() throws IOException {
		List<BaseEvent> events = run("read line\necho \"got:[$line]\"\n");
		assertEquals("got:[]\n", ((OutputEvent) events.get(0)).getOutput());
	}

	@Test
	void theScriptStartsInTheCwd() throws IOException {
		Path work = Files.createDirectory(folder.resolve("work")).toRealPath();
		List<BaseEvent> events = run("pwd\n", "cwd", work.toString());
		assertEquals(work+"\n", ((OutputEvent) events.get(0)).getOutput());
		assertEquals(0L, ((ExitedEvent) events.get(1)).getExitCode());
	}

	@Test
	void theScriptHasTheEnvVariablesOfTheLaunch() throws IOException {
		List<BaseEvent> events = run("echo \"$GREETING\"\nsh -c 'echo child $GREETING'\n",
				"env", java.util.Map.of("GREETING", "hello there"));
		assertEquals("hello there\n", ((OutputEvent) events.get(0)).getOutput());
		assertEquals("child hello there\n", ((OutputEvent) events.get(1)).getOutput());
	}

	@Test
	void envMustBeAnObjectOfTexts() throws IOException {
		String program = script("exit 0\n");
		assertError(session.client.request(DapTestSession.launch("program", program, "env", List.of("A=B"))),
				"launch", DapProcessor.ERROR_INVALID_ARGUMENTS, "invalidArguments", "'env'");
		assertError(session.client.request(DapTestSession.launch("program", program, "env", java.util.Map.of("A", 1))),
				"launch", DapProcessor.ERROR_INVALID_ARGUMENTS, "invalidArguments", "'env'");
		assertError(session.client.request(DapTestSession.launch("program", program, "env", java.util.Map.of("A=B", "x"))),
				"launch", DapProcessor.ERROR_INVALID_ARGUMENTS, "invalidArguments", "'env'");
		assertNull(session.processor.getDebuggee());
	}

	@Test
	void noDebugRunsTheScriptToItsEnd() throws IOException {
		List<BaseEvent> events = run("echo hi\n", "noDebug", Boolean.TRUE, "stopOnEntry", Boolean.TRUE);
		assertEquals(3, events.size(), String.valueOf(events));
		assertEquals("hi\n", ((OutputEvent) events.get(0)).getOutput());
		assertEquals(0L, ((ExitedEvent) events.get(1)).getExitCode());
	}

	// ---- stopOnEntry

	@Test
	void stopOnEntryStopsBeforeTheFirstStatement() throws Exception {
		launchOk("program", script("# a comment\n\necho hi\n"), "stopOnEntry", Boolean.TRUE);
		configurationDone();

		BaseEvent event = session.client.nextEvent(DapTestSession.WAIT_MS);
		assertTrue(event instanceof StoppedEvent, String.valueOf(event));
		StoppedEvent stopped = (StoppedEvent) event;
		assertEquals("entry", stopped.getReason());
		assertEquals(Debuggee.THREAD_ID, stopped.getThreadId());
		assertNull(session.client.nextEvent(500), "nothing has run");
		assertTrue(session.processor.getDebuggee().isRunning());
	}

	// ---- the script's end, from the client

	@Test
	void terminateStopsAScriptThatIsRunning() throws Exception {
		launchOk("program", script(FOREVER));
		configurationDone();
		waitUntilRunning();

		BaseDapResponse response = session.client.request(new Terminate(), TerminateResponse.class);
		assertEquals(Boolean.TRUE, response.getSuccess());
		List<BaseEvent> events = session.eventsUntil(TerminatedEvent.class);
		assertTrue(events.stream().anyMatch(e -> e instanceof ExitedEvent), String.valueOf(events));
		assertFalse(session.processor.getDebuggee().isRunning());
	}

	@Test
	void terminateNeedsAScriptThatIsRunning() throws IOException {
		assertError(session.client.request(new Terminate()), "terminate", DapProcessor.ERROR_NOT_RUNNING,
				"notRunning", "No program");
		launchOk("program", script("exit 0\n"));
		assertError(session.client.request(new Terminate()), "terminate", DapProcessor.ERROR_NOT_RUNNING,
				"notRunning", "No program");
	}

	@Test
	void disconnectStopsTheScriptAndSendsNoMoreEvents() throws Exception {
		launchOk("program", script(FOREVER));
		configurationDone();
		waitUntilRunning();
		Debuggee debuggee = session.processor.getDebuggee();

		BaseDapResponse response = session.client.request(new Disconnect());
		assertEquals(Boolean.TRUE, response.getSuccess());
		session.processor.join(DapTestSession.WAIT_MS);
		assertFalse(debuggee.isRunning());
		BaseEvent event = null;
		try {
			event = session.client.nextEvent(500);
		} catch (IOException e) {
			// the connection is closed
		}
		assertNull(event, "the session is closed: no exited or terminated");
	}

	@Test
	void aClientThatDropsTheConnectionDoesNotLeaveTheScriptRunning() throws Exception {
		launchOk("program", script(FOREVER));
		configurationDone();
		waitUntilRunning();
		Debuggee debuggee = session.processor.getDebuggee();

		session.client.close();
		session.processor.join(DapTestSession.WAIT_MS);
		assertFalse(debuggee.isRunning());
	}

	@Test
	void aClientThatDropsTheConnectionWhileStoppedAtEntry() throws Exception {
		launchOk("program", script("echo hi\n"), "stopOnEntry", Boolean.TRUE);
		configurationDone();
		assertTrue(session.client.nextEvent(DapTestSession.WAIT_MS) instanceof StoppedEvent);
		Debuggee debuggee = session.processor.getDebuggee();

		session.client.close();
		session.processor.join(DapTestSession.WAIT_MS);
		assertFalse(debuggee.isRunning());
	}
}
