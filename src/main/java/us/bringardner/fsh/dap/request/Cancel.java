package us.bringardner.fsh.dap.request;

import java.io.IOException;

import us.bringardner.fsh.dap.base.AbstractDapRequest;
import us.bringardner.parley.net.server.ICommandProcessor;
import us.bringardner.parley.net.server.IRequestContext;
import java.util.Map;
import us.bringardner.fsh.dap.protocol.JsonFields;
import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * The `cancel` request is used by the client in two situations:
 */
public class Cancel extends AbstractDapRequest {
	/**
	 *{"seq":1,"type":"request","command":"cancel"}
	 */

	private static final long serialVersionUID = 1L;
	public static final String NAME = "cancel";

	/**
	 * The ID (attribute `seq`) of the request to cancel. If missing no request is cancelled.
	 * Both a `requestId` and a `progressId` can be specified in one request.
	 */
	private Long requestId;

	/**
	 * The ID (attribute `progressId`) of the progress to cancel. If missing no progress is cancelled.
	 * Both a `requestId` and a `progressId` can be specified in one request.
	 */
	private String progressId;

	public Cancel() {
		super(NAME);
	}




	@Override
	public void execute(ICommandProcessor processor, IRequestContext context) throws IOException {
		throw new UnsupportedOperationException(NAME + " is not implemented");
	}

	public Long getRequestId() {
		return requestId;
	}

	public void setRequestId(Long requestId) {
		this.requestId = requestId;
	}

	public String getProgressId() {
		return progressId;
	}

	public void setProgressId(String progressId) {
		this.progressId = progressId;
	}

	@Override
	protected void writeBody(Map<String, Object> body) {
		JsonValues.put(body, "requestId", requestId);
		JsonValues.put(body, "progressId", progressId);
	}

	@Override
	protected void readBody(Map<String, Object> body) throws JsonException {
		requestId = JsonFields.readLong(body.get("requestId"), "arguments.requestId");
		progressId = JsonValues.string(body.get("progressId"), "arguments.progressId");
	}

}
