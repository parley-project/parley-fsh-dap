package us.bringardner.fsh.dap.request;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;

import us.bringardner.fsh.dap.base.BaseDapResponse;
import us.bringardner.fsh.dap.response.ContinueResponse;
import us.bringardner.fsh.dap.response.ErrorResponse;
import us.bringardner.fsh.dap.response.EvaluateResponse;
import us.bringardner.fsh.dap.response.NextResponse;
import us.bringardner.fsh.dap.response.ScopesResponse;
import us.bringardner.fsh.dap.response.SetVariableResponse;
import us.bringardner.fsh.dap.response.VariablesResponse;
import us.bringardner.fsh.dap.server.DapProcessor;
import us.bringardner.fsh.dap.type.Variable;

/** `evaluate` and `setVariable` while a real fsh script is stopped. */
class EvaluateAndSetTest extends DebugRequestTestBase {

	/** Stops the script at the line (the client's number) and returns. */
	private void stopAt(String text, int line, Object... launchArguments) throws IOException {
		String path = script(text);
		launch(path, launchArguments);
		setBreakpoints(path, line);
		configurationDone();
		assertEquals("breakpoint", nextStop().getReason());
	}

	private Evaluate evaluate(String expression, String context) {
		Evaluate ret = new Evaluate();
		ret.setExpression(expression);
		ret.setContext(context);
		return ret;
	}

	private EvaluateResponse value(String expression) throws IOException {
		return ok(evaluate(expression, "watch"), EvaluateResponse.class);
	}

	private void assertCannotEvaluate(String expression, String reason) throws IOException {
		BaseDapResponse response = session.client.request(evaluate(expression, "watch"));
		assertError(response, "evaluate", DapProcessor.ERROR_CANNOT_EVALUATE, "cannotEvaluate");
		String text = ((ErrorResponse) response).getError().getFormat();
		assertTrue(text.contains(reason), text);
	}

	private long scope(int index) throws IOException {
		Scopes request = new Scopes();
		request.setFrameId(1);
		return ok(request, ScopesResponse.class).getScopes().get(index).getVariablesReference();
	}

	private List<Variable> variables(long reference) throws IOException {
		Variables request = new Variables();
		request.setVariablesReference(reference);
		return ok(request, VariablesResponse.class).getVariables();
	}

	private Variable named(long reference, String name) throws IOException {
		for(Variable v : variables(reference)) {
			if( v.getName().equals(name) ) {
				return v;
			}
		}
		throw new AssertionError("no "+name+" in "+variables(reference).stream().map(Variable::getName).collect(Collectors.toList()));
	}

	private SetVariable set(long reference, String name, String value) {
		SetVariable ret = new SetVariable();
		ret.setVariablesReference(reference);
		ret.setArgName(name);
		ret.setValue(value);
		return ret;
	}

	private void resume() throws IOException {
		Continue request = new Continue();
		request.setThreadId(1);
		ok(request, ContinueResponse.class);
	}

	// ---- evaluate

	@Test
	void evaluateNeedsAStoppedScript() throws IOException {
		assertError(session.client.request(evaluate("x", "watch")), "evaluate", DapProcessor.ERROR_NOT_LAUNCHED, "notLaunched");
		launch(script("x=1\n"));
		assertError(session.client.request(evaluate("x", "watch")), "evaluate", DapProcessor.ERROR_NOT_STOPPED, "notStopped");
	}

	@Test
	void aVariablesNameGivesItsValue() throws IOException {
		stopAt("name=world\necho $name\n", 2);
		EvaluateResponse response = value("name");
		assertEquals("world", response.getResult());
		assertEquals("string", response.getBodyType());
		assertEquals(0L, response.getVariablesReference());
		// as the script writes it
		assertEquals("world", value("$name").getResult());
		assertEquals("world", value("${name}").getResult());
	}

