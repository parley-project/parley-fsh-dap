package us.bringardner.fsh.dap.request;

import java.io.IOException;

import us.bringardner.fsh.dap.base.AbstractDapRequest;
import us.bringardner.fsh.dap.response.TerminateResponse;
import us.bringardner.fsh.dap.server.Debuggee;
import us.bringardner.fsh.dap.server.DapProcessor;
import us.bringardner.parley.net.server.ICommandProcessor;
import us.bringardner.parley.net.server.IRequestContext;
import java.util.Map;
import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * The `terminate` request is sent from the client to the debug adapter in order to shut down the debuggee gracefully. Clients should only call this request if the capability `supportsTerminateRequest` is true.
 */
public class Terminate extends AbstractDapRequest {
	/**
	 *{"seq":1,"type":"request","command":"terminate"}
	 */

	private static final long serialVersionUID = 1L;
	public static final String NAME = "terminate";

	/**
	 * A value of true indicates that this `terminate` request is part of a restart sequence.
	 */
	private Boolean restart;

	public Terminate() {
		super(NAME);
	}




	/**
	 * Stops the script and answers. The end of the script is told as it always is, with `exited`
	 * and `terminated`. There is an error response if no script is running.
	 */
	@Override
	public void execute(ICommandProcessor processor, IRequestContext context) throws IOException {
		DapProcessor dap = dapProcessor(processor);
		Debuggee debuggee = dap.getDebuggee();
		if( debuggee == null || !debuggee.terminate() ) {
			dap.sendError(DapProcessor.ERROR_NOT_RUNNING, "notRunning", "No program is running.", true);
			return;
		}

		TerminateResponse response = new TerminateResponse();
		response.setRequest(this);
		response.setSuccess(true);
		dap.send(response);
	}

	public Boolean getRestart() {
		return restart;
	}

	public void setRestart(Boolean restart) {
		this.restart = restart;
	}

	@Override
	protected void writeBody(Map<String, Object> body) {
		JsonValues.put(body, "restart", restart);
	}

	@Override
	protected void readBody(Map<String, Object> body) throws JsonException {
		restart = JsonValues.bool(body.get("restart"), "arguments.restart");
	}

}
