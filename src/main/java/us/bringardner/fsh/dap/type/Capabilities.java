package us.bringardner.fsh.dap.type;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import us.bringardner.parley.json.JsonException;
import us.bringardner.parley.json.JsonConvertible;
import us.bringardner.parley.json.PlainJson;

/**
 * Information about the capabilities of a debug adapter.
 */
public class Capabilities implements JsonConvertible {

	/**
	 * The debug adapter supports the `configurationDone` request.
	 */
	private Boolean supportsConfigurationDoneRequest;

	/**
	 * The debug adapter supports function breakpoints.
	 */
	private Boolean supportsFunctionBreakpoints;

	/**
	 * The debug adapter supports conditional breakpoints.
	 */
	private Boolean supportsConditionalBreakpoints;

	/**
	 * The debug adapter supports breakpoints that break execution after a specified number of hits.
	 */
	private Boolean supportsHitConditionalBreakpoints;

	/**
	 * The debug adapter supports a (side effect free) `evaluate` request for data hovers.
	 */
	private Boolean supportsEvaluateForHovers;

	/**
	 * Available exception filter options for the `setExceptionBreakpoints` request.
	 */
	private List<ExceptionBreakpointsFilter> exceptionBreakpointFilters;

	/**
	 * The debug adapter supports stepping back via the `stepBack` and `reverseContinue` requests.
	 */
	private Boolean supportsStepBack;

	/**
	 * The debug adapter supports setting a variable to a value.
	 */
	private Boolean supportsSetVariable;

	/**
	 * The debug adapter supports restarting a frame.
	 */
	private Boolean supportsRestartFrame;

	/**
	 * The debug adapter supports the `gotoTargets` request.
	 */
	private Boolean supportsGotoTargetsRequest;

	/**
	 * The debug adapter supports the `stepInTargets` request.
	 */
	private Boolean supportsStepInTargetsRequest;

	/**
	 * The debug adapter supports the `completions` request.
	 */
	private Boolean supportsCompletionsRequest;

	/**
	 * The set of characters that should automatically trigger a completion request in a REPL. If not specified, the client should assume the `.` character. The client may trigger additional completion requests on characters such as ones that make up common identifiers, or as otherwise requested by a user.
	 */
	private List<String> completionTriggerCharacters;

	/**
	 * The debug adapter supports the `modules` request.
	 */
	private Boolean supportsModulesRequest;

	/**
	 * The set of additional module information exposed by the debug adapter.
	 */
	private List<ColumnDescriptor> additionalModuleColumns;

	/**
	 * Checksum algorithms supported by the debug adapter.
	 */
	private List<String> supportedChecksumAlgorithms;

	/**
	 * The debug adapter supports the `restart` request. In this case a client should not implement `restart` by terminating and relaunching the adapter but by calling the `restart` request.
	 */
	private Boolean supportsRestartRequest;

	/**
	 * The debug adapter supports `exceptionOptions` on the `setExceptionBreakpoints` request.
	 */
	private Boolean supportsExceptionOptions;

	/**
	 * The debug adapter supports a `format` attribute on the `stackTrace`, `variables`, and `evaluate` requests.
	 */
	private Boolean supportsValueFormattingOptions;

	/**
	 * The debug adapter supports the `exceptionInfo` request.
	 */
	private Boolean supportsExceptionInfoRequest;

	/**
	 * The debug adapter supports the `terminateDebuggee` attribute on the `disconnect` request.
	 */
	private Boolean supportTerminateDebuggee;

	/**
	 * The debug adapter supports the `suspendDebuggee` attribute on the `disconnect` request.
	 */
	private Boolean supportSuspendDebuggee;

	/**
	 * The debug adapter supports the delayed loading of parts of the stack, which requires that both the `startFrame` and `levels` arguments and the `totalFrames` result of the `stackTrace` request are supported.
	 */
	private Boolean supportsDelayedStackTraceLoading;

	/**
	 * The debug adapter supports the `loadedSources` request.
	 */
	private Boolean supportsLoadedSourcesRequest;

	/**
	 * The debug adapter supports log points by interpreting the `logMessage` attribute of the `SourceBreakpoint`.
	 */
	private Boolean supportsLogPoints;

