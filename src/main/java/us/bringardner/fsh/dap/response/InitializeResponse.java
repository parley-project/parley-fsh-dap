package us.bringardner.fsh.dap.response;

import java.util.Map;

import us.bringardner.fsh.dap.base.BaseDapResponse;
import us.bringardner.fsh.dap.type.Capabilities;
import us.bringardner.parley.dap.json.JsonException;

/**
 * The capabilities of this debug adapter.
 */
public class InitializeResponse extends BaseDapResponse {

	private Capabilities capabilities;

	public Capabilities getCapabilities() {
		return capabilities;
	}

	public void setCapabilities(Capabilities capabilities) {
		this.capabilities = capabilities;
	}

	@Override
	@SuppressWarnings("unchecked")
	protected void writeBody(Map<String, Object> body) {
		if (capabilities != null) {
			body.putAll((Map<String, Object>) capabilities.toJson());
		}
	}

	@Override
	protected void readBody(Map<String, Object> body) throws JsonException {
		capabilities = Capabilities.fromJson(body.isEmpty() ? null : body, "body");
	}

}
