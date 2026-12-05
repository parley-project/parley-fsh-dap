package us.bringardner.fsh.dap.event;

import java.util.Map;

import us.bringardner.fsh.dap.base.BaseEvent;
import us.bringardner.parley.json.JsonException;
import us.bringardner.parley.json.PlainJson;

/**
 * The event signals the end of the progress reporting with a final message.
 * This event should only be sent if the corresponding capability `supportsProgressReporting` is true.
 */
public class ProgressEndEvent extends BaseEvent {

	/**
	 * The ID that was introduced in the initial `ProgressStartEvent`.
	 */
	private String progressId;

	/**
	 * More detailed progress message. If omitted, the previous message (if any) is used.
	 */
	private String message;

	/** The name of the event on the wire. */
	public static final String NAME = "progressEnd";

	public ProgressEndEvent() {
		super(NAME);
	}

	public String getProgressId() {
		return progressId;
	}

	public void setProgressId(String progressId) {
		this.progressId = progressId;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

	@Override
	protected void writeBody(Map<String, Object> body) {
		PlainJson.put(body, "progressId", progressId);
		PlainJson.put(body, "message", message);
	}

	@Override
	protected void readBody(Map<String, Object> body) throws JsonException {
		progressId = PlainJson.string(body.get("progressId"), "body.progressId");
		message = PlainJson.string(body.get("message"), "body.message");
	}

	@Override
	protected boolean bodyRequired() {
		return true;
	}

}