	/**
	 * The debug adapter supports the `terminateThreads` request.
	 */
	private Boolean supportsTerminateThreadsRequest;

	/**
	 * The debug adapter supports the `setExpression` request.
	 */
	private Boolean supportsSetExpression;

	/**
	 * The debug adapter supports the `terminate` request.
	 */
	private Boolean supportsTerminateRequest;

	/**
	 * The debug adapter supports data breakpoints.
	 */
	private Boolean supportsDataBreakpoints;

	/**
	 * The debug adapter supports the `readMemory` request.
	 */
	private Boolean supportsReadMemoryRequest;

	/**
	 * The debug adapter supports the `writeMemory` request.
	 */
	private Boolean supportsWriteMemoryRequest;

	/**
	 * The debug adapter supports the `disassemble` request.
	 */
	private Boolean supportsDisassembleRequest;

	/**
	 * The debug adapter supports the `cancel` request.
	 */
	private Boolean supportsCancelRequest;

	/**
	 * The debug adapter supports the `breakpointLocations` request.
	 */
	private Boolean supportsBreakpointLocationsRequest;

	/**
	 * The debug adapter supports the `clipboard` context value in the `evaluate` request.
	 */
	private Boolean supportsClipboardContext;

	/**
	 * The debug adapter supports stepping granularities (argument `granularity`) for the stepping requests.
	 */
	private Boolean supportsSteppingGranularity;

	/**
	 * The debug adapter supports adding breakpoints based on instruction references.
	 */
	private Boolean supportsInstructionBreakpoints;

	/**
	 * The debug adapter supports `filterOptions` as an argument on the `setExceptionBreakpoints` request.
	 */
	private Boolean supportsExceptionFilterOptions;

	/**
	 * The debug adapter supports the `singleThread` property on the execution requests (`continue`, `next`, `stepIn`, `stepOut`, `reverseContinue`, `stepBack`).
	 */
	private Boolean supportsSingleThreadExecutionRequests;

	/**
	 * The debug adapter supports the `asAddress` and `bytes` fields in the `dataBreakpointInfo` request.
	 */
	private Boolean supportsDataBreakpointBytes;

	/**
	 * Modes of breakpoints supported by the debug adapter, such as 'hardware' or 'software'. If present, the client may allow the user to select a mode and include it in its `setBreakpoints` request.
	 * 
	 * Clients may present the first applicable mode in this array as the 'default' mode in gestures that set breakpoints.
	 */
	private List<BreakpointMode> breakpointModes;

	/**
	 * The debug adapter supports ANSI escape sequences in styling of `OutputEvent.output` and `Variable.value` fields.
	 */
	private Boolean supportsANSIStyling;

	public Boolean getSupportsConfigurationDoneRequest() {
		return supportsConfigurationDoneRequest;
	}

	public void setSupportsConfigurationDoneRequest(Boolean supportsConfigurationDoneRequest) {
		this.supportsConfigurationDoneRequest = supportsConfigurationDoneRequest;
	}

	public Boolean getSupportsFunctionBreakpoints() {
		return supportsFunctionBreakpoints;
	}

	public void setSupportsFunctionBreakpoints(Boolean supportsFunctionBreakpoints) {
		this.supportsFunctionBreakpoints = supportsFunctionBreakpoints;
	}

	public Boolean getSupportsConditionalBreakpoints() {
		return supportsConditionalBreakpoints;
	}

	public void setSupportsConditionalBreakpoints(Boolean supportsConditionalBreakpoints) {
		this.supportsConditionalBreakpoints = supportsConditionalBreakpoints;
	}

	public Boolean getSupportsHitConditionalBreakpoints() {
		return supportsHitConditionalBreakpoints;
	}

	public void setSupportsHitConditionalBreakpoints(Boolean supportsHitConditionalBreakpoints) {
		this.supportsHitConditionalBreakpoints = supportsHitConditionalBreakpoints;
	}

	public Boolean getSupportsEvaluateForHovers() {
		return supportsEvaluateForHovers;
	}

	public void setSupportsEvaluateForHovers(Boolean supportsEvaluateForHovers) {
		this.supportsEvaluateForHovers = supportsEvaluateForHovers;
	}

