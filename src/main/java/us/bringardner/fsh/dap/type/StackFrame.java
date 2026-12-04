package us.bringardner.fsh.dap.type;

import java.util.LinkedHashMap;
import java.util.Map;

import us.bringardner.fsh.dap.protocol.JsonFields;
import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValue;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * A Stackframe contains the source location.
 */
public class StackFrame implements JsonValue {

	/**
	 * An identifier for the stack frame. It must be unique across all threads.
	 * This id can be used to retrieve the scopes of the frame with the `scopes` request or to restart the execution of a stack frame.
	 */
	private long id;

	/**
	 * The name of the stack frame, typically a method name.
	 */
	private String name;

	/**
	 * The source of the frame.
	 */
	private Source source;

	/**
	 * The line within the source of the frame. If the source attribute is missing or doesn't exist, `line` is 0 and should be ignored by the client.
	 */
	private long line;

	/**
	 * Start position of the range covered by the stack frame. It is measured in UTF-16 code units and the client capability `columnsStartAt1` determines whether it is 0- or 1-based. If attribute `source` is missing or doesn't exist, `column` is 0 and should be ignored by the client.
	 */
	private long column;

	/**
	 * The end line of the range covered by the stack frame.
	 */
	private Long endLine;

	/**
	 * End position of the range covered by the stack frame. It is measured in UTF-16 code units and the client capability `columnsStartAt1` determines whether it is 0- or 1-based.
	 */
	private Long endColumn;

	/**
	 * Indicates whether this frame can be restarted with the `restartFrame` request. Clients should only use this if the debug adapter supports the `restart` request and the corresponding capability `supportsRestartFrame` is true. If a debug adapter has this capability, then `canRestart` defaults to `true` if the property is absent.
	 */
	private Boolean canRestart;

	/**
	 * A memory reference for the current instruction pointer in this frame.
	 */
	private String instructionPointerReference;

	/**
	 * The module associated with this frame, if any.
	 */
	private Object moduleId;

	/**
	 * A hint for how to present this frame in the UI.
	 * A value of `label` can be used to indicate that the frame is an artificial frame that is used as a visual label or separator. A value of `subtle` can be used to change the appearance of a frame in a 'subtle' way.
	 */
	private String presentationHint;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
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

	public long getColumn() {
		return column;
	}

	public void setColumn(long column) {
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

	public Boolean getCanRestart() {
		return canRestart;
	}

	public void setCanRestart(Boolean canRestart) {
		this.canRestart = canRestart;
	}

	public String getInstructionPointerReference() {
		return instructionPointerReference;
	}

	public void setInstructionPointerReference(String instructionPointerReference) {
		this.instructionPointerReference = instructionPointerReference;
	}

	public Object getModuleId() {
		return moduleId;
	}

	public void setModuleId(Object moduleId) {
		this.moduleId = moduleId;
	}

	public String getPresentationHint() {
		return presentationHint;
	}

	public void setPresentationHint(String presentationHint) {
		this.presentationHint = presentationHint;
	}

	@Override
	public Object toJson() {
		Map<String, Object> json = new LinkedHashMap<>();
		JsonValues.put(json, "id", id);
		JsonValues.put(json, "name", name);
		JsonValues.put(json, "source", source);
		JsonValues.put(json, "line", line);
		JsonValues.put(json, "column", column);
		JsonValues.put(json, "endLine", endLine);
		JsonValues.put(json, "endColumn", endColumn);
		JsonValues.put(json, "canRestart", canRestart);
		JsonValues.put(json, "instructionPointerReference", instructionPointerReference);
		JsonValues.put(json, "moduleId", moduleId);
		JsonValues.put(json, "presentationHint", presentationHint);
		return json;
	}

	/** Reads a StackFrame from a parsed JSON value; null stays null. */
	public static StackFrame fromJson(Object value, String what) throws JsonException {
		if (value == null) {
			return null;
		}
		Map<String, Object> json = JsonValues.object(value, what);
		StackFrame ret = new StackFrame();
		ret.id = JsonFields.readRequiredLong(json.get("id"), what + ".id");
		ret.name = JsonValues.string(json.get("name"), what + ".name");
		ret.source = Source.fromJson(json.get("source"), what + ".source");
		ret.line = JsonFields.readRequiredLong(json.get("line"), what + ".line");
		ret.column = JsonFields.readRequiredLong(json.get("column"), what + ".column");
		ret.endLine = JsonFields.readLong(json.get("endLine"), what + ".endLine");
		ret.endColumn = JsonFields.readLong(json.get("endColumn"), what + ".endColumn");
		ret.canRestart = JsonValues.bool(json.get("canRestart"), what + ".canRestart");
		ret.instructionPointerReference = JsonValues.string(json.get("instructionPointerReference"), what + ".instructionPointerReference");
		ret.moduleId = JsonValues.any(json.get("moduleId"), what + ".moduleId");
		ret.presentationHint = JsonValues.string(json.get("presentationHint"), what + ".presentationHint");
		return ret;
	}

}
