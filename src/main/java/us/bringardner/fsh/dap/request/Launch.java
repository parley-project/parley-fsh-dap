package us.bringardner.fsh.dap.request;

import java.io.IOException;

import us.bringardner.fsh.dap.base.AbstractDapRequest;
import us.bringardner.fsh.dap.response.LaunchResponse;
import us.bringardner.fsh.dap.server.Debuggee;
import us.bringardner.fsh.dap.server.DapProcessor;
import us.bringardner.fsh.dap.server.LaunchSettings;
import us.bringardner.parley.net.server.ICommandProcessor;
import us.bringardner.parley.net.server.IRequestContext;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * This launch request is sent from the client to the debug adapter to start the debuggee with or without debugging (if `noDebug` is true).
 */
public class Launch extends AbstractDapRequest {
	/**
	 *{"seq":1,"type":"request","command":"launch","arguments":{}}
	 */

	private static final long serialVersionUID = 1L;
	public static final String NAME = "launch";

	private static final Set<String> KNOWN = new HashSet<>(Arrays.asList("noDebug", "__restart"));

	/**
	 * If true, the launch request should launch the program without enabling debugging.
	 */
	private Boolean noDebug;

	/**
	 * Arbitrary data from the previous, restarted session.
	 * The data is sent as the `restart` attribute of the `terminated` event.
	 * The client should leave the data intact.
	 * JSON name: "__restart"
	 */
	private Object restart;

	/**
	 * Implementation specific attributes that are not defined by the schema. They are kept as received and written back unchanged.
	 */
	private Map<String, Object> additionalProperties;

	public Launch() {
		super(NAME);
	}




	/**
	 * Checks the arguments (see {@link LaunchSettings}), reads the script and answers. The script
	 * does not run yet: it starts at `configurationDone`, after the client has set its
	 * breakpoints. An error response says why the script can't be launched.
	 */
	@Override
	public void execute(ICommandProcessor processor, IRequestContext context) throws IOException {
		DapProcessor dap = dapProcessor(processor);
		if( dap.getHost() != null ) {
			dap.sendError(DapProcessor.ERROR_USE_ATTACH, "useAttach",
					"This adapter debugs a program that was started with it: attach to it.", true);
			return;
		}
		if( dap.getDebuggee() != null ) {
			dap.sendError(DapProcessor.ERROR_ALREADY_LAUNCHED, "alreadyLaunched",
					"A program was already launched in this session.", true);
			return;
		}

		LaunchSettings settings;
		try {
			settings = LaunchSettings.from(this);
		} catch (LaunchSettings.Invalid e) {
			dap.sendError(DapProcessor.ERROR_INVALID_ARGUMENTS, "invalidArguments", e.getMessage(), true);
			return;
		}
		dap.setDebuggee(new Debuggee(dap, settings));

		LaunchResponse response = new LaunchResponse();
		response.setRequest(this);
		response.setSuccess(true);
		dap.send(response);
	}

	public Boolean getNoDebug() {
		return noDebug;
	}

	public void setNoDebug(Boolean noDebug) {
		this.noDebug = noDebug;
	}

	public Object getRestart() {
		return restart;
	}

	public void setRestart(Object restart) {
		this.restart = restart;
	}

	public Map<String, Object> getAdditionalProperties() {
		return additionalProperties;
	}

	public void setAdditionalProperties(Map<String, Object> additionalProperties) {
		this.additionalProperties = additionalProperties;
	}

	@Override
	protected void writeBody(Map<String, Object> body) {
		JsonValues.put(body, "noDebug", noDebug);
		JsonValues.put(body, "__restart", restart);
		if (additionalProperties != null) {
			for (Map.Entry<String, Object> e : additionalProperties.entrySet()) {
				body.putIfAbsent(e.getKey(), e.getValue());
			}
		}
	}

	@Override
	protected void readBody(Map<String, Object> body) throws JsonException {
		noDebug = JsonValues.bool(body.get("noDebug"), "arguments.noDebug");
		restart = JsonValues.any(body.get("__restart"), "arguments.__restart");
		Map<String, Object> extra = new LinkedHashMap<>(body);
		KNOWN.forEach(extra::remove);
		additionalProperties = extra.isEmpty() ? null : extra;
	}

	@Override
	protected boolean bodyRequired() {
		return true;
	}

}
