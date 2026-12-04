package us.bringardner.fsh.dap.event;

import java.util.Map;

import us.bringardner.fsh.dap.base.BaseEvent;
import us.bringardner.fsh.dap.type.Breakpoint;
import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * The event indicates that some information about a breakpoint has changed. While debug adapters may notify the clients of `changed` breakpoints using this event, clients should continue to use the breakpoint's original properties when updating a source's breakpoints in the `breakpoint` request.
 */
public class BreakpointEvent extends BaseEvent {

	/**
	 * The reason for the event.
	 */
	private String reason;

	/**
	 * The `id` attribute is used to find the target breakpoint, the other attributes are used as the new values.
	 */
	private Breakpoint breakpoint;

	/** The name of the event on the wire. */
	public static final String NAME = "breakpoint";

	public BreakpointEvent() {
		super(NAME);
	}

	public String getReason() {
		return reason;
	}

	public void setReason(String reason) {
		this.reason = reason;
	}

	public Breakpoint getBreakpoint() {
		return breakpoint;
	}

	public void setBreakpoint(Breakpoint breakpoint) {
		this.breakpoint = breakpoint;
	}

	@Override
	protected void writeBody(Map<String, Object> body) {
		JsonValues.put(body, "reason", reason);
		JsonValues.put(body, "breakpoint", breakpoint);
	}

	@Override
	protected void readBody(Map<String, Object> body) throws JsonException {
		reason = JsonValues.string(body.get("reason"), "body.reason");
		breakpoint = Breakpoint.fromJson(body.get("breakpoint"), "body.breakpoint");
	}

	@Override
	protected boolean bodyRequired() {
		return true;
	}

}
