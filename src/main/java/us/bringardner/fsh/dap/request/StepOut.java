package us.bringardner.fsh.dap.request;

import us.bringardner.fsh.dap.server.DapProcessor;
import us.bringardner.fsh.dap.server.Debuggee;
import us.bringardner.fsh.dap.response.StepOutResponse;
import java.io.IOException;

import us.bringardner.fsh.dap.base.AbstractDapRequest;
import us.bringardner.parley.net.server.ICommandProcessor;
import us.bringardner.parley.net.server.IRequestContext;
import java.util.Map;
import us.bringardner.fsh.dap.protocol.JsonFields;
import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * The request resumes the given thread to step out (return) from a function/method and allows all other threads to run freely by resuming them.
 */
public class StepOut extends AbstractDapRequest {
	/**
	 *{"seq":1,"type":"request","command":"stepOut","arguments":{"threadId":1}}
	 */

	private static final long serialVersionUID = 1L;
	public static final String NAME = "stepOut";

	/**
	 * Specifies the thread for which to resume execution for one step-out (of the given granularity).
	 */
	private long threadId;

	/**
	 * If this flag is true, all other suspended threads are not resumed.
	 */
	private Boolean singleThread;

	/**
	 * Stepping granularity. If no granularity is specified, a granularity of `statement` is assumed.
	 */
	private String granularity;

	public StepOut() {
		super(NAME);
	}




	@Override
	public void execute(ICommandProcessor processor, IRequestContext context) throws IOException {
		DapProcessor dap = dapProcessor(processor);
		Debuggee debuggee = dap.requireStopped(threadId);
		if( debuggee == null ) {
			return;
		}
		// (the response first: the script's next stop is an event after it)
		StepOutResponse response = new StepOutResponse();
		response.setRequest(this);
		response.setSuccess(true);
		dap.send(response);
		debuggee.stepOut();
	}

	public long getThreadId() {
		return threadId;
	}

	public void setThreadId(long threadId) {
		this.threadId = threadId;
	}

	public Boolean getSingleThread() {
		return singleThread;
	}

	public void setSingleThread(Boolean singleThread) {
		this.singleThread = singleThread;
	}

	public String getGranularity() {
		return granularity;
	}

	public void setGranularity(String granularity) {
		this.granularity = granularity;
	}

	@Override
	protected void writeBody(Map<String, Object> body) {
		JsonValues.put(body, "threadId", threadId);
		JsonValues.put(body, "singleThread", singleThread);
		JsonValues.put(body, "granularity", granularity);
	}

	@Override
	protected void readBody(Map<String, Object> body) throws JsonException {
		threadId = JsonFields.readRequiredLong(body.get("threadId"), "arguments.threadId");
		singleThread = JsonValues.bool(body.get("singleThread"), "arguments.singleThread");
		granularity = JsonValues.string(body.get("granularity"), "arguments.granularity");
	}

	@Override
	protected boolean bodyRequired() {
		return true;
	}

}
