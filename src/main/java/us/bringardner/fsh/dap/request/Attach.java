package us.bringardner.fsh.dap.request;

import java.io.IOException;

import us.bringardner.fsh.dap.base.AbstractDapRequest;
import us.bringardner.fsh.dap.response.AttachResponse;
import us.bringardner.fsh.dap.server.DapProcessor;
import us.bringardner.fsh.dap.server.Debuggee;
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
 * The `attach` request is sent from the client to the debug adapter to attach to a debuggee that is already running.
 */
public class Attach extends AbstractDapRequest {
	/**
	 *{"seq":1,"type":"request","command":"attach","arguments":{}}
	 */

	private static final long serialVersionUID = 1L;
	public static final String NAME = "attach";

	private static final Set<String> KNOWN = new HashSet<>(Arrays.asList("__restart"));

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

	public Attach() {
		super(NAME);
	}




	@Override
	public void execute(ICommandProcessor processor, IRequestContext context) throws IOException {
		DapProcessor dap = dapProcessor(processor);
		if( dap.getDebuggee() != null ) {
			dap.sendError(DapProcessor.ERROR_ALREADY_LAUNCHED, "alreadyLaunched",
					"A program is already launched or attached in this session.", true);
			return;
		}
		us.bringardner.fsh.dap.server.DebuggeeHost host = dap.getHost();
		if( host == null ) {
			dap.sendError(DapProcessor.ERROR_NOTHING_TO_ATTACH, "nothingToAttach",
					"This adapter has no program to attach to; launch one.", true);
			return;
		}
		Object stopOnEntry = additionalProperties == null ? null : additionalProperties.get("stopOnEntry");
		if( stopOnEntry != null && !(stopOnEntry instanceof Boolean) ) {
			dap.sendError(DapProcessor.ERROR_INVALID_ARGUMENTS, "invalidArguments",
					"attach: 'stopOnEntry' must be true or false.", true);
			return;
		}
		Debuggee debuggee;
		try {
			debuggee = host.attach(dap);
		} catch (IllegalStateException e) {
			dap.sendError(DapProcessor.ERROR_DEBUGGER_ATTACHED, "debuggerAttached",
					"Another debugger is attached to the program.", true);
			return;
		}
		dap.setDebuggee(debuggee);
		// (a program that is running can't be stopped at its entry: the setting is for one waiting to start)
		if( stopOnEntry != null && !debuggee.isStarted() ) {
			debuggee.stopOnEntry((Boolean) stopOnEntry);
		}

		AttachResponse response = new AttachResponse();
		response.setRequest(this);
		response.setSuccess(true);
		dap.send(response);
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
		JsonValues.put(body, "__restart", restart);
		if (additionalProperties != null) {
			for (Map.Entry<String, Object> e : additionalProperties.entrySet()) {
				body.putIfAbsent(e.getKey(), e.getValue());
			}
		}
	}

	@Override
	protected void readBody(Map<String, Object> body) throws JsonException {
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
