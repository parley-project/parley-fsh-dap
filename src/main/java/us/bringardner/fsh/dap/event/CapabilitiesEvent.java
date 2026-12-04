package us.bringardner.fsh.dap.event;

import java.util.Map;

import us.bringardner.fsh.dap.base.BaseEvent;
import us.bringardner.fsh.dap.type.Capabilities;
import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * The event indicates that one or more capabilities have changed.
 * Since the capabilities are dependent on the client and its UI, it might not be possible to change that at random times (or too late).
 * Consequently this event has a hint characteristic: a client can only be expected to make a 'best effort' in honoring individual capabilities but there are no guarantees.
 * Only changed capabilities need to be included, all other capabilities keep their values.
 */
public class CapabilitiesEvent extends BaseEvent {

	/**
	 * The set of updated capabilities.
	 */
	private Capabilities capabilities;

	/** The name of the event on the wire. */
	public static final String NAME = "capabilities";

	public CapabilitiesEvent() {
		super(NAME);
	}

	public Capabilities getCapabilities() {
		return capabilities;
	}

	public void setCapabilities(Capabilities capabilities) {
		this.capabilities = capabilities;
	}

	@Override
	protected void writeBody(Map<String, Object> body) {
		JsonValues.put(body, "capabilities", capabilities);
	}

	@Override
	protected void readBody(Map<String, Object> body) throws JsonException {
		capabilities = Capabilities.fromJson(body.get("capabilities"), "body.capabilities");
	}

	@Override
	protected boolean bodyRequired() {
		return true;
	}

}
