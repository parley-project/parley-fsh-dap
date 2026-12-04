package us.bringardner.fsh.dap.event;

import java.util.Map;

import us.bringardner.fsh.dap.base.BaseEvent;
import us.bringardner.fsh.dap.protocol.JsonFields;
import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * The event indicates that the debuggee has exited and returns its exit code.
 */
public class ExitedEvent extends BaseEvent {

	/**
	 * The exit code returned from the debuggee.
	 */
	private long exitCode;

	/** The name of the event on the wire. */
	public static final String NAME = "exited";

	public ExitedEvent() {
		super(NAME);
	}

	public long getExitCode() {
		return exitCode;
	}

	public void setExitCode(long exitCode) {
		this.exitCode = exitCode;
	}

	@Override
	protected void writeBody(Map<String, Object> body) {
		JsonValues.put(body, "exitCode", exitCode);
	}

	@Override
	protected void readBody(Map<String, Object> body) throws JsonException {
		exitCode = JsonFields.readRequiredLong(body.get("exitCode"), "body.exitCode");
	}

	@Override
	protected boolean bodyRequired() {
		return true;
	}

}
