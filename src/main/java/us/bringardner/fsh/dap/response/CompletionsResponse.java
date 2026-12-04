package us.bringardner.fsh.dap.response;

import java.util.List;
import java.util.Map;

import us.bringardner.fsh.dap.base.BaseDapResponse;
import us.bringardner.fsh.dap.type.CompletionItem;
import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * Response to `completions` request.
 */
public class CompletionsResponse extends BaseDapResponse {

	/**
	 * The possible completions for .
	 */
	private List<CompletionItem> targets;

	public List<CompletionItem> getTargets() {
		return targets;
	}

	public void setTargets(List<CompletionItem> targets) {
		this.targets = targets;
	}

	@Override
	protected void writeBody(Map<String, Object> body) {
		JsonValues.put(body, "targets", targets);
	}

	@Override
	protected void readBody(Map<String, Object> body) throws JsonException {
		targets = JsonValues.list(body.get("targets"), "body.targets", CompletionItem::fromJson);
	}

	@Override
	protected boolean bodyRequired() {
		return true;
	}

}
