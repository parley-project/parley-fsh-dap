package us.bringardner.fsh.dap.type;

import java.util.LinkedHashMap;
import java.util.Map;

import us.bringardner.fsh.dap.protocol.JsonFields;
import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValue;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * Properties of a breakpoint passed to the `setInstructionBreakpoints` request
 */
public class InstructionBreakpoint implements JsonValue {

	/**
	 * The instruction reference of the breakpoint.
	 * This should be a memory or instruction pointer reference from an `EvaluateResponse`, `Variable`, `StackFrame`, `GotoTarget`, or `Breakpoint`.
	 */
	private String instructionReference;

	/**
	 * The offset from the instruction reference in bytes.
	 * This can be negative.
	 */
	private Long offset;

	/**
	 * An expression for conditional breakpoints.
	 * It is only honored by a debug adapter if the corresponding capability `supportsConditionalBreakpoints` is true.
	 */
	private String condition;

	/**
	 * An expression that controls how many hits of the breakpoint are ignored.
	 * The debug adapter is expected to interpret the expression as needed.
	 * The attribute is only honored by a debug adapter if the corresponding capability `supportsHitConditionalBreakpoints` is true.
	 */
	private String hitCondition;

	/**
	 * The mode of this breakpoint. If defined, this must be one of the `breakpointModes` the debug adapter advertised in its `Capabilities`.
	 */
	private String mode;

	public String getInstructionReference() {
		return instructionReference;
	}

	public void setInstructionReference(String instructionReference) {
		this.instructionReference = instructionReference;
	}

	public Long getOffset() {
		return offset;
	}

	public void setOffset(Long offset) {
		this.offset = offset;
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

	public String getMode() {
		return mode;
	}

	public void setMode(String mode) {
		this.mode = mode;
	}

	@Override
	public Object toJson() {
		Map<String, Object> json = new LinkedHashMap<>();
		JsonValues.put(json, "instructionReference", instructionReference);
		JsonValues.put(json, "offset", offset);
		JsonValues.put(json, "condition", condition);
		JsonValues.put(json, "hitCondition", hitCondition);
		JsonValues.put(json, "mode", mode);
		return json;
	}

	/** Reads a InstructionBreakpoint from a parsed JSON value; null stays null. */
	public static InstructionBreakpoint fromJson(Object value, String what) throws JsonException {
		if (value == null) {
			return null;
		}
		Map<String, Object> json = JsonValues.object(value, what);
		InstructionBreakpoint ret = new InstructionBreakpoint();
		ret.instructionReference = JsonValues.string(json.get("instructionReference"), what + ".instructionReference");
		ret.offset = JsonFields.readLong(json.get("offset"), what + ".offset");
		ret.condition = JsonValues.string(json.get("condition"), what + ".condition");
		ret.hitCondition = JsonValues.string(json.get("hitCondition"), what + ".hitCondition");
		ret.mode = JsonValues.string(json.get("mode"), what + ".mode");
		return ret;
	}

}
