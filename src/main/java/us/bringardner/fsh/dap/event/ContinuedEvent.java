package us.bringardner.fsh.dap.event;

import java.util.Map;

import us.bringardner.fsh.dap.base.BaseEvent;
import us.bringardner.fsh.dap.protocol.JsonFields;
import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * The event indicates that the execution of the debuggee has continued.
 * Please note: a debug adapter is not expected to send this event in response to a request that implies that execution continues, e.g. `launch` or `continue`.
 * It is only necessary to send a `continued` event if there was no previous request that implied this.
 */
public class ContinuedEvent extends BaseEvent {

	/**
	 * The thread which was continued.
	 */
	private long threadId;

	/**
	 * If omitted or set to `true`, this event signals to the client that all threads have been resumed. The value `false` indicates that not all threads were resumed.
	 */
	private Boolean allThreadsContinued;

	/** The name of the event on the wire. */
	public static final String NAME = "continued";

	public ContinuedEvent() {
		super(NAME);
	}

	public long getThreadId() {
		return threadId;
	}

	public void setThreadId(long threadId) {
		this.threadId = threadId;
	}

	public Boolean getAllThreadsContinued() {
		return allThreadsContinued;
	}

	public void setAllThreadsContinued(Boolean allThreadsContinued) {
		this.allThreadsContinued = allThreadsContinued;
	}

	@Override
	protected void writeBody(Map<String, Object> body) {
		JsonValues.put(body, "threadId", threadId);
		JsonValues.put(body, "allThreadsContinued", allThreadsContinued);
	}

	@Override
	protected void readBody(Map<String, Object> body) throws JsonException {
		threadId = JsonFields.readRequiredLong(body.get("threadId"), "body.threadId");
		allThreadsContinued = JsonValues.bool(body.get("allThreadsContinued"), "body.allThreadsContinued");
	}

	@Override
	protected boolean bodyRequired() {
		return true;
	}

}
