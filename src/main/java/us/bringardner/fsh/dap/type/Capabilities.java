package us.bringardner.fsh.dap.type;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValue;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * Information about the capabilities of a debug adapter.
 */
public class Capabilities implements JsonValue {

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
		JsonValues.put(json, "supportsConfigurationDoneRequest", supportsConfigurationDoneRequest);
		JsonValues.put(json, "supportsFunctionBreakpoints", supportsFunctionBreakpoints);
		JsonValues.put(json, "supportsConditionalBreakpoints", supportsConditionalBreakpoints);
		JsonValues.put(json, "supportsHitConditionalBreakpoints", supportsHitConditionalBreakpoints);
		JsonValues.put(json, "supportsEvaluateForHovers", supportsEvaluateForHovers);
		JsonValues.put(json, "exceptionBreakpointFilters", exceptionBreakpointFilters);
		JsonValues.put(json, "supportsStepBack", supportsStepBack);
		JsonValues.put(json, "supportsSetVariable", supportsSetVariable);
		JsonValues.put(json, "supportsRestartFrame", supportsRestartFrame);
		JsonValues.put(json, "supportsGotoTargetsRequest", supportsGotoTargetsRequest);
		JsonValues.put(json, "supportsStepInTargetsRequest", supportsStepInTargetsRequest);
		JsonValues.put(json, "supportsCompletionsRequest", supportsCompletionsRequest);
		JsonValues.put(json, "completionTriggerCharacters", completionTriggerCharacters);
		JsonValues.put(json, "supportsModulesRequest", supportsModulesRequest);
		JsonValues.put(json, "additionalModuleColumns", additionalModuleColumns);
		JsonValues.put(json, "supportedChecksumAlgorithms", supportedChecksumAlgorithms);
		JsonValues.put(json, "supportsRestartRequest", supportsRestartRequest);
		JsonValues.put(json, "supportsExceptionOptions", supportsExceptionOptions);
		JsonValues.put(json, "supportsValueFormattingOptions", supportsValueFormattingOptions);
		JsonValues.put(json, "supportsExceptionInfoRequest", supportsExceptionInfoRequest);
		JsonValues.put(json, "supportTerminateDebuggee", supportTerminateDebuggee);
		JsonValues.put(json, "supportSuspendDebuggee", supportSuspendDebuggee);
		JsonValues.put(json, "supportsDelayedStackTraceLoading", supportsDelayedStackTraceLoading);
		JsonValues.put(json, "supportsLoadedSourcesRequest", supportsLoadedSourcesRequest);
		JsonValues.put(json, "supportsLogPoints", supportsLogPoints);
		JsonValues.put(json, "supportsTerminateThreadsRequest", supportsTerminateThreadsRequest);
		JsonValues.put(json, "supportsSetExpression", supportsSetExpression);
		JsonValues.put(json, "supportsTerminateRequest", supportsTerminateRequest);
		JsonValues.put(json, "supportsDataBreakpoints", supportsDataBreakpoints);
		JsonValues.put(json, "supportsReadMemoryRequest", supportsReadMemoryRequest);
		JsonValues.put(json, "supportsWriteMemoryRequest", supportsWriteMemoryRequest);
		JsonValues.put(json, "supportsDisassembleRequest", supportsDisassembleRequest);
		JsonValues.put(json, "supportsCancelRequest", supportsCancelRequest);
		JsonValues.put(json, "supportsBreakpointLocationsRequest", supportsBreakpointLocationsRequest);
		JsonValues.put(json, "supportsClipboardContext", supportsClipboardContext);
		JsonValues.put(json, "supportsSteppingGranularity", supportsSteppingGranularity);
		JsonValues.put(json, "supportsInstructionBreakpoints", supportsInstructionBreakpoints);
		JsonValues.put(json, "supportsExceptionFilterOptions", supportsExceptionFilterOptions);
		JsonValues.put(json, "supportsSingleThreadExecutionRequests", supportsSingleThreadExecutionRequests);
		JsonValues.put(json, "supportsDataBreakpointBytes", supportsDataBreakpointBytes);
		JsonValues.put(json, "breakpointModes", breakpointModes);
		JsonValues.put(json, "supportsANSIStyling", supportsANSIStyling);
		return json;
	}

	/** Reads a Capabilities from a parsed JSON value; null stays null. */
	public static Capabilities fromJson(Object value, String what) throws JsonException {
		if (value == null) {
			return null;
		}
		Map<String, Object> json = JsonValues.object(value, what);
		Capabilities ret = new Capabilities();
		ret.supportsConfigurationDoneRequest = JsonValues.bool(json.get("supportsConfigurationDoneRequest"), what + ".supportsConfigurationDoneRequest");
		ret.supportsFunctionBreakpoints = JsonValues.bool(json.get("supportsFunctionBreakpoints"), what + ".supportsFunctionBreakpoints");
		ret.supportsConditionalBreakpoints = JsonValues.bool(json.get("supportsConditionalBreakpoints"), what + ".supportsConditionalBreakpoints");
		ret.supportsHitConditionalBreakpoints = JsonValues.bool(json.get("supportsHitConditionalBreakpoints"), what + ".supportsHitConditionalBreakpoints");
		ret.supportsEvaluateForHovers = JsonValues.bool(json.get("supportsEvaluateForHovers"), what + ".supportsEvaluateForHovers");
		ret.exceptionBreakpointFilters = JsonValues.list(json.get("exceptionBreakpointFilters"), what + ".exceptionBreakpointFilters", ExceptionBreakpointsFilter::fromJson);
		ret.supportsStepBack = JsonValues.bool(json.get("supportsStepBack"), what + ".supportsStepBack");
		ret.supportsSetVariable = JsonValues.bool(json.get("supportsSetVariable"), what + ".supportsSetVariable");
		ret.supportsRestartFrame = JsonValues.bool(json.get("supportsRestartFrame"), what + ".supportsRestartFrame");
		ret.supportsGotoTargetsRequest = JsonValues.bool(json.get("supportsGotoTargetsRequest"), what + ".supportsGotoTargetsRequest");
		ret.supportsStepInTargetsRequest = JsonValues.bool(json.get("supportsStepInTargetsRequest"), what + ".supportsStepInTargetsRequest");
		ret.supportsCompletionsRequest = JsonValues.bool(json.get("supportsCompletionsRequest"), what + ".supportsCompletionsRequest");
		ret.completionTriggerCharacters = JsonValues.list(json.get("completionTriggerCharacters"), what + ".completionTriggerCharacters", JsonValues::string);
		ret.supportsModulesRequest = JsonValues.bool(json.get("supportsModulesRequest"), what + ".supportsModulesRequest");
		ret.additionalModuleColumns = JsonValues.list(json.get("additionalModuleColumns"), what + ".additionalModuleColumns", ColumnDescriptor::fromJson);
		ret.supportedChecksumAlgorithms = JsonValues.list(json.get("supportedChecksumAlgorithms"), what + ".supportedChecksumAlgorithms", JsonValues::string);
		ret.supportsRestartRequest = JsonValues.bool(json.get("supportsRestartRequest"), what + ".supportsRestartRequest");
		ret.supportsExceptionOptions = JsonValues.bool(json.get("supportsExceptionOptions"), what + ".supportsExceptionOptions");
		ret.supportsValueFormattingOptions = JsonValues.bool(json.get("supportsValueFormattingOptions"), what + ".supportsValueFormattingOptions");
		ret.supportsExceptionInfoRequest = JsonValues.bool(json.get("supportsExceptionInfoRequest"), what + ".supportsExceptionInfoRequest");
		ret.supportTerminateDebuggee = JsonValues.bool(json.get("supportTerminateDebuggee"), what + ".supportTerminateDebuggee");
		ret.supportSuspendDebuggee = JsonValues.bool(json.get("supportSuspendDebuggee"), what + ".supportSuspendDebuggee");
		ret.supportsDelayedStackTraceLoading = JsonValues.bool(json.get("supportsDelayedStackTraceLoading"), what + ".supportsDelayedStackTraceLoading");
		ret.supportsLoadedSourcesRequest = JsonValues.bool(json.get("supportsLoadedSourcesRequest"), what + ".supportsLoadedSourcesRequest");
		ret.supportsLogPoints = JsonValues.bool(json.get("supportsLogPoints"), what + ".supportsLogPoints");
		ret.supportsTerminateThreadsRequest = JsonValues.bool(json.get("supportsTerminateThreadsRequest"), what + ".supportsTerminateThreadsRequest");
		ret.supportsSetExpression = JsonValues.bool(json.get("supportsSetExpression"), what + ".supportsSetExpression");
		ret.supportsTerminateRequest = JsonValues.bool(json.get("supportsTerminateRequest"), what + ".supportsTerminateRequest");
		ret.supportsDataBreakpoints = JsonValues.bool(json.get("supportsDataBreakpoints"), what + ".supportsDataBreakpoints");
		ret.supportsReadMemoryRequest = JsonValues.bool(json.get("supportsReadMemoryRequest"), what + ".supportsReadMemoryRequest");
		ret.supportsWriteMemoryRequest = JsonValues.bool(json.get("supportsWriteMemoryRequest"), what + ".supportsWriteMemoryRequest");
		ret.supportsDisassembleRequest = JsonValues.bool(json.get("supportsDisassembleRequest"), what + ".supportsDisassembleRequest");
		ret.supportsCancelRequest = JsonValues.bool(json.get("supportsCancelRequest"), what + ".supportsCancelRequest");
		ret.supportsBreakpointLocationsRequest = JsonValues.bool(json.get("supportsBreakpointLocationsRequest"), what + ".supportsBreakpointLocationsRequest");
		ret.supportsClipboardContext = JsonValues.bool(json.get("supportsClipboardContext"), what + ".supportsClipboardContext");
		ret.supportsSteppingGranularity = JsonValues.bool(json.get("supportsSteppingGranularity"), what + ".supportsSteppingGranularity");
		ret.supportsInstructionBreakpoints = JsonValues.bool(json.get("supportsInstructionBreakpoints"), what + ".supportsInstructionBreakpoints");
		ret.supportsExceptionFilterOptions = JsonValues.bool(json.get("supportsExceptionFilterOptions"), what + ".supportsExceptionFilterOptions");
		ret.supportsSingleThreadExecutionRequests = JsonValues.bool(json.get("supportsSingleThreadExecutionRequests"), what + ".supportsSingleThreadExecutionRequests");
		ret.supportsDataBreakpointBytes = JsonValues.bool(json.get("supportsDataBreakpointBytes"), what + ".supportsDataBreakpointBytes");
		ret.breakpointModes = JsonValues.list(json.get("breakpointModes"), what + ".breakpointModes", BreakpointMode::fromJson);
		ret.supportsANSIStyling = JsonValues.bool(json.get("supportsANSIStyling"), what + ".supportsANSIStyling");
		return ret;
	}

}
