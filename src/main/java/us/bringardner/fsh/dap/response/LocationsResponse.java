package us.bringardner.fsh.dap.response;

import java.util.Map;

import us.bringardner.fsh.dap.base.BaseDapResponse;
import us.bringardner.fsh.dap.protocol.JsonFields;
import us.bringardner.fsh.dap.type.Source;
import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * Response to `locations` request.
 */
public class LocationsResponse extends BaseDapResponse {

	/**
	 * The source containing the location; either `source.path` or `source.sourceReference` must be specified.
	 */
	private Source source;

	/**
	 * The line number of the location. The client capability `linesStartAt1` determines whether it is 0- or 1-based.
	 */
	private long line;

	/**
	 * Position of the location within the `line`. It is measured in UTF-16 code units and the client capability `columnsStartAt1` determines whether it is 0- or 1-based. If no column is given, the first position in the start line is assumed.
	 */
	private Long column;

	/**
	 * End line of the location, present if the location refers to a range.  The client capability `linesStartAt1` determines whether it is 0- or 1-based.
	 */
	private Long endLine;

	/**
	 * End position of the location within `endLine`, present if the location refers to a range. It is measured in UTF-16 code units and the client capability `columnsStartAt1` determines whether it is 0- or 1-based.
	 */
	private Long endColumn;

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
		source = Source.fromJson(body.get("source"), "body.source");
		line = JsonFields.readRequiredLong(body.get("line"), "body.line");
		column = JsonFields.readLong(body.get("column"), "body.column");
		endLine = JsonFields.readLong(body.get("endLine"), "body.endLine");
		endColumn = JsonFields.readLong(body.get("endColumn"), "body.endColumn");
	}

}
