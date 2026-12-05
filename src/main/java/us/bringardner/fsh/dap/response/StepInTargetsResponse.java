package us.bringardner.fsh.dap.response;

import java.util.List;
import java.util.Map;

import us.bringardner.fsh.dap.base.BaseDapResponse;
import us.bringardner.fsh.dap.type.StepInTarget;
import us.bringardner.parley.json.JsonException;
import us.bringardner.parley.json.PlainJson;

/**
 * Response to `stepInTargets` request.
 */
public class StepInTargetsResponse extends BaseDapResponse {

	/**
	 * The possible step-in targets of the specified source location.
	 */
	private List<StepInTarget> targets;

	public List<StepInTarget> getTargets() {
		return targets;
	}

	public void setTargets(List<StepInTarget> targets) {
		this.targets = targets;
	}

	@Override
	protected void writeBody(Map<String, Object> body) {
		PlainJson.put(body, "targets", targets);
	}

	@Override
	protected void readBody(Map<String, Object> body) throws JsonException {
		targets = PlainJson.list(body.get("targets"), "body.targets", StepInTarget::fromJson);
	}

	@Override
	protected boolean bodyRequired() {
		return true;
	}

}
