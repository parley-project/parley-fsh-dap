package us.bringardner.fsh.dap.request;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;

import us.bringardner.fsh.dap.response.ContinueResponse;
import us.bringardner.fsh.dap.response.NextResponse;
import us.bringardner.fsh.dap.response.ScopesResponse;
import us.bringardner.fsh.dap.response.StackTraceResponse;
import us.bringardner.fsh.dap.response.StepInResponse;
import us.bringardner.fsh.dap.response.ThreadsResponse;
import us.bringardner.fsh.dap.response.VariablesResponse;
import us.bringardner.fsh.dap.server.DapProcessor;
import us.bringardner.fsh.dap.type.Scope;
import us.bringardner.fsh.dap.type.StackFrame;
import us.bringardner.fsh.dap.type.Variable;

/** `threads`, `stackTrace`, `scopes` and `variables`, with real fsh scripts. */
class InspectRequestsTest extends DebugRequestTestBase {

	// the function's body is line 3, called from line 6
	private static final String FUNCTION = "count=2\nf() {\n  local n=5\n  echo $n\n}\nf\necho after\n";

	private ThreadsResponse threads() throws IOException {
		return ok(new Threads(), ThreadsResponse.class);
	}

	private StackTraceResponse stack() throws IOException {
		StackTrace request = new StackTrace();
		request.setThreadId(1);
		return ok(request, StackTraceResponse.class);
	}

	private ScopesResponse scopes(long frameId) throws IOException {
		Scopes request = new Scopes();
		request.setFrameId(frameId);
		return ok(request, ScopesResponse.class);
	}

	private List<Variable> variables(long reference) throws IOException {
		Variables request = new Variables();
		request.setVariablesReference(reference);
		return ok(request, VariablesResponse.class).getVariables();
	}

	private static Variable named(List<Variable> variables, String name) {
		for(Variable v : variables) {
			if( v.getName().equals(name) ) {
				return v;
			}
		}
		throw new AssertionError("no "+name+" in "+variables.stream().map(Variable::getName).collect(Collectors.toList()));
	}

	/** The script's own variables at the stop the entry makes after `statements` have run. */
	private List<Variable> scriptVariablesAt(String text, int nexts) throws IOException {
		launch(script(text), "stopOnEntry", true);
		configurationDone();
		nextStop();
		for(int idx=0; idx < nexts; idx++) {
			ok(nextRequest(), NextResponse.class);
			nextStop();
		}
		Scope script = scopes(1).getScopes().get(0);
		return variables(script.getVariablesReference());
	}

	private static Next nextRequest() {
		Next ret = new Next();
		ret.setThreadId(1);
		return ret;
	}

	@Test
	void threadsListsTheScriptWhileItRuns() throws IOException {
		assertTrue(threads().getThreads().isEmpty());
		launch(script("x=1\nx=2\n"), "stopOnEntry", true);
		// (not started yet)
		assertTrue(threads().getThreads().isEmpty());
		configurationDone();
		nextStop();

		List<us.bringardner.fsh.dap.type.Thread> list = threads().getThreads();
		assertEquals(1, list.size());
		assertEquals(1L, list.get(0).getId());
		assertEquals("main", list.get(0).getName());

		Continue resume = new Continue();
		resume.setThreadId(1);
		ok(resume, ContinueResponse.class);
		runToEnd();
		assertTrue(threads().getThreads().isEmpty());
	}

	@Test
	void stackTraceNeedsAStoppedScript() throws IOException {
		StackTrace request = new StackTrace();
		request.setThreadId(1);
		assertError(session.client.request(request), "stackTrace", DapProcessor.ERROR_NOT_LAUNCHED, "notLaunched");
		launch(script("x=1\n"));
		assertError(session.client.request(request), "stackTrace", DapProcessor.ERROR_NOT_STOPPED, "notStopped");
		request.setThreadId(3);
		assertError(session.client.request(request), "stackTrace", DapProcessor.ERROR_INVALID_ARGUMENTS, "invalidArguments");
	}

	@Test
	void theTopLevelIsOneFrameNamedMain() throws IOException {
		String path = script("x=1\nx=2\n");
		launch(path, "stopOnEntry", true);
		configurationDone();
		nextStop();

		StackTraceResponse response = stack();
		assertEquals(1L, response.getTotalFrames());
		StackFrame frame = response.getStackFrames().get(0);
		assertEquals(1L, frame.getId());
		assertEquals("main", frame.getName());
		assertEquals(1L, frame.getLine());
		assertEquals(1L, frame.getColumn());
		assertEquals(Path.of(path).toAbsolutePath().normalize().toString(), frame.getSource().getPath());
		assertEquals(Path.of(path).getFileName().toString(), frame.getSource().getName());
	}

