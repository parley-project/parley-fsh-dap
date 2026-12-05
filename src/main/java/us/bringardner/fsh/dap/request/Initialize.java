package us.bringardner.fsh.dap.request;

import java.io.IOException;

import us.bringardner.fsh.dap.base.AbstractDapRequest;
import us.bringardner.fsh.dap.event.InitializedEvent;
import us.bringardner.fsh.dap.server.DapProcessor;
import us.bringardner.fsh.dap.response.InitializeResponse;
import us.bringardner.fsh.dap.type.Capabilities;
import us.bringardner.parley.net.server.ICommandProcessor;
import us.bringardner.parley.net.server.IRequestContext;
import java.util.Map;
import us.bringardner.parley.json.JsonException;
import us.bringardner.parley.json.PlainJson;

/**
 * The `initialize` request is sent as the first request from the client to the debug adapter in order to configure it with client capabilities and to retrieve capabilities from the debug adapter.
 */
public class Initialize extends AbstractDapRequest {
	/**
	 *{"seq":1,"type":"request","command":"initialize",
	 *	"arguments":{
	 *		"clientID":"fshstudio","clientName":"Fsh Studio","adapterID":"fsh",
	 *		"linesStartAt1":true,"columnsStartAt1":true,"pathFormat":"path"}}
	 */

	private static final long serialVersionUID = 1L;
	public static final String NAME = "initialize";

	/**
	 * The ID of the client using this adapter.
	 */
	private String clientID;

	/**
	 * The human-readable name of the client using this adapter.
	 */
	private String clientName;

	/**
	 * The ID of the debug adapter.
	 */
	private String adapterID;

	/**
	 * The ISO-639 locale of the client using this adapter, e.g. en-US or de-CH.
	 */
	private String locale;

	/**
	 * If true all line numbers are 1-based (default).
	 */
	private Boolean linesStartAt1;

	/**
	 * If true all column numbers are 1-based (default).
	 */
	private Boolean columnsStartAt1;

	/**
	 * Determines in what format paths are specified. The default is `path`, which is the native format.
	 */
	private String pathFormat;

	/**
	 * Client supports the `type` attribute for variables.
	 */
	private Boolean supportsVariableType;

	/**
	 * Client supports the paging of variables.
	 */
	private Boolean supportsVariablePaging;

	/**
	 * Client supports the `runInTerminal` request.
	 */
	private Boolean supportsRunInTerminalRequest;

	/**
	 * Client supports memory references.
	 */
	private Boolean supportsMemoryReferences;

	/**
	 * Client supports progress reporting.
	 */
	private Boolean supportsProgressReporting;

	/**
	 * Client supports the `invalidated` event.
	 */
	private Boolean supportsInvalidatedEvent;

	/**
	 * Client supports the `memory` event.
	 */
	private Boolean supportsMemoryEvent;

	/**
	 * Client supports the `argsCanBeInterpretedByShell` attribute on the `runInTerminal` request.
	 */
	private Boolean supportsArgsCanBeInterpretedByShell;

	/**
	 * Client supports the `startDebugging` request.
	 */
	private Boolean supportsStartDebuggingRequest;

	/**
	 * The client will interpret ANSI escape sequences in the display of `OutputEvent.output` and `Variable.value` fields when `Capabilities.supportsANSIStyling` is also enabled.
	 */
	private Boolean supportsANSIStyling;

	public Initialize() {
		super(NAME);
	}




