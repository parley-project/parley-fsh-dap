package us.bringardner.fsh.dap.response;

import java.util.Map;

import us.bringardner.fsh.dap.base.BaseDapResponse;
import us.bringardner.fsh.dap.protocol.JsonFields;
import us.bringardner.fsh.dap.type.VariablePresentationHint;
import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * Response to `evaluate` request.
 */
public class EvaluateResponse extends BaseDapResponse {

	/**
	 * The result of the evaluate request.
	 */
	private String result;

	/**
	 * The type of the evaluate result.
	 * This attribute should only be returned by a debug adapter if the corresponding capability `supportsVariableType` is true.
	 * JSON name: "type"
	 */
	private String bodyType;

	/**
	 * Properties of an evaluate result that can be used to determine how to render the result in the UI.
	 */
	private VariablePresentationHint presentationHint;

	/**
	 * If `variablesReference` is > 0, the evaluate result is structured and its children can be retrieved by passing `variablesReference` to the `variables` request as long as execution remains suspended. See 'Lifetime of Object References' in the Overview section for details.
	 */
	private long variablesReference;

	/**
	 * The number of named child variables.
	 * The client can use this information to present the variables in a paged UI and fetch them in chunks.
	 * The value should be less than or equal to 2147483647 (2^31-1).
	 */
	private Long namedVariables;

	/**
	 * The number of indexed child variables.
	 * The client can use this information to present the variables in a paged UI and fetch them in chunks.
	 * The value should be less than or equal to 2147483647 (2^31-1).
	 */
	private Long indexedVariables;

	/**
	 * A memory reference to a location appropriate for this result.
	 * For pointer type eval results, this is generally a reference to the memory address contained in the pointer.
	 * This attribute may be returned by a debug adapter if corresponding capability `supportsMemoryReferences` is true.
	 */
	private String memoryReference;

	/**
	 * A reference that allows the client to request the location where the returned value is declared. For example, if a function pointer is returned, the adapter may be able to look up the function's location. This should be present only if the adapter is likely to be able to resolve the location.
	 * 
	 * This reference shares the same lifetime as the `variablesReference`. See 'Lifetime of Object References' in the Overview section for details.
	 */
	private Long valueLocationReference;

	public String getResult() {
		return result;
	}

	public void setResult(String result) {
		this.result = result;
	}

	public String getBodyType() {
		return bodyType;
	}

	public void setBodyType(String bodyType) {
		this.bodyType = bodyType;
	}

	public VariablePresentationHint getPresentationHint() {
		return presentationHint;
	}

	public void setPresentationHint(VariablePresentationHint presentationHint) {
		this.presentationHint = presentationHint;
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

	public Long getValueLocationReference() {
		return valueLocationReference;
	}

	public void setValueLocationReference(Long valueLocationReference) {
		this.valueLocationReference = valueLocationReference;
	}

	@Override
	protected void writeBody(Map<String, Object> body) {
		JsonValues.put(body, "result", result);
		JsonValues.put(body, "type", bodyType);
		JsonValues.put(body, "presentationHint", presentationHint);
		JsonValues.put(body, "variablesReference", variablesReference);
		JsonValues.put(body, "namedVariables", namedVariables);
		JsonValues.put(body, "indexedVariables", indexedVariables);
		JsonValues.put(body, "memoryReference", memoryReference);
		JsonValues.put(body, "valueLocationReference", valueLocationReference);
	}

	@Override
	protected void readBody(Map<String, Object> body) throws JsonException {
		result = JsonValues.string(body.get("result"), "body.result");
		bodyType = JsonValues.string(body.get("type"), "body.type");
		presentationHint = VariablePresentationHint.fromJson(body.get("presentationHint"), "body.presentationHint");
		variablesReference = JsonFields.readRequiredLong(body.get("variablesReference"), "body.variablesReference");
		namedVariables = JsonFields.readLong(body.get("namedVariables"), "body.namedVariables");
		indexedVariables = JsonFields.readLong(body.get("indexedVariables"), "body.indexedVariables");
		memoryReference = JsonValues.string(body.get("memoryReference"), "body.memoryReference");
		valueLocationReference = JsonFields.readLong(body.get("valueLocationReference"), "body.valueLocationReference");
	}

	@Override
	protected boolean bodyRequired() {
		return true;
	}

}
