package us.bringardner.fsh.dap.event;

import java.util.Map;

import us.bringardner.fsh.dap.base.BaseEvent;
import us.bringardner.fsh.dap.protocol.JsonFields;
import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * The event indicates that a thread has started or exited.
 */
public class ThreadEvent extends BaseEvent {

	/**
	 * The reason for the event.
	 */
	private String reason;

	/**
	 * The identifier of the thread.
	 */
	private long threadId;

	/** The name of the event on the wire. */
	public static final String NAME = "thread";

	public ThreadEvent() {
		super(NAME);
	}

	public String getReason() {
		return reason;
	}

	public void setReason(String reason) {
		this.reason = reason;
	}

	public long getThreadId() {
		return threadId;
	}

	public void setThreadId(long threadId) {
		this.threadId = threadId;
	}

	@Override
	protected void writeBody(Map<String, Object> body) {
		JsonValues.put(body, "reason", reason);
		JsonValues.put(body, "threadId", threadId);
	}

	@Override
	protected void readBody(Map<String, Object> body) throws JsonException {
		reason = JsonValues.string(body.get("reason"), "body.reason");
		threadId = JsonFields.readRequiredLong(body.get("threadId"), "body.threadId");
	}

	@Override
	protected boolean bodyRequired() {
		return true;
	}

}
