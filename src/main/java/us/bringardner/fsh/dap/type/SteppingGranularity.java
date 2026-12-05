package us.bringardner.fsh.dap.type;

/**
 * The granularity of one 'step' in the stepping requests `next`, `stepIn`, `stepOut`, and `stepBack`.
 */
public enum SteppingGranularity {

	/** "statement" */
	STATEMENT("statement"),
	/** "line" */
	LINE("line"),
	/** "instruction" */
	INSTRUCTION("instruction");

	private final String value;

	SteppingGranularity(String value) {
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

	public static SteppingGranularity fromValue(String value) {
		for (SteppingGranularity e : values()) {
			if (e.value.equals(value)) {
				return e;
			}
		}
		return null;
	}
}
