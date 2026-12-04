package us.bringardner.fsh.dap.type;

import java.util.LinkedHashMap;
import java.util.Map;

import us.bringardner.fsh.dap.protocol.JsonFields;
import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValue;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * Properties of a breakpoint or logpoint passed to the `setBreakpoints` request.
 */
public class SourceBreakpoint implements JsonValue {

	/**
	 * The source line of the breakpoint or logpoint.
	 */
	private long line;

	/**
	 * Start position within source line of the breakpoint or logpoint. It is measured in UTF-16 code units and the client capability `columnsStartAt1` determines whether it is 0- or 1-based.
	 */
	private Long column;

	/**
	 * The expression for conditional breakpoints.
	 * It is only honored by a debug adapter if the corresponding capability `supportsConditionalBreakpoints` is true.
	 */
	private String condition;

	/**
	 * The expression that controls how many hits of the breakpoint are ignored.
	 * The debug adapter is expected to interpret the expression as needed.
	 * The attribute is only honored by a debug adapter if the corresponding capability `supportsHitConditionalBreakpoints` is true.
	 * If both this property and `condition` are specified, `hitCondition` should be evaluated only if the `condition` is met, and the debug adapter should stop only if both conditions are met.
	 */
	private String hitCondition;

	/**
	 * If this attribute exists and is non-empty, the debug adapter must not 'break' (stop)
	 * but log the message instead. Expressions within `{}` are interpolated.
	 * The attribute is only honored by a debug adapter if the corresponding capability `supportsLogPoints` is true.
	 * If either `hitCondition` or `condition` is specified, then the message should only be logged if those conditions are met.
	 */
	private String logMessage;

	/**
	 * The mode of this breakpoint. If defined, this must be one of the `breakpointModes` the debug adapter advertised in its `Capabilities`.
	 */
	private String mode;

	public long getLine() {
		return line;
	}

	public void setLine(long line) {
		this.line = line;
	}

	public Long getColumn() {
		return column;
	}

	public void setColumn(Long column) {
		this.column = column;
	}

	public String getCondition() {
		return condition;
	}

	public void setCondition(String condition) {
		this.condition = condition;
	}

	public String getHitCondition() {
		return hitCondition;
	}

	public void setHitCondition(String hitCondition) {
		this.hitCondition = hitCondition;
	}

	public String getLogMessage() {
		return logMessage;
	}

	public void setLogMessage(String logMessage) {
		this.logMessage = logMessage;
	}

	public String getMode() {
		return mode;
	}

	public void setMode(String mode) {
		this.mode = mode;
	}

	@Override
	public Object toJson() {
		Map<String, Object> json = new LinkedHashMap<>();
		JsonValues.put(json, "line", line);
		JsonValues.put(json, "column", column);
		JsonValues.put(json, "condition", condition);
		JsonValues.put(json, "hitCondition", hitCondition);
		JsonValues.put(json, "logMessage", logMessage);
		JsonValues.put(json, "mode", mode);
		return json;
	}

	/** Reads a SourceBreakpoint from a parsed JSON value; null stays null. */
	public static SourceBreakpoint fromJson(Object value, String what) throws JsonException {
		if (value == null) {
			return null;
		}
		Map<String, Object> json = JsonValues.object(value, what);
		SourceBreakpoint ret = new SourceBreakpoint();
		ret.line = JsonFields.readRequiredLong(json.get("line"), what + ".line");
		ret.column = JsonFields.readLong(json.get("column"), what + ".column");
		ret.condition = JsonValues.string(json.get("condition"), what + ".condition");
		ret.hitCondition = JsonValues.string(json.get("hitCondition"), what + ".hitCondition");
		ret.logMessage = JsonValues.string(json.get("logMessage"), what + ".logMessage");
		ret.mode = JsonValues.string(json.get("mode"), what + ".mode");
		return ret;
	}

}
