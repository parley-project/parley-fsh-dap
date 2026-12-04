package us.bringardner.fsh.dap.type;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValue;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * Properties of a variable that can be used to determine how to render the variable in the UI.
 */
public class VariablePresentationHint implements JsonValue {

	/**
	 * The kind of variable. Before introducing additional values, try to use the listed values.
	 */
	private String kind;

	/**
	 * Set of attributes represented as an array of strings. Before introducing additional values, try to use the listed values.
	 */
	private List<String> attributes;

	/**
	 * Visibility of variable. Before introducing additional values, try to use the listed values.
	 */
	private String visibility;

	/**
	 * If true, clients can present the variable with a UI that supports a specific gesture to trigger its evaluation.
	 * This mechanism can be used for properties that require executing code when retrieving their value and where the code execution can be expensive and/or produce side-effects. A typical example are properties based on a getter function.
	 * Please note that in addition to the `lazy` flag, the variable's `variablesReference` is expected to refer to a variable that will provide the value through another `variable` request.
	 */
	private Boolean lazy;

	public String getKind() {
		return kind;
	}

	public void setKind(String kind) {
		this.kind = kind;
	}

	public List<String> getAttributes() {
		return attributes;
	}

	public void setAttributes(List<String> attributes) {
		this.attributes = attributes;
	}

	public String getVisibility() {
		return visibility;
	}

	public void setVisibility(String visibility) {
		this.visibility = visibility;
	}

	public Boolean getLazy() {
		return lazy;
	}

	public void setLazy(Boolean lazy) {
		this.lazy = lazy;
	}

	@Override
	public Object toJson() {
		Map<String, Object> json = new LinkedHashMap<>();
		JsonValues.put(json, "kind", kind);
		JsonValues.put(json, "attributes", attributes);
		JsonValues.put(json, "visibility", visibility);
		JsonValues.put(json, "lazy", lazy);
		return json;
	}

	/** Reads a VariablePresentationHint from a parsed JSON value; null stays null. */
	public static VariablePresentationHint fromJson(Object value, String what) throws JsonException {
		if (value == null) {
			return null;
		}
		Map<String, Object> json = JsonValues.object(value, what);
		VariablePresentationHint ret = new VariablePresentationHint();
		ret.kind = JsonValues.string(json.get("kind"), what + ".kind");
		ret.attributes = JsonValues.list(json.get("attributes"), what + ".attributes", JsonValues::string);
		ret.visibility = JsonValues.string(json.get("visibility"), what + ".visibility");
		ret.lazy = JsonValues.bool(json.get("lazy"), what + ".lazy");
		return ret;
	}

}
