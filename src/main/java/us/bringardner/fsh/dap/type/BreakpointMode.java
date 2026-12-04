package us.bringardner.fsh.dap.type;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValue;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * A `BreakpointMode` is provided as a option when setting breakpoints on sources or instructions.
 */
public class BreakpointMode implements JsonValue {

	/**
	 * The internal ID of the mode. This value is passed to the `setBreakpoints` request.
	 */
	private String mode;

	/**
	 * The name of the breakpoint mode. This is shown in the UI.
	 */
	private String label;

	/**
	 * A help text providing additional information about the breakpoint mode. This string is typically shown as a hover and can be translated.
	 */
	private String description;

	/**
	 * Describes one or more type of breakpoint this mode applies to.
	 */
	private List<String> appliesTo;

	public String getMode() {
		return mode;
	}

	public void setMode(String mode) {
		this.mode = mode;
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

	public List<String> getAppliesTo() {
		return appliesTo;
	}

	public void setAppliesTo(List<String> appliesTo) {
		this.appliesTo = appliesTo;
	}

	@Override
	public Object toJson() {
		Map<String, Object> json = new LinkedHashMap<>();
		JsonValues.put(json, "mode", mode);
		JsonValues.put(json, "label", label);
		JsonValues.put(json, "description", description);
		JsonValues.put(json, "appliesTo", appliesTo);
		return json;
	}

	/** Reads a BreakpointMode from a parsed JSON value; null stays null. */
	public static BreakpointMode fromJson(Object value, String what) throws JsonException {
		if (value == null) {
			return null;
		}
		Map<String, Object> json = JsonValues.object(value, what);
		BreakpointMode ret = new BreakpointMode();
		ret.mode = JsonValues.string(json.get("mode"), what + ".mode");
		ret.label = JsonValues.string(json.get("label"), what + ".label");
		ret.description = JsonValues.string(json.get("description"), what + ".description");
		ret.appliesTo = JsonValues.list(json.get("appliesTo"), what + ".appliesTo", JsonValues::string);
		return ret;
	}

}
