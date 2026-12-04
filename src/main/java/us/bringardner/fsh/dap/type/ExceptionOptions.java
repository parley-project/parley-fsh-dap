package us.bringardner.fsh.dap.type;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValue;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * An `ExceptionOptions` assigns configuration options to a set of exceptions.
 */
public class ExceptionOptions implements JsonValue {

	/**
	 * A path that selects a single or multiple exceptions in a tree. If `path` is missing, the whole tree is selected.
	 * By convention the first segment of the path is a category that is used to group exceptions in the UI.
	 */
	private List<ExceptionPathSegment> path;

	/**
	 * Condition when a thrown exception should result in a break.
	 */
	private String breakMode;

	public List<ExceptionPathSegment> getPath() {
		return path;
	}

	public void setPath(List<ExceptionPathSegment> path) {
		this.path = path;
	}

	public String getBreakMode() {
		return breakMode;
	}

	public void setBreakMode(String breakMode) {
		this.breakMode = breakMode;
	}

	@Override
	public Object toJson() {
		Map<String, Object> json = new LinkedHashMap<>();
		JsonValues.put(json, "path", path);
		JsonValues.put(json, "breakMode", breakMode);
		return json;
	}

	/** Reads a ExceptionOptions from a parsed JSON value; null stays null. */
	public static ExceptionOptions fromJson(Object value, String what) throws JsonException {
		if (value == null) {
			return null;
		}
		Map<String, Object> json = JsonValues.object(value, what);
		ExceptionOptions ret = new ExceptionOptions();
		ret.path = JsonValues.list(json.get("path"), what + ".path", ExceptionPathSegment::fromJson);
		ret.breakMode = JsonValues.string(json.get("breakMode"), what + ".breakMode");
		return ret;
	}

}
