package us.bringardner.fsh.dap.client;

import java.util.Map;
import java.util.function.Supplier;

import us.bringardner.fsh.dap.base.AbstractDapRequest;
import us.bringardner.fsh.dap.base.BaseDapResponse;
import us.bringardner.fsh.dap.base.BaseEvent;
import us.bringardner.fsh.dap.base.BaseMessage;
import us.bringardner.fsh.dap.server.DapCommandFactory;
import us.bringardner.fsh.dap.response.ErrorResponse;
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
import us.bringardner.fsh.dap.event.BreakpointEvent;
import us.bringardner.fsh.dap.event.CapabilitiesEvent;
import us.bringardner.fsh.dap.event.ContinuedEvent;
import us.bringardner.fsh.dap.event.ExitedEvent;
import us.bringardner.fsh.dap.event.InitializedEvent;
import us.bringardner.fsh.dap.event.InvalidatedEvent;
import us.bringardner.fsh.dap.event.LoadedSourceEvent;
import us.bringardner.fsh.dap.event.MemoryEvent;
import us.bringardner.fsh.dap.event.ModuleEvent;
import us.bringardner.fsh.dap.event.OutputEvent;
import us.bringardner.fsh.dap.event.ProcessEvent;
import us.bringardner.fsh.dap.event.ProgressEndEvent;
import us.bringardner.fsh.dap.event.ProgressStartEvent;
import us.bringardner.fsh.dap.event.ProgressUpdateEvent;
import us.bringardner.fsh.dap.event.StoppedEvent;
import us.bringardner.fsh.dap.event.TerminatedEvent;
import us.bringardner.fsh.dap.event.ThreadEvent;
import us.bringardner.fsh.dap.response.AttachResponse;
import us.bringardner.fsh.dap.response.BreakpointLocationsResponse;
import us.bringardner.fsh.dap.response.CancelResponse;
import us.bringardner.fsh.dap.response.CompletionsResponse;
import us.bringardner.fsh.dap.response.ConfigurationDoneResponse;
import us.bringardner.fsh.dap.response.ContinueResponse;
import us.bringardner.fsh.dap.response.DataBreakpointInfoResponse;
import us.bringardner.fsh.dap.response.DisassembleResponse;
import us.bringardner.fsh.dap.response.DisconnectResponse;
import us.bringardner.fsh.dap.response.EvaluateResponse;
import us.bringardner.fsh.dap.response.ExceptionInfoResponse;
import us.bringardner.fsh.dap.response.GotoResponse;
import us.bringardner.fsh.dap.response.GotoTargetsResponse;
import us.bringardner.fsh.dap.response.InitializeResponse;
import us.bringardner.fsh.dap.response.LaunchResponse;
import us.bringardner.fsh.dap.response.LoadedSourcesResponse;
import us.bringardner.fsh.dap.response.LocationsResponse;
import us.bringardner.fsh.dap.response.ModulesResponse;
import us.bringardner.fsh.dap.response.NextResponse;
import us.bringardner.fsh.dap.response.PauseResponse;
import us.bringardner.fsh.dap.response.ReadMemoryResponse;
import us.bringardner.fsh.dap.response.RestartFrameResponse;
import us.bringardner.fsh.dap.response.RestartResponse;
import us.bringardner.fsh.dap.response.ReverseContinueResponse;
import us.bringardner.fsh.dap.response.RunInTerminalResponse;
import us.bringardner.fsh.dap.response.ScopesResponse;
import us.bringardner.fsh.dap.response.SetBreakpointsResponse;
import us.bringardner.fsh.dap.response.SetDataBreakpointsResponse;
import us.bringardner.fsh.dap.response.SetExceptionBreakpointsResponse;
import us.bringardner.fsh.dap.response.SetExpressionResponse;
import us.bringardner.fsh.dap.response.SetFunctionBreakpointsResponse;
import us.bringardner.fsh.dap.response.SetInstructionBreakpointsResponse;
import us.bringardner.fsh.dap.response.SetVariableResponse;
import us.bringardner.fsh.dap.response.SourceResponse;
import us.bringardner.fsh.dap.response.StackTraceResponse;
import us.bringardner.fsh.dap.response.StartDebuggingResponse;
import us.bringardner.fsh.dap.response.StepBackResponse;
import us.bringardner.fsh.dap.response.StepInResponse;
import us.bringardner.fsh.dap.response.StepInTargetsResponse;
import us.bringardner.fsh.dap.response.StepOutResponse;
import us.bringardner.fsh.dap.response.TerminateResponse;
import us.bringardner.fsh.dap.response.TerminateThreadsResponse;
import us.bringardner.fsh.dap.response.ThreadsResponse;
import us.bringardner.fsh.dap.response.VariablesResponse;
import us.bringardner.fsh.dap.response.WriteMemoryResponse;
import us.bringardner.parley.json.PlainJson;
import us.bringardner.parley.json.JsonException;

