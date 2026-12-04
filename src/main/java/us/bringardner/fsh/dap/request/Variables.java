package us.bringardner.fsh.dap.request;

import us.bringardner.fsh.dap.server.DapProcessor;
import us.bringardner.fsh.dap.server.Debuggee;
import us.bringardner.fsh.dap.response.VariablesResponse;
import us.bringardner.fsh.dap.type.Variable;
import java.util.List;
import java.io.IOException;

import us.bringardner.fsh.dap.base.AbstractDapRequest;
import us.bringardner.parley.net.server.ICommandProcessor;
import us.bringardner.parley.net.server.IRequestContext;
import java.util.Map;
import us.bringardner.fsh.dap.protocol.JsonFields;
import us.bringardner.fsh.dap.type.ValueFormat;
import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * Retrieves all child variables for the given variable reference.
 */
public class Variables extends AbstractDapRequest {
	/**
	 *{"seq":1,"type":"request","command":"variables","arguments":{"variablesReference":1}}
	 */

	private static final long serialVersionUID = 1L;
	public static final String NAME = "variables";

	/**
	 * The variable for which to retrieve its children. The `variablesReference` must have been obtained in the current suspended state. See 'Lifetime of Object References' in the Overview section for details.
	 */
	private long variablesReference;

	/**
	 * Filter to limit the child variables to either named or indexed. If omitted, both types are fetched.
	 */
	private String filter;

	/**
	 * The index of the first variable to return; if omitted children start at 0. If the value of `start` exceeeds the number of available variables, the debug adapter should return an empty array.
	 * The attribute is only honored by a debug adapter if the corresponding capability `supportsVariablePaging` is true.
	 */
	private Long start;

	/**
	 * The number of variables to return. If count is missing or 0, all variables are returned. If fewer than `count` variables are returned, the client should assume no further variables are available.
	 * The attribute is only honored by a debug adapter if the corresponding capability `supportsVariablePaging` is true.
	 */
	private Long count;

	/**
	 * Specifies details on how to format the Variable values.
	 * The attribute is only honored by a debug adapter if the corresponding capability `supportsValueFormattingOptions` is true.
	 */
	private ValueFormat format;

	public Variables() {
		super(NAME);
	}




	@Override
	public void execute(ICommandProcessor processor, IRequestContext context) throws IOException {
		DapProcessor dap = dapProcessor(processor);
		Debuggee debuggee = dap.requireStopped(Debuggee.THREAD_ID);
		if( debuggee == null ) {
			return;
		}
		List<Variable> variables = debuggee.getStop().variables(variablesReference, filter, start, count);
		if( variables == null ) {
			dap.sendError(DapProcessor.ERROR_INVALID_ARGUMENTS, "invalidArguments",
					"There is no variables reference "+variablesReference+".", true);
			return;
		}
		VariablesResponse response = new VariablesResponse();
		response.setRequest(this);
		response.setSuccess(true);
		response.setVariables(variables);
		dap.send(response);
	}

	public long getVariablesReference() {
		return variablesReference;
	}

	public void setVariablesReference(long variablesReference) {
		this.variablesReference = variablesReference;
	}

	public String getFilter() {
		return filter;
	}

	public void setFilter(String filter) {
		this.filter = filter;
	}

	public Long getStart() {
		return start;
	}

	public void setStart(Long start) {
		this.start = start;
	}

	public Long getCount() {
		return count;
	}

	public void setCount(Long count) {
		this.count = count;
	}

	public ValueFormat getFormat() {
		return format;
	}

	public void setFormat(ValueFormat format) {
		this.format = format;
	}

	@Override
	protected void writeBody(Map<String, Object> body) {
		JsonValues.put(body, "variablesReference", variablesReference);
		JsonValues.put(body, "filter", filter);
		JsonValues.put(body, "start", start);
		JsonValues.put(body, "count", count);
		JsonValues.put(body, "format", format);
	}

	@Override
	protected void readBody(Map<String, Object> body) throws JsonException {
		variablesReference = JsonFields.readRequiredLong(body.get("variablesReference"), "arguments.variablesReference");
		filter = JsonValues.string(body.get("filter"), "arguments.filter");
		start = JsonFields.readLong(body.get("start"), "arguments.start");
		count = JsonFields.readLong(body.get("count"), "arguments.count");
		format = ValueFormat.fromJson(body.get("format"), "arguments.format");
	}

	@Override
	protected boolean bodyRequired() {
		return true;
	}

}
