package us.bringardner.fsh.dap.response;

import java.util.Map;

import us.bringardner.fsh.dap.base.BaseDapResponse;
import us.bringardner.fsh.dap.type.Message;
import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * On error (whenever `success` is false), the body can provide more details.
 */
public class ErrorResponse extends BaseDapResponse {

	/**
	 * A structured error message.
	 */
	private Message error;

	public Message getError() {
		return error;
	}

	public void setError(Message error) {
		this.error = error;
	}

	@Override
	protected void writeBody(Map<String, Object> body) {
		JsonValues.put(body, "error", error);
	}

	@Override
	protected void readBody(Map<String, Object> body) throws JsonException {
		error = Message.fromJson(body.get("error"), "body.error");
	}

	@Override
	protected boolean bodyRequired() {
		return true;
	}

}
