package us.bringardner.fsh.dap.type;

/**
 * This enumeration defines all possible conditions when a thrown exception should result in a break.
 * never: never breaks,
 * always: always breaks,
 * unhandled: breaks when exception unhandled,
 * userUnhandled: breaks if the exception is not handled by user code.
 */
public enum ExceptionBreakMode {

	/** "never" */
	NEVER("never"),
	/** "always" */
	ALWAYS("always"),
	/** "unhandled" */
	UNHANDLED("unhandled"),
	/** "userUnhandled" */
	USERUNHANDLED("userUnhandled");

	private final String value;

	ExceptionBreakMode(String value) {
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

	public static ExceptionBreakMode fromValue(String value) {
		for (ExceptionBreakMode e : values()) {
			if (e.value.equals(value)) {
				return e;
			}
		}
		return null;
	}
}
