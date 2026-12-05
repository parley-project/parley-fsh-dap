package us.bringardner.fsh.dap.server;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.locks.ReentrantLock;

import us.bringardner.fsh.dap.base.BaseMessage;
import us.bringardner.fsh.dap.request.Initialize;
import us.bringardner.fsh.dap.response.ErrorResponse;
import us.bringardner.fsh.dap.type.Message;
import us.bringardner.parley.json.PlainJson;
import us.bringardner.parley.json.JsonException;
import us.bringardner.parley.net.server.AbstractCommandProcessor;
import us.bringardner.parley.net.server.ICommand;
import us.bringardner.parley.net.server.ICommandFactory;
import us.bringardner.parley.net.server.SessionLog;
import us.bringardner.parley.net.server.IRequestContext;
import us.bringardner.parley.net.server.StateMachine;

public class DapProcessor extends AbstractCommandProcessor implements DebuggeePeer {

	private static final long serialVersionUID = 1L;

	private transient ICommandFactory factory;

	// seq of the last message sent; each message the adapter sends has the next number
	private final AtomicLong lastSeq = new AtomicLong();

	// set by endSession(), read by the session's loop
	private volatile boolean ending;

	// The request being run, for the error response to name. Only the session's own thread
	// reads and writes these (runRequest, the reply methods and afterRequest all run on it).
	private boolean inRequest;
	private long requestSeq;
	private String requestCommand = "";

	@Override
	public String translateResponseCode(int code) {
		return String.valueOf(code);
	}

	@Override
	public synchronized ICommandFactory getCommandFactory() {
		if( factory == null ) {
			factory = new DapCommandFactory();
		}
		return factory;
	}

	/**
	 * Sends a response or an event. It gets the next seq, and the seq and the write are under the
	 * session's output lock, so messages from different threads go out in seq order.
	 */
	@Override
	public void send(BaseMessage message) throws IOException {
		ReentrantLock lock = getOutputLock();
		lock.lock();
		try {
			message.setSeq(lastSeq.incrementAndGet());
			reply(PlainJson.write(message));
		} finally {
			lock.unlock();
		}
	}

	/** The client's `initialize` request, or null before the client has sent it. */
	public Initialize getInitialize() {
		return (Initialize) getSessionValue(Initialize.NAME);
	}

	// ---- the program the client launched

	/** The ids of the errors the requests that run the program answer with. */
	public static final int ERROR_INVALID_ARGUMENTS = 1001;
	public static final int ERROR_ALREADY_LAUNCHED = 1002;
	public static final int ERROR_NOT_LAUNCHED = 1003;
	public static final int ERROR_ALREADY_STARTED = 1004;
	public static final int ERROR_NOT_RUNNING = 1005;
	public static final int ERROR_NOT_STOPPED = 1006;
	public static final int ERROR_NOT_DEBUGGING = 1007;
	public static final int ERROR_ALREADY_STOPPED = 1008;
	public static final int ERROR_CANNOT_EVALUATE = 1009;
	public static final int ERROR_CANNOT_SET = 1010;
	public static final int ERROR_NOTHING_TO_ATTACH = 1011;
	public static final int ERROR_DEBUGGER_ATTACHED = 1012;
	public static final int ERROR_USE_ATTACH = 1013;
	public static final int ERROR_CANNOT_RESTART = 1014;

	private static final String DEBUGGEE = "debuggee";

	// the host whose script a debugger can attach to; null when the adapter runs what `launch` asks for
	private volatile DebuggeeHost host;

	/** The host whose script `attach` binds to, or null if this adapter only launches. */
	public DebuggeeHost getHost() {
		return host;
	}

	public void setHost(DebuggeeHost host) {
		this.host = host;
	}

	/** The script this session launched, or null before `launch`. */
	public Debuggee getDebuggee() {
		return (Debuggee) getSessionValue(DEBUGGEE);
	}

	/**
	 * The script that requests which only look at it (threads, loadedSources, source) are about:
	 * this session's, or before `attach` the one the host runs. Null if there is none.
	 */
	public Debuggee getVisibleDebuggee() {
		Debuggee mine = getDebuggee();
		if( mine != null ) {
			return mine;
		}
		DebuggeeHost h = host;
		return h == null ? null : h.getDebuggee();
	}

	public void setDebuggee(Debuggee debuggee) {
		setSessionValue(DEBUGGEE, debuggee);
	}

	/**
	 * The script of a request that needs it to be debugged (breakpoints, stepping ...).
	 * @return the script, or null after the error response that says why not: nothing was
	 *         launched, or it was launched with `noDebug`
	 */
	public Debuggee requireDebugging() throws IOException {
		Debuggee debuggee = getDebuggee();
		if( debuggee == null ) {
			sendError(ERROR_NOT_LAUNCHED, "notLaunched", "No program was launched.", true);
			return null;
		}
		if( !debuggee.isDebugging() ) {
			sendError(ERROR_NOT_DEBUGGING, "notDebugging", "The program runs with noDebug.", true);
			return null;
		}
		return debuggee;
	}

