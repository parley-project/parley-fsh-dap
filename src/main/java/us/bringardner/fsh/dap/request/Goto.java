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
 * The request sets the location where the debuggee will continue to run.
 */
public class Goto extends AbstractDapRequest {
	/**
	 *{"seq":1,"type":"request","command":"goto","arguments":{"threadId":1,"targetId":1}}
	 */

	private static final long serialVersionUID = 1L;
	public static final String NAME = "goto";

	/**
	 * Set the goto target for this thread.
	 */
	private long threadId;

	/**
	 * The location where the debuggee will continue to run.
	 */
	private long targetId;

	public Goto() {
		super(NAME);
	}




	@Override
	public void execute(ICommandProcessor processor, IRequestContext context) throws IOException {
		throw new UnsupportedOperationException(NAME + " is not implemented");
	}

	public long getThreadId() {
		return threadId;
	}

	public void setThreadId(long threadId) {
		this.threadId = threadId;
	}

	public long getTargetId() {
		return targetId;
	}

	public void setTargetId(long targetId) {
		this.targetId = targetId;
	}

	@Override
	protected void writeBody(Map<String, Object> body) {
		JsonValues.put(body, "threadId", threadId);
		JsonValues.put(body, "targetId", targetId);
	}

	@Override
	protected void readBody(Map<String, Object> body) throws JsonException {
		threadId = JsonFields.readRequiredLong(body.get("threadId"), "arguments.threadId");
		targetId = JsonFields.readRequiredLong(body.get("targetId"), "arguments.targetId");
	}

	@Override
	protected boolean bodyRequired() {
		return true;
	}

}