	/**
	 * Records the client's settings, answers with the adapter's capabilities and then sends the
	 * `initialized` event. A capability is true only while its request is implemented: so far
	 * `configurationDone` and `terminate`. A client only uses a feature the adapter says it has.
	 */
	@Override
	public void execute(ICommandProcessor processor, IRequestContext context) throws IOException {
		DapProcessor dap = dapProcessor(processor);
		dap.setSessionValue(NAME, this);

		InitializeResponse response = new InitializeResponse();
		response.setRequest(this);
		response.setSuccess(true);
		Capabilities capabilities = new Capabilities();
		capabilities.setSupportsConfigurationDoneRequest(true);
		capabilities.setSupportsTerminateRequest(true);
		capabilities.setSupportsConditionalBreakpoints(true);
		capabilities.setSupportsHitConditionalBreakpoints(true);
		capabilities.setSupportsEvaluateForHovers(true);
		capabilities.setSupportsSetVariable(true);
		capabilities.setSupportsLoadedSourcesRequest(true);
		capabilities.setSupportsDataBreakpoints(true);
		capabilities.setSupportsSetExpression(true);
		capabilities.setSupportsCompletionsRequest(true);
		capabilities.setSupportsRestartRequest(true);
		capabilities.setSupportsLogPoints(true);
		response.setCapabilities(capabilities);
		dap.send(response);

		// the client may send its configuration requests after this
		dap.send(new InitializedEvent());
	}

	public String getClientID() {
		return clientID;
	}

	public void setClientID(String clientID) {
		this.clientID = clientID;
	}

	public String getClientName() {
		return clientName;
	}

	public void setClientName(String clientName) {
		this.clientName = clientName;
	}

	public String getAdapterID() {
		return adapterID;
	}

	public void setAdapterID(String adapterID) {
		this.adapterID = adapterID;
	}

	public String getLocale() {
		return locale;
	}

	public void setLocale(String locale) {
		this.locale = locale;
	}

	public Boolean getLinesStartAt1() {
		return linesStartAt1;
	}

	public void setLinesStartAt1(Boolean linesStartAt1) {
		this.linesStartAt1 = linesStartAt1;
	}

	public Boolean getColumnsStartAt1() {
		return columnsStartAt1;
	}

	public void setColumnsStartAt1(Boolean columnsStartAt1) {
		this.columnsStartAt1 = columnsStartAt1;
	}

	public String getPathFormat() {
		return pathFormat;
	}

	public void setPathFormat(String pathFormat) {
		this.pathFormat = pathFormat;
	}

	public Boolean getSupportsVariableType() {
		return supportsVariableType;
	}

	public void setSupportsVariableType(Boolean supportsVariableType) {
		this.supportsVariableType = supportsVariableType;
	}

	public Boolean getSupportsVariablePaging() {
		return supportsVariablePaging;
	}

	public void setSupportsVariablePaging(Boolean supportsVariablePaging) {
		this.supportsVariablePaging = supportsVariablePaging;
	}

	public Boolean getSupportsRunInTerminalRequest() {
		return supportsRunInTerminalRequest;
	}

	public void setSupportsRunInTerminalRequest(Boolean supportsRunInTerminalRequest) {
		this.supportsRunInTerminalRequest = supportsRunInTerminalRequest;
	}

	public Boolean getSupportsMemoryReferences() {
		return supportsMemoryReferences;
	}

	public void setSupportsMemoryReferences(Boolean supportsMemoryReferences) {
		this.supportsMemoryReferences = supportsMemoryReferences;
	}

	public Boolean getSupportsProgressReporting() {
		return supportsProgressReporting;
	}

	public void setSupportsProgressReporting(Boolean supportsProgressReporting) {
		this.supportsProgressReporting = supportsProgressReporting;
	}

	public Boolean getSupportsInvalidatedEvent() {
		return supportsInvalidatedEvent;
	}

	public void setSupportsInvalidatedEvent(Boolean supportsInvalidatedEvent) {
		this.supportsInvalidatedEvent = supportsInvalidatedEvent;
	}

	public Boolean getSupportsMemoryEvent() {
		return supportsMemoryEvent;
	}

	public void setSupportsMemoryEvent(Boolean supportsMemoryEvent) {
		this.supportsMemoryEvent = supportsMemoryEvent;
	}

	public Boolean getSupportsArgsCanBeInterpretedByShell() {
		return supportsArgsCanBeInterpretedByShell;
	}

	public void setSupportsArgsCanBeInterpretedByShell(Boolean supportsArgsCanBeInterpretedByShell) {
		this.supportsArgsCanBeInterpretedByShell = supportsArgsCanBeInterpretedByShell;
	}

	public Boolean getSupportsStartDebuggingRequest() {
		return supportsStartDebuggingRequest;
	}

