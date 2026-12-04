package us.bringardner.fsh.dap.server;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Proxy;

import org.junit.jupiter.api.Test;

import us.bringardner.fsh.dap.base.AbstractDapRequest;
import us.bringardner.fsh.dap.request.Attach;
import us.bringardner.fsh.dap.request.Initialize;
import us.bringardner.fsh.dap.request.BreakpointLocations;
import us.bringardner.fsh.dap.request.Cancel;
import us.bringardner.fsh.dap.request.Completions;
import us.bringardner.fsh.dap.request.ConfigurationDone;
import us.bringardner.fsh.dap.request.Continue;
import us.bringardner.fsh.dap.request.DataBreakpointInfo;
import us.bringardner.fsh.dap.request.Disassemble;
import us.bringardner.fsh.dap.request.Disconnect;
import us.bringardner.fsh.dap.request.Evaluate;
import us.bringardner.fsh.dap.request.ExceptionInfo;
import us.bringardner.fsh.dap.request.Goto;
import us.bringardner.fsh.dap.request.GotoTargets;
import us.bringardner.fsh.dap.request.Launch;
import us.bringardner.fsh.dap.request.LoadedSources;
import us.bringardner.fsh.dap.request.Locations;
import us.bringardner.fsh.dap.request.Modules;
import us.bringardner.fsh.dap.request.Next;
import us.bringardner.fsh.dap.request.Pause;
import us.bringardner.fsh.dap.request.ReadMemory;
import us.bringardner.fsh.dap.request.Restart;
import us.bringardner.fsh.dap.request.RestartFrame;
import us.bringardner.fsh.dap.request.ReverseContinue;
import us.bringardner.fsh.dap.request.RunInTerminal;
import us.bringardner.fsh.dap.request.Scopes;
import us.bringardner.fsh.dap.request.SetBreakpoints;
import us.bringardner.fsh.dap.request.SetDataBreakpoints;
import us.bringardner.fsh.dap.request.SetExceptionBreakpoints;
import us.bringardner.fsh.dap.request.SetExpression;
import us.bringardner.fsh.dap.request.SetFunctionBreakpoints;
import us.bringardner.fsh.dap.request.SetInstructionBreakpoints;
import us.bringardner.fsh.dap.request.SetVariable;
import us.bringardner.fsh.dap.request.Source;
import us.bringardner.fsh.dap.request.StackTrace;
import us.bringardner.fsh.dap.request.StartDebugging;
import us.bringardner.fsh.dap.request.StepBack;
import us.bringardner.fsh.dap.request.StepIn;
import us.bringardner.fsh.dap.request.StepInTargets;
import us.bringardner.fsh.dap.request.StepOut;
import us.bringardner.fsh.dap.request.Terminate;
import us.bringardner.fsh.dap.request.TerminateThreads;
import us.bringardner.fsh.dap.request.Threads;
import us.bringardner.fsh.dap.request.Variables;
import us.bringardner.fsh.dap.request.WriteMemory;
import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.net.server.ICommand;
import us.bringardner.parley.net.server.IRequestContext;

/** Checks that the factory builds a new, filled request for each message. Holds no resources. */
class DapCommandFactoryTest {

	private static final String INIT = "{\"seq\":1,\"type\":\"request\",\"command\":\"initialize\",\"arguments\":{\"clientID\":\"fshstudio\",\"adapterID\":\"fsh\",\"linesStartAt1\":true}}";

	private final DapCommandFactory factory = new DapCommandFactory();

	@Test
	void createsRequestFilledFromJson() throws Exception {
		AbstractDapRequest r = factory.createRequest(INIT);
		assertTrue(r instanceof Initialize);
		Initialize in = (Initialize) r;
		assertEquals(1, in.getSeq());
		assertEquals("initialize", in.getCommand());
		assertEquals("initialize", in.getName());
		assertEquals("fshstudio", in.getClientID());
		assertEquals("fsh", in.getAdapterID());
		assertEquals(Boolean.TRUE, in.getLinesStartAt1());
	}

