package us.bringardner.fsh.dap.request;

import java.io.IOException;

import us.bringardner.fsh.dap.base.AbstractDapRequest;
import us.bringardner.parley.net.server.ICommandProcessor;
import us.bringardner.parley.net.server.IRequestContext;
import java.util.Map;
import us.bringardner.fsh.dap.protocol.JsonFields;
import us.bringardner.fsh.dap.type.Source;
import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * This request retrieves the possible goto targets for the specified source location.
 */
public class GotoTargets extends AbstractDapRequest {
	/**
	 *{"seq":1,"type":"request","command":"gotoTargets","arguments":{"source":{},"line":1}}
	 */

	private static final long serialVersionUID = 1L;
	public static final String NAME = "gotoTargets";

	/**
	 * The source location for which the goto targets are determined.
	 */
	private Source source;

	/**
	 * The line location for which the goto targets are determined.
	 */
	private long line;

	/**
	 * The position within `line` for which the goto targets are determined. It is measured in UTF-16 code units and the client capability `columnsStartAt1` determines whether it is 0- or 1-based.
	 */
	private Long column;

	public GotoTargets() {
		super(NAME);
	}




	@Override
	public void execute(ICommandProcessor processor, IRequestContext context) throws IOException {
		throw new UnsupportedOperationException(NAME + " is not implemented");
	}

	public Source getSource() {
		return source;
	}

	public void setSource(Source source) {
		this.source = source;
	}

	public long getLine() {
		return line;
	}

	public void setLine(long line) {
		this.line = line;
	}

	public Long getColumn() {
		return column;
	}

	public void setColumn(Long column) {
		this.column = column;
	}

	@Override
	protected void writeBody(Map<String, Object> body) {
		JsonValues.put(body, "source", source);
		JsonValues.put(body, "line", line);
		JsonValues.put(body, "column", column);
	}

	@Override
	protected void readBody(Map<String, Object> body) throws JsonException {
		source = Source.fromJson(body.get("source"), "arguments.source");
		line = JsonFields.readRequiredLong(body.get("line"), "arguments.line");
		column = JsonFields.readLong(body.get("column"), "arguments.column");
	}

	@Override
	protected boolean bodyRequired() {
		return true;
	}

}
