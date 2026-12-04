package us.bringardner.fsh.dap.event;

import java.util.Map;

import us.bringardner.fsh.dap.base.BaseEvent;
import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * The event signals that the progress reporting needs to be updated with a new message and/or percentage.
 * The client does not have to update the UI immediately, but the clients needs to keep track of the message and/or percentage values.
 * This event should only be sent if the corresponding capability `supportsProgressReporting` is true.
 */
public class ProgressUpdateEvent extends BaseEvent {

	/**
	 * The ID that was introduced in the initial `progressStart` event.
	 */
	private String progressId;

	/**
	 * More detailed progress message. If omitted, the previous message (if any) is used.
	 */
	private String message;

	/**
	 * Progress percentage to display. If omitted no percentage is shown.
	 */
	private Double percentage;

	/** The name of the event on the wire. */
	public static final String NAME = "progressUpdate";

	public ProgressUpdateEvent() {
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

	public Double getPercentage() {
		return percentage;
	}

	public void setPercentage(Double percentage) {
		this.percentage = percentage;
	}

	@Override
	protected void writeBody(Map<String, Object> body) {
		JsonValues.put(body, "progressId", progressId);
		JsonValues.put(body, "message", message);
		JsonValues.put(body, "percentage", percentage);
	}

	@Override
	protected void readBody(Map<String, Object> body) throws JsonException {
		progressId = JsonValues.string(body.get("progressId"), "body.progressId");
		message = JsonValues.string(body.get("message"), "body.message");
		percentage = JsonValues.number(body.get("percentage"), "body.percentage");
	}

	@Override
	protected boolean bodyRequired() {
		return true;
	}

}