/**
 * Makes the right object for a DAP message from its JSON, for the side that receives responses
 * and events (the client). The class comes from the message's name: a response from the
 * command it answers, an event from its event name, a request (one the adapter sends, such as
 * runInTerminal) from its command, with {@link DapCommandFactory}.
 * <p>
 * A failed response (success=false) is always an {@link ErrorResponse}. A response or event with
 * a name this class does not know is a plain {@link BaseDapResponse} or {@link BaseEvent}, so a newer
 * adapter's messages are not lost; its body is not read.
 */
public class DapMessageFactory {

	private static final Map<String, Supplier<BaseDapResponse>> RESPONSES = Map.ofEntries(
				Map.entry(Attach.NAME, AttachResponse::new),
				Map.entry(BreakpointLocations.NAME, BreakpointLocationsResponse::new),
				Map.entry(Cancel.NAME, CancelResponse::new),
				Map.entry(Completions.NAME, CompletionsResponse::new),
				Map.entry(ConfigurationDone.NAME, ConfigurationDoneResponse::new),
				Map.entry(Continue.NAME, ContinueResponse::new),
				Map.entry(DataBreakpointInfo.NAME, DataBreakpointInfoResponse::new),
				Map.entry(Disassemble.NAME, DisassembleResponse::new),
				Map.entry(Disconnect.NAME, DisconnectResponse::new),
				Map.entry(Evaluate.NAME, EvaluateResponse::new),
				Map.entry(ExceptionInfo.NAME, ExceptionInfoResponse::new),
				Map.entry(Goto.NAME, GotoResponse::new),
				Map.entry(GotoTargets.NAME, GotoTargetsResponse::new),
				Map.entry(Initialize.NAME, InitializeResponse::new),
				Map.entry(Launch.NAME, LaunchResponse::new),
				Map.entry(LoadedSources.NAME, LoadedSourcesResponse::new),
				Map.entry(Locations.NAME, LocationsResponse::new),
				Map.entry(Modules.NAME, ModulesResponse::new),
				Map.entry(Next.NAME, NextResponse::new),
				Map.entry(Pause.NAME, PauseResponse::new),
				Map.entry(ReadMemory.NAME, ReadMemoryResponse::new),
				Map.entry(Restart.NAME, RestartResponse::new),
				Map.entry(RestartFrame.NAME, RestartFrameResponse::new),
				Map.entry(ReverseContinue.NAME, ReverseContinueResponse::new),
				Map.entry(RunInTerminal.NAME, RunInTerminalResponse::new),
				Map.entry(Scopes.NAME, ScopesResponse::new),
				Map.entry(SetBreakpoints.NAME, SetBreakpointsResponse::new),
				Map.entry(SetDataBreakpoints.NAME, SetDataBreakpointsResponse::new),
				Map.entry(SetExceptionBreakpoints.NAME, SetExceptionBreakpointsResponse::new),
				Map.entry(SetExpression.NAME, SetExpressionResponse::new),
				Map.entry(SetFunctionBreakpoints.NAME, SetFunctionBreakpointsResponse::new),
				Map.entry(SetInstructionBreakpoints.NAME, SetInstructionBreakpointsResponse::new),
				Map.entry(SetVariable.NAME, SetVariableResponse::new),
				Map.entry(Source.NAME, SourceResponse::new),
				Map.entry(StackTrace.NAME, StackTraceResponse::new),
				Map.entry(StartDebugging.NAME, StartDebuggingResponse::new),
				Map.entry(StepBack.NAME, StepBackResponse::new),
				Map.entry(StepIn.NAME, StepInResponse::new),
				Map.entry(StepInTargets.NAME, StepInTargetsResponse::new),
				Map.entry(StepOut.NAME, StepOutResponse::new),
				Map.entry(Terminate.NAME, TerminateResponse::new),
				Map.entry(TerminateThreads.NAME, TerminateThreadsResponse::new),
				Map.entry(Threads.NAME, ThreadsResponse::new),
				Map.entry(Variables.NAME, VariablesResponse::new),
				Map.entry(WriteMemory.NAME, WriteMemoryResponse::new)
	);