	public List<ExceptionBreakpointsFilter> getExceptionBreakpointFilters() {
		return exceptionBreakpointFilters;
	}

	public void setExceptionBreakpointFilters(List<ExceptionBreakpointsFilter> exceptionBreakpointFilters) {
		this.exceptionBreakpointFilters = exceptionBreakpointFilters;
	}

	public Boolean getSupportsStepBack() {
		return supportsStepBack;
	}

	public void setSupportsStepBack(Boolean supportsStepBack) {
		this.supportsStepBack = supportsStepBack;
	}

	public Boolean getSupportsSetVariable() {
		return supportsSetVariable;
	}

	public void setSupportsSetVariable(Boolean supportsSetVariable) {
		this.supportsSetVariable = supportsSetVariable;
	}

	public Boolean getSupportsRestartFrame() {
		return supportsRestartFrame;
	}

	public void setSupportsRestartFrame(Boolean supportsRestartFrame) {
		this.supportsRestartFrame = supportsRestartFrame;
	}

	public Boolean getSupportsGotoTargetsRequest() {
		return supportsGotoTargetsRequest;
	}

	public void setSupportsGotoTargetsRequest(Boolean supportsGotoTargetsRequest) {
		this.supportsGotoTargetsRequest = supportsGotoTargetsRequest;
	}

	public Boolean getSupportsStepInTargetsRequest() {
		return supportsStepInTargetsRequest;
	}

	public void setSupportsStepInTargetsRequest(Boolean supportsStepInTargetsRequest) {
		this.supportsStepInTargetsRequest = supportsStepInTargetsRequest;
	}

	public Boolean getSupportsCompletionsRequest() {
		return supportsCompletionsRequest;
	}

	public void setSupportsCompletionsRequest(Boolean supportsCompletionsRequest) {
		this.supportsCompletionsRequest = supportsCompletionsRequest;
	}

	public List<String> getCompletionTriggerCharacters() {
		return completionTriggerCharacters;
	}

	public void setCompletionTriggerCharacters(List<String> completionTriggerCharacters) {
		this.completionTriggerCharacters = completionTriggerCharacters;
	}

	public Boolean getSupportsModulesRequest() {
		return supportsModulesRequest;
	}

	public void setSupportsModulesRequest(Boolean supportsModulesRequest) {
		this.supportsModulesRequest = supportsModulesRequest;
	}

	public List<ColumnDescriptor> getAdditionalModuleColumns() {
		return additionalModuleColumns;
	}

	public void setAdditionalModuleColumns(List<ColumnDescriptor> additionalModuleColumns) {
		this.additionalModuleColumns = additionalModuleColumns;
	}

	public List<String> getSupportedChecksumAlgorithms() {
		return supportedChecksumAlgorithms;
	}

	public void setSupportedChecksumAlgorithms(List<String> supportedChecksumAlgorithms) {
		this.supportedChecksumAlgorithms = supportedChecksumAlgorithms;
	}

	public Boolean getSupportsRestartRequest() {
		return supportsRestartRequest;
	}

	public void setSupportsRestartRequest(Boolean supportsRestartRequest) {
		this.supportsRestartRequest = supportsRestartRequest;
	}

	public Boolean getSupportsExceptionOptions() {
		return supportsExceptionOptions;
	}

	public void setSupportsExceptionOptions(Boolean supportsExceptionOptions) {
		this.supportsExceptionOptions = supportsExceptionOptions;
	}

	public Boolean getSupportsValueFormattingOptions() {
		return supportsValueFormattingOptions;
	}

	public void setSupportsValueFormattingOptions(Boolean supportsValueFormattingOptions) {
		this.supportsValueFormattingOptions = supportsValueFormattingOptions;
	}

	public Boolean getSupportsExceptionInfoRequest() {
		return supportsExceptionInfoRequest;
	}

	public void setSupportsExceptionInfoRequest(Boolean supportsExceptionInfoRequest) {
		this.supportsExceptionInfoRequest = supportsExceptionInfoRequest;
	}

	public Boolean getSupportTerminateDebuggee() {
		return supportTerminateDebuggee;
	}

	public void setSupportTerminateDebuggee(Boolean supportTerminateDebuggee) {
		this.supportTerminateDebuggee = supportTerminateDebuggee;
	}

