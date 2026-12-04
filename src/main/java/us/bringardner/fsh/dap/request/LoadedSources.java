package us.bringardner.fsh.dap.request;

import java.io.IOException;
import java.util.Map;

import java.util.ArrayList;
import java.util.List;

import us.bringardner.fsh.dap.base.AbstractDapRequest;
import us.bringardner.fsh.dap.response.LoadedSourcesResponse;
import us.bringardner.fsh.dap.server.DapProcessor;
import us.bringardner.fsh.dap.server.Debuggee;
import us.bringardner.fsh.dap.type.Source;
import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.net.server.ICommandProcessor;
import us.bringardner.parley.net.server.IRequestContext;

/**
 * Retrieves the set of all sources currently loaded by the debugged process.
 */
public class LoadedSources extends AbstractDapRequest {
	/**
	 *{"seq":1,"type":"request","command":"loadedSources"}
	 */

	private static final long serialVersionUID = 1L;
	public static final String NAME = "loadedSources";


	public LoadedSources() {
		super(NAME);
	}




	@Override
	public void execute(ICommandProcessor processor, IRequestContext context) throws IOException {
		DapProcessor dap = dapProcessor(processor);
		// the script is the only source there is (before `attach` it is the host's)
		Debuggee debuggee = dap.getVisibleDebuggee();
		List<Source> sources = new ArrayList<>();
		if( debuggee != null ) {
			sources.add(debuggee.getSource());
		}
		LoadedSourcesResponse response = new LoadedSourcesResponse();
		response.setRequest(this);
		response.setSuccess(true);
		response.setSources(sources);
		dap.send(response);
	}

	@Override
	protected void writeBody(Map<String, Object> body) {
	}

	@Override
	protected void readBody(Map<String, Object> body) throws JsonException {
	}

}
