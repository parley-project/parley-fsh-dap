package us.bringardner.fsh.dap.type;

/**
 * Logical areas that can be invalidated by the `invalidated` event.
 */
public enum InvalidatedAreas {

	/** "all" */
	ALL("all"),
	/** "stacks" */
	STACKS("stacks"),
	/** "threads" */
	THREADS("threads"),
	/** "variables" */
	VARIABLES("variables");

	private final String value;

	InvalidatedAreas(String value) {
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

	public static InvalidatedAreas fromValue(String value) {
		for (InvalidatedAreas e : values()) {
			if (e.value.equals(value)) {
				return e;
			}
		}
		return null;
	}
}
