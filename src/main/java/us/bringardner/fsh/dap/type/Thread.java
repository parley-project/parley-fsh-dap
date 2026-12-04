package us.bringardner.fsh.dap.type;

import java.util.LinkedHashMap;
import java.util.Map;

import us.bringardner.fsh.dap.protocol.JsonFields;
import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValue;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * A Thread
 */
public class Thread implements JsonValue {

	/**
	 * Unique identifier for the thread.
	 */
	private long id;

	/**
	 * The name of the thread.
	 */
	private String name;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	@Override
	public Object toJson() {
		Map<String, Object> json = new LinkedHashMap<>();
		JsonValues.put(json, "id", id);
		JsonValues.put(json, "name", name);
		return json;
	}

	/** Reads a Thread from a parsed JSON value; null stays null. */
	public static Thread fromJson(Object value, String what) throws JsonException {
		if (value == null) {
			return null;
		}
		Map<String, Object> json = JsonValues.object(value, what);
		Thread ret = new Thread();
		ret.id = JsonFields.readRequiredLong(json.get("id"), what + ".id");
		ret.name = JsonValues.string(json.get("name"), what + ".name");
		return ret;
	}

}
