package us.bringardner.fsh.dap.response;

import java.util.List;
import java.util.Map;

import us.bringardner.fsh.dap.base.BaseDapResponse;
import us.bringardner.fsh.dap.type.Breakpoint;
import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * Response to `setFunctionBreakpoints` request.
 * Returned is information about each breakpoint created by this request.
 */
public class SetFunctionBreakpointsResponse extends BaseDapResponse {

	/**
	 * Information about the breakpoints. The array elements correspond to the elements of the `breakpoints` array.
	 */
	private List<Breakpoint> breakpoints;

	public List<Breakpoint> getBreakpoints() {
		return breakpoints;
	}

	public void setBreakpoints(List<Breakpoint> breakpoints) {
		this.breakpoints = breakpoints;
	}

	@Override
	protected void writeBody(Map<String, Object> body) {
		JsonValues.put(body, "breakpoints", breakpoints);
	}

	@Override
	protected void readBody(Map<String, Object> body) throws JsonException {
		breakpoints = JsonValues.list(body.get("breakpoints"), "body.breakpoints", Breakpoint::fromJson);
	}

	@Override
	protected boolean bodyRequired() {
		return true;
	}

}