	public Boolean getSupportSuspendDebuggee() {
		return supportSuspendDebuggee;
	}

	public void setSupportSuspendDebuggee(Boolean supportSuspendDebuggee) {
		this.supportSuspendDebuggee = supportSuspendDebuggee;
	}

	public Boolean getSupportsDelayedStackTraceLoading() {
		return supportsDelayedStackTraceLoading;
	}

	public void setSupportsDelayedStackTraceLoading(Boolean supportsDelayedStackTraceLoading) {
		this.supportsDelayedStackTraceLoading = supportsDelayedStackTraceLoading;
	}

	public Boolean getSupportsLoadedSourcesRequest() {
		return supportsLoadedSourcesRequest;
	}

	public void setSupportsLoadedSourcesRequest(Boolean supportsLoadedSourcesRequest) {
		this.supportsLoadedSourcesRequest = supportsLoadedSourcesRequest;
	}

	public Boolean getSupportsLogPoints() {
		return supportsLogPoints;
	}

	public void setSupportsLogPoints(Boolean supportsLogPoints) {
		this.supportsLogPoints = supportsLogPoints;
	}

	public Boolean getSupportsTerminateThreadsRequest() {
		return supportsTerminateThreadsRequest;
	}

	public void setSupportsTerminateThreadsRequest(Boolean supportsTerminateThreadsRequest) {
		this.supportsTerminateThreadsRequest = supportsTerminateThreadsRequest;
	}

	public Boolean getSupportsSetExpression() {
		return supportsSetExpression;
	}

	public void setSupportsSetExpression(Boolean supportsSetExpression) {
		this.supportsSetExpression = supportsSetExpression;
	}

	public Boolean getSupportsTerminateRequest() {
		return supportsTerminateRequest;
	}

	public void setSupportsTerminateRequest(Boolean supportsTerminateRequest) {
		this.supportsTerminateRequest = supportsTerminateRequest;
	}

	public Boolean getSupportsDataBreakpoints() {
		return supportsDataBreakpoints;
	}

	public void setSupportsDataBreakpoints(Boolean supportsDataBreakpoints) {
		this.supportsDataBreakpoints = supportsDataBreakpoints;
	}

	public Boolean getSupportsReadMemoryRequest() {
		return supportsReadMemoryRequest;
	}

	public void setSupportsReadMemoryRequest(Boolean supportsReadMemoryRequest) {
		this.supportsReadMemoryRequest = supportsReadMemoryRequest;
	}

	public Boolean getSupportsWriteMemoryRequest() {
		return supportsWriteMemoryRequest;
	}

	public void setSupportsWriteMemoryRequest(Boolean supportsWriteMemoryRequest) {
		this.supportsWriteMemoryRequest = supportsWriteMemoryRequest;
	}

	public Boolean getSupportsDisassembleRequest() {
		return supportsDisassembleRequest;
	}

	public void setSupportsDisassembleRequest(Boolean supportsDisassembleRequest) {
		this.supportsDisassembleRequest = supportsDisassembleRequest;
	}

	public Boolean getSupportsCancelRequest() {
		return supportsCancelRequest;
	}

	public void setSupportsCancelRequest(Boolean supportsCancelRequest) {
		this.supportsCancelRequest = supportsCancelRequest;
	}

	public Boolean getSupportsBreakpointLocationsRequest() {
		return supportsBreakpointLocationsRequest;
	}

	public void setSupportsBreakpointLocationsRequest(Boolean supportsBreakpointLocationsRequest) {
		this.supportsBreakpointLocationsRequest = supportsBreakpointLocationsRequest;
	}

	public Boolean getSupportsClipboardContext() {
		return supportsClipboardContext;
	}

	public void setSupportsClipboardContext(Boolean supportsClipboardContext) {
		this.supportsClipboardContext = supportsClipboardContext;
	}

	public Boolean getSupportsSteppingGranularity() {
		return supportsSteppingGranularity;
	}

	public void setSupportsSteppingGranularity(Boolean supportsSteppingGranularity) {
		this.supportsSteppingGranularity = supportsSteppingGranularity;
	}

