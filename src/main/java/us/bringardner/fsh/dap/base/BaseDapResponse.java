package us.bringardner.fsh.dap.base;

import java.util.Map;

import us.bringardner.fsh.dap.protocol.DAP;
import us.bringardner.fsh.dap.protocol.JsonFields;
import us.bringardner.fsh.dap.protocol.Request;
import us.bringardner.fsh.dap.protocol.Response;
import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * Base class for all DAP responses. The fields of a subclass are the members
 * of the response's body.
 */
public class BaseDapResponse extends BaseMessage implements Response {

	private transient Request request;
	private long requestSeq = -1;
	private boolean success;
	private String command;
	private String message;

	public BaseDapResponse() {
		super(DAP.Type.response);
	}

	public Request getRequest() {
		return request;
	}

	/**
	 * Remember the request this response answers and copy its seq (as
	 * request_seq) and command.
	 */
	public void setRequest(Request request) {
		this.request = request;
		if (request != null) {
			this.requestSeq = request.getSeq();
			this.command = request.getCommand();
		}
	}

	@Override
	public long getRequestSeq() {
		return requestSeq;
	}

	@Override
	public void setRequestSeq(long requestSeq) {
		this.requestSeq = requestSeq;
	}

	@Override
	public boolean getSuccess() {
		return success;
	}

	@Override
	public void setSuccess(boolean success) {
		this.success = success;
	}

	@Override
	public String getCommand() {
		return command;
	}

	@Override
	public void setCommand(String command) {
		this.command = command;
	}

	@Override
	public String getMessage() {
		return message;
	}

	@Override
	public void setMessage(String message) {
		this.message = message;
	}

	@Override
	protected void writeHeader(Map<String, Object> json) {
		json.put("request_seq", requestSeq);
		json.put("success", success);
		JsonValues.put(json, "command", command);
		JsonValues.put(json, "message", message);
	}

	@Override
	protected void readHeader(Map<String, Object> json) throws JsonException {
		Long value = JsonFields.readLong(json.get("request_seq"), "request_seq");
		if (value != null) {
			requestSeq = value;
		}
		Object ok = json.get("success");
		success = ok instanceof Boolean && (Boolean) ok;
		command = JsonValues.string(json.get("command"), "command");
		message = JsonValues.string(json.get("message"), "message");
	}

}
