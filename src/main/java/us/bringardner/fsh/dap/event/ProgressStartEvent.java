package us.bringardner.fsh.dap.event;

import java.util.Map;

import us.bringardner.fsh.dap.base.BaseEvent;
import us.bringardner.fsh.dap.protocol.JsonFields;
import us.bringardner.parley.json.JsonException;
import us.bringardner.parley.json.PlainJson;

/**
 * The event signals that a long running operation is about to start and provides additional information for the client to set up a corresponding progress and cancellation UI.
 * The client is free to delay the showing of the UI in order to reduce flicker.
 * This event should only be sent if the corresponding capability `supportsProgressReporting` is true.
 */
public class ProgressStartEvent extends BaseEvent {

	/**
	 * An ID that can be used in subsequent `progressUpdate` and `progressEnd` events to make them refer to the same progress reporting.
	 * IDs must be unique within a debug session.
	 */
	private String progressId;

	/**
	 * Short title of the progress reporting. Shown in the UI to describe the long running operation.
	 */
	private String title;

	/**
	 * The request ID that this progress report is related to. If specified a debug adapter is expected to emit progress events for the long running request until the request has been either completed or cancelled.
	 * If the request ID is omitted, the progress report is assumed to be related to some general activity of the debug adapter.
	 */
	private Long requestId;

	/**
	 * If true, the request that reports progress may be cancelled with a `cancel` request.
	 * So this property basically controls whether the client should use UX that supports cancellation.
	 * Clients that don't support cancellation are allowed to ignore the setting.
	 */
	private Boolean cancellable;

	/**
	 * More detailed progress message.
	 */
	private String message;

	/**
	 * Progress percentage to display. If omitted no percentage is shown.
	 */
	private Double percentage;

	/** The name of the event on the wire. */
	public static final String NAME = "progressStart";

	public ProgressStartEvent() {
		super(NAME);
	}

	public String getProgressId() {
		return progressId;
	}

	public void setProgressId(String progressId) {
		this.progressId = progressId;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public Long getRequestId() {
		return requestId;
	}

	public void setRequestId(Long requestId) {
		this.requestId = requestId;
	}

	public Boolean getCancellable() {
		return cancellable;
	}

	public void setCancellable(Boolean cancellable) {
		this.cancellable = cancellable;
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
		PlainJson.put(body, "progressId", progressId);
		PlainJson.put(body, "title", title);
		PlainJson.put(body, "requestId", requestId);
		PlainJson.put(body, "cancellable", cancellable);
		PlainJson.put(body, "message", message);
		PlainJson.put(body, "percentage", percentage);
	}

	@Override
	protected void readBody(Map<String, Object> body) throws JsonException {
		progressId = PlainJson.string(body.get("progressId"), "body.progressId");
		title = PlainJson.string(body.get("title"), "body.title");
		requestId = JsonFields.readLong(body.get("requestId"), "body.requestId");
		cancellable = PlainJson.bool(body.get("cancellable"), "body.cancellable");
		message = PlainJson.string(body.get("message"), "body.message");
		percentage = PlainJson.number(body.get("percentage"), "body.percentage");
	}

	@Override
	protected boolean bodyRequired() {
		return true;
	}

}
