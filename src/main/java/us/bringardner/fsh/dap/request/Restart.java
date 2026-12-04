package us.bringardner.fsh.dap.request;

import java.io.IOException;

import us.bringardner.fsh.dap.base.AbstractDapRequest;
import us.bringardner.fsh.dap.response.RestartResponse;
import us.bringardner.fsh.dap.server.DapProcessor;
import us.bringardner.fsh.dap.server.Debuggee;
import us.bringardner.fsh.dap.server.LaunchSettings;
import us.bringardner.parley.net.server.ICommandProcessor;
import us.bringardner.parley.net.server.IRequestContext;
import java.util.Map;
import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * Restarts a debug session. Clients should only call this request if the corresponding capability `supportsRestartRequest` is true.
 */
public class Restart extends AbstractDapRequest {
	/**
	 *{"seq":1,"type":"request","command":"restart"}
	 */

	private static final long serialVersionUID = 1L;
	public static final String NAME = "restart";

	/**
	 * The latest version of the `launch` or `attach` configuration.
	 */
	private Object arguments;

	public Restart() {
		super(NAME);
	}




	@Override
	public void execute(ICommandProcessor processor, IRequestContext context) throws IOException {
		DapProcessor dap = dapProcessor(processor);
		if( dap.getHost() != null ) {
			restartHosted(dap);
			return;
		}
		Debuggee old = dap.getDebuggee();
		if( old == null ) {
			dap.sendError(DapProcessor.ERROR_NOT_LAUNCHED, "notLaunched", "No program was launched.", true);
			return;
		}
		LaunchSettings settings;
		try {
			settings = old.getSettings().fresh();
		} catch (LaunchSettings.Invalid e) {
			dap.sendError(DapProcessor.ERROR_INVALID_ARGUMENTS, "invalidArguments", e.getMessage(), true);
			return;
		}
		// the old script ends without an event: to the client the session goes on
		old.close();
		Debuggee next = new Debuggee(dap, settings);
		next.inherit(old);
		dap.setDebuggee(next);

		RestartResponse response = new RestartResponse();
		response.setRequest(this);
		response.setSuccess(true);
		dap.send(response);
		next.start();
	}

	/** The script a host made: the host makes it again, on its console, and the debugger goes on with that. */
	private void restartHosted(DapProcessor dap) throws IOException {
		Debuggee old = dap.getDebuggee();
		if( old == null ) {
			dap.sendError(DapProcessor.ERROR_NOT_LAUNCHED, "notLaunched", "No program is attached.", true);
			return;
		}
		Debuggee next;
		try {
			next = dap.getHost().restart(dap);
		} catch (LaunchSettings.Invalid e) {
			dap.sendError(DapProcessor.ERROR_INVALID_ARGUMENTS, "invalidArguments", e.getMessage(), true);
			return;
		} catch (IllegalStateException e) {
			dap.sendError(DapProcessor.ERROR_CANNOT_RESTART, "cannotRestart", e.getMessage(), true);
			return;
		}
		dap.setDebuggee(next);
		// the old script ends without an event: to the debugger the session goes on
		old.close();
		RestartResponse response = new RestartResponse();
		response.setRequest(this);
		response.setSuccess(true);
		dap.send(response);
		next.start();
	}

	public Object getArguments() {
		return arguments;
	}

	public void setArguments(Object arguments) {
		this.arguments = arguments;
	}

	@Override
	protected void writeBody(Map<String, Object> body) {
		JsonValues.put(body, "arguments", arguments);
	}

	@Override
	protected void readBody(Map<String, Object> body) throws JsonException {
		arguments = JsonValues.any(body.get("arguments"), "arguments.arguments");
	}

}
