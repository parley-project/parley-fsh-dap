package us.bringardner.fsh.dap.server;

import java.util.Collections;
import java.util.Map;
import java.util.function.Supplier;

import us.bringardner.fsh.dap.base.AbstractDapRequest;
import us.bringardner.fsh.dap.request.Attach;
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
import us.bringardner.fsh.dap.request.Initialize;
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
import us.bringardner.parley.dap.json.Json;
import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValues;
import us.bringardner.parley.net.server.AbstractCommandFactory;
import us.bringardner.parley.net.server.ICommand;
import us.bringardner.parley.net.server.IRequestContext;

/**
 * Creates a request object from each incoming DAP message. The registry holds a maker for
 * each command, not a shared instance, so every message gets its own object, filled from
 * the message's JSON.
 */
public class DapCommandFactory extends AbstractCommandFactory {

	private static final long serialVersionUID = 1L;
	private static final System.Logger LOG = System.getLogger(DapCommandFactory.class.getName());

	/**
	 * DAP command name (exact case, as it appears in the message) to the maker of its request class.
	 * Immutable, so it is safe to share across connections.
	 */
	private static final Map<String, Supplier<? extends AbstractDapRequest>> makers = Map.ofEntries(
			Map.entry(Attach.NAME, Attach::new),
			Map.entry(BreakpointLocations.NAME, BreakpointLocations::new),
			Map.entry(Cancel.NAME, Cancel::new),
			Map.entry(Completions.NAME, Completions::new),
			Map.entry(ConfigurationDone.NAME, ConfigurationDone::new),
			Map.entry(Continue.NAME, Continue::new),
			Map.entry(DataBreakpointInfo.NAME, DataBreakpointInfo::new),
			Map.entry(Disassemble.NAME, Disassemble::new),
			Map.entry(Disconnect.NAME, Disconnect::new),
			Map.entry(Evaluate.NAME, Evaluate::new),
			Map.entry(ExceptionInfo.NAME, ExceptionInfo::new),
			Map.entry(Goto.NAME, Goto::new),
			Map.entry(GotoTargets.NAME, GotoTargets::new),
			Map.entry(Initialize.NAME, Initialize::new),
			Map.entry(Launch.NAME, Launch::new),
			Map.entry(LoadedSources.NAME, LoadedSources::new),
			Map.entry(Locations.NAME, Locations::new),
			Map.entry(Modules.NAME, Modules::new),
			Map.entry(Next.NAME, Next::new),
			Map.entry(Pause.NAME, Pause::new),
			Map.entry(ReadMemory.NAME, ReadMemory::new),
			Map.entry(Restart.NAME, Restart::new),
			Map.entry(RestartFrame.NAME, RestartFrame::new),
			Map.entry(ReverseContinue.NAME, ReverseContinue::new),
			Map.entry(RunInTerminal.NAME, RunInTerminal::new),
			Map.entry(Scopes.NAME, Scopes::new),
			Map.entry(SetBreakpoints.NAME, SetBreakpoints::new),
			Map.entry(SetDataBreakpoints.NAME, SetDataBreakpoints::new),
			Map.entry(SetExceptionBreakpoints.NAME, SetExceptionBreakpoints::new),
			Map.entry(SetExpression.NAME, SetExpression::new),
			Map.entry(SetFunctionBreakpoints.NAME, SetFunctionBreakpoints::new),
			Map.entry(SetInstructionBreakpoints.NAME, SetInstructionBreakpoints::new),
			Map.entry(SetVariable.NAME, SetVariable::new),
			Map.entry(Source.NAME, Source::new),
			Map.entry(StackTrace.NAME, StackTrace::new),
			Map.entry(StartDebugging.NAME, StartDebugging::new),
			Map.entry(StepBack.NAME, StepBack::new),
			Map.entry(StepIn.NAME, StepIn::new),
			Map.entry(StepInTargets.NAME, StepInTargets::new),
			Map.entry(StepOut.NAME, StepOut::new),
			Map.entry(Terminate.NAME, Terminate::new),
			Map.entry(TerminateThreads.NAME, TerminateThreads::new),
			Map.entry(Threads.NAME, Threads::new),
			Map.entry(Variables.NAME, Variables::new),
			Map.entry(WriteMemory.NAME, WriteMemory::new));

	public DapCommandFactory() {
		// The superclass registry stores names in upper case; DAP command names are case
		// sensitive, so this factory keeps its own registry and the superclass one stays empty.
		super(Collections.emptyMap());
	}

	/**
	 * Builds the request for one DAP message: a new object of the class registered for the
	 * message's "command", filled from the message.
	 *
	 * @param line one DAP message as JSON text
	 * @return the request, or null if the command is not registered
	 * @throws JsonException if the text is not valid JSON or a member has the wrong type
	 */
	public AbstractDapRequest createRequest(String line) throws JsonException {
		Map<String, Object> json = Json.parseObject(line);
		String command = JsonValues.string(json.get("command"), "command");
		Supplier<? extends AbstractDapRequest> maker = command == null ? null : makers.get(command);
		if (maker == null) {
			return null;
		}
		AbstractDapRequest ret = maker.get();
		ret.fromJson(json);
		return ret;
	}

	@Override
	public ICommand getCommand(IRequestContext context) {
		try {
			return createRequest(context.getCommandLine());
		} catch (JsonException e) {
			LOG.log(System.Logger.Level.WARNING, "Cannot read DAP request: " + e.getMessage(), e);
			return null;
		}
	}

	/** A new, empty request for the command name, or null if it is not registered. */
	@Override
	public ICommand getCommand(String name) {
		Supplier<? extends AbstractDapRequest> maker = name == null ? null : makers.get(name);
		return maker == null ? null : maker.get();
	}

}
