package us.bringardner.fsh.dap.type;

import java.util.LinkedHashMap;
import java.util.Map;

import us.bringardner.fsh.dap.protocol.JsonFields;
import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValue;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * A Variable is a name/value pair.
 * The `type` attribute is shown if space permits or when hovering over the variable's name.
 * The `kind` attribute is used to render additional properties of the variable, e.g. different icons can be used to indicate that a variable is public or private.
 * If the value is structured (has children), a handle is provided to retrieve the children with the `variables` request.
 * If the number of named or indexed children is large, the numbers should be returned via the `namedVariables` and `indexedVariables` attributes.
 * The client can use this information to present the children in a paged UI and fetch them in chunks.
 */
public class Variable implements JsonValue {

	/**
	 * The variable's name.
	 */
	private String name;

	/**
	 * The variable's value.
	 * This can be a multi-line text, e.g. for a function the body of a function.
	 * For structured variables (which do not have a simple value), it is recommended to provide a one-line representation of the structured object. This helps to identify the structured object in the collapsed state when its children are not yet visible.
	 * An empty string can be used if no value should be shown in the UI.
	 */
	private String value;

	/**
	 * The type of the variable's value. Typically shown in the UI when hovering over the value.
	 * This attribute should only be returned by a debug adapter if the corresponding capability `supportsVariableType` is true.
	 */
	private String type;

	/**
	 * Properties of a variable that can be used to determine how to render the variable in the UI.
	 */
	private VariablePresentationHint presentationHint;

	/**
	 * The evaluatable name of this variable which can be passed to the `evaluate` request to fetch the variable's value.
	 */
	private String evaluateName;

	/**
	 * If `variablesReference` is > 0, the variable is structured and its children can be retrieved by passing `variablesReference` to the `variables` request as long as execution remains suspended. See 'Lifetime of Object References' in the Overview section for details.
	 */
	private long variablesReference;

	/**
	 * The number of named child variables.
	 * The client can use this information to present the children in a paged UI and fetch them in chunks.
	 */
	private Long namedVariables;

	/**
	 * The number of indexed child variables.
	 * The client can use this information to present the children in a paged UI and fetch them in chunks.
	 */
	private Long indexedVariables;

	/**
	 * A memory reference associated with this variable.
	 * For pointer type variables, this is generally a reference to the memory address contained in the pointer.
	 * For executable data, this reference may later be used in a `disassemble` request.
	 * This attribute may be returned by a debug adapter if corresponding capability `supportsMemoryReferences` is true.
	 */
	private String memoryReference;

	/**
	 * A reference that allows the client to request the location where the variable is declared. This should be present only if the adapter is likely to be able to resolve the location.
	 * 
	 * This reference shares the same lifetime as the `variablesReference`. See 'Lifetime of Object References' in the Overview section for details.
	 */
	private Long declarationLocationReference;

	/**
	 * A reference that allows the client to request the location where the variable's value is declared. For example, if the variable contains a function pointer, the adapter may be able to look up the function's location. This should be present only if the adapter is likely to be able to resolve the location.
	 * 
	 * This reference shares the same lifetime as the `variablesReference`. See 'Lifetime of Object References' in the Overview section for details.
	 */
	private Long valueLocationReference;

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getValue() {
		return value;
	}

	public void setValue(String value) {
		this.value = value;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public VariablePresentationHint getPresentationHint() {
		return presentationHint;
	}

	public void setPresentationHint(VariablePresentationHint presentationHint) {
		this.presentationHint = presentationHint;
	}

	public String getEvaluateName() {
		return evaluateName;
	}

	public void setEvaluateName(String evaluateName) {
		this.evaluateName = evaluateName;
	}

	public long getVariablesReference() {
		return variablesReference;
	}

	public void setVariablesReference(long variablesReference) {
		this.variablesReference = variablesReference;
	}

	public Long getNamedVariables() {
		return namedVariables;
	}

	public void setNamedVariables(Long namedVariables) {
		this.namedVariables = namedVariables;
	}

	public Long getIndexedVariables() {
		return indexedVariables;
	}

	public void setIndexedVariables(Long indexedVariables) {
		this.indexedVariables = indexedVariables;
	}

	public String getMemoryReference() {
		return memoryReference;
	}

	public void setMemoryReference(String memoryReference) {
		this.memoryReference = memoryReference;
	}

	public Long getDeclarationLocationReference() {
		return declarationLocationReference;
	}

	public void setDeclarationLocationReference(Long declarationLocationReference) {
		this.declarationLocationReference = declarationLocationReference;
	}

	public Long getValueLocationReference() {
		return valueLocationReference;
	}

	public void setValueLocationReference(Long valueLocationReference) {
		this.valueLocationReference = valueLocationReference;
	}

	@Override
	public Object toJson() {
		Map<String, Object> json = new LinkedHashMap<>();
		JsonValues.put(json, "name", name);
		JsonValues.put(json, "value", value);
		JsonValues.put(json, "type", type);
		JsonValues.put(json, "presentationHint", presentationHint);
		JsonValues.put(json, "evaluateName", evaluateName);
		JsonValues.put(json, "variablesReference", variablesReference);
		JsonValues.put(json, "namedVariables", namedVariables);
		JsonValues.put(json, "indexedVariables", indexedVariables);
		JsonValues.put(json, "memoryReference", memoryReference);
		JsonValues.put(json, "declarationLocationReference", declarationLocationReference);
		JsonValues.put(json, "valueLocationReference", valueLocationReference);
		return json;
	}

	/** Reads a Variable from a parsed JSON value; null stays null. */
	public static Variable fromJson(Object value, String what) throws JsonException {
		if (value == null) {
			return null;
		}
		Map<String, Object> json = JsonValues.object(value, what);
		Variable ret = new Variable();
		ret.name = JsonValues.string(json.get("name"), what + ".name");
		ret.value = JsonValues.string(json.get("value"), what + ".value");
		ret.type = JsonValues.string(json.get("type"), what + ".type");
		ret.presentationHint = VariablePresentationHint.fromJson(json.get("presentationHint"), what + ".presentationHint");
		ret.evaluateName = JsonValues.string(json.get("evaluateName"), what + ".evaluateName");
		ret.variablesReference = JsonFields.readRequiredLong(json.get("variablesReference"), what + ".variablesReference");
		ret.namedVariables = JsonFields.readLong(json.get("namedVariables"), what + ".namedVariables");
		ret.indexedVariables = JsonFields.readLong(json.get("indexedVariables"), what + ".indexedVariables");
		ret.memoryReference = JsonValues.string(json.get("memoryReference"), what + ".memoryReference");
		ret.declarationLocationReference = JsonFields.readLong(json.get("declarationLocationReference"), what + ".declarationLocationReference");
		ret.valueLocationReference = JsonFields.readLong(json.get("valueLocationReference"), what + ".valueLocationReference");
		return ret;
	}

}
