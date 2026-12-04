package us.bringardner.fsh.dap.request;

import java.io.IOException;

import us.bringardner.fsh.dap.base.AbstractDapRequest;
import us.bringardner.fsh.dap.response.SetExpressionResponse;
import us.bringardner.fsh.dap.server.DapProcessor;
import us.bringardner.fsh.dap.server.Debuggee;
import us.bringardner.fsh.dap.server.StopState;
import us.bringardner.fsh.dap.type.Variable;
import us.bringardner.parley.net.server.ICommandProcessor;
import us.bringardner.parley.net.server.IRequestContext;
import java.util.Map;
import us.bringardner.fsh.dap.protocol.JsonFields;
import us.bringardner.fsh.dap.type.ValueFormat;
import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * Evaluates the given `value` expression and assigns it to the `expression` which must be a modifiable l-value.
 */
public class SetExpression extends AbstractDapRequest {
	/**
	 *{"seq":1,"type":"request","command":"setExpression","arguments":{"expression":"string","value":"string"}}
	 */

	private static final long serialVersionUID = 1L;
	public static final String NAME = "setExpression";

	/**
	 * The l-value expression to assign to.
	 */
	private String expression;

	/**
	 * The value expression to assign to the l-value expression.
	 */
	private String value;

	/**
	 * Evaluate the expressions in the scope of this stack frame. If not specified, the expressions are evaluated in the global scope.
	 */
	private Long frameId;

	/**
	 * Specifies how the resulting value should be formatted.
	 */
	private ValueFormat format;

	public SetExpression() {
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
			now = debuggee.getStop().setExpression(frameId == null ? StopState.TOP_FRAME : frameId, expression, value);
		} catch (IllegalArgumentException e) {
			dap.sendError(DapProcessor.ERROR_CANNOT_SET, "cannotSet", e.getMessage(), true);
			return;
		}
		SetExpressionResponse response = new SetExpressionResponse();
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

	public String getExpression() {
		return expression;
	}

	public void setExpression(String expression) {
		this.expression = expression;
	}

	public String getValue() {
		return value;
	}

	public void setValue(String value) {
		this.value = value;
	}

	public Long getFrameId() {
		return frameId;
	}

	public void setFrameId(Long frameId) {
		this.frameId = frameId;
	}

	public ValueFormat getFormat() {
		return format;
	}

	public void setFormat(ValueFormat format) {
		this.format = format;
	}

	@Override
	protected void writeBody(Map<String, Object> body) {
		JsonValues.put(body, "expression", expression);
		JsonValues.put(body, "value", value);
		JsonValues.put(body, "frameId", frameId);
		JsonValues.put(body, "format", format);
	}

	@Override
	protected void readBody(Map<String, Object> body) throws JsonException {
		expression = JsonValues.string(body.get("expression"), "arguments.expression");
		value = JsonValues.string(body.get("value"), "arguments.value");
		frameId = JsonFields.readLong(body.get("frameId"), "arguments.frameId");
		format = ValueFormat.fromJson(body.get("format"), "arguments.format");
	}

	@Override
	protected boolean bodyRequired() {
		return true;
	}

}
