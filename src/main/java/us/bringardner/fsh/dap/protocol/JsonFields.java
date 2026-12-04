package us.bringardner.fsh.dap.protocol;

import java.math.BigInteger;

import us.bringardner.parley.dap.json.JsonException;

/**
 * Readers for the JSON numbers and booleans that JsonValues does not cover:
 * DAP integers are Java long, and a required member must be present.
 */
public class JsonFields {

	private JsonFields() {
	}

	/** An integer member that may be missing. */
	public static Long readLong(Object value, String what) throws JsonException {
		if (value == null) {
			return null;
		}
		if (value instanceof BigInteger) {
			BigInteger big = (BigInteger) value;
			if (big.bitLength() > 63) {
				throw new JsonException(what + " is too large for an integer: " + value);
			}
			return big.longValue();
		}
		if (value instanceof Number) {
			double d = ((Number) value).doubleValue();
			if (d != Math.rint(d) || Math.abs(d) >= 9.2e18) {
				throw new JsonException(what + " must be an integer, not " + value);
			}
			return ((Number) value).longValue();
		}
		throw new JsonException(what + " must be an integer");
	}

	public static long readRequiredLong(Object value, String what) throws JsonException {
		Long ret = readLong(value, what);
		if (ret == null) {
			throw new JsonException(what + " is required");
		}
		return ret;
	}

	public static double readRequiredDouble(Object value, String what) throws JsonException {
		if (value instanceof Number) {
			return ((Number) value).doubleValue();
		}
		throw new JsonException(what + (value == null ? " is required" : " must be a number"));
	}

	public static boolean readRequiredBoolean(Object value, String what) throws JsonException {
		if (value instanceof Boolean) {
			return (Boolean) value;
		}
		throw new JsonException(what + (value == null ? " is required" : " must be true or false"));
	}

}
