package us.bringardner.fsh.dap.request;

import us.bringardner.fsh.dap.server.DapProcessor;
import us.bringardner.fsh.dap.server.Debuggee;
import us.bringardner.fsh.dap.response.ThreadsResponse;
import java.util.ArrayList;
import java.util.List;
import java.io.IOException;

import us.bringardner.fsh.dap.base.AbstractDapRequest;
import us.bringardner.parley.net.server.ICommandProcessor;
import us.bringardner.parley.net.server.IRequestContext;

/**
 * The request retrieves a list of all threads.
 */
public class Threads extends AbstractDapRequest {
	/**
	 *{"seq":1,"type":"request","command":"threads"}
	 */

	private static final long serialVersionUID = 1L;
	public static final String NAME = "threads";

	public Threads() {
		super(NAME);
	}




	@Override
	public void execute(ICommandProcessor processor, IRequestContext context) throws IOException {
		DapProcessor dap = dapProcessor(processor);
		Debuggee debuggee = dap.getVisibleDebuggee();
		List<us.bringardner.fsh.dap.type.Thread> threads = new ArrayList<>();
		if( debuggee != null && debuggee.isRunning() ) {
			us.bringardner.fsh.dap.type.Thread thread = new us.bringardner.fsh.dap.type.Thread();
			thread.setId(Debuggee.THREAD_ID);
			thread.setName("main");
			threads.add(thread);
		}
		ThreadsResponse response = new ThreadsResponse();
		response.setRequest(this);
		response.setSuccess(true);
		response.setThreads(threads);
		dap.send(response);
	}



}
