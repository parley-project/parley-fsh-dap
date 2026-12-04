package us.bringardner.fsh.dap.event;

import java.util.List;
import java.util.Map;

import us.bringardner.fsh.dap.base.BaseEvent;
import us.bringardner.fsh.dap.protocol.JsonFields;
import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * This event signals that some state in the debug adapter has changed and requires that the client needs to re-render the data snapshot previously requested.
 * Debug adapters do not have to emit this event for runtime changes like stopped or thread events because in that case the client refetches the new state anyway. But the event can be used for example to refresh the UI after rendering formatting has changed in the debug adapter.
 * This event should only be sent if the corresponding capability `supportsInvalidatedEvent` is true.
 */
public class InvalidatedEvent extends BaseEvent {

	/**
	 * Set of logical areas that got invalidated. This property has a hint characteristic: a client can only be expected to make a 'best effort' in honoring the areas but there are no guarantees. If this property is missing, empty, or if values are not understood, the client should assume a single value `all`.
	 */
	private List<String> areas;

	/**
	 * If specified, the client only needs to refetch data related to this thread.
	 */
	private Long threadId;

	/**
	 * If specified, the client only needs to refetch data related to this stack frame (and the `threadId` is ignored).
	 */
	private Long stackFrameId;

	/** The name of the event on the wire. */
	public static final String NAME = "invalidated";

	public InvalidatedEvent() {
		super(NAME);
	}

	public List<String> getAreas() {
		return areas;
	}

	public void setAreas(List<String> areas) {
		this.areas = areas;
	}

	public Long getThreadId() {
		return threadId;
	}

	public void setThreadId(Long threadId) {
		this.threadId = threadId;
	}

	public Long getStackFrameId() {
		return stackFrameId;
	}

	public void setStackFrameId(Long stackFrameId) {
		this.stackFrameId = stackFrameId;
	}

	@Override
	protected void writeBody(Map<String, Object> body) {
		JsonValues.put(body, "areas", areas);
		JsonValues.put(body, "threadId", threadId);
		JsonValues.put(body, "stackFrameId", stackFrameId);
	}

	@Override
	protected void readBody(Map<String, Object> body) throws JsonException {
		areas = JsonValues.list(body.get("areas"), "body.areas", JsonValues::string);
		threadId = JsonFields.readLong(body.get("threadId"), "body.threadId");
		stackFrameId = JsonFields.readLong(body.get("stackFrameId"), "body.stackFrameId");
	}

	@Override
	protected boolean bodyRequired() {
		return true;
	}

}
