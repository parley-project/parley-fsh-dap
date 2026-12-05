package us.bringardner.fsh.dap.event;

import java.util.Map;

import us.bringardner.fsh.dap.base.BaseEvent;
import us.bringardner.fsh.dap.type.Source;
import us.bringardner.parley.json.JsonException;
import us.bringardner.parley.json.PlainJson;

/**
 * The event indicates that some source has been added, changed, or removed from the set of all loaded sources.
 */
public class LoadedSourceEvent extends BaseEvent {

	/**
	 * The reason for the event.
	 */
	private String reason;

	/**
	 * The new, changed, or removed source.
	 */
	private Source source;

	/** The name of the event on the wire. */
	public static final String NAME = "loadedSource";

	public LoadedSourceEvent() {
		super(NAME);
	}

	public String getReason() {
		return reason;
	}

	public void setReason(String reason) {
		this.reason = reason;
	}

	public Source getSource() {
		return source;
	}

	public void setSource(Source source) {
		this.source = source;
	}

	@Override
	protected void writeBody(Map<String, Object> body) {
		PlainJson.put(body, "reason", reason);
		PlainJson.put(body, "source", source);
	}

	@Override
	protected void readBody(Map<String, Object> body) throws JsonException {
		reason = PlainJson.string(body.get("reason"), "body.reason");
		source = Source.fromJson(body.get("source"), "body.source");
	}

	@Override
	protected boolean bodyRequired() {
		return true;
	}

}