	private static final Map<String, Supplier<BaseEvent>> EVENTS = Map.ofEntries(
				Map.entry(BreakpointEvent.NAME, BreakpointEvent::new),
				Map.entry(CapabilitiesEvent.NAME, CapabilitiesEvent::new),
				Map.entry(ContinuedEvent.NAME, ContinuedEvent::new),
				Map.entry(ExitedEvent.NAME, ExitedEvent::new),
				Map.entry(InitializedEvent.NAME, InitializedEvent::new),
				Map.entry(InvalidatedEvent.NAME, InvalidatedEvent::new),
				Map.entry(LoadedSourceEvent.NAME, LoadedSourceEvent::new),
				Map.entry(MemoryEvent.NAME, MemoryEvent::new),
				Map.entry(ModuleEvent.NAME, ModuleEvent::new),
				Map.entry(OutputEvent.NAME, OutputEvent::new),
				Map.entry(ProcessEvent.NAME, ProcessEvent::new),
				Map.entry(ProgressEndEvent.NAME, ProgressEndEvent::new),
				Map.entry(ProgressStartEvent.NAME, ProgressStartEvent::new),
				Map.entry(ProgressUpdateEvent.NAME, ProgressUpdateEvent::new),
				Map.entry(StoppedEvent.NAME, StoppedEvent::new),
				Map.entry(TerminatedEvent.NAME, TerminatedEvent::new),
				Map.entry(ThreadEvent.NAME, ThreadEvent::new)
	);

	private final DapCommandFactory requests = new DapCommandFactory();

	/**
	 * @return the message, filled from the JSON
	 * @throws JsonException if the text is not a JSON object, or is not a DAP message
	 */
	public BaseMessage parse(String json) throws JsonException {
		Map<String, Object> map = PlainJson.parseObject(json);
		Object type = map.get("type");
		if( "response".equals(type) ) {
			return response(map);
		}
		if( "event".equals(type) ) {
			return event(map);
		}
		if( "request".equals(type) ) {
			AbstractDapRequest request = requests.createRequest(json);
			if( request == null ) {
				throw new JsonException("Unknown request: "+map.get("command"));
			}
			return request;
		}
		throw new JsonException("Not a DAP message, type is "+type);
	}

	private BaseDapResponse response(Map<String, Object> map) throws JsonException {
		BaseDapResponse ret;
		if( Boolean.FALSE.equals(map.get("success")) ) {
			ret = new ErrorResponse();
		} else {
			Supplier<BaseDapResponse> maker = RESPONSES.get(map.get("command"));
			ret = maker == null ? new BaseDapResponse() : maker.get();
		}
		ret.fromJson(map);
		return ret;
	}

	private BaseEvent event(Map<String, Object> map) throws JsonException {
		Object name = map.get("event");
		Supplier<BaseEvent> maker = name instanceof String ? EVENTS.get(name) : null;
		BaseEvent ret = maker == null ? new BaseEvent(String.valueOf(name)) : maker.get();
		ret.fromJson(map);
		return ret;
	}

}
