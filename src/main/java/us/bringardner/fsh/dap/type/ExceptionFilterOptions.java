package us.bringardner.fsh.dap.type;

import java.util.LinkedHashMap;
import java.util.Map;

import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValue;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * An `ExceptionFilterOptions` is used to specify an exception filter together with a condition for the `setExceptionBreakpoints` request.
 */
public class ExceptionFilterOptions implements JsonValue {

	/**
	 * ID of an exception filter returned by the `exceptionBreakpointFilters` capability.
	 */
	private String filterId;

	/**
	 * An expression for conditional exceptions.
	 * The exception breaks into the debugger if the result of the condition is true.
	 */
	private String condition;

	/**
	 * The mode of this exception breakpoint. If defined, this must be one of the `breakpointModes` the debug adapter advertised in its `Capabilities`.
	 */
	private String mode;

	public String getFilterId() {
		return filterId;
	}

	public void setFilterId(String filterId) {
		this.filterId = filterId;
	}

	public String getCondition() {
		return condition;
	}

	public void setCondition(String condition) {
		this.condition = condition;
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
		JsonValues.put(json, "filterId", filterId);
		JsonValues.put(json, "condition", condition);
		JsonValues.put(json, "mode", mode);
		return json;
	}

	/** Reads a ExceptionFilterOptions from a parsed JSON value; null stays null. */
	public static ExceptionFilterOptions fromJson(Object value, String what) throws JsonException {
		if (value == null) {
			return null;
		}
		Map<String, Object> json = JsonValues.object(value, what);
		ExceptionFilterOptions ret = new ExceptionFilterOptions();
		ret.filterId = JsonValues.string(json.get("filterId"), what + ".filterId");
		ret.condition = JsonValues.string(json.get("condition"), what + ".condition");
		ret.mode = JsonValues.string(json.get("mode"), what + ".mode");
		return ret;
	}

}
