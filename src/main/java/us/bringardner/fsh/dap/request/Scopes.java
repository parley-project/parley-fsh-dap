package us.bringardner.fsh.dap.request;

import us.bringardner.fsh.dap.server.DapProcessor;
import us.bringardner.fsh.dap.server.Debuggee;
import us.bringardner.fsh.dap.response.ScopesResponse;
import us.bringardner.fsh.dap.type.Scope;
import java.util.List;
import java.io.IOException;

import us.bringardner.fsh.dap.base.AbstractDapRequest;
import us.bringardner.parley.net.server.ICommandProcessor;
import us.bringardner.parley.net.server.IRequestContext;
import java.util.Map;
import us.bringardner.fsh.dap.protocol.JsonFields;
import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * The request returns the variable scopes for a given stack frame ID.
 */
public class Scopes extends AbstractDapRequest {
	/**
	 *{"seq":1,"type":"request","command":"scopes","arguments":{"frameId":1}}
	 */

	private static final long serialVersionUID = 1L;
	public static final String NAME = "scopes";

	/**
	 * Retrieve the scopes for the stack frame identified by `frameId`. The `frameId` must have been obtained in the current suspended state. See 'Lifetime of Object References' in the Overview section for details.
	 */
	private long frameId;

	public Scopes() {
		super(NAME);
	}




	@Override
	public void execute(ICommandProcessor processor, IRequestContext context) throws IOException {
		DapProcessor dap = dapProcessor(processor);
		Debuggee debuggee = dap.requireStopped(Debuggee.THREAD_ID);
		if( debuggee == null ) {
			return;
		}
		List<Scope> scopes = debuggee.getStop().scopes(frameId);
		if( scopes == null ) {
			dap.sendError(DapProcessor.ERROR_INVALID_ARGUMENTS, "invalidArguments", "There is no frame "+frameId+".", true);
			return;
		}
		ScopesResponse response = new ScopesResponse();
		response.setRequest(this);
		response.setSuccess(true);
		response.setScopes(scopes);
		dap.send(response);
	}

	public long getFrameId() {
		return frameId;
	}

	public void setFrameId(long frameId) {
		this.frameId = frameId;
	}

	@Override
	protected void writeBody(Map<String, Object> body) {
		JsonValues.put(body, "frameId", frameId);
	}

	@Override
	protected void readBody(Map<String, Object> body) throws JsonException {
		frameId = JsonFields.readRequiredLong(body.get("frameId"), "arguments.frameId");
	}

	@Override
	protected boolean bodyRequired() {
		return true;
	}

}
