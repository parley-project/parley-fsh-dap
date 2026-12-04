package us.bringardner.fsh.dap.request;

import java.io.IOException;

import us.bringardner.fsh.dap.base.AbstractDapRequest;
import us.bringardner.fsh.dap.server.DapProcessor;
import us.bringardner.fsh.dap.server.Debuggee;
import us.bringardner.fsh.dap.response.DisconnectResponse;
import us.bringardner.parley.net.server.ICommandProcessor;
import us.bringardner.parley.net.server.IRequestContext;
import java.util.Map;
import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * The `disconnect` request asks the debug adapter to disconnect from the debuggee (thus ending the debug session) and then to shut down itself (the debug adapter).
 */
public class Disconnect extends AbstractDapRequest {
	/**
	 *{"seq":1,"type":"request","command":"disconnect"}
	 */

	private static final long serialVersionUID = 1L;
	public static final String NAME = "disconnect";

	/**
	 * A value of true indicates that this `disconnect` request is part of a restart sequence.
	 */
	private Boolean restart;

	/**
	 * Indicates whether the debuggee should be terminated when the debugger is disconnected.
	 * If unspecified, the debug adapter is free to do whatever it thinks is best.
	 * The attribute is only honored by a debug adapter if the corresponding capability `supportTerminateDebuggee` is true.
	 */
	private Boolean terminateDebuggee;

	/**
	 * Indicates whether the debuggee should stay suspended when the debugger is disconnected.
	 * If unspecified, the debuggee should resume execution.
	 * The attribute is only honored by a debug adapter if the corresponding capability `supportSuspendDebuggee` is true.
	 */
	private Boolean suspendDebuggee;

	public Disconnect() {
		super(NAME);
	}




	/**
	 * Answers, then ends the session: the client has said it is done, so the adapter closes the
	 * connection. A script still running is stopped (and no more events are sent for it).
	 * `restart`, `terminateDebuggee` and `suspendDebuggee` change nothing yet: the adapter always
	 * stops the script it launched.
	 */
	@Override
	public void execute(ICommandProcessor processor, IRequestContext context) throws IOException {
		DapProcessor dap = dapProcessor(processor);
		DisconnectResponse response = new DisconnectResponse();
		response.setRequest(this);
		response.setSuccess(true);
		dap.send(response);
		Debuggee debuggee = dap.getDebuggee();
		if( debuggee != null ) {
			if( debuggee.isHosted() && dap.getHost() != null ) {
				// (as DAP says: an attached program goes on unless the debugger asks to end it)
				if( terminateDebuggee != null && terminateDebuggee ) {
					debuggee.terminate();
				}
				dap.getHost().release(dap);
			} else {
				debuggee.close();
			}
		}
		dap.endSession();
	}

	public Boolean getRestart() {
		return restart;
	}

	public void setRestart(Boolean restart) {
		this.restart = restart;
	}

	public Boolean getTerminateDebuggee() {
		return terminateDebuggee;
	}

	public void setTerminateDebuggee(Boolean terminateDebuggee) {
		this.terminateDebuggee = terminateDebuggee;
	}

	public Boolean getSuspendDebuggee() {
		return suspendDebuggee;
	}

	public void setSuspendDebuggee(Boolean suspendDebuggee) {
		this.suspendDebuggee = suspendDebuggee;
	}

	@Override
	protected void writeBody(Map<String, Object> body) {
		JsonValues.put(body, "restart", restart);
		JsonValues.put(body, "terminateDebuggee", terminateDebuggee);
		JsonValues.put(body, "suspendDebuggee", suspendDebuggee);
	}

	@Override
	protected void readBody(Map<String, Object> body) throws JsonException {
		restart = JsonValues.bool(body.get("restart"), "arguments.restart");
		terminateDebuggee = JsonValues.bool(body.get("terminateDebuggee"), "arguments.terminateDebuggee");
		suspendDebuggee = JsonValues.bool(body.get("suspendDebuggee"), "arguments.suspendDebuggee");
	}

}