	@Test
	void aFunctionIsAFrameAboveItsCaller() throws IOException {
		String path = script(FUNCTION);
		launch(path);
		setBreakpoints(path, 4);
		configurationDone();
		nextStop();

		StackTraceResponse response = stack();
		assertEquals(2L, response.getTotalFrames());
		StackFrame inner = response.getStackFrames().get(0);
		assertEquals("f", inner.getName());
		assertEquals(4L, inner.getLine());
		assertEquals(1L, inner.getId());
		StackFrame outer = response.getStackFrames().get(1);
		assertEquals("main", outer.getName());
		// where the call was made
		assertEquals(6L, outer.getLine());
		assertEquals(2L, outer.getId());
		assertEquals(inner.getSource().getPath(), outer.getSource().getPath());
	}

	@Test
	void stackTraceCanBePaged() throws IOException {
		String path = script(FUNCTION);
		launch(path);
		setBreakpoints(path, 4);
		configurationDone();
		nextStop();

		StackTrace request = new StackTrace();
		request.setThreadId(1);
		request.setStartFrame(1L);
		StackTraceResponse second = ok(request, StackTraceResponse.class);
		assertEquals(2L, second.getTotalFrames());
		assertEquals(1, second.getStackFrames().size());
		assertEquals("main", second.getStackFrames().get(0).getName());

		request.setStartFrame(0L);
		request.setLevels(1L);
		StackTraceResponse first = ok(request, StackTraceResponse.class);
		assertEquals(2L, first.getTotalFrames());
		assertEquals(1, first.getStackFrames().size());
		assertEquals("f", first.getStackFrames().get(0).getName());
	}

	@Test
	void theTopFrameHasTheScriptsAndTheShellsVariables() throws IOException {
		launch(script("a=1\nb=2\n"), "stopOnEntry", true);
		configurationDone();
		nextStop();

		List<Scope> scopes = scopes(1).getScopes();
		assertEquals(List.of("Script", "Shell"), scopes.stream().map(Scope::getName).collect(Collectors.toList()));
		assertEquals("locals", scopes.get(0).getPresentationHint());
		assertFalse(scopes.get(0).isExpensive());
		assertTrue(scopes.get(0).getVariablesReference() > 0);
		assertTrue(scopes.get(1).getVariablesReference() > 0);
		assertFalse(scopes.get(0).getVariablesReference() == scopes.get(1).getVariablesReference());
		// the shell's: $0 is fsh's
		assertEquals(scopes.get(1).getNamedVariables().intValue(), variables(scopes.get(1).getVariablesReference()).size());
		named(variables(scopes.get(1).getVariablesReference()), "$0");
	}

	@Test
	void anUnknownFrameIsAnError() throws IOException {
		String path = script(FUNCTION);
		launch(path);
		setBreakpoints(path, 4);
		configurationDone();
		nextStop();

		assertEquals(2, scopes(1).getScopes().size());
		Scopes request = new Scopes();
		request.setFrameId(3);
		assertError(session.client.request(request), "scopes", DapProcessor.ERROR_INVALID_ARGUMENTS, "invalidArguments");
		request.setFrameId(0);
		assertError(session.client.request(request), "scopes", DapProcessor.ERROR_INVALID_ARGUMENTS, "invalidArguments");
	}

	// n is global, and local to each call; line 8 is in g, which f called with arguments
	private static final String CALLS = "n=global\nf() {\n  local n=outer\n  g one two\n}\ng() {\n  local n=inner\n  echo $1\n}\nf\n";

	private void stopInG() throws IOException {
		String path = script(CALLS);
		launch(path);
		setBreakpoints(path, 8);
		configurationDone();
		nextStop();
	}

