package us.bringardner.fsh.dap.response;

import java.util.Map;

import us.bringardner.fsh.dap.base.BaseDapResponse;
import us.bringardner.parley.json.JsonException;
import us.bringardner.parley.json.PlainJson;

/**
 * Response to `continue` request.
 */
public class ContinueResponse extends BaseDapResponse {

	/**
	 * If omitted or set to `true`, this response signals to the client that all threads have been resumed. The value `false` indicates that not all threads were resumed.
	 */
	private Boolean allThreadsContinued;

	public Boolean getAllThreadsContinued() {
		return allThreadsContinued;
	}

	public void setAllThreadsContinued(Boolean allThreadsContinued) {
		this.allThreadsContinued = allThreadsContinued;
	}

	@Override
	protected void writeBody(Map<String, Object> body) {
		PlainJson.put(body, "allThreadsContinued", allThreadsContinued);
	}

	@Override
	protected void readBody(Map<String, Object> body) throws JsonException {
		allThreadsContinued = PlainJson.bool(body.get("allThreadsContinued"), "body.allThreadsContinued");
	}

	@Override
	protected boolean bodyRequired() {
		return true;
	}

}
