package us.bringardner.fsh.dap.response;

import java.util.List;
import java.util.Map;

import us.bringardner.fsh.dap.base.BaseDapResponse;
import us.bringardner.fsh.dap.type.Variable;
import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * Response to `variables` request.
 */
public class VariablesResponse extends BaseDapResponse {

	/**
	 * All (or a range) of variables for the given variable reference.
	 */
	private List<Variable> variables;

	public List<Variable> getVariables() {
		return variables;
	}

	public void setVariables(List<Variable> variables) {
		this.variables = variables;
	}

	@Override
	protected void writeBody(Map<String, Object> body) {
		JsonValues.put(body, "variables", variables);
	}

	@Override
	protected void readBody(Map<String, Object> body) throws JsonException {
		variables = JsonValues.list(body.get("variables"), "body.variables", Variable::fromJson);
	}

	@Override
	protected boolean bodyRequired() {
		return true;
	}

}
