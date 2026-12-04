package us.bringardner.fsh.dap.request;

import java.io.IOException;

import us.bringardner.fsh.dap.base.AbstractDapRequest;
import us.bringardner.parley.net.server.ICommandProcessor;
import us.bringardner.parley.net.server.IRequestContext;
import java.util.List;
import java.util.Map;
import us.bringardner.fsh.dap.type.FunctionBreakpoint;
import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * Replaces all existing function breakpoints with new function breakpoints.
 */
public class SetFunctionBreakpoints extends AbstractDapRequest {
	/**
	 *{"seq":1,"type":"request","command":"setFunctionBreakpoints","arguments":{"breakpoints":[{"name":"string"}]}}
	 */

	private static final long serialVersionUID = 1L;
	public static final String NAME = "setFunctionBreakpoints";

	/**
	 * The function names of the breakpoints.
	 */
	private List<FunctionBreakpoint> breakpoints;

	public SetFunctionBreakpoints() {
		super(NAME);
	}




	@Override
	public void execute(ICommandProcessor processor, IRequestContext context) throws IOException {
		throw new UnsupportedOperationException(NAME + " is not implemented");
	}

	public List<FunctionBreakpoint> getBreakpoints() {
		return breakpoints;
	}

	public void setBreakpoints(List<FunctionBreakpoint> breakpoints) {
		this.breakpoints = breakpoints;
	}

	@Override
	protected void writeBody(Map<String, Object> body) {
		JsonValues.put(body, "breakpoints", breakpoints);
	}

	@Override
	protected void readBody(Map<String, Object> body) throws JsonException {
		breakpoints = JsonValues.list(body.get("breakpoints"), "arguments.breakpoints", FunctionBreakpoint::fromJson);
	}

	@Override
	protected boolean bodyRequired() {
		return true;
	}

}
