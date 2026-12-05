package us.bringardner.fsh.dap.type;

/**
 * Some predefined types for the CompletionItem. Please note that not all clients have specific icons for all of them.
 */
public enum CompletionItemType {

	/** "method" */
	METHOD("method"),
	/** "function" */
	FUNCTION("function"),
	/** "constructor" */
	CONSTRUCTOR("constructor"),
	/** "field" */
	FIELD("field"),
	/** "variable" */
	VARIABLE("variable"),
	/** "class" */
	CLASS("class"),
	/** "interface" */
	INTERFACE("interface"),
	/** "module" */
	MODULE("module"),
	/** "property" */
	PROPERTY("property"),
	/** "unit" */
	UNIT("unit"),
	/** "value" */
	VALUE("value"),
	/** "enum" */
	ENUM("enum"),
	/** "keyword" */
	KEYWORD("keyword"),
	/** "snippet" */
	SNIPPET("snippet"),
	/** "text" */
	TEXT("text"),
	/** "color" */
	COLOR("color"),
	/** "file" */
	FILE("file"),
	/** "reference" */
	REFERENCE("reference"),
	/** "customcolor" */
	CUSTOMCOLOR("customcolor");

	private final String value;

	CompletionItemType(String value) {
		this.value = value;
	}

	public String getValue() {
		return value;
	}

	/** The wire value, which is what PlainJson.write writes for an enum. */
	@Override
	public String toString() {
		return value;
	}

	public static CompletionItemType fromValue(String value) {
		for (CompletionItemType e : values()) {
			if (e.value.equals(value)) {
				return e;
			}
		}
		return null;
	}
}
