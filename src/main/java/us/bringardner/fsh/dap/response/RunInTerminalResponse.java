package us.bringardner.fsh.dap.response;

import java.util.Map;

import us.bringardner.fsh.dap.base.BaseDapResponse;
import us.bringardner.fsh.dap.protocol.JsonFields;
import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * Response to `runInTerminal` request.
 */
public class RunInTerminalResponse extends BaseDapResponse {

	/**
	 * The process ID.
	 */
	private Long processId;

	/**
	 * The process ID of the terminal shell.
	 */
	private Long shellProcessId;

	public Long getProcessId() {
		return processId;
	}

	public void setProcessId(Long processId) {
		this.processId = processId;
	}

	public Long getShellProcessId() {
		return shellProcessId;
	}

	public void setShellProcessId(Long shellProcessId) {
		this.shellProcessId = shellProcessId;
	}

	@Override
	protected void writeBody(Map<String, Object> body) {
		JsonValues.put(body, "processId", processId);
		JsonValues.put(body, "shellProcessId", shellProcessId);
	}

	@Override
	protected void readBody(Map<String, Object> body) throws JsonException {
		processId = JsonFields.readLong(body.get("processId"), "body.processId");
		shellProcessId = JsonFields.readLong(body.get("shellProcessId"), "body.shellProcessId");
	}

	@Override
	protected boolean bodyRequired() {
		return true;
	}

}