	public void setSupportsStartDebuggingRequest(Boolean supportsStartDebuggingRequest) {
		this.supportsStartDebuggingRequest = supportsStartDebuggingRequest;
	}

	public Boolean getSupportsANSIStyling() {
		return supportsANSIStyling;
	}

	public void setSupportsANSIStyling(Boolean supportsANSIStyling) {
		this.supportsANSIStyling = supportsANSIStyling;
	}

	@Override
	protected void writeBody(Map<String, Object> body) {
		PlainJson.put(body, "clientID", clientID);
		PlainJson.put(body, "clientName", clientName);
		PlainJson.put(body, "adapterID", adapterID);
		PlainJson.put(body, "locale", locale);
		PlainJson.put(body, "linesStartAt1", linesStartAt1);
		PlainJson.put(body, "columnsStartAt1", columnsStartAt1);
		PlainJson.put(body, "pathFormat", pathFormat);
		PlainJson.put(body, "supportsVariableType", supportsVariableType);
		PlainJson.put(body, "supportsVariablePaging", supportsVariablePaging);
		PlainJson.put(body, "supportsRunInTerminalRequest", supportsRunInTerminalRequest);
		PlainJson.put(body, "supportsMemoryReferences", supportsMemoryReferences);
		PlainJson.put(body, "supportsProgressReporting", supportsProgressReporting);
		PlainJson.put(body, "supportsInvalidatedEvent", supportsInvalidatedEvent);
		PlainJson.put(body, "supportsMemoryEvent", supportsMemoryEvent);
		PlainJson.put(body, "supportsArgsCanBeInterpretedByShell", supportsArgsCanBeInterpretedByShell);
		PlainJson.put(body, "supportsStartDebuggingRequest", supportsStartDebuggingRequest);
		PlainJson.put(body, "supportsANSIStyling", supportsANSIStyling);
	}

	@Override
	protected void readBody(Map<String, Object> body) throws JsonException {
		clientID = PlainJson.string(body.get("clientID"), "arguments.clientID");
		clientName = PlainJson.string(body.get("clientName"), "arguments.clientName");
		adapterID = PlainJson.string(body.get("adapterID"), "arguments.adapterID");
		locale = PlainJson.string(body.get("locale"), "arguments.locale");
		linesStartAt1 = PlainJson.bool(body.get("linesStartAt1"), "arguments.linesStartAt1");
		columnsStartAt1 = PlainJson.bool(body.get("columnsStartAt1"), "arguments.columnsStartAt1");
		pathFormat = PlainJson.string(body.get("pathFormat"), "arguments.pathFormat");
		supportsVariableType = PlainJson.bool(body.get("supportsVariableType"), "arguments.supportsVariableType");
		supportsVariablePaging = PlainJson.bool(body.get("supportsVariablePaging"), "arguments.supportsVariablePaging");
		supportsRunInTerminalRequest = PlainJson.bool(body.get("supportsRunInTerminalRequest"), "arguments.supportsRunInTerminalRequest");
		supportsMemoryReferences = PlainJson.bool(body.get("supportsMemoryReferences"), "arguments.supportsMemoryReferences");
		supportsProgressReporting = PlainJson.bool(body.get("supportsProgressReporting"), "arguments.supportsProgressReporting");
		supportsInvalidatedEvent = PlainJson.bool(body.get("supportsInvalidatedEvent"), "arguments.supportsInvalidatedEvent");
		supportsMemoryEvent = PlainJson.bool(body.get("supportsMemoryEvent"), "arguments.supportsMemoryEvent");
		supportsArgsCanBeInterpretedByShell = PlainJson.bool(body.get("supportsArgsCanBeInterpretedByShell"), "arguments.supportsArgsCanBeInterpretedByShell");
		supportsStartDebuggingRequest = PlainJson.bool(body.get("supportsStartDebuggingRequest"), "arguments.supportsStartDebuggingRequest");
		supportsANSIStyling = PlainJson.bool(body.get("supportsANSIStyling"), "arguments.supportsANSIStyling");
	}

	@Override
	protected boolean bodyRequired() {
		return true;
	}

}