	@Test
	void anArrayHasItsElementsBehindAReference() throws IOException {
		stopAt("arr=(red green blue)\necho $arr\n", 2);
		EvaluateResponse response = value("arr");
		assertEquals("array[3]", response.getResult());
		assertEquals(3L, response.getIndexedVariables());
		assertTrue(response.getVariablesReference() > 0);
		List<Variable> elements = variables(response.getVariablesReference());
		assertEquals(List.of("red", "green", "blue"), elements.stream().map(Variable::getValue).collect(Collectors.toList()));
	}

	@Test
	void textWithADollarIsExpandedAsTheShellDoes() throws IOException {
		stopAt("arr=(red green blue)\nn=4\necho $n\n", 3);
		assertEquals("green", value("${arr[1]}").getResult());
		assertEquals("5", value("$((n+1))").getResult());
		assertEquals("4 items", value("$n items").getResult());
	}

	@Test
	void aHoverEvaluatesTheSameWay() throws IOException {
		stopAt("n=4\necho $n\n", 2);
		EvaluateResponse response = ok(evaluate("$((n*2))", "hover"), EvaluateResponse.class);
		assertEquals("8", response.getResult());
	}

	@Test
	void aVariableThatIsNotSetIsAnErrorThatSaysSo() throws IOException {
		stopAt("x=1\necho $x\n", 2);
		assertCannotEvaluate("nothere", "nothere isn't set");
	}

	@Test
	void textWithNoDollarThatIsNotAVariableIsNotValued() throws IOException {
		stopAt("x=1\necho $x\n", 2);
		assertCannotEvaluate("1 + 2", "Not a variable");
		assertCannotEvaluate("   ", "Nothing to show");
	}

	@Test
	void textThatWouldRunACommandIsRefused() throws IOException {
		stopAt("x=1\necho $x\n", 2);
		assertCannotEvaluate("$(echo hi)", "run a command");
		assertCannotEvaluate("`echo hi`", "run a command");
		assertCannotEvaluate("<(echo hi)", "run a command");
	}

	@Test
	void evaluatingChangesNothingOfTheScript() throws IOException {
		stopAt("x=1\necho $x\n", 2);
		assertEquals("1", value("$((x++))").getResult());
		assertEquals("1", value("${x:=7}").getResult());
		assertEquals("1", value("x").getResult());
		// it gives the value it would assign, and assigns nothing
		assertEquals("5", value("${y:=5}").getResult());
		assertCannotEvaluate("y", "y isn't set");
		resume();
		assertEquals("1\n", runToEnd());
	}

	@Test
	void evaluateKnowsTheFrames() throws IOException {
		stopAt("f() {\n  local n=5\n  echo $n\n}\nf\n", 3);
		// the top frame, by its id
		Evaluate top = evaluate("n", "watch");
		top.setFrameId(1L);
		assertEquals("5", ok(top, EvaluateResponse.class).getResult());

		// the script's frame: n is not a variable outside the function
		Evaluate caller = evaluate("n", "watch");
		caller.setFrameId(2L);
		assertError(session.client.request(caller), "evaluate", DapProcessor.ERROR_CANNOT_EVALUATE, "cannotEvaluate");

		Evaluate none = evaluate("n", "watch");
		none.setFrameId(9L);
		assertError(session.client.request(none), "evaluate", DapProcessor.ERROR_INVALID_ARGUMENTS, "invalidArguments");
	}

	@Test
	void aCallersFrameLooksUpAVariablesNameAsFshDoes() throws IOException {
		// g is called by f: n is the one of f's call, m the script's; the top frame sees g's own
		stopAt("n=global\nm=5\nf() {\n  local n=outer\n  g\n}\ng() {\n  local n=inner\n  echo $n\n}\nf\n", 9);
		Evaluate top = evaluate("n", "watch");
		top.setFrameId(1L);
		assertEquals("inner", ok(top, EvaluateResponse.class).getResult());
		Evaluate caller = evaluate("n", "watch");
		caller.setFrameId(2L);
		assertEquals("outer", ok(caller, EvaluateResponse.class).getResult());
		Evaluate script = evaluate("n", "watch");
		script.setFrameId(3L);
		assertEquals("global", ok(script, EvaluateResponse.class).getResult());
		// (a caller's call sees the script's variables too)
		Evaluate outside = evaluate("m", "watch");
		outside.setFrameId(2L);
		assertEquals("5", ok(outside, EvaluateResponse.class).getResult());
		// only a name, in a caller's frame
		Evaluate text = evaluate("$((m+1))", "watch");
		text.setFrameId(2L);
		assertError(session.client.request(text), "evaluate", DapProcessor.ERROR_CANNOT_EVALUATE, "cannotEvaluate");
		Evaluate unset = evaluate("nothing", "watch");
		unset.setFrameId(2L);
		assertError(session.client.request(unset), "evaluate", DapProcessor.ERROR_CANNOT_EVALUATE, "cannotEvaluate");
	}

