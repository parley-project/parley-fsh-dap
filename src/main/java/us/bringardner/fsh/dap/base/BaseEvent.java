package us.bringardner.fsh.dap.base;

import java.util.Map;

import us.bringardner.fsh.dap.protocol.DAP;
import us.bringardner.fsh.dap.protocol.Event;
import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * Base class for all DAP events. An event is a protocol message of type
 * `event` that the debug adapter sends to the client. The fields of a
 * subclass are the members of the event's body.
 */
public class BaseEvent extends BaseMessage implements Event {

	private String event;

	public BaseEvent(String event) {
		super(DAP.Type.event);
		this.event = event;
	}

	/**
	 * Type of event, for example `stopped`.
	 */
	@Override
	public String getEvent() {
		return event;
	}

	@Override
	public void setEvent(String event) {
		this.event = event;
	}

	@Override
	protected void writeHeader(Map<String, Object> json) {
		JsonValues.put(json, "event", event);
	}

	@Override
	protected void readHeader(Map<String, Object> json) throws JsonException {
		String value = JsonValues.string(json.get("event"), "event");
		if (value != null) {
			event = value;
		}
	}

}
