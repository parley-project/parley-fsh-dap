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
 * Retrieves the details of the exception that caused this event to be raised.
 */
public class ExceptionInfo extends AbstractDapRequest {
	/**
	 *{"seq":1,"type":"request","command":"exceptionInfo","arguments":{"threadId":1}}
	 */

	private static final long serialVersionUID = 1L;
	public static final String NAME = "exceptionInfo";

	/**
	 * Thread for which exception information should be retrieved.
	 */
	private long threadId;

	public ExceptionInfo() {
		super(NAME);
	}




	@Override
	public void execute(ICommandProcessor processor, IRequestContext context) throws IOException {
		throw new UnsupportedOperationException(NAME + " is not implemented");
	}

	public long getThreadId() {
		return threadId;
	}

	public void setThreadId(long threadId) {
		this.threadId = threadId;
	}

	@Override
	protected void writeBody(Map<String, Object> body) {
		JsonValues.put(body, "threadId", threadId);
	}

	@Override
	protected void readBody(Map<String, Object> body) throws JsonException {
		threadId = JsonFields.readRequiredLong(body.get("threadId"), "arguments.threadId");
	}

	@Override
	protected boolean bodyRequired() {
		return true;
	}

}
