package us.bringardner.fsh.dap.type;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValue;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * An `ExceptionPathSegment` represents a segment in a path that is used to match leafs or nodes in a tree of exceptions.
 * If a segment consists of more than one name, it matches the names provided if `negate` is false or missing, or it matches anything except the names provided if `negate` is true.
 */
public class ExceptionPathSegment implements JsonValue {

	/**
	 * If false or missing this segment matches the names provided, otherwise it matches anything except the names provided.
	 */
	private Boolean negate;

	/**
	 * Depending on the value of `negate` the names that should match or not match.
	 */
	private List<String> names;

	public Boolean getNegate() {
		return negate;
	}

	public void setNegate(Boolean negate) {
		this.negate = negate;
	}

	public List<String> getNames() {
		return names;
	}

	public void setNames(List<String> names) {
		this.names = names;
	}

	@Override
	public Object toJson() {
		Map<String, Object> json = new LinkedHashMap<>();
		JsonValues.put(json, "negate", negate);
		JsonValues.put(json, "names", names);
		return json;
	}

	/** Reads a ExceptionPathSegment from a parsed JSON value; null stays null. */
	public static ExceptionPathSegment fromJson(Object value, String what) throws JsonException {
		if (value == null) {
			return null;
		}
		Map<String, Object> json = JsonValues.object(value, what);
		ExceptionPathSegment ret = new ExceptionPathSegment();
		ret.negate = JsonValues.bool(json.get("negate"), what + ".negate");
		ret.names = JsonValues.list(json.get("names"), what + ".names", JsonValues::string);
		return ret;
	}

}
