package us.bringardner.fsh.dap.response;

import java.util.List;
import java.util.Map;

import us.bringardner.fsh.dap.base.BaseDapResponse;
import us.bringardner.fsh.dap.type.GotoTarget;
import us.bringardner.parley.json.JsonException;
import us.bringardner.parley.json.PlainJson;

/**
 * Response to `gotoTargets` request.
 */
public class GotoTargetsResponse extends BaseDapResponse {

	/**
	 * The possible goto targets of the specified location.
	 */
	private List<GotoTarget> targets;

	public List<GotoTarget> getTargets() {
		return targets;
	}

	public void setTargets(List<GotoTarget> targets) {
		this.targets = targets;
	}

	@Override
	protected void writeBody(Map<String, Object> body) {
		PlainJson.put(body, "targets", targets);
	}

	@Override
	protected void readBody(Map<String, Object> body) throws JsonException {
		targets = PlainJson.list(body.get("targets"), "body.targets", GotoTarget::fromJson);
	}

	@Override
	protected boolean bodyRequired() {
		return true;
	}

}
