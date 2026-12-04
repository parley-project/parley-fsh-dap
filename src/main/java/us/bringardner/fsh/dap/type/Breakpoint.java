package us.bringardner.fsh.dap.type;

import java.util.LinkedHashMap;
import java.util.Map;

import us.bringardner.fsh.dap.protocol.JsonFields;
import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValue;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * Information about a breakpoint created in `setBreakpoints`, `setFunctionBreakpoints`, `setInstructionBreakpoints`, or `setDataBreakpoints` requests.
 */
public class Breakpoint implements JsonValue {

	/**
	 * The identifier for the breakpoint. It is needed if breakpoint events are used to update or remove breakpoints.
	 */
	private Long id;

	/**
	 * If true, the breakpoint could be set (but not necessarily at the desired location).
	 */
	private boolean verified;

	/**
	 * A message about the state of the breakpoint.
	 * This is shown to the user and can be used to explain why a breakpoint could not be verified.
	 */
	private String message;

	/**
	 * The source where the breakpoint is located.
	 */
	private Source source;

	/**
	 * The start line of the actual range covered by the breakpoint.
	 */
	private Long line;

	/**
	 * Start position of the source range covered by the breakpoint. It is measured in UTF-16 code units and the client capability `columnsStartAt1` determines whether it is 0- or 1-based.
	 */
	private Long column;

	/**
	 * The end line of the actual range covered by the breakpoint.
	 */
	private Long endLine;

	/**
	 * End position of the source range covered by the breakpoint. It is measured in UTF-16 code units and the client capability `columnsStartAt1` determines whether it is 0- or 1-based.
	 * If no end line is given, then the end column is assumed to be in the start line.
	 */
	private Long endColumn;

	/**
	 * A memory reference to where the breakpoint is set.
	 */
	private String instructionReference;

	/**
	 * The offset from the instruction reference.
	 * This can be negative.
	 */
	private Long offset;

	/**
	 * A machine-readable explanation of why a breakpoint may not be verified. If a breakpoint is verified or a specific reason is not known, the adapter should omit this property. Possible values include:
	 * 
	 * - `pending`: Indicates a breakpoint might be verified in the future, but the adapter cannot verify it in the current state.
	 *  - `failed`: Indicates a breakpoint was not able to be verified, and the adapter does not believe it can be verified without intervention.
	 */
	private String reason;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public boolean isVerified() {
		return verified;
	}

	public void setVerified(boolean verified) {
		this.verified = verified;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

	public Source getSource() {
		return source;
	}

	public void setSource(Source source) {
		this.source = source;
	}

	public Long getLine() {
		return line;
	}

	public void setLine(Long line) {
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

	public String getInstructionReference() {
		return instructionReference;
	}

	public void setInstructionReference(String instructionReference) {
		this.instructionReference = instructionReference;
	}

	public Long getOffset() {
		return offset;
	}

	public void setOffset(Long offset) {
		this.offset = offset;
	}

	public String getReason() {
		return reason;
	}

	public void setReason(String reason) {
		this.reason = reason;
	}

	@Override
	public Object toJson() {
		Map<String, Object> json = new LinkedHashMap<>();
		JsonValues.put(json, "id", id);
		JsonValues.put(json, "verified", verified);
		JsonValues.put(json, "message", message);
		JsonValues.put(json, "source", source);
		JsonValues.put(json, "line", line);
		JsonValues.put(json, "column", column);
		JsonValues.put(json, "endLine", endLine);
		JsonValues.put(json, "endColumn", endColumn);
		JsonValues.put(json, "instructionReference", instructionReference);
		JsonValues.put(json, "offset", offset);
		JsonValues.put(json, "reason", reason);
		return json;
	}

	/** Reads a Breakpoint from a parsed JSON value; null stays null. */
	public static Breakpoint fromJson(Object value, String what) throws JsonException {
		if (value == null) {
			return null;
		}
		Map<String, Object> json = JsonValues.object(value, what);
		Breakpoint ret = new Breakpoint();
		ret.id = JsonFields.readLong(json.get("id"), what + ".id");
		ret.verified = JsonFields.readRequiredBoolean(json.get("verified"), what + ".verified");
		ret.message = JsonValues.string(json.get("message"), what + ".message");
		ret.source = Source.fromJson(json.get("source"), what + ".source");
		ret.line = JsonFields.readLong(json.get("line"), what + ".line");
		ret.column = JsonFields.readLong(json.get("column"), what + ".column");
		ret.endLine = JsonFields.readLong(json.get("endLine"), what + ".endLine");
		ret.endColumn = JsonFields.readLong(json.get("endColumn"), what + ".endColumn");
		ret.instructionReference = JsonValues.string(json.get("instructionReference"), what + ".instructionReference");
		ret.offset = JsonFields.readLong(json.get("offset"), what + ".offset");
		ret.reason = JsonValues.string(json.get("reason"), what + ".reason");
		return ret;
	}

}
