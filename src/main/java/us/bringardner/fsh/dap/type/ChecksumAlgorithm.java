package us.bringardner.fsh.dap.type;

/**
 * Names of checksum algorithms that may be supported by a debug adapter.
 */
public enum ChecksumAlgorithm {

	/** "MD5" */
	MD5("MD5"),
	/** "SHA1" */
	SHA1("SHA1"),
	/** "SHA256" */
	SHA256("SHA256"),
	/** "timestamp" */
	TIMESTAMP("timestamp");

	private final String value;

	ChecksumAlgorithm(String value) {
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

	public static ChecksumAlgorithm fromValue(String value) {
		for (ChecksumAlgorithm e : values()) {
			if (e.value.equals(value)) {
				return e;
			}
		}
		return null;
	}
}
