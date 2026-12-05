package us.bringardner.fsh.dap.type;

import java.util.LinkedHashMap;
import java.util.Map;

import us.bringardner.parley.json.JsonException;
import us.bringardner.parley.json.JsonConvertible;
import us.bringardner.parley.json.PlainJson;

/**
 * The checksum of an item calculated by the specified algorithm.
 */
public class Checksum implements JsonConvertible {

	/**
	 * The algorithm used to calculate this checksum.
	 */
	private String algorithm;

	/**
	 * Value of the checksum, encoded as a hexadecimal value.
	 */
	private String checksum;

	public String getAlgorithm() {
		return algorithm;
	}

	public void setAlgorithm(String algorithm) {
		this.algorithm = algorithm;
	}

	public String getChecksum() {
		return checksum;
	}

	public void setChecksum(String checksum) {
		this.checksum = checksum;
	}

	@Override
	public Object toJson() {
		Map<String, Object> json = new LinkedHashMap<>();
		PlainJson.put(json, "algorithm", algorithm);
		PlainJson.put(json, "checksum", checksum);
		return json;
	}

	/** Reads a Checksum from a parsed JSON value; null stays null. */
	public static Checksum fromJson(Object value, String what) throws JsonException {
		if (value == null) {
			return null;
		}
		Map<String, Object> json = PlainJson.object(value, what);
		Checksum ret = new Checksum();
		ret.algorithm = PlainJson.string(json.get("algorithm"), what + ".algorithm");
		ret.checksum = PlainJson.string(json.get("checksum"), what + ".checksum");
		return ret;
	}

}
