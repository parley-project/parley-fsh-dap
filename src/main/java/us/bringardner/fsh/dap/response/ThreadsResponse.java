package us.bringardner.fsh.dap.response;

import java.util.List;
import java.util.Map;

import us.bringardner.fsh.dap.base.BaseDapResponse;
import us.bringardner.fsh.dap.type.Thread;
import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * Response to `threads` request.
 */
public class ThreadsResponse extends BaseDapResponse {

	/**
	 * All threads.
	 */
	private List<Thread> threads;

	public List<Thread> getThreads() {
		return threads;
	}

	public void setThreads(List<Thread> threads) {
		this.threads = threads;
	}

	@Override
	protected void writeBody(Map<String, Object> body) {
		JsonValues.put(body, "threads", threads);
	}

	@Override
	protected void readBody(Map<String, Object> body) throws JsonException {
		threads = JsonValues.list(body.get("threads"), "body.threads", Thread::fromJson);
	}

	@Override
	protected boolean bodyRequired() {
		return true;
	}

}
