package us.bringardner.fsh.dap.request;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;

import us.bringardner.fsh.dap.base.BaseDapResponse;
import us.bringardner.fsh.dap.response.CompletionsResponse;
import us.bringardner.fsh.dap.response.EvaluateResponse;
import us.bringardner.fsh.dap.response.RestartResponse;
import us.bringardner.fsh.dap.response.SetExpressionResponse;
import us.bringardner.fsh.dap.server.DapProcessor;
import us.bringardner.fsh.dap.type.CompletionItem;

/** `setExpression`, `completions` and `restart` on a real connection to a stopped fsh script. */
class ExpressionsAndRestartTest extends DebugRequestTestBase {

	private void stopAt(String text, int line) throws IOException {
		String path = script(text);
		launch(path);
		setBreakpoints(path, line);
		configurationDone();
		assertEquals("breakpoint", nextStop().getReason());
	}

	private SetExpression set(String expression, String value) {
		SetExpression ret = new SetExpression();
		ret.setExpression(expression);
		ret.setValue(value);
		return ret;
	}

	private Completions complete(String text, long column) {
		Completions ret = new Completions();
		ret.setText(text);
		ret.setColumn(column);
		return ret;
	}

	private String value(String expression) throws IOException {
		Evaluate request = new Evaluate();
		request.setExpression(expression);
		request.setContext("watch");
		return ok(request, EvaluateResponse.class).getResult();
	}

	// ---- setExpression

	@Test
	void aVariableIsSetAndTheScriptSeesIt() throws IOException {
		stopAt("n=4\nname=world\necho $n $name\n", 3);
		SetExpressionResponse response = ok(set("n", "9"), SetExpressionResponse.class);
		assertEquals("9", response.getValue());
		assertEquals("world2", ok(set("name", "world2"), SetExpressionResponse.class).getValue());
		assertEquals("9", value("n"));
		Next next = new Next();
		next.setThreadId(1);
		ok(next, us.bringardner.fsh.dap.response.NextResponse.class);
	}

	@Test
	void aVariableThatIsNotSetYetIsMade() throws IOException {
		stopAt("x=1\necho $x\n", 2);
		assertEquals("hello", ok(set("fresh", "hello"), SetExpressionResponse.class).getValue());
		assertEquals("hello", value("fresh"));
	}

	@Test
	void oneOfFshsOwnVariablesIsSetToo() throws IOException {
		// (IFS is the shell's: in the Shell scope, not the Script's)
		stopAt("x=1\necho $x\n", 2);
		assertEquals(":", ok(set("IFS", ":"), SetExpressionResponse.class).getValue());
		assertEquals(":", value("IFS"));
	}

	@Test
	void anElementOfAnArrayIsSet() throws IOException {
		stopAt("arr=(red green blue)\necho $arr\n", 2);
		assertEquals("teal", ok(set("arr[1]", "teal"), SetExpressionResponse.class).getValue());
		assertEquals("teal", value("${arr[1]}"));
	}

	@Test
	void whatIsNotAVariableCantBeSet() throws IOException {
		stopAt("x=1\necho $x\n", 2);
		BaseDapResponse response = session.client.request(set("1 + 2", "3"));
		assertError(response, "setExpression", DapProcessor.ERROR_CANNOT_SET, "cannotSet");
		response = session.client.request(set("x[0", "3"));
		assertError(response, "setExpression", DapProcessor.ERROR_CANNOT_SET, "cannotSet");
	}

	// ---- completions

	private List<String> labels(CompletionsResponse response) {
		return response.getTargets().stream().map(CompletionItem::getLabel).collect(Collectors.toList());
	}

	@Test
	void completionsGiveTheVariablesThatStartTheWord() throws IOException {
		stopAt("alpha=1\nalbum=2\nbeta=3\necho $alpha\n", 4);
		CompletionsResponse response = ok(complete("echo $al", 9), CompletionsResponse.class);
		assertEquals(List.of("album", "alpha"), labels(response));
		CompletionItem first = response.getTargets().get(0);
		assertEquals(Long.valueOf(7), first.getStart());
		assertEquals(Long.valueOf(2), first.getLength());
		assertEquals("variable", first.getType());
	}

	@Test
	void anEmptyWordGivesEveryVariableAndAMissGivesNone() throws IOException {
		stopAt("alpha=1\nbeta=3\necho $alpha\n", 3);
		assertTrue(labels(ok(complete("", 1), CompletionsResponse.class)).containsAll(List.of("alpha", "beta")));
		assertEquals(List.of(), labels(ok(complete("zzz", 4), CompletionsResponse.class)));
		assertEquals(List.of("beta"), labels(ok(complete("${be", 4), CompletionsResponse.class)));
	}

	@Test
	void completionsNeedAStoppedScript() throws IOException {
		launch(script("x=1\n"));
		assertError(session.client.request(complete("x", 2)), "completions", DapProcessor.ERROR_NOT_STOPPED, "notStopped");
	}

	// ---- restart

	@Test
	void restartRunsTheScriptAgainFromTheTopWithTheSameBreakpoints() throws IOException {
		String path = script("n=1\necho first $n\necho end\n");
		launch(path);
		setBreakpoints(path, 2);
		configurationDone();
		assertEquals("breakpoint", nextStop().getReason());
		// the file changed before the restart: the new text runs
		Files.write(Path.of(path), "n=2\necho second $n\necho end\n".getBytes(StandardCharsets.UTF_8));

		ok(new Restart(), RestartResponse.class);
		assertEquals("breakpoint", nextStop().getReason());
		assertEquals(2L, topLine());
		assertEquals("2", value("n"));
		ok(new Continue() {{ setThreadId(1); }}, us.bringardner.fsh.dap.response.ContinueResponse.class);
		assertTrue(runToEnd().contains("second 2"));
	}

	@Test
	void restartWithNothingLaunchedIsAnError() throws IOException {
		assertError(session.client.request(new Restart()), "restart", DapProcessor.ERROR_NOT_LAUNCHED, "notLaunched");
		assertNull(null);
	}

	@Test
	void restartWorksAfterTheScriptEnded() throws IOException {
		String path = script("echo once\n");
		launch(path);
		configurationDone();
		runToEnd();
		ok(new Restart(), RestartResponse.class);
		assertTrue(runToEnd().contains("once"));
	}
}
