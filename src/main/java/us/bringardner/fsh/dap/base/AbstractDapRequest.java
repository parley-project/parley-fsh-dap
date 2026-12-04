package us.bringardner.fsh.dap.base;

import java.util.Map;

import us.bringardner.fsh.dap.server.DapProcessor;
import us.bringardner.fsh.dap.protocol.DAP;
import us.bringardner.fsh.dap.protocol.Request;
import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValues;
import us.bringardner.parley.iam.ParleyPermission;
import us.bringardner.parley.iam.permission.BasicParleyPermission;
import us.bringardner.parley.net.server.ICommand;
import us.bringardner.parley.net.server.ICommandProcessor;

public abstract  class AbstractDapRequest extends BaseMessage implements DAP,Request,ICommand {

	
	private static final long serialVersionUID = 1L;
	public static final ParleyPermission PERMISSION = new BasicParleyPermission("ANY", null) {
		@Override
		public boolean implies(ParleyPermission needed) {
			return true;
		}
	};

	private String command;
	
	
	/**
	 * @param command the DAP command this request carries, for example "initialize"
	 */
	public AbstractDapRequest(String command) {
		super(Type.request);
		this.command = command;
	}

	
	
	/** The name ICommand needs; for a DAP request it is the command. */
	@Override
	public String getName() {
		return command;
	}
	public String getCommand() {
		return command;
	}
	public void setCommand(String command) {
		this.command = command;
	}
	
	@Override
	protected String bodyName() {
		return "arguments";
	}

	@Override
	protected void writeHeader(Map<String, Object> json) {
		JsonValues.put(json, "command", command);
	}

	@Override
	protected void readHeader(Map<String, Object> json) throws JsonException {
		String value = JsonValues.string(json.get("command"), "command");
		if (value != null) {
			command = value;
		}
	}

	@Override
	public ParleyPermission getPermission() {
		return PERMISSION;
	}

	/** The adapter's processor, which sends responses and events; a DAP request only runs on one. */
	protected DapProcessor dapProcessor(ICommandProcessor processor) {
		if (!(processor instanceof DapProcessor)) {
			throw new IllegalStateException(getCommand() + " needs a DapProcessor, not " + processor.getClass().getName());
		}
		return (DapProcessor) processor;
	}

	/**
	 * DAP has no sign-in step, so there is no principal to check. Who may connect is decided
	 * where the server listens (loopback by default), not per request.
	 */
	@Override
	public boolean requiresAuthorization() {
		return false;
	}
	
		


}