	@Test
	void aCallersFrameHasItsOwnLocalsAndArguments() throws IOException {
		stopInG();
		// g, f, then the script
		assertEquals(3, stack().getStackFrames().size());

		List<Scope> g = scopes(1).getScopes();
		assertEquals(List.of("Script", "Shell"), g.stream().map(Scope::getName).collect(Collectors.toList()));

		List<Scope> f = scopes(2).getScopes();
		assertEquals(List.of("Locals"), f.stream().map(Scope::getName).collect(Collectors.toList()));
		assertEquals("locals", f.get(0).getPresentationHint());
		List<Variable> fLocals = variables(f.get(0).getVariablesReference());
		assertEquals(List.of("n"), fLocals.stream().map(Variable::getName).collect(Collectors.toList()));
		// (the top frame sees the inner n only: this is the caller's)
		assertEquals("outer", named(fLocals, "n").getValue());
		assertEquals("inner", named(variables(g.get(0).getVariablesReference()), "n").getValue());
	}

	@Test
	void theScriptFrameHasTheVariablesOutsideTheFunctions() throws IOException {
		stopInG();
		List<Scope> main = scopes(3).getScopes();
		assertEquals(List.of("Script", "Shell"), main.stream().map(Scope::getName).collect(Collectors.toList()));
		List<Variable> script = variables(main.get(0).getVariablesReference());
		assertEquals("global", named(script, "n").getValue());
		// (g's arguments are g's, not the script's)
		for(Variable v : script) {
			assertFalse(v.getName().equals("$1"), "$1 is g's");
		}
		named(variables(main.get(1).getVariablesReference()), "$0");
	}

	@Test
	void aCallersArgumentsAreItsOwn() throws IOException {
		String path = script("f() {\n  g\n}\ng() {\n  echo in g\n}\nf a \"b c\"\n");
		launch(path);
		setBreakpoints(path, 5);
		configurationDone();
		nextStop();
		List<Scope> f = scopes(2).getScopes();
		assertEquals(List.of("Locals", "Arguments"), f.stream().map(Scope::getName).collect(Collectors.toList()));
		List<Variable> arguments = variables(f.get(1).getVariablesReference());
		assertEquals(List.of("1", "2"), arguments.stream().map(Variable::getName).collect(Collectors.toList()));
		assertEquals("a", arguments.get(0).getValue());
		assertEquals("b c", arguments.get(1).getValue());
	}

	@Test
	void aCallersVariablesCannotBeChanged() throws IOException {
		stopInG();
		Scope locals = scopes(2).getScopes().get(0);
		SetVariable request = new SetVariable();
		request.setVariablesReference(locals.getVariablesReference());
		request.setArgName("n");
		request.setValue("x");
		assertError(session.client.request(request), "setVariable", DapProcessor.ERROR_CANNOT_SET, "cannotSet");
	}

	@Test
	void scopesNeedAStoppedScript() throws IOException {
		Scopes request = new Scopes();
		request.setFrameId(1);
		assertError(session.client.request(request), "scopes", DapProcessor.ERROR_NOT_LAUNCHED, "notLaunched");
		launch(script("x=1\n"));
		assertError(session.client.request(request), "scopes", DapProcessor.ERROR_NOT_STOPPED, "notStopped");
	}

	@Test
	void variablesShowTheValuesAsTheyAre() throws IOException {
		// stopped at the third statement: a and b are set
		List<Variable> variables = scriptVariablesAt("a=1\nb=\"hello world\"\necho $a\n", 2);
		Variable a = named(variables, "a");
		assertEquals("1", a.getValue());
		assertEquals(0L, a.getVariablesReference());
		Variable b = named(variables, "b");
		assertEquals("hello world", b.getValue());
		// by name
		List<String> names = variables.stream().map(Variable::getName).collect(Collectors.toList());
		assertEquals(names.stream().sorted().collect(Collectors.toList()), names);
	}

	@Test
	void aVariableNotSetYetIsNotThere() throws IOException {
		List<Variable> variables = scriptVariablesAt("a=1\nb=2\n", 0);
		assertTrue(variables.stream().noneMatch(v -> v.getName().equals("a")), String.valueOf(variables));
	}

	@Test
	void anArrayHasItsElementsBehindAReference() throws IOException {
		List<Variable> variables = scriptVariablesAt("arr=(red green blue)\necho $arr\n", 1);
		Variable arr = named(variables, "arr");
		assertEquals("array[3]", arr.getValue());
		assertEquals("array", arr.getType());
		assertEquals(3L, arr.getIndexedVariables());
		assertTrue(arr.getVariablesReference() > 0);

		List<Variable> elements = variables(arr.getVariablesReference());
		assertEquals(List.of("0", "1", "2"), elements.stream().map(Variable::getName).collect(Collectors.toList()));
		assertEquals(List.of("red", "green", "blue"), elements.stream().map(Variable::getValue).collect(Collectors.toList()));
	}

