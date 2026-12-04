package us.bringardner.fsh.dap.type;

import java.util.LinkedHashMap;
import java.util.Map;

import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValue;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * Properties of a breakpoint passed to the `setFunctionBreakpoints` request.
 */
public class FunctionBreakpoint implements JsonValue {

	/**
	 * The name of the function.
	 */
	private String name;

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

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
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

	@Override
	public Object toJson() {
		Map<String, Object> json = new LinkedHashMap<>();
		JsonValues.put(json, "name", name);
		JsonValues.put(json, "condition", condition);
		JsonValues.put(json, "hitCondition", hitCondition);
		return json;
	}

	/** Reads a FunctionBreakpoint from a parsed JSON value; null stays null. */
	public static FunctionBreakpoint fromJson(Object value, String what) throws JsonException {
		if (value == null) {
			return null;
		}
		Map<String, Object> json = JsonValues.object(value, what);
		FunctionBreakpoint ret = new FunctionBreakpoint();
		ret.name = JsonValues.string(json.get("name"), what + ".name");
		ret.condition = JsonValues.string(json.get("condition"), what + ".condition");
		ret.hitCondition = JsonValues.string(json.get("hitCondition"), what + ".hitCondition");
		return ret;
	}

}
