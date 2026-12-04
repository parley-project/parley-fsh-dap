package us.bringardner.fsh.dap.request;

import us.bringardner.fsh.dap.server.DapProcessor;
import us.bringardner.fsh.dap.server.Debuggee;
import us.bringardner.fsh.dap.response.ContinueResponse;
import java.io.IOException;

import us.bringardner.fsh.dap.base.AbstractDapRequest;
import us.bringardner.parley.net.server.ICommandProcessor;
import us.bringardner.parley.net.server.IRequestContext;
import java.util.Map;
import us.bringardner.fsh.dap.protocol.JsonFields;
import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * The request resumes execution of all threads. If the debug adapter supports single thread execution (see capability `supportsSingleThreadExecutionRequests`), setting the `singleThread` argument to true resumes only the specified thread. If not all threads were resumed, the `allThreadsContinued` attribute of the response should be set to false.
 */
public class Continue extends AbstractDapRequest {
	/**
	 *{"seq":1,"type":"request","command":"continue","arguments":{"threadId":1}}
	 */

	private static final long serialVersionUID = 1L;
	public static final String NAME = "continue";

	/**
	 * Specifies the active thread. If the debug adapter supports single thread execution (see `supportsSingleThreadExecutionRequests`) and the argument `singleThread` is true, only the thread with this ID is resumed.
	 */
	private long threadId;

	/**
	 * If this flag is true, execution is resumed only for the thread with given `threadId`.
	 */
	private Boolean singleThread;

	public Continue() {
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
		ContinueResponse response = new ContinueResponse();
		response.setRequest(this);
		response.setSuccess(true);
		response.setAllThreadsContinued(true);
		dap.send(response);
		debuggee.resume();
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

	@Override
	protected void writeBody(Map<String, Object> body) {
		JsonValues.put(body, "threadId", threadId);
		JsonValues.put(body, "singleThread", singleThread);
	}

	@Override
	protected void readBody(Map<String, Object> body) throws JsonException {
		threadId = JsonFields.readRequiredLong(body.get("threadId"), "arguments.threadId");
		singleThread = JsonValues.bool(body.get("singleThread"), "arguments.singleThread");
	}

	@Override
	protected boolean bodyRequired() {
		return true;
	}

}
