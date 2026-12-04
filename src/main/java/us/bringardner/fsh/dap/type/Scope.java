package us.bringardner.fsh.dap.type;

import java.util.LinkedHashMap;
import java.util.Map;

import us.bringardner.fsh.dap.protocol.JsonFields;
import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValue;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * A `Scope` is a named container for variables. Optionally a scope can map to a source or a range within a source.
 */
public class Scope implements JsonValue {

	/**
	 * Name of the scope such as 'Arguments', 'Locals', or 'Registers'. This string is shown in the UI as is and can be translated.
	 */
	private String name;

	/**
	 * A hint for how to present this scope in the UI. If this attribute is missing, the scope is shown with a generic UI.
	 */
	private String presentationHint;

	/**
	 * The variables of this scope can be retrieved by passing the value of `variablesReference` to the `variables` request as long as execution remains suspended. See 'Lifetime of Object References' in the Overview section for details.
	 */
	private long variablesReference;

	/**
	 * The number of named variables in this scope.
	 * The client can use this information to present the variables in a paged UI and fetch them in chunks.
	 */
	private Long namedVariables;

	/**
	 * The number of indexed variables in this scope.
	 * The client can use this information to present the variables in a paged UI and fetch them in chunks.
	 */
	private Long indexedVariables;

	/**
	 * If true, the number of variables in this scope is large or expensive to retrieve.
	 */
	private boolean expensive;

	/**
	 * The source for this scope.
	 */
	private Source source;

	/**
	 * The start line of the range covered by this scope.
	 */
	private Long line;

	/**
	 * Start position of the range covered by the scope. It is measured in UTF-16 code units and the client capability `columnsStartAt1` determines whether it is 0- or 1-based.
	 */
	private Long column;

	/**
	 * The end line of the range covered by this scope.
	 */
	private Long endLine;

	/**
	 * End position of the range covered by the scope. It is measured in UTF-16 code units and the client capability `columnsStartAt1` determines whether it is 0- or 1-based.
	 */
	private Long endColumn;

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getPresentationHint() {
		return presentationHint;
	}

	public void setPresentationHint(String presentationHint) {
		this.presentationHint = presentationHint;
	}

	public long getVariablesReference() {
		return variablesReference;
	}

	public void setVariablesReference(long variablesReference) {
		this.variablesReference = variablesReference;
	}

	public Long getNamedVariables() {
		return namedVariables;
	}

	public void setNamedVariables(Long namedVariables) {
		this.namedVariables = namedVariables;
	}

	public Long getIndexedVariables() {
		return indexedVariables;
	}

	public void setIndexedVariables(Long indexedVariables) {
		this.indexedVariables = indexedVariables;
	}

	public boolean isExpensive() {
		return expensive;
	}

	public void setExpensive(boolean expensive) {
		this.expensive = expensive;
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

	@Override
	public Object toJson() {
		Map<String, Object> json = new LinkedHashMap<>();
		JsonValues.put(json, "name", name);
		JsonValues.put(json, "presentationHint", presentationHint);
		JsonValues.put(json, "variablesReference", variablesReference);
		JsonValues.put(json, "namedVariables", namedVariables);
		JsonValues.put(json, "indexedVariables", indexedVariables);
		JsonValues.put(json, "expensive", expensive);
		JsonValues.put(json, "source", source);
		JsonValues.put(json, "line", line);
		JsonValues.put(json, "column", column);
		JsonValues.put(json, "endLine", endLine);
		JsonValues.put(json, "endColumn", endColumn);
		return json;
	}

	/** Reads a Scope from a parsed JSON value; null stays null. */
	public static Scope fromJson(Object value, String what) throws JsonException {
		if (value == null) {
			return null;
		}
		Map<String, Object> json = JsonValues.object(value, what);
		Scope ret = new Scope();
		ret.name = JsonValues.string(json.get("name"), what + ".name");
		ret.presentationHint = JsonValues.string(json.get("presentationHint"), what + ".presentationHint");
		ret.variablesReference = JsonFields.readRequiredLong(json.get("variablesReference"), what + ".variablesReference");
		ret.namedVariables = JsonFields.readLong(json.get("namedVariables"), what + ".namedVariables");
		ret.indexedVariables = JsonFields.readLong(json.get("indexedVariables"), what + ".indexedVariables");
		ret.expensive = JsonFields.readRequiredBoolean(json.get("expensive"), what + ".expensive");
		ret.source = Source.fromJson(json.get("source"), what + ".source");
		ret.line = JsonFields.readLong(json.get("line"), what + ".line");
		ret.column = JsonFields.readLong(json.get("column"), what + ".column");
		ret.endLine = JsonFields.readLong(json.get("endLine"), what + ".endLine");
		ret.endColumn = JsonFields.readLong(json.get("endColumn"), what + ".endColumn");
		return ret;
	}

}