	public Boolean getSupportsInstructionBreakpoints() {
		return supportsInstructionBreakpoints;
	}

	public void setSupportsInstructionBreakpoints(Boolean supportsInstructionBreakpoints) {
		this.supportsInstructionBreakpoints = supportsInstructionBreakpoints;
	}

	public Boolean getSupportsExceptionFilterOptions() {
		return supportsExceptionFilterOptions;
	}

	public void setSupportsExceptionFilterOptions(Boolean supportsExceptionFilterOptions) {
		this.supportsExceptionFilterOptions = supportsExceptionFilterOptions;
	}

	public Boolean getSupportsSingleThreadExecutionRequests() {
		return supportsSingleThreadExecutionRequests;
	}

	public void setSupportsSingleThreadExecutionRequests(Boolean supportsSingleThreadExecutionRequests) {
		this.supportsSingleThreadExecutionRequests = supportsSingleThreadExecutionRequests;
	}

	public Boolean getSupportsDataBreakpointBytes() {
		return supportsDataBreakpointBytes;
	}

	public void setSupportsDataBreakpointBytes(Boolean supportsDataBreakpointBytes) {
		this.supportsDataBreakpointBytes = supportsDataBreakpointBytes;
	}

	public List<BreakpointMode> getBreakpointModes() {
		return breakpointModes;
	}

	public void setBreakpointModes(List<BreakpointMode> breakpointModes) {
		this.breakpointModes = breakpointModes;
	}

	public Boolean getSupportsANSIStyling() {
		return supportsANSIStyling;
	}

	public void setSupportsANSIStyling(Boolean supportsANSIStyling) {
		this.supportsANSIStyling = supportsANSIStyling;
	}

	@Override
	public Object toJson() {
		Map<String, Object> json = new LinkedHashMap<>();
		PlainJson.put(json, "supportsConfigurationDoneRequest", supportsConfigurationDoneRequest);
		PlainJson.put(json, "supportsFunctionBreakpoints", supportsFunctionBreakpoints);
		PlainJson.put(json, "supportsConditionalBreakpoints", supportsConditionalBreakpoints);
		PlainJson.put(json, "supportsHitConditionalBreakpoints", supportsHitConditionalBreakpoints);
		PlainJson.put(json, "supportsEvaluateForHovers", supportsEvaluateForHovers);
		PlainJson.put(json, "exceptionBreakpointFilters", exceptionBreakpointFilters);
		PlainJson.put(json, "supportsStepBack", supportsStepBack);
		PlainJson.put(json, "supportsSetVariable", supportsSetVariable);
		PlainJson.put(json, "supportsRestartFrame", supportsRestartFrame);
		PlainJson.put(json, "supportsGotoTargetsRequest", supportsGotoTargetsRequest);
		PlainJson.put(json, "supportsStepInTargetsRequest", supportsStepInTargetsRequest);
		PlainJson.put(json, "supportsCompletionsRequest", supportsCompletionsRequest);
		PlainJson.put(json, "completionTriggerCharacters", completionTriggerCharacters);
		PlainJson.put(json, "supportsModulesRequest", supportsModulesRequest);
		PlainJson.put(json, "additionalModuleColumns", additionalModuleColumns);
		PlainJson.put(json, "supportedChecksumAlgorithms", supportedChecksumAlgorithms);
		PlainJson.put(json, "supportsRestartRequest", supportsRestartRequest);
		PlainJson.put(json, "supportsExceptionOptions", supportsExceptionOptions);
		PlainJson.put(json, "supportsValueFormattingOptions", supportsValueFormattingOptions);
		PlainJson.put(json, "supportsExceptionInfoRequest", supportsExceptionInfoRequest);
		PlainJson.put(json, "supportTerminateDebuggee", supportTerminateDebuggee);
		PlainJson.put(json, "supportSuspendDebuggee", supportSuspendDebuggee);
		PlainJson.put(json, "supportsDelayedStackTraceLoading", supportsDelayedStackTraceLoading);
		PlainJson.put(json, "supportsLoadedSourcesRequest", supportsLoadedSourcesRequest);
		PlainJson.put(json, "supportsLogPoints", supportsLogPoints);
		PlainJson.put(json, "supportsTerminateThreadsRequest", supportsTerminateThreadsRequest);
		PlainJson.put(json, "supportsSetExpression", supportsSetExpression);
		PlainJson.put(json, "supportsTerminateRequest", supportsTerminateRequest);
		PlainJson.put(json, "supportsDataBreakpoints", supportsDataBreakpoints);
		PlainJson.put(json, "supportsReadMemoryRequest", supportsReadMemoryRequest);
		PlainJson.put(json, "supportsWriteMemoryRequest", supportsWriteMemoryRequest);
		PlainJson.put(json, "supportsDisassembleRequest", supportsDisassembleRequest);
		PlainJson.put(json, "supportsCancelRequest", supportsCancelRequest);
		PlainJson.put(json, "supportsBreakpointLocationsRequest", supportsBreakpointLocationsRequest);
		PlainJson.put(json, "supportsClipboardContext", supportsClipboardContext);
		PlainJson.put(json, "supportsSteppingGranularity", supportsSteppingGranularity);
		PlainJson.put(json, "supportsInstructionBreakpoints", supportsInstructionBreakpoints);
		PlainJson.put(json, "supportsExceptionFilterOptions", supportsExceptionFilterOptions);
		PlainJson.put(json, "supportsSingleThreadExecutionRequests", supportsSingleThreadExecutionRequests);
		PlainJson.put(json, "supportsDataBreakpointBytes", supportsDataBreakpointBytes);
		PlainJson.put(json, "breakpointModes", breakpointModes);
		PlainJson.put(json, "supportsANSIStyling", supportsANSIStyling);
		return json;
	}