	// ---- setVariable

	@Test
	void setVariableNeedsAStoppedScript() throws IOException {
		assertError(session.client.request(set(1, "x", "2")), "setVariable", DapProcessor.ERROR_NOT_LAUNCHED, "notLaunched");
		launch(script("x=1\n"));
		assertError(session.client.request(set(1, "x", "2")), "setVariable", DapProcessor.ERROR_NOT_STOPPED, "notStopped");
	}

	@Test
	void aVariableCanBeChangedAndTheScriptSeesIt() throws IOException {
		stopAt("a=1\necho $a\n", 2);
		long script = scope(0);
		SetVariableResponse response = ok(set(script, "a", "9"), SetVariableResponse.class);
		assertEquals("9", response.getValue());
		assertEquals("string", response.getBodyType());
		assertEquals("9", named(script, "a").getValue());
		assertEquals("9", value("a").getResult());

		resume();
		assertEquals("9\n", runToEnd());
	}

	@Test
	void onePairOfQuotesAroundAValueIsTakenOff() throws IOException {
		stopAt("a=1\nb=2\necho $a $b\n", 3);
		long script = scope(0);
		// text with spaces can be sent as it is, in quotes
		assertEquals("x y", ok(set(script, "a", "\"x y\""), SetVariableResponse.class).getValue());
		assertEquals("x y", named(script, "a").getValue());
		assertEquals("z", ok(set(script, "b", "'z'"), SetVariableResponse.class).getValue());
		// to keep the quotes, quote them again
		assertEquals("\"q\"", ok(set(script, "b", "\"\"q\"\""), SetVariableResponse.class).getValue());
		resume();
		assertEquals("x y \"q\"\n", runToEnd());
	}

	@Test
	void aNumberStaysANumber() throws IOException {
		stopAt("let q=4\necho $q\n", 2);
		long script = scope(0);
		assertEquals("number", named(script, "q").getType());
		BaseDapResponse bad = session.client.request(set(script, "q", "x"));
		assertError(bad, "setVariable", DapProcessor.ERROR_CANNOT_SET, "cannotSet");
		assertTrue(((ErrorResponse) bad).getError().getFormat().contains("whole number"), ((ErrorResponse) bad).getError().getFormat());
		assertEquals("4", named(script, "q").getValue());

		assertEquals("12", ok(set(script, "q", "12"), SetVariableResponse.class).getValue());
		resume();
		assertEquals("12\n", runToEnd());
	}

	@Test
	void anElementOfAnArrayCanBeChanged() throws IOException {
		stopAt("arr=(red green blue)\necho ${arr[1]}\n", 2);
		Variable arr = named(scope(0), "arr");
		SetVariableResponse response = ok(set(arr.getVariablesReference(), "1", "teal"), SetVariableResponse.class);
		assertEquals("teal", response.getValue());
		// the same reference shows it now
		assertEquals(List.of("red", "teal", "blue"),
				variables(arr.getVariablesReference()).stream().map(Variable::getValue).collect(Collectors.toList()));
		resume();
		assertEquals("teal\n", runToEnd());
	}

	@Test
	void anEntryOfAnAssociativeArrayCanBeChanged() throws IOException {
		stopAt("declare -A color\ncolor[sky]=blue\necho ${color[sky]}\n", 3);
		Variable color = named(scope(0), "color");
		ok(set(color.getVariablesReference(), "sky", "grey"), SetVariableResponse.class);
		assertEquals("grey", named(color.getVariablesReference(), "sky").getValue());
		resume();
		assertEquals("grey\n", runToEnd());
	}

