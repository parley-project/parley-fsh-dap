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
 * The `breakpointLocations` request returns all possible locations for source breakpoints in a given range.
 */
public class BreakpointLocations extends AbstractDapRequest {
	/**
	 *{"seq":1,"type":"request","command":"breakpointLocations"}
	 */

	private static final long serialVersionUID = 1L;
	public static final String NAME = "breakpointLocations";

	/**
	 * The source location of the breakpoints; either `source.path` or `source.sourceReference` must be specified.
	 */
	private Source source;

	/**
	 * Start line of range to search possible breakpoint locations in. If only the line is specified, the request returns all possible locations in that line.
	 */
	private long line;

	/**
	 * Start position within `line` to search possible breakpoint locations in. It is measured in UTF-16 code units and the client capability `columnsStartAt1` determines whether it is 0- or 1-based. If no column is given, the first position in the start line is assumed.
	 */
	private Long column;

	/**
	 * End line of range to search possible breakpoint locations in. If no end line is given, then the end line is assumed to be the start line.
	 */
	private Long endLine;

	/**
	 * End position within `endLine` to search possible breakpoint locations in. It is measured in UTF-16 code units and the client capability `columnsStartAt1` determines whether it is 0- or 1-based. If no end column is given, the last position in the end line is assumed.
	 */
	private Long endColumn;

	public BreakpointLocations() {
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

	public Long getEndLine() {
		return endLine;
	}

	public void setEndLine(Long endLine) {
		this.endLine = endLine;
	}

	public Long getEndColumn() {
		return endColumn;
	}

	public void setEndColumn(Long endColumn) {
		this.endColumn = endColumn;
	}

	@Override
	protected void writeBody(Map<String, Object> body) {
		JsonValues.put(body, "source", source);
		JsonValues.put(body, "line", line);
		JsonValues.put(body, "column", column);
		JsonValues.put(body, "endLine", endLine);
		JsonValues.put(body, "endColumn", endColumn);
	}

	@Override
	protected void readBody(Map<String, Object> body) throws JsonException {
		source = Source.fromJson(body.get("source"), "arguments.source");
		line = JsonFields.readRequiredLong(body.get("line"), "arguments.line");
		column = JsonFields.readLong(body.get("column"), "arguments.column");
		endLine = JsonFields.readLong(body.get("endLine"), "arguments.endLine");
		endColumn = JsonFields.readLong(body.get("endColumn"), "arguments.endColumn");
	}

}
