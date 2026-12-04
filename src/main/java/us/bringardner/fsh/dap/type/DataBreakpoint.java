package us.bringardner.fsh.dap.type;

import java.util.LinkedHashMap;
import java.util.Map;

import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValue;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * Properties of a data breakpoint passed to the `setDataBreakpoints` request.
 */
public class DataBreakpoint implements JsonValue {

	/**
	 * An id representing the data. This id is returned from the `dataBreakpointInfo` request.
	 */
	private String dataId;

	/**
	 * The access type of the data.
	 */
	private String accessType;

	/**
	 * An expression for conditional breakpoints.
	 */
	private String condition;

	/**
	 * An expression that controls how many hits of the breakpoint are ignored.
	 * The debug adapter is expected to interpret the expression as needed.
	 */
	private String hitCondition;

	public String getDataId() {
		return dataId;
	}

	public void setDataId(String dataId) {
		this.dataId = dataId;
	}

	public String getAccessType() {
		return accessType;
	}

	public void setAccessType(String accessType) {
		this.accessType = accessType;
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
		JsonValues.put(json, "dataId", dataId);
		JsonValues.put(json, "accessType", accessType);
		JsonValues.put(json, "condition", condition);
		JsonValues.put(json, "hitCondition", hitCondition);
		return json;
	}

	/** Reads a DataBreakpoint from a parsed JSON value; null stays null. */
	public static DataBreakpoint fromJson(Object value, String what) throws JsonException {
		if (value == null) {
			return null;
		}
		Map<String, Object> json = JsonValues.object(value, what);
		DataBreakpoint ret = new DataBreakpoint();
		ret.dataId = JsonValues.string(json.get("dataId"), what + ".dataId");
		ret.accessType = JsonValues.string(json.get("accessType"), what + ".accessType");
		ret.condition = JsonValues.string(json.get("condition"), what + ".condition");
		ret.hitCondition = JsonValues.string(json.get("hitCondition"), what + ".hitCondition");
		return ret;
	}

}