	@Test
	void everyMessageGetsItsOwnObject() throws Exception {
		Initialize a = (Initialize) factory.createRequest(INIT);
		Initialize b = (Initialize) factory.createRequest(INIT.replace("\"seq\":1", "\"seq\":2").replace("fshstudio", "other"));
		assertNotSame(a, b);
		assertEquals(1, a.getSeq());
		assertEquals("fshstudio", a.getClientID());
		assertEquals(2, b.getSeq());
		assertEquals("other", b.getClientID());
	}

	@Test
	void unknownCommandIsNull() throws Exception {
		assertNull(factory.createRequest("{\"seq\":3,\"type\":\"request\",\"command\":\"noSuchCommand\"}"));
		assertNull(factory.createRequest("{\"seq\":3,\"type\":\"request\"}"));
	}

	@Test
	void badJsonIsAnError() {
		assertThrows(JsonException.class, () -> factory.createRequest("not json"));
		assertThrows(JsonException.class, () -> factory.createRequest("{\"command\":5}"));
	}

	@Test
	void lookupByNameIsExactCaseAndNew() {
		ICommand a = factory.getCommand(Attach.NAME);
		assertNotNull(a);
		assertNotSame(a, factory.getCommand(Attach.NAME));
		assertNull(factory.getCommand("ATTACH"));
		assertNull(factory.getCommand("nope"));
	}

	@Test
	void everyRequestIsRegistered() {
		String[] all = {
				Attach.NAME,
				BreakpointLocations.NAME,
				Cancel.NAME,
				Completions.NAME,
				ConfigurationDone.NAME,
				Continue.NAME,
				DataBreakpointInfo.NAME,
				Disassemble.NAME,
				Disconnect.NAME,
				Evaluate.NAME,
				ExceptionInfo.NAME,
				Goto.NAME,
				GotoTargets.NAME,
				Initialize.NAME,
				Launch.NAME,
				LoadedSources.NAME,
				Locations.NAME,
				Modules.NAME,
				Next.NAME,
				Pause.NAME,
				ReadMemory.NAME,
				Restart.NAME,
				RestartFrame.NAME,
				ReverseContinue.NAME,
				RunInTerminal.NAME,
				Scopes.NAME,
				SetBreakpoints.NAME,
				SetDataBreakpoints.NAME,
				SetExceptionBreakpoints.NAME,
				SetExpression.NAME,
				SetFunctionBreakpoints.NAME,
				SetInstructionBreakpoints.NAME,
				SetVariable.NAME,
				Source.NAME,
				StackTrace.NAME,
				StartDebugging.NAME,
				StepBack.NAME,
				StepIn.NAME,
				StepInTargets.NAME,
				StepOut.NAME,
				Terminate.NAME,
				TerminateThreads.NAME,
				Threads.NAME,
				Variables.NAME,
				WriteMemory.NAME };
		assertEquals(45, all.length);
		for (String name : all) {
			ICommand c = factory.getCommand(name);
			assertNotNull(c, name);
			assertEquals(name, c.getName());
		}
	}

	@Test
	void unimplementedRequestSaysSo() {
		ICommand unimplemented = factory.getCommand("loadedSources");
		UnsupportedOperationException e = assertThrows(UnsupportedOperationException.class, () -> unimplemented.execute(null, null));
		assertEquals("loadedSources is not implemented", e.getMessage());
	}

	@Test
	void contextPathReadsTheCommandLine() {
		IRequestContext context = (IRequestContext) Proxy.newProxyInstance(
				IRequestContext.class.getClassLoader(), new Class<?>[] { IRequestContext.class },
				(proxy, method, args) -> "getCommandLine".equals(method.getName()) ? INIT : null);
		ICommand c = factory.getCommand(context);
		assertTrue(c instanceof Initialize);
		assertEquals("fshstudio", ((Initialize) c).getClientID());
	}
}
