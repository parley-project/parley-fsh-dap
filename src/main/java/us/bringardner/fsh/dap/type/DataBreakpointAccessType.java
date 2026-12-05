package us.bringardner.fsh.dap.type;

/**
 * This enumeration defines all possible access types for data breakpoints.
 */
public enum DataBreakpointAccessType {

	/** "read" */
	READ("read"),
	/** "write" */
	WRITE("write"),
	/** "readWrite" */
	READWRITE("readWrite");

	private final String value;

	DataBreakpointAccessType(String value) {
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

	public static DataBreakpointAccessType fromValue(String value) {
		for (DataBreakpointAccessType e : values()) {
			if (e.value.equals(value)) {
				return e;
			}
		}
		return null;
	}
}
