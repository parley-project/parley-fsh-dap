package us.bringardner.fsh.dap.event;

import java.util.Map;

import us.bringardner.fsh.dap.base.BaseEvent;
import us.bringardner.fsh.dap.type.Module;
import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * The event indicates that some information about a module has changed.
 */
public class ModuleEvent extends BaseEvent {

	/**
	 * The reason for the event.
	 */
	private String reason;

	/**
	 * The new, changed, or removed module. In case of `removed` only the module id is used.
	 */
	private Module module;

	/** The name of the event on the wire. */
	public static final String NAME = "module";

	public ModuleEvent() {
		super(NAME);
	}

	public String getReason() {
		return reason;
	}

	public void setReason(String reason) {
		this.reason = reason;
	}

	public Module getModule() {
		return module;
	}

	public void setModule(Module module) {
		this.module = module;
	}

	@Override
	protected void writeBody(Map<String, Object> body) {
		JsonValues.put(body, "reason", reason);
		JsonValues.put(body, "module", module);
	}

	@Override
	protected void readBody(Map<String, Object> body) throws JsonException {
		reason = JsonValues.string(body.get("reason"), "body.reason");
		module = Module.fromJson(body.get("module"), "body.module");
	}

	@Override
	protected boolean bodyRequired() {
		return true;
	}

}