	@Test
	void anAssociativeArrayHasItsEntriesBehindAReference() throws IOException {
		List<Variable> variables = scriptVariablesAt("declare -A color\ncolor[sky]=blue\necho $color\n", 2);
		Variable color = named(variables, "color");
		assertEquals("associative array[1]", color.getValue());
		assertEquals(1L, color.getNamedVariables());

		List<Variable> entries = variables(color.getVariablesReference());
		assertEquals(1, entries.size());
		assertEquals("sky", entries.get(0).getName());
		assertEquals("blue", entries.get(0).getValue());
	}

	@Test
	void variablesCanBePagedAndFiltered() throws IOException {
		List<Variable> variables = scriptVariablesAt("arr=(a b c d e)\necho $arr\n", 1);
		long reference = named(variables, "arr").getVariablesReference();

		Variables request = new Variables();
		request.setVariablesReference(reference);
		request.setStart(1L);
		request.setCount(2L);
		List<Variable> page = ok(request, VariablesResponse.class).getVariables();
		assertEquals(List.of("1", "2"), page.stream().map(Variable::getName).collect(Collectors.toList()));

		request = new Variables();
		request.setVariablesReference(reference);
		request.setFilter("named");
		assertTrue(ok(request, VariablesResponse.class).getVariables().isEmpty());
		request.setFilter("indexed");
		assertEquals(5, ok(request, VariablesResponse.class).getVariables().size());
	}

	@Test
	void anUnknownReferenceIsAnError() throws IOException {
		launch(script("x=1\n"), "stopOnEntry", true);
		configurationDone();
		nextStop();
		Variables request = new Variables();
		request.setVariablesReference(99);
		assertError(session.client.request(request), "variables", DapProcessor.ERROR_INVALID_ARGUMENTS, "invalidArguments");
		request.setVariablesReference(0);
		assertError(session.client.request(request), "variables", DapProcessor.ERROR_INVALID_ARGUMENTS, "invalidArguments");
	}

	@Test
	void whatIsSeenIsOfTheStopThatIsNow() throws IOException {
		launch(script("a=1\na=2\na=3\n"), "stopOnEntry", true);
		configurationDone();
		nextStop();
		ok(nextRequest(), NextResponse.class);
		nextStop();
		assertEquals("1", named(variables(scopes(1).getScopes().get(0).getVariablesReference()), "a").getValue());
		ok(nextRequest(), NextResponse.class);
		nextStop();
		assertEquals("2", named(variables(scopes(1).getScopes().get(0).getVariablesReference()), "a").getValue());
	}

	@Test
	void afterTheScriptRunsAgainTheOldIdsAreGone() throws IOException {
		launch(script("a=1\na=2\n"), "stopOnEntry", true);
		configurationDone();
		nextStop();
		long reference = scopes(1).getScopes().get(0).getVariablesReference();
		Continue resume = new Continue();
		resume.setThreadId(1);
		ok(resume, ContinueResponse.class);
		runToEnd();

		Variables request = new Variables();
		request.setVariablesReference(reference);
		assertError(session.client.request(request), "variables", DapProcessor.ERROR_NOT_STOPPED, "notStopped");
		Scopes scopes = new Scopes();
		scopes.setFrameId(1);
		assertError(session.client.request(scopes), "scopes", DapProcessor.ERROR_NOT_STOPPED, "notStopped");
	}

	@Test
	void stepInShowsTheFunctionsOwnVariable() throws IOException {
		String path = script(FUNCTION);
		launch(path, "stopOnEntry", true);
		configurationDone();
		nextStop();
		// count=2 then the definition, then the call on line 6
		ok(nextRequest(), NextResponse.class);
		nextStop();
		ok(nextRequest(), NextResponse.class);
		nextStop();
		assertEquals(6, topLine());
		assertEquals(1, stack().getStackFrames().size());

		// into the function: it stops on the line that opens its body, then runs it
		StepIn into = new StepIn();
		into.setThreadId(1);
		ok(into, StepInResponse.class);
		nextStop();
		assertEquals(2, topLine());
		assertEquals(2, stack().getStackFrames().size());
		for(int line=3; line <= 4; line++) {
			ok(nextRequest(), NextResponse.class);
			nextStop();
			assertEquals(line, topLine());
		}
		List<Variable> variables = variables(scopes(1).getScopes().get(0).getVariablesReference());
		assertEquals("5", named(variables, "n").getValue());
		assertEquals("2", named(variables, "count").getValue());
	}
}
