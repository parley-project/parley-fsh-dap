package us.bringardner.fsh.dap.request;

import us.bringardner.fsh.dap.server.DapProcessor;
import us.bringardner.fsh.dap.server.Debuggee;
import us.bringardner.fsh.dap.server.StopState;
import us.bringardner.fsh.dap.response.EvaluateResponse;
import us.bringardner.fsh.dap.type.Variable;
import java.io.IOException;

import us.bringardner.fsh.dap.base.AbstractDapRequest;
import us.bringardner.parley.net.server.ICommandProcessor;
import us.bringardner.parley.net.server.IRequestContext;
import java.util.Map;
import us.bringardner.fsh.dap.protocol.JsonFields;
import us.bringardner.fsh.dap.type.Source;
import us.bringardner.fsh.dap.type.ValueFormat;
import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * Evaluates the given expression in the context of a stack frame.
 */
public class Evaluate extends AbstractDapRequest {
	/**
	 *{"seq":1,"type":"request","command":"evaluate","arguments":{"expression":"string"}}
	 */

	private static final long serialVersionUID = 1L;
	public static final String NAME = "evaluate";

	/**
	 * The expression to evaluate.
	 */
	private String expression;

	/**
	 * Evaluate the expression in the scope of this stack frame. If not specified, the expression is evaluated in the global scope.
	 */
	private Long frameId;

	/**
	 * The contextual line where the expression should be evaluated. In the 'hover' context, this should be set to the start of the expression being hovered.
	 */
	private Long line;

	/**
	 * The contextual column where the expression should be evaluated. This may be provided if `line` is also provided.
	 * 
	 * It is measured in UTF-16 code units and the client capability `columnsStartAt1` determines whether it is 0- or 1-based.
	 */
	private Long column;

	/**
	 * The contextual source in which the `line` is found. This must be provided if `line` is provided.
	 */
	private Source source;

	/**
	 * The context in which the evaluate request is used.
	 */
	private String context;

	/**
	 * Specifies details on how to format the result.
	 * The attribute is only honored by a debug adapter if the corresponding capability `supportsValueFormattingOptions` is true.
	 */
	private ValueFormat format;

	public Evaluate() {
		super(NAME);
	}




	@Override
	public void execute(ICommandProcessor processor, IRequestContext context) throws IOException {
		DapProcessor dap = dapProcessor(processor);
		Debuggee debuggee = dap.requireStopped(Debuggee.THREAD_ID);
		if( debuggee == null ) {
			return;
		}
		StopState stop = debuggee.getStop();
		if( frameId != null && (frameId < StopState.TOP_FRAME || frameId >= StopState.TOP_FRAME+stop.frameCount()) ) {
			dap.sendError(DapProcessor.ERROR_INVALID_ARGUMENTS, "invalidArguments", "There is no frame "+frameId+".", true);
			return;
		}
		if( frameId != null && frameId != StopState.TOP_FRAME ) {
			// fsh keeps the variables of the running function only
			dap.sendError(DapProcessor.ERROR_CANNOT_EVALUATE, "cannotEvaluate",
					"Only the top frame has variables to evaluate in.", true);
			return;
		}

		Variable value;
		try {
			value = stop.evaluate(expression);
		} catch (IllegalArgumentException e) {
			dap.sendError(DapProcessor.ERROR_CANNOT_EVALUATE, "cannotEvaluate", e.getMessage(), true);
			return;
		}
		EvaluateResponse response = new EvaluateResponse();
		response.setRequest(this);
		response.setSuccess(true);
		response.setResult(value.getValue());
		response.setBodyType(value.getType());
		response.setVariablesReference(value.getVariablesReference());
		response.setNamedVariables(value.getNamedVariables());
		response.setIndexedVariables(value.getIndexedVariables());
		dap.send(response);
	}

	public String getExpression() {
		return expression;
	}

	public void setExpression(String expression) {
		this.expression = expression;
	}

	public Long getFrameId() {
		return frameId;
	}

	public void setFrameId(Long frameId) {
		this.frameId = frameId;
	}

	public Long getLine() {
		return line;
	}

	public void setLine(Long line) {
		this.line = line;
	}

	public Long getColumn() {
		return column;
	}

	public void setColumn(Long column) {
		this.column = column;
	}

	public Source getSource() {
		return source;
	}

	public void setSource(Source source) {
		this.source = source;
	}

	public String getContext() {
		return context;
	}

	public void setContext(String context) {
		this.context = context;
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
		JsonValues.put(body, "frameId", frameId);
		JsonValues.put(body, "line", line);
		JsonValues.put(body, "column", column);
		JsonValues.put(body, "source", source);
		JsonValues.put(body, "context", context);
		JsonValues.put(body, "format", format);
	}

	@Override
	protected void readBody(Map<String, Object> body) throws JsonException {
		expression = JsonValues.string(body.get("expression"), "arguments.expression");
		frameId = JsonFields.readLong(body.get("frameId"), "arguments.frameId");
		line = JsonFields.readLong(body.get("line"), "arguments.line");
		column = JsonFields.readLong(body.get("column"), "arguments.column");
		source = Source.fromJson(body.get("source"), "arguments.source");
		context = JsonValues.string(body.get("context"), "arguments.context");
		format = ValueFormat.fromJson(body.get("format"), "arguments.format");
	}

	@Override
	protected boolean bodyRequired() {
		return true;
	}

}
