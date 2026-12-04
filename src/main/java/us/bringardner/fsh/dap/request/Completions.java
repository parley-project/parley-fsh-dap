package us.bringardner.fsh.dap.request;

import java.io.IOException;

import java.util.List;

import us.bringardner.fsh.dap.base.AbstractDapRequest;
import us.bringardner.fsh.dap.response.CompletionsResponse;
import us.bringardner.fsh.dap.server.DapProcessor;
import us.bringardner.fsh.dap.server.Debuggee;
import us.bringardner.fsh.dap.type.CompletionItem;
import us.bringardner.parley.net.server.ICommandProcessor;
import us.bringardner.parley.net.server.IRequestContext;
import java.util.Map;
import us.bringardner.fsh.dap.protocol.JsonFields;
import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * Returns a list of possible completions for a given caret position and text.
 */
public class Completions extends AbstractDapRequest {
	/**
	 *{"seq":1,"type":"request","command":"completions","arguments":{"text":"string","column":1}}
	 */

	private static final long serialVersionUID = 1L;
	public static final String NAME = "completions";

	/**
	 * Returns completions in the scope of this stack frame. If not specified, the completions are returned for the global scope.
	 */
	private Long frameId;

	/**
	 * One or more source lines. Typically this is the text users have typed into the debug console before they asked for completion.
	 */
	private String text;

	/**
	 * The position within `text` for which to determine the completion proposals. It is measured in UTF-16 code units and the client capability `columnsStartAt1` determines whether it is 0- or 1-based.
	 */
	private long column;

	/**
	 * A line for which to determine the completion proposals. If missing the first line of the text is assumed.
	 */
	private Long line;

	public Completions() {
		super(NAME);
	}




	@Override
	public void execute(ICommandProcessor processor, IRequestContext context) throws IOException {
		DapProcessor dap = dapProcessor(processor);
		Debuggee debuggee = dap.requireStopped(Debuggee.THREAD_ID);
		if( debuggee == null ) {
			return;
		}
		String lineText = text == null ? "" : text;
		if( line != null && line > 1 ) {
			String[] all = lineText.split("\n", -1);
			lineText = line <= all.length ? all[(int) (line-1)] : "";
		}
		List<CompletionItem> items;
		try {
			items = debuggee.getStop().completions(frameId, lineText, column);
		} catch (IllegalArgumentException e) {
			dap.sendError(DapProcessor.ERROR_INVALID_ARGUMENTS, "invalidArguments", e.getMessage(), true);
			return;
		}
		CompletionsResponse response = new CompletionsResponse();
		response.setRequest(this);
		response.setSuccess(true);
		response.setTargets(items);
		dap.send(response);
	}

	public Long getFrameId() {
		return frameId;
	}

	public void setFrameId(Long frameId) {
		this.frameId = frameId;
	}

	public String getText() {
		return text;
	}

	public void setText(String text) {
		this.text = text;
	}

	public long getColumn() {
		return column;
	}

	public void setColumn(long column) {
		this.column = column;
	}

	public Long getLine() {
		return line;
	}

	public void setLine(Long line) {
		this.line = line;
	}

	@Override
	protected void writeBody(Map<String, Object> body) {
		JsonValues.put(body, "frameId", frameId);
		JsonValues.put(body, "text", text);
		JsonValues.put(body, "column", column);
		JsonValues.put(body, "line", line);
	}

	@Override
	protected void readBody(Map<String, Object> body) throws JsonException {
		frameId = JsonFields.readLong(body.get("frameId"), "arguments.frameId");
		text = JsonValues.string(body.get("text"), "arguments.text");
		column = JsonFields.readRequiredLong(body.get("column"), "arguments.column");
		line = JsonFields.readLong(body.get("line"), "arguments.line");
	}

	@Override
	protected boolean bodyRequired() {
		return true;
	}

}
