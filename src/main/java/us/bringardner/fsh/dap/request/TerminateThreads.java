package us.bringardner.fsh.dap.request;

import java.io.IOException;

import us.bringardner.fsh.dap.base.AbstractDapRequest;
import us.bringardner.parley.net.server.ICommandProcessor;
import us.bringardner.parley.net.server.IRequestContext;
import java.util.List;
import java.util.Map;
import us.bringardner.fsh.dap.protocol.JsonFields;
import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * The request terminates the threads with the given ids.
 */
public class TerminateThreads extends AbstractDapRequest {
	/**
	 *{"seq":1,"type":"request","command":"terminateThreads","arguments":{}}
	 */

	private static final long serialVersionUID = 1L;
	public static final String NAME = "terminateThreads";

	/**
	 * Ids of threads to be terminated.
	 */
	private List<Long> threadIds;

	public TerminateThreads() {
		super(NAME);
	}




	@Override
	public void execute(ICommandProcessor processor, IRequestContext context) throws IOException {
		throw new UnsupportedOperationException(NAME + " is not implemented");
	}

	public List<Long> getThreadIds() {
		return threadIds;
	}

	public void setThreadIds(List<Long> threadIds) {
		this.threadIds = threadIds;
	}

	@Override
	protected void writeBody(Map<String, Object> body) {
		JsonValues.put(body, "threadIds", threadIds);
	}

	@Override
	protected void readBody(Map<String, Object> body) throws JsonException {
		threadIds = JsonValues.list(body.get("threadIds"), "arguments.threadIds", JsonFields::readLong);
	}

	@Override
	protected boolean bodyRequired() {
		return true;
	}

}
