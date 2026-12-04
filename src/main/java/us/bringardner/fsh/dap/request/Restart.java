package us.bringardner.fsh.dap.request;

import java.io.IOException;

import us.bringardner.fsh.dap.base.AbstractDapRequest;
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
		throw new UnsupportedOperationException(NAME + " is not implemented");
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
