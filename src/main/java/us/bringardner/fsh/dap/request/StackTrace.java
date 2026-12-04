package us.bringardner.fsh.dap.request;

import us.bringardner.fsh.dap.server.DapProcessor;
import us.bringardner.fsh.dap.server.Debuggee;
import us.bringardner.fsh.dap.response.StackTraceResponse;
import us.bringardner.fsh.dap.type.StackFrame;
import java.util.List;
import java.io.IOException;

import us.bringardner.fsh.dap.base.AbstractDapRequest;
import us.bringardner.parley.net.server.ICommandProcessor;
import us.bringardner.parley.net.server.IRequestContext;
import java.util.Map;
import us.bringardner.fsh.dap.protocol.JsonFields;
import us.bringardner.fsh.dap.type.StackFrameFormat;
import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * The request returns a stacktrace from the current execution state of a given thread.
 */
public class StackTrace extends AbstractDapRequest {
	/**
	 *{"seq":1,"type":"request","command":"stackTrace","arguments":{"threadId":1}}
	 */

	private static final long serialVersionUID = 1L;
	public static final String NAME = "stackTrace";

	/**
	 * Retrieve the stacktrace for this thread.
	 */
	private long threadId;

	/**
	 * The index of the first frame to return; if omitted frames start at 0.
	 */
	private Long startFrame;

	/**
	 * The maximum number of frames to return. If levels is not specified or 0, all frames are returned.
	 */
	private Long levels;

	/**
	 * Specifies details on how to format the returned `StackFrame.name`. The debug adapter may format requested details in any way that would make sense to a developer.
	 * The attribute is only honored by a debug adapter if the corresponding capability `supportsValueFormattingOptions` is true.
	 */
	private StackFrameFormat format;

	public StackTrace() {
		super(NAME);
	}




	@Override
	public void execute(ICommandProcessor processor, IRequestContext context) throws IOException {
		DapProcessor dap = dapProcessor(processor);
		Debuggee debuggee = dap.requireStopped(threadId);
		if( debuggee == null ) {
			return;
		}
		List<StackFrame> frames = debuggee.getStop().frames();
		int from = startFrame == null ? 0 : (int) Math.max(0, Math.min(startFrame, frames.size()));
		int to = levels == null || levels <= 0 ? frames.size() : (int) Math.min(frames.size(), (long) from+levels);

		StackTraceResponse response = new StackTraceResponse();
		response.setRequest(this);
		response.setSuccess(true);
		response.setStackFrames(new java.util.ArrayList<>(frames.subList(from, to)));
		response.setTotalFrames((long) frames.size());
		dap.send(response);
	}

	public long getThreadId() {
		return threadId;
	}

	public void setThreadId(long threadId) {
		this.threadId = threadId;
	}

	public Long getStartFrame() {
		return startFrame;
	}

	public void setStartFrame(Long startFrame) {
		this.startFrame = startFrame;
	}

	public Long getLevels() {
		return levels;
	}

	public void setLevels(Long levels) {
		this.levels = levels;
	}

	public StackFrameFormat getFormat() {
		return format;
	}

	public void setFormat(StackFrameFormat format) {
		this.format = format;
	}

	@Override
	protected void writeBody(Map<String, Object> body) {
		JsonValues.put(body, "threadId", threadId);
		JsonValues.put(body, "startFrame", startFrame);
		JsonValues.put(body, "levels", levels);
		JsonValues.put(body, "format", format);
	}

	@Override
	protected void readBody(Map<String, Object> body) throws JsonException {
		threadId = JsonFields.readRequiredLong(body.get("threadId"), "arguments.threadId");
		startFrame = JsonFields.readLong(body.get("startFrame"), "arguments.startFrame");
		levels = JsonFields.readLong(body.get("levels"), "arguments.levels");
		format = StackFrameFormat.fromJson(body.get("format"), "arguments.format");
	}

	@Override
	protected boolean bodyRequired() {
		return true;
	}

}
