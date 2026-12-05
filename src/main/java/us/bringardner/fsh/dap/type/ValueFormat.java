package us.bringardner.fsh.dap.type;

import java.util.LinkedHashMap;
import java.util.Map;

import us.bringardner.parley.json.JsonException;
import us.bringardner.parley.json.JsonConvertible;
import us.bringardner.parley.json.PlainJson;

/**
 * Provides formatting information for a value.
 */
public class ValueFormat implements JsonConvertible {

	/**
	 * Display the value in hex.
	 */
	private Boolean hex;

	public Boolean getHex() {
		return hex;
	}

	public void setHex(Boolean hex) {
		this.hex = hex;
	}

	@Override
	public Object toJson() {
		Map<String, Object> json = new LinkedHashMap<>();
		PlainJson.put(json, "hex", hex);
		return json;
	}

	/** Reads a ValueFormat from a parsed JSON value; null stays null. */
	public static ValueFormat fromJson(Object value, String what) throws JsonException {
		if (value == null) {
			return null;
		}
		Map<String, Object> json = PlainJson.object(value, what);
		ValueFormat ret = new ValueFormat();
		ret.hex = PlainJson.bool(json.get("hex"), what + ".hex");
		return ret;
	}

}
