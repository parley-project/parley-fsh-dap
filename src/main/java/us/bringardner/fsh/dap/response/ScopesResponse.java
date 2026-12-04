package us.bringardner.fsh.dap.response;

import java.util.List;
import java.util.Map;

import us.bringardner.fsh.dap.base.BaseDapResponse;
import us.bringardner.fsh.dap.type.Scope;
import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * Response to `scopes` request.
 */
public class ScopesResponse extends BaseDapResponse {

	/**
	 * The scopes of the stack frame. If the array has length zero, there are no scopes available.
	 */
	private List<Scope> scopes;

	public List<Scope> getScopes() {
		return scopes;
	}

	public void setScopes(List<Scope> scopes) {
		this.scopes = scopes;
	}

	@Override
	protected void writeBody(Map<String, Object> body) {
		JsonValues.put(body, "scopes", scopes);
	}

	@Override
	protected void readBody(Map<String, Object> body) throws JsonException {
		scopes = JsonValues.list(body.get("scopes"), "body.scopes", Scope::fromJson);
	}

	@Override
	protected boolean bodyRequired() {
		return true;
	}

}
