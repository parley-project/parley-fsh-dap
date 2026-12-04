package us.bringardner.fsh.dap.type;

import java.util.LinkedHashMap;
import java.util.Map;

import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValue;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * An `ExceptionBreakpointsFilter` is shown in the UI as an filter option for configuring how exceptions are dealt with.
 */
public class ExceptionBreakpointsFilter implements JsonValue {

	/**
	 * The internal ID of the filter option. This value is passed to the `setExceptionBreakpoints` request.
	 */
	private String filter;

	/**
	 * The name of the filter option. This is shown in the UI.
	 */
	private String label;

	/**
	 * A help text providing additional information about the exception filter. This string is typically shown as a hover and can be translated.
	 */
	private String description;

	/**
	 * Initial value of the filter option. If not specified a value false is assumed.
	 * JSON name: "default"
	 */
	private Boolean defaultValue;

	/**
	 * Controls whether a condition can be specified for this filter option. If false or missing, a condition can not be set.
	 */
	private Boolean supportsCondition;

	/**
	 * A help text providing information about the condition. This string is shown as the placeholder text for a text box and can be translated.
	 */
	private String conditionDescription;

	public String getFilter() {
		return filter;
	}

	public void setFilter(String filter) {
		this.filter = filter;
	}

	public String getLabel() {
		return label;
	}

	public void setLabel(String label) {
		this.label = label;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public Boolean getDefaultValue() {
		return defaultValue;
	}

	public void setDefaultValue(Boolean defaultValue) {
		this.defaultValue = defaultValue;
	}

	public Boolean getSupportsCondition() {
		return supportsCondition;
	}

	public void setSupportsCondition(Boolean supportsCondition) {
		this.supportsCondition = supportsCondition;
	}

	public String getConditionDescription() {
		return conditionDescription;
	}

	public void setConditionDescription(String conditionDescription) {
		this.conditionDescription = conditionDescription;
	}

	@Override
	public Object toJson() {
		Map<String, Object> json = new LinkedHashMap<>();
		JsonValues.put(json, "filter", filter);
		JsonValues.put(json, "label", label);
		JsonValues.put(json, "description", description);
		JsonValues.put(json, "default", defaultValue);
		JsonValues.put(json, "supportsCondition", supportsCondition);
		JsonValues.put(json, "conditionDescription", conditionDescription);
		return json;
	}

	/** Reads a ExceptionBreakpointsFilter from a parsed JSON value; null stays null. */
	public static ExceptionBreakpointsFilter fromJson(Object value, String what) throws JsonException {
		if (value == null) {
			return null;
		}
		Map<String, Object> json = JsonValues.object(value, what);
		ExceptionBreakpointsFilter ret = new ExceptionBreakpointsFilter();
		ret.filter = JsonValues.string(json.get("filter"), what + ".filter");
		ret.label = JsonValues.string(json.get("label"), what + ".label");
		ret.description = JsonValues.string(json.get("description"), what + ".description");
		ret.defaultValue = JsonValues.bool(json.get("default"), what + ".default");
		ret.supportsCondition = JsonValues.bool(json.get("supportsCondition"), what + ".supportsCondition");
		ret.conditionDescription = JsonValues.string(json.get("conditionDescription"), what + ".conditionDescription");
		return ret;
	}

}
