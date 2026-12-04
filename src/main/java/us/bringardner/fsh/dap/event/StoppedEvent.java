package us.bringardner.fsh.dap.event;

import java.util.List;
import java.util.Map;

import us.bringardner.fsh.dap.base.BaseEvent;
import us.bringardner.fsh.dap.protocol.JsonFields;
import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * The event indicates that the execution of the debuggee has stopped due to some condition.
 * This can be caused by a breakpoint previously set, a stepping request has completed, by executing a debugger statement etc.
 */
public class StoppedEvent extends BaseEvent {

	/**
	 * The reason for the event.
	 * For backward compatibility this string is shown in the UI if the `description` attribute is missing (but it must not be translated).
	 */
	private String reason;

	/**
	 * The full reason for the event, e.g. 'Paused on exception'. This string is shown in the UI as is and can be translated.
	 */
	private String description;

	/**
	 * The thread which was stopped.
	 */
	private Long threadId;

	/**
	 * A value of true hints to the client that this event should not change the focus.
	 */
	private Boolean preserveFocusHint;

	/**
	 * Additional information. E.g. if reason is `exception`, text contains the exception name. This string is shown in the UI.
	 */
	private String text;

	/**
	 * If `allThreadsStopped` is true, a debug adapter can announce that all threads have stopped.
	 * - The client should use this information to enable that all threads can be expanded to access their stacktraces.
	 * - If the attribute is missing or false, only the thread with the given `threadId` can be expanded.
	 */
	private Boolean allThreadsStopped;

	/**
	 * Ids of the breakpoints that triggered the event. In most cases there is only a single breakpoint but here are some examples for multiple breakpoints:
	 * - Different types of breakpoints map to the same location.
	 * - Multiple source breakpoints get collapsed to the same instruction by the compiler/runtime.
	 * - Multiple function breakpoints with different function names map to the same location.
	 */
	private List<Long> hitBreakpointIds;

	/** The name of the event on the wire. */
	public static final String NAME = "stopped";

	public StoppedEvent() {
		super(NAME);
	}

	public String getReason() {
		return reason;
	}

	public void setReason(String reason) {
		this.reason = reason;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public Long getThreadId() {
		return threadId;
	}

	public void setThreadId(Long threadId) {
		this.threadId = threadId;
	}

	public Boolean getPreserveFocusHint() {
		return preserveFocusHint;
	}

	public void setPreserveFocusHint(Boolean preserveFocusHint) {
		this.preserveFocusHint = preserveFocusHint;
	}

	public String getText() {
		return text;
	}

	public void setText(String text) {
		this.text = text;
	}

	public Boolean getAllThreadsStopped() {
		return allThreadsStopped;
	}

	public void setAllThreadsStopped(Boolean allThreadsStopped) {
		this.allThreadsStopped = allThreadsStopped;
	}

	public List<Long> getHitBreakpointIds() {
		return hitBreakpointIds;
	}

	public void setHitBreakpointIds(List<Long> hitBreakpointIds) {
		this.hitBreakpointIds = hitBreakpointIds;
	}

	@Override
	protected void writeBody(Map<String, Object> body) {
		JsonValues.put(body, "reason", reason);
		JsonValues.put(body, "description", description);
		JsonValues.put(body, "threadId", threadId);
		JsonValues.put(body, "preserveFocusHint", preserveFocusHint);
		JsonValues.put(body, "text", text);
		JsonValues.put(body, "allThreadsStopped", allThreadsStopped);
		JsonValues.put(body, "hitBreakpointIds", hitBreakpointIds);
	}

	@Override
	protected void readBody(Map<String, Object> body) throws JsonException {
		reason = JsonValues.string(body.get("reason"), "body.reason");
		description = JsonValues.string(body.get("description"), "body.description");
		threadId = JsonFields.readLong(body.get("threadId"), "body.threadId");
		preserveFocusHint = JsonValues.bool(body.get("preserveFocusHint"), "body.preserveFocusHint");
		text = JsonValues.string(body.get("text"), "body.text");
		allThreadsStopped = JsonValues.bool(body.get("allThreadsStopped"), "body.allThreadsStopped");
		hitBreakpointIds = JsonValues.list(body.get("hitBreakpointIds"), "body.hitBreakpointIds", JsonFields::readLong);
	}

	@Override
	protected boolean bodyRequired() {
		return true;
	}

}
