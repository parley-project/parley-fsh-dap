package us.bringardner.fsh.dap.request;

import java.io.IOException;
import java.util.Map;

import us.bringardner.fsh.dap.base.AbstractDapRequest;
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
		throw new UnsupportedOperationException(NAME + " is not implemented");
	}

	@Override
	protected void writeBody(Map<String, Object> body) {
	}

	@Override
	protected void readBody(Map<String, Object> body) throws JsonException {
	}

}
