package us.bringardner.fsh.dap.request;

import java.io.IOException;

import us.bringardner.fsh.dap.base.AbstractDapRequest;
import us.bringardner.parley.net.server.ICommandProcessor;
import us.bringardner.parley.net.server.IRequestContext;
import java.util.Map;
import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * This request is sent from the debug adapter to the client to start a new debug session of the same type as the caller.
 */
public class StartDebugging extends AbstractDapRequest {
	/**
	 *{"seq":1,"type":"request","command":"startDebugging","arguments":{"configuration":{},"request":"launch"}}
	 */

	private static final long serialVersionUID = 1L;
	public static final String NAME = "startDebugging";

	/**
	 * Arguments passed to the new debug session. The arguments must only contain properties understood by the `launch` or `attach` requests of the debug adapter and they must not contain any client-specific properties (e.g. `type`) or client-specific features (e.g. substitutable 'variables').
	 */
	private Map<String, Object> configuration;

	/**
	 * Hints whether output of the child sessions should be presented separately or merged with that of the parent session's.
	 */
	private String outputPresentation;

	/**
	 * Indicates whether the new debug session should be started with a `launch` or `attach` request.
	 */
	private String request;

	public StartDebugging() {
		super(NAME);
	}




	@Override
	public void execute(ICommandProcessor processor, IRequestContext context) throws IOException {
		throw new UnsupportedOperationException(NAME + " is not implemented");
	}

	public Map<String, Object> getConfiguration() {
		return configuration;
	}

	public void setConfiguration(Map<String, Object> configuration) {
		this.configuration = configuration;
	}

	public String getOutputPresentation() {
		return outputPresentation;
	}

	public void setOutputPresentation(String outputPresentation) {
		this.outputPresentation = outputPresentation;
	}

	public String getRequest() {
		return request;
	}

	public void setRequest(String request) {
		this.request = request;
	}

	@Override
	protected void writeBody(Map<String, Object> body) {
		JsonValues.put(body, "configuration", configuration);
		JsonValues.put(body, "outputPresentation", outputPresentation);
		JsonValues.put(body, "request", request);
	}

	@Override
	protected void readBody(Map<String, Object> body) throws JsonException {
		configuration = JsonValues.object(body.get("configuration"), "arguments.configuration");
		outputPresentation = JsonValues.string(body.get("outputPresentation"), "arguments.outputPresentation");
		request = JsonValues.string(body.get("request"), "arguments.request");
	}

	@Override
	protected boolean bodyRequired() {
		return true;
	}

}