	@Test
	void aWholeArrayIsSetFromALinePerElement() throws IOException {
		stopAt("arr=(a b c)\necho ${#arr[@]}\n", 2);
		long script = scope(0);
		SetVariableResponse response = ok(set(script, "arr", "x\ny"), SetVariableResponse.class);
		assertEquals("array[2]", response.getValue());
		assertEquals("array", response.getBodyType());
		assertTrue(response.getVariablesReference() > 0);
		assertEquals(2L, response.getIndexedVariables());
		resume();
		assertEquals("2\n", runToEnd());
	}

	@Test
	void aPositionalParameterCanBeChanged() throws IOException {
		stopAt("echo $1\necho $1\n", 2, "args", List.of("first"));
		long script = scope(0);
		assertEquals("first", named(script, "$1").getValue());
		ok(set(script, "$1", "other"), SetVariableResponse.class);
		resume();
		// (the first echo ran before the stop)
		assertEquals("other\n", runToEnd());
	}

	@Test
	void aReadOnlyVariableIsAnErrorThatSaysSo() throws IOException {
		stopAt("readonly r=1\necho $r\n", 2);
		BaseDapResponse response = session.client.request(set(scope(0), "r", "2"));
		assertError(response, "setVariable", DapProcessor.ERROR_CANNOT_SET, "cannotSet");
		assertTrue(((ErrorResponse) response).getError().getFormat().contains("readonly"), ((ErrorResponse) response).getError().getFormat());
		assertEquals("1", named(scope(0), "r").getValue());
	}

	@Test
	void whatCannotBeSetIsAnError() throws IOException {
		stopAt("x=1\narr=(a b)\necho $x\n", 3);
		long script = scope(0);
		// no such variable
		assertError(session.client.request(set(script, "nothere", "1")), "setVariable", DapProcessor.ERROR_CANNOT_SET, "cannotSet");
		// no such reference
		assertError(session.client.request(set(99, "x", "1")), "setVariable", DapProcessor.ERROR_INVALID_ARGUMENTS, "invalidArguments");
		// an array element that holds a line break can't be edited as text
		Variable arr = named(script, "arr");
		assertError(session.client.request(set(arr.getVariablesReference(), "7", "x")), "setVariable", DapProcessor.ERROR_CANNOT_SET, "cannotSet");
	}

	@Test
	void variablesAreNamedSoTheyCanBeAddedToAWatch() throws IOException {
		stopAt("x=1\narr=(a b)\necho $x\n", 3);
		long script = scope(0);
		assertEquals("x", named(script, "x").getEvaluateName());
		Variable arr = named(script, "arr");
		assertEquals("arr", arr.getEvaluateName());
		assertEquals("${arr[1]}", named(arr.getVariablesReference(), "1").getEvaluateName());
		// and what it says evaluates
		assertEquals("b", value("${arr[1]}").getResult());
		assertNotNull(value(named(script, "x").getEvaluateName()));
	}

	@Test
	void theCapabilitiesSayHoversAndSetVariableAreSupported() throws IOException {
		try( DapTestSession other = new DapTestSession() ) {
			Initialize init = new Initialize();
			init.setClientID("test");
			init.setAdapterID("fsh");
			us.bringardner.fsh.dap.response.InitializeResponse response =
					other.client.request(init, us.bringardner.fsh.dap.response.InitializeResponse.class);
			assertEquals(Boolean.TRUE, response.getCapabilities().getSupportsEvaluateForHovers());
			assertEquals(Boolean.TRUE, response.getCapabilities().getSupportsSetVariable());
		}
	}

	@Test
	void afterNextTheValuesAreOfTheNewStop() throws IOException {
		stopAt("a=1\na=2\na=3\n", 1);
		assertCannotEvaluate("a", "a isn't set");
		ok(nextRequest(), NextResponse.class);
		nextStop();
		assertEquals("1", value("a").getResult());
	}

	private static Next nextRequest() {
		Next ret = new Next();
		ret.setThreadId(1);
		return ret;
	}
}