	/** Reads a Capabilities from a parsed JSON value; null stays null. */
	public static Capabilities fromJson(Object value, String what) throws JsonException {
		if (value == null) {
			return null;
		}
		Map<String, Object> json = PlainJson.object(value, what);
		Capabilities ret = new Capabilities();
		ret.supportsConfigurationDoneRequest = PlainJson.bool(json.get("supportsConfigurationDoneRequest"), what + ".supportsConfigurationDoneRequest");
		ret.supportsFunctionBreakpoints = PlainJson.bool(json.get("supportsFunctionBreakpoints"), what + ".supportsFunctionBreakpoints");
		ret.supportsConditionalBreakpoints = PlainJson.bool(json.get("supportsConditionalBreakpoints"), what + ".supportsConditionalBreakpoints");
		ret.supportsHitConditionalBreakpoints = PlainJson.bool(json.get("supportsHitConditionalBreakpoints"), what + ".supportsHitConditionalBreakpoints");
		ret.supportsEvaluateForHovers = PlainJson.bool(json.get("supportsEvaluateForHovers"), what + ".supportsEvaluateForHovers");
		ret.exceptionBreakpointFilters = PlainJson.list(json.get("exceptionBreakpointFilters"), what + ".exceptionBreakpointFilters", ExceptionBreakpointsFilter::fromJson);
		ret.supportsStepBack = PlainJson.bool(json.get("supportsStepBack"), what + ".supportsStepBack");
		ret.supportsSetVariable = PlainJson.bool(json.get("supportsSetVariable"), what + ".supportsSetVariable");
		ret.supportsRestartFrame = PlainJson.bool(json.get("supportsRestartFrame"), what + ".supportsRestartFrame");
		ret.supportsGotoTargetsRequest = PlainJson.bool(json.get("supportsGotoTargetsRequest"), what + ".supportsGotoTargetsRequest");
		ret.supportsStepInTargetsRequest = PlainJson.bool(json.get("supportsStepInTargetsRequest"), what + ".supportsStepInTargetsRequest");
		ret.supportsCompletionsRequest = PlainJson.bool(json.get("supportsCompletionsRequest"), what + ".supportsCompletionsRequest");
		ret.completionTriggerCharacters = PlainJson.list(json.get("completionTriggerCharacters"), what + ".completionTriggerCharacters", PlainJson::string);
		ret.supportsModulesRequest = PlainJson.bool(json.get("supportsModulesRequest"), what + ".supportsModulesRequest");
		ret.additionalModuleColumns = PlainJson.list(json.get("additionalModuleColumns"), what + ".additionalModuleColumns", ColumnDescriptor::fromJson);
		ret.supportedChecksumAlgorithms = PlainJson.list(json.get("supportedChecksumAlgorithms"), what + ".supportedChecksumAlgorithms", PlainJson::string);
		ret.supportsRestartRequest = PlainJson.bool(json.get("supportsRestartRequest"), what + ".supportsRestartRequest");
		ret.supportsExceptionOptions = PlainJson.bool(json.get("supportsExceptionOptions"), what + ".supportsExceptionOptions");
		ret.supportsValueFormattingOptions = PlainJson.bool(json.get("supportsValueFormattingOptions"), what + ".supportsValueFormattingOptions");
		ret.supportsExceptionInfoRequest = PlainJson.bool(json.get("supportsExceptionInfoRequest"), what + ".supportsExceptionInfoRequest");
		ret.supportTerminateDebuggee = PlainJson.bool(json.get("supportTerminateDebuggee"), what + ".supportTerminateDebuggee");
		ret.supportSuspendDebuggee = PlainJson.bool(json.get("supportSuspendDebuggee"), what + ".supportSuspendDebuggee");
		ret.supportsDelayedStackTraceLoading = PlainJson.bool(json.get("supportsDelayedStackTraceLoading"), what + ".supportsDelayedStackTraceLoading");
		ret.supportsLoadedSourcesRequest = PlainJson.bool(json.get("supportsLoadedSourcesRequest"), what + ".supportsLoadedSourcesRequest");
		ret.supportsLogPoints = PlainJson.bool(json.get("supportsLogPoints"), what + ".supportsLogPoints");
		ret.supportsTerminateThreadsRequest = PlainJson.bool(json.get("supportsTerminateThreadsRequest"), what + ".supportsTerminateThreadsRequest");
		ret.supportsSetExpression = PlainJson.bool(json.get("supportsSetExpression"), what + ".supportsSetExpression");
		ret.supportsTerminateRequest = PlainJson.bool(json.get("supportsTerminateRequest"), what + ".supportsTerminateRequest");
		ret.supportsDataBreakpoints = PlainJson.bool(json.get("supportsDataBreakpoints"), what + ".supportsDataBreakpoints");
		ret.supportsReadMemoryRequest = PlainJson.bool(json.get("supportsReadMemoryRequest"), what + ".supportsReadMemoryRequest");
		ret.supportsWriteMemoryRequest = PlainJson.bool(json.get("supportsWriteMemoryRequest"), what + ".supportsWriteMemoryRequest");
		ret.supportsDisassembleRequest = PlainJson.bool(json.get("supportsDisassembleRequest"), what + ".supportsDisassembleRequest");
		ret.supportsCancelRequest = PlainJson.bool(json.get("supportsCancelRequest"), what + ".supportsCancelRequest");
		ret.supportsBreakpointLocationsRequest = PlainJson.bool(json.get("supportsBreakpointLocationsRequest"), what + ".supportsBreakpointLocationsRequest");
		ret.supportsClipboardContext = PlainJson.bool(json.get("supportsClipboardContext"), what + ".supportsClipboardContext");
		ret.supportsSteppingGranularity = PlainJson.bool(json.get("supportsSteppingGranularity"), what + ".supportsSteppingGranularity");
		ret.supportsInstructionBreakpoints = PlainJson.bool(json.get("supportsInstructionBreakpoints"), what + ".supportsInstructionBreakpoints");
		ret.supportsExceptionFilterOptions = PlainJson.bool(json.get("supportsExceptionFilterOptions"), what + ".supportsExceptionFilterOptions");
		ret.supportsSingleThreadExecutionRequests = PlainJson.bool(json.get("supportsSingleThreadExecutionRequests"), what + ".supportsSingleThreadExecutionRequests");
		ret.supportsDataBreakpointBytes = PlainJson.bool(json.get("supportsDataBreakpointBytes"), what + ".supportsDataBreakpointBytes");
		ret.breakpointModes = PlainJson.list(json.get("breakpointModes"), what + ".breakpointModes", BreakpointMode::fromJson);
		ret.supportsANSIStyling = PlainJson.bool(json.get("supportsANSIStyling"), what + ".supportsANSIStyling");
		return ret;
	}

}
