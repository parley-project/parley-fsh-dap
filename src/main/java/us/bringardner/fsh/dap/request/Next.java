package us.bringardner.fsh.dap.request;

import us.bringardner.fsh.dap.server.DapProcessor;
import us.bringardner.fsh.dap.server.Debuggee;
import us.bringardner.fsh.dap.response.NextResponse;
import java.io.IOException;

import us.bringardner.fsh.dap.base.AbstractDapRequest;
import us.bringardner.parley.net.server.ICommandProcessor;
import us.bringardner.parley.net.server.IRequestContext;
import java.util.Map;
import us.bringardner.fsh.dap.protocol.JsonFields;
import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * The request executes one step (in the given granularity) for the specified thread and allows all other threads to run freely by resuming them.
 */
public class Next extends AbstractDapRequest {
	/**
	 *{"seq":1,"type":"request","command":"next","arguments":{"threadId":1}}
	 */

	private static final long serialVersionUID = 1L;
	public static final String NAME = "next";

	/**
	 * Specifies the thread for which to resume execution for one step (of the given granularity).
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

	public Next() {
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
		NextResponse response = new NextResponse();
		response.setRequest(this);
		response.setSuccess(true);
		dap.send(response);
		debuggee.stepOver();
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
