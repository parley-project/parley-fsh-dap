package us.bringardner.fsh.dap.request;

import us.bringardner.fsh.dap.server.DapProcessor;
import us.bringardner.fsh.dap.server.Debuggee;
import us.bringardner.fsh.dap.response.PauseResponse;
import java.io.IOException;

import us.bringardner.fsh.dap.base.AbstractDapRequest;
import us.bringardner.parley.net.server.ICommandProcessor;
import us.bringardner.parley.net.server.IRequestContext;
import java.util.Map;
import us.bringardner.fsh.dap.protocol.JsonFields;
import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * The request suspends the debuggee.
 */
public class Pause extends AbstractDapRequest {
	/**
	 *{"seq":1,"type":"request","command":"pause","arguments":{"threadId":1}}
	 */

	private static final long serialVersionUID = 1L;
	public static final String NAME = "pause";

	/**
	 * Pause execution for this thread.
	 */
	private long threadId;

	public Pause() {
		super(NAME);
	}




	@Override
	public void execute(ICommandProcessor processor, IRequestContext context) throws IOException {
		DapProcessor dap = dapProcessor(processor);
		Debuggee debuggee = dap.requireDebugging();
		if( debuggee == null ) {
			return;
		}
		if( threadId != Debuggee.THREAD_ID ) {
			dap.sendError(DapProcessor.ERROR_INVALID_ARGUMENTS, "invalidArguments", "There is no thread "+threadId+".", true);
			return;
		}
		if( !debuggee.isRunning() ) {
			dap.sendError(DapProcessor.ERROR_NOT_RUNNING, "notRunning", "No program is running.", true);
			return;
		}
		if( debuggee.isStopped() ) {
			dap.sendError(DapProcessor.ERROR_ALREADY_STOPPED, "alreadyStopped", "The program is already stopped.", true);
			return;
		}
		// (the response first: the stop is an event after it)
		PauseResponse response = new PauseResponse();
		response.setRequest(this);
		response.setSuccess(true);
		dap.send(response);
		debuggee.pause();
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
