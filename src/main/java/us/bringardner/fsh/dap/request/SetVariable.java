package us.bringardner.fsh.dap.request;

import us.bringardner.fsh.dap.server.DapProcessor;
import us.bringardner.fsh.dap.server.Debuggee;
import us.bringardner.fsh.dap.server.StopState;
import us.bringardner.fsh.dap.response.SetVariableResponse;
import us.bringardner.fsh.dap.type.Variable;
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
 * Set the variable with the given name in the variable container to a new value. Clients should only call this request if the corresponding capability `supportsSetVariable` is true.
 */
public class SetVariable extends AbstractDapRequest {
	/**
	 *{"seq":1,"type":"request","command":"setVariable","arguments":{"variablesReference":1,"name":"string","value":"string"}}
	 */

	private static final long serialVersionUID = 1L;
	public static final String NAME = "setVariable";

	/**
	 * The reference of the variable container. The `variablesReference` must have been obtained in the current suspended state. See 'Lifetime of Object References' in the Overview section for details.
	 */
	private long variablesReference;

	/**
	 * The name of the variable in the container.
	 * JSON name: "name"
	 */
	private String argName;

	/**
	 * The value of the variable.
	 */
	private String value;

	/**
	 * Specifies details on how to format the response value.
	 */
	private ValueFormat format;

	public SetVariable() {
		super(NAME);
	}




	@Override
	public void execute(ICommandProcessor processor, IRequestContext context) throws IOException {
		DapProcessor dap = dapProcessor(processor);
		Debuggee debuggee = dap.requireStopped(Debuggee.THREAD_ID);
		if( debuggee == null ) {
			return;
		}
		Variable now;
		try {
			now = debuggee.getStop().setVariable(variablesReference, argName, value);
		} catch (IllegalArgumentException e) {
			dap.sendError(DapProcessor.ERROR_CANNOT_SET, "cannotSet", e.getMessage(), true);
			return;
		}
		if( now == null ) {
			dap.sendError(DapProcessor.ERROR_INVALID_ARGUMENTS, "invalidArguments",
					"There is no variables reference "+variablesReference+".", true);
			return;
		}
		SetVariableResponse response = new SetVariableResponse();
		response.setRequest(this);
		response.setSuccess(true);
		response.setValue(now.getValue());
		response.setBodyType(now.getType());
		if( now.getVariablesReference() > 0 ) {
			response.setVariablesReference(now.getVariablesReference());
		}
		response.setNamedVariables(now.getNamedVariables());
		response.setIndexedVariables(now.getIndexedVariables());
		dap.send(response);
	}

	public long getVariablesReference() {
		return variablesReference;
	}

	public void setVariablesReference(long variablesReference) {
		this.variablesReference = variablesReference;
	}

	public String getArgName() {
		return argName;
	}

	public void setArgName(String argName) {
		this.argName = argName;
	}

	public String getValue() {
		return value;
	}

	public void setValue(String value) {
		this.value = value;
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
		JsonValues.put(body, "name", argName);
		JsonValues.put(body, "value", value);
		JsonValues.put(body, "format", format);
	}

	@Override
	protected void readBody(Map<String, Object> body) throws JsonException {
		variablesReference = JsonFields.readRequiredLong(body.get("variablesReference"), "arguments.variablesReference");
		argName = JsonValues.string(body.get("name"), "arguments.name");
		value = JsonValues.string(body.get("value"), "arguments.value");
		format = ValueFormat.fromJson(body.get("format"), "arguments.format");
	}

	@Override
	protected boolean bodyRequired() {
		return true;
	}

}
