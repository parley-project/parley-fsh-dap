package us.bringardner.fsh.dap.response;

import java.util.List;
import java.util.Map;

import us.bringardner.fsh.dap.base.BaseDapResponse;
import us.bringardner.fsh.dap.protocol.JsonFields;
import us.bringardner.fsh.dap.type.StackFrame;
import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * Response to `stackTrace` request.
 */
public class StackTraceResponse extends BaseDapResponse {

	/**
	 * The frames of the stack frame. If the array has length zero, there are no stack frames available.
	 * This means that there is no location information available.
	 */
	private List<StackFrame> stackFrames;

	/**
	 * The total number of frames available in the stack. If omitted or if `totalFrames` is larger than the available frames, a client is expected to request frames until a request returns less frames than requested (which indicates the end of the stack). Returning monotonically increasing `totalFrames` values for subsequent requests can be used to enforce paging in the client.
	 */
	private Long totalFrames;

	public List<StackFrame> getStackFrames() {
		return stackFrames;
	}

	public void setStackFrames(List<StackFrame> stackFrames) {
		this.stackFrames = stackFrames;
	}

	public Long getTotalFrames() {
		return totalFrames;
	}

	public void setTotalFrames(Long totalFrames) {
		this.totalFrames = totalFrames;
	}

	@Override
	protected void writeBody(Map<String, Object> body) {
		JsonValues.put(body, "stackFrames", stackFrames);
		JsonValues.put(body, "totalFrames", totalFrames);
	}

	@Override
	protected void readBody(Map<String, Object> body) throws JsonException {
		stackFrames = JsonValues.list(body.get("stackFrames"), "body.stackFrames", StackFrame::fromJson);
		totalFrames = JsonFields.readLong(body.get("totalFrames"), "body.totalFrames");
	}

	@Override
	protected boolean bodyRequired() {
		return true;
	}

}
