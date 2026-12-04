package us.bringardner.fsh.dap.event;

import java.util.Map;

import us.bringardner.fsh.dap.base.BaseEvent;
import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * The event indicates that debugging of the debuggee has terminated. This does **not** mean that the debuggee itself has exited.
 */
public class TerminatedEvent extends BaseEvent {

	/**
	 * A debug adapter may set `restart` to true (or to an arbitrary object) to request that the client restarts the session.
	 * The value is not interpreted by the client and passed unmodified as an attribute `__restart` to the `launch` and `attach` requests.
	 */
	private Object restart;

	/** The name of the event on the wire. */
	public static final String NAME = "terminated";

	public TerminatedEvent() {
		super(NAME);
	}

	public Object getRestart() {
		return restart;
	}

	public void setRestart(Object restart) {
		this.restart = restart;
	}

	@Override
	protected void writeBody(Map<String, Object> body) {
		JsonValues.put(body, "restart", restart);
	}

	@Override
	protected void readBody(Map<String, Object> body) throws JsonException {
		restart = JsonValues.any(body.get("restart"), "body.restart");
	}

}
