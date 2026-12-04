package us.bringardner.fsh.dap.type;

import java.util.LinkedHashMap;
import java.util.Map;

import us.bringardner.fsh.dap.protocol.JsonFields;
import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValue;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * A `GotoTarget` describes a code location that can be used as a target in the `goto` request.
 * The possible goto targets can be determined via the `gotoTargets` request.
 */
public class GotoTarget implements JsonValue {

	/**
	 * Unique identifier for a goto target. This is used in the `goto` request.
	 */
	private long id;

	/**
	 * The name of the goto target (shown in the UI).
	 */
	private String label;

	/**
	 * The line of the goto target.
	 */
	private long line;

	/**
	 * The column of the goto target.
	 */
	private Long column;

	/**
	 * The end line of the range covered by the goto target.
	 */
	private Long endLine;

	/**
	 * The end column of the range covered by the goto target.
	 */
	private Long endColumn;

	/**
	 * A memory reference for the instruction pointer value represented by this target.
	 */
	private String instructionPointerReference;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getLabel() {
		return label;
	}

	public void setLabel(String label) {
		this.label = label;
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

	public String getInstructionPointerReference() {
		return instructionPointerReference;
	}

	public void setInstructionPointerReference(String instructionPointerReference) {
		this.instructionPointerReference = instructionPointerReference;
	}

	@Override
	public Object toJson() {
		Map<String, Object> json = new LinkedHashMap<>();
		JsonValues.put(json, "id", id);
		JsonValues.put(json, "label", label);
		JsonValues.put(json, "line", line);
		JsonValues.put(json, "column", column);
		JsonValues.put(json, "endLine", endLine);
		JsonValues.put(json, "endColumn", endColumn);
		JsonValues.put(json, "instructionPointerReference", instructionPointerReference);
		return json;
	}

	/** Reads a GotoTarget from a parsed JSON value; null stays null. */
	public static GotoTarget fromJson(Object value, String what) throws JsonException {
		if (value == null) {
			return null;
		}
		Map<String, Object> json = JsonValues.object(value, what);
		GotoTarget ret = new GotoTarget();
		ret.id = JsonFields.readRequiredLong(json.get("id"), what + ".id");
		ret.label = JsonValues.string(json.get("label"), what + ".label");
		ret.line = JsonFields.readRequiredLong(json.get("line"), what + ".line");
		ret.column = JsonFields.readLong(json.get("column"), what + ".column");
		ret.endLine = JsonFields.readLong(json.get("endLine"), what + ".endLine");
		ret.endColumn = JsonFields.readLong(json.get("endColumn"), what + ".endColumn");
		ret.instructionPointerReference = JsonValues.string(json.get("instructionPointerReference"), what + ".instructionPointerReference");
		return ret;
	}

}
