package us.bringardner.fsh.dap.type;

/**
 * Describes one or more type of breakpoint a `BreakpointMode` applies to. This is a non-exhaustive enumeration and may expand as future breakpoint types are added.
 */
public enum BreakpointModeApplicability {

	/** "source" */
	SOURCE("source"),
	/** "exception" */
	EXCEPTION("exception"),
	/** "data" */
	DATA("data"),
	/** "instruction" */
	INSTRUCTION("instruction");

	private final String value;

	BreakpointModeApplicability(String value) {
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

	public static BreakpointModeApplicability fromValue(String value) {
		for (BreakpointModeApplicability e : values()) {
			if (e.value.equals(value)) {
				return e;
			}
		}
		return null;
	}
}
