package us.bringardner.fsh.dap.response;

import java.util.List;
import java.util.Map;

import us.bringardner.fsh.dap.base.BaseDapResponse;
import us.bringardner.fsh.dap.type.Source;
import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * Response to `loadedSources` request.
 */
public class LoadedSourcesResponse extends BaseDapResponse {

	/**
	 * Set of loaded sources.
	 */
	private List<Source> sources;

	public List<Source> getSources() {
		return sources;
	}

	public void setSources(List<Source> sources) {
		this.sources = sources;
	}

	@Override
	protected void writeBody(Map<String, Object> body) {
		JsonValues.put(body, "sources", sources);
	}

	@Override
	protected void readBody(Map<String, Object> body) throws JsonException {
		sources = JsonValues.list(body.get("sources"), "body.sources", Source::fromJson);
	}

	@Override
	protected boolean bodyRequired() {
		return true;
	}

}
