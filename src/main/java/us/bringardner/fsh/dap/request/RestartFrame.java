package us.bringardner.fsh.dap.request;

import java.io.IOException;

import us.bringardner.fsh.dap.base.AbstractDapRequest;
import us.bringardner.parley.net.server.ICommandProcessor;
import us.bringardner.parley.net.server.IRequestContext;
import java.util.Map;
import us.bringardner.fsh.dap.protocol.JsonFields;
import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * The request restarts execution of the specified stack frame.
 */
public class RestartFrame extends AbstractDapRequest {
	/**
	 *{"seq":1,"type":"request","command":"restartFrame","arguments":{"frameId":1}}
	 */

	private static final long serialVersionUID = 1L;
	public static final String NAME = "restartFrame";

	/**
	 * Restart the stack frame identified by `frameId`. The `frameId` must have been obtained in the current suspended state. See 'Lifetime of Object References' in the Overview section for details.
	 */
	private long frameId;

	public RestartFrame() {
		super(NAME);
	}




	@Override
	public void execute(ICommandProcessor processor, IRequestContext context) throws IOException {
		throw new UnsupportedOperationException(NAME + " is not implemented");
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