	/**
	 * The script of a request about a stopped thread (what it looks like, how it goes on).
	 * @return the script, or null after the error response that says why not: it isn't being
	 *         debugged, the thread is not the script's, or the script is not stopped
	 */
	public Debuggee requireStopped(long threadId) throws IOException {
		Debuggee debuggee = requireDebugging();
		if( debuggee == null ) {
			return null;
		}
		if( threadId != Debuggee.THREAD_ID ) {
			sendError(ERROR_INVALID_ARGUMENTS, "invalidArguments", "There is no thread "+threadId+".", true);
			return null;
		}
		if( !debuggee.isStopped() ) {
			sendError(ERROR_NOT_STOPPED, "notStopped", "The program is not stopped.", true);
			return null;
		}
		return debuggee;
	}

	/** True if the client counts columns from 1, as DAP says unless it asks for 0. */
	@Override
	public boolean columnsStartAt1() {
		Initialize init = getInitialize();
		return init == null || init.getColumnsStartAt1() == null || init.getColumnsStartAt1();
	}

	/** True if the client counts lines from 1, as DAP says unless it asks for 0. */
	@Override
	public boolean linesStartAt1() {
		Initialize init = getInitialize();
		return init == null || init.getLinesStartAt1() == null || init.getLinesStartAt1();
	}

	/**
	 * The connection is closing, whoever ended it. A script this session launched doesn't outlive
	 * it; a script of the host goes on without the debugger.
	 */
	@Override
	protected void sessionEnded() {
		Debuggee debuggee = getDebuggee();
		if( debuggee == null ) {
			return;
		}
		DebuggeeHost h = host;
		if( debuggee.isHosted() && h != null ) {
			h.release(this);
		} else {
			debuggee.close();
		}
	}

	// ---- the end of the session

	/**
	 * The client asked to end the session: the loop stops after the request being run, and the
	 * connection is closed (after what the request sent has gone out).
	 */
	public void endSession() {
		setCloseReason(SessionLog.REASON_CLIENT_QUIT);
		ending = true;
	}

	@Override
	protected boolean isSessionEnding() {
		return ending;
	}

	// ---- the request being run

	@Override
	protected void runRequest(IRequestContext context) throws IOException {
		rememberRequest(context);
		super.runRequest(context);
	}

	/** The request is over (also after a command that failed): the next error is not about it. */
	@Override
	protected void afterRequest() throws IOException {
		inRequest = false;
		requestSeq = 0;
		requestCommand = "";
	}

	private void rememberRequest(IRequestContext context) {
		inRequest = true;
		requestSeq = 0;
		requestCommand = "";
		try {
			Map<String, Object> json = PlainJson.parseObject(context.getCommandLine());
			Object seq = json.get("seq");
			if( seq instanceof Number ) {
				requestSeq = ((Number) seq).longValue();
			}
			Object command = json.get("command");
			if( command instanceof String ) {
				requestCommand = (String) command;
			}
		} catch(JsonException e) {
			// not JSON: the error says so, with request_seq 0
		}
	}

	// ---- errors: a failed request is a response with success=false, not a line of text

	/**
	 * Sends the error response for the request being run (request_seq 0 and no command when the
	 * line wasn't a request).
	 * @param id a number the client can tell the error by
	 * @param message the short reason of the response
	 * @param format the text for the user
	 * @param showUser true if the client should show the text to the user
	 */
	public void sendError(int id, String message, String format, boolean showUser) throws IOException {
		Message error = new Message();
		error.setId(id);
		error.setFormat(format);
		error.setShowUser(showUser);

		ErrorResponse response = new ErrorResponse();
		response.setRequestSeq(requestSeq);
		response.setCommand(requestCommand);
		response.setSuccess(false);
		response.setMessage(message);
		response.setError(error);
		send(response);
	}

	/**
	 * Every reply of the framework that has no method of its own below ends here. Outside a
	 * request there is nothing to answer, so it is logged.
	 */
	@Override
	public void reply(int responseCode, String text) throws IOException {
		if( !inRequest ) {
			logWarn("Not sent to the client, no request is being run: "+responseCode+" "+text);
			return;
		}
		// the framework's text for a command it can't find holds the whole request line
		String format = text.startsWith("Not a valid command")
				? "Unknown request: "+requestCommand
				: text;
		sendError(responseCode, "failed", format, false);
	}

	@Override
	protected void replyCommandFailed(IRequestContext request) throws IOException {
		sendError(REPLY_500_GENERIC_ERROR, "failed", "The "+requestCommand+" request failed.", false);
	}

	@Override
	protected void replyNotAuthorized(ICommand command, String reason) throws IOException {
		sendError(REPLY_500_GENERIC_ERROR, "notAuthorized", command.getName()+" refused: "+reason, true);
	}

	@Override
	protected void replyPermissionUnavailable(ICommand command) throws IOException {
		sendError(REPLY_400_GENERIC_TEMPORARY_ERROR, "unavailable",
				command.getName()+" can't be checked now, try again later", true);
	}

	@Override
	protected void replyInvalidState(ICommand command, StateMachine<?> states) throws IOException {
		sendError(REPLY_500_GENERIC_ERROR, "invalidState",
				command.getName()+" is not valid in the "+states.get()+" state", false);
	}

	/** The line wasn't read as a request, so there is no request to name: request_seq is 0. */
	@Override
	protected void replyLineTooLong(int maxLineLength) throws IOException {
		inRequest = true;
		requestSeq = 0;
		requestCommand = "";
		sendError(REPLY_500_GENERIC_ERROR, "tooLong", "The message is longer than "+maxLineLength+" bytes.", true);
		afterRequest();
	}

}
