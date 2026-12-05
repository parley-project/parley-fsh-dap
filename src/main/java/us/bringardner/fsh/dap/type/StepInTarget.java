package us.bringardner.fsh.dap.type;

import java.util.LinkedHashMap;
import java.util.Map;

import us.bringardner.fsh.dap.protocol.JsonFields;
import us.bringardner.parley.json.JsonException;
import us.bringardner.parley.json.JsonConvertible;
import us.bringardner.parley.json.PlainJson;

/**
 * A `StepInTarget` can be used in the `stepIn` request and determines into which single target the `stepIn` request should step.
 */
public class StepInTarget implements JsonConvertible {

	/**
	 * Unique identifier for a step-in target.
	 */
	private long id;

	/**
	 * The name of the step-in target (shown in the UI).
	 */
	private String label;

	/**
	 * The line of the step-in target.
	 */
	private Long line;

	/**
	 * Start position of the range covered by the step in target. It is measured in UTF-16 code units and the client capability `columnsStartAt1` determines whether it is 0- or 1-based.
	 */
	private Long column;

	/**
	 * The end line of the range covered by the step-in target.
	 */
	private Long endLine;

	/**
	 * End position of the range covered by the step in target. It is measured in UTF-16 code units and the client capability `columnsStartAt1` determines whether it is 0- or 1-based.
	 */
	private Long endColumn;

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

	@Override
	public Object toJson() {
		Map<String, Object> json = new LinkedHashMap<>();
		PlainJson.put(json, "id", id);
		PlainJson.put(json, "label", label);
		PlainJson.put(json, "line", line);
		PlainJson.put(json, "column", column);
		PlainJson.put(json, "endLine", endLine);
		PlainJson.put(json, "endColumn", endColumn);
		return json;
	}

	/** Reads a StepInTarget from a parsed JSON value; null stays null. */
	public static StepInTarget fromJson(Object value, String what) throws JsonException {
		if (value == null) {
			return null;
		}
		Map<String, Object> json = PlainJson.object(value, what);
		StepInTarget ret = new StepInTarget();
		ret.id = JsonFields.readRequiredLong(json.get("id"), what + ".id");
		ret.label = PlainJson.string(json.get("label"), what + ".label");
		ret.line = JsonFields.readLong(json.get("line"), what + ".line");
		ret.column = JsonFields.readLong(json.get("column"), what + ".column");
		ret.endLine = JsonFields.readLong(json.get("endLine"), what + ".endLine");
		ret.endColumn = JsonFields.readLong(json.get("endColumn"), what + ".endColumn");
		return ret;
	}

}
