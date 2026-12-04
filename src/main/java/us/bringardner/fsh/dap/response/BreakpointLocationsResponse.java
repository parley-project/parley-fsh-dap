package us.bringardner.fsh.dap.response;

import java.util.List;
import java.util.Map;

import us.bringardner.fsh.dap.base.BaseDapResponse;
import us.bringardner.fsh.dap.type.BreakpointLocation;
import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * Response to `breakpointLocations` request.
 * Contains possible locations for source breakpoints.
 */
public class BreakpointLocationsResponse extends BaseDapResponse {

	/**
	 * Sorted set of possible breakpoint locations.
	 */
	private List<BreakpointLocation> breakpoints;

	public List<BreakpointLocation> getBreakpoints() {
		return breakpoints;
	}

	public void setBreakpoints(List<BreakpointLocation> breakpoints) {
		this.breakpoints = breakpoints;
	}

	@Override
	protected void writeBody(Map<String, Object> body) {
		JsonValues.put(body, "breakpoints", breakpoints);
	}

	@Override
	protected void readBody(Map<String, Object> body) throws JsonException {
		breakpoints = JsonValues.list(body.get("breakpoints"), "body.breakpoints", BreakpointLocation::fromJson);
	}

	@Override
	protected boolean bodyRequired() {
		return true;
	}

}
