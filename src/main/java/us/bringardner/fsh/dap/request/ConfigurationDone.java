package us.bringardner.fsh.dap.request;

import java.io.IOException;
import java.util.Map;

import us.bringardner.fsh.dap.base.AbstractDapRequest;
import us.bringardner.fsh.dap.response.ConfigurationDoneResponse;
import us.bringardner.fsh.dap.server.Debuggee;
import us.bringardner.fsh.dap.server.DapProcessor;
import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.net.server.ICommandProcessor;
import us.bringardner.parley.net.server.IRequestContext;

/**
 * This request indicates that the client has finished initialization of the debug adapter.
 */
public class ConfigurationDone extends AbstractDapRequest {
	/**
	 *{"seq":1,"type":"request","command":"configurationDone"}
	 */

	private static final long serialVersionUID = 1L;
	public static final String NAME = "configurationDone";


	public ConfigurationDone() {
		super(NAME);
	}




	/**
	 * The client has set what it wanted to (its breakpoints, after `initialized`): answers, then
	 * starts the script `launch` prepared. The answer goes first, so the script's events follow it.
	 */
	@Override
	public void execute(ICommandProcessor processor, IRequestContext context) throws IOException {
		DapProcessor dap = dapProcessor(processor);
		Debuggee debuggee = dap.getDebuggee();
		if( debuggee == null ) {
			dap.sendError(DapProcessor.ERROR_NOT_LAUNCHED, "notLaunched",
					"configurationDone needs a launch request first.", true);
			return;
		}
		if( debuggee.isHosted() && debuggee.isStarted() ) {
			// the host started it (or an earlier debugger's configurationDone did): nothing to start
			ConfigurationDoneResponse running = new ConfigurationDoneResponse();
			running.setRequest(this);
			running.setSuccess(true);
			dap.send(running);
			return;
		}
		if( debuggee.isStarted() ) {
			dap.sendError(DapProcessor.ERROR_ALREADY_STARTED, "alreadyStarted",
					"The program was already started by an earlier configurationDone.", true);
			return;
		}

		ConfigurationDoneResponse response = new ConfigurationDoneResponse();
		response.setRequest(this);
		response.setSuccess(true);
		dap.send(response);
		debuggee.start();
	}

	@Override
	protected void writeBody(Map<String, Object> body) {
	}

	@Override
	protected void readBody(Map<String, Object> body) throws JsonException {
	}

}
