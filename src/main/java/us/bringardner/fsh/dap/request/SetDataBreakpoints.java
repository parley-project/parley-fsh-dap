package us.bringardner.fsh.dap.request;

import java.io.IOException;
import us.bringardner.fsh.dap.server.DapProcessor;
import us.bringardner.fsh.dap.server.Debuggee;

import us.bringardner.fsh.dap.base.AbstractDapRequest;
import us.bringardner.parley.net.server.ICommandProcessor;
import us.bringardner.parley.net.server.IRequestContext;
import java.util.List;
import us.bringardner.fsh.dap.response.SetDataBreakpointsResponse;
import java.util.Map;
import us.bringardner.fsh.dap.type.DataBreakpoint;
import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * Replaces all existing data breakpoints with new data breakpoints.
 */
public class SetDataBreakpoints extends AbstractDapRequest {
	/**
	 *{"seq":1,"type":"request","command":"setDataBreakpoints","arguments":{"breakpoints":[{"dataId":"string"}]}}
	 */

	private static final long serialVersionUID = 1L;
	public static final String NAME = "setDataBreakpoints";

	/**
	 * The contents of this array replaces all existing data breakpoints. An empty array clears all data breakpoints.
	 */
	private List<DataBreakpoint> breakpoints;

	public SetDataBreakpoints() {
		super(NAME);
	}




	@Override
	public void execute(ICommandProcessor processor, IRequestContext context) throws IOException {
		DapProcessor dap = dapProcessor(processor);
		Debuggee debuggee = dap.getDebuggee();
		if( debuggee == null ) {
			dap.sendError(DapProcessor.ERROR_NOT_LAUNCHED, "notLaunched", "No program was launched.", true);
			return;
		}
		SetDataBreakpointsResponse response = new SetDataBreakpointsResponse();
		response.setRequest(this);
		response.setSuccess(true);
		response.setBreakpoints(debuggee.setDataBreakpoints(breakpoints));
		dap.send(response);
	}

	public List<DataBreakpoint> getBreakpoints() {
		return breakpoints;
	}

	public void setBreakpoints(List<DataBreakpoint> breakpoints) {
		this.breakpoints = breakpoints;
	}

	@Override
	protected void writeBody(Map<String, Object> body) {
		JsonValues.put(body, "breakpoints", breakpoints);
	}

	@Override
	protected void readBody(Map<String, Object> body) throws JsonException {
		breakpoints = JsonValues.list(body.get("breakpoints"), "arguments.breakpoints", DataBreakpoint::fromJson);
	}

	@Override
	protected boolean bodyRequired() {
		return true;
	}

}
