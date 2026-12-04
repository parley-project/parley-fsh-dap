package us.bringardner.fsh.dap.type;

import java.util.LinkedHashMap;
import java.util.Map;

import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValue;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * A Module object represents a row in the modules view.
 * The `id` attribute identifies a module in the modules view and is used in a `module` event for identifying a module for adding, updating or deleting.
 * The `name` attribute is used to minimally render the module in the UI.
 * 
 * Additional attributes can be added to the module. They show up in the module view if they have a corresponding `ColumnDescriptor`.
 * 
 * To avoid an unnecessary proliferation of additional attributes with similar semantics but different names, we recommend to re-use attributes from the 'recommended' list below first, and only introduce new attributes if nothing appropriate could be found.
 */
public class Module implements JsonValue {

	/**
	 * Unique identifier for the module.
	 */
	private Object id;

	/**
	 * A name of the module.
	 */
	private String name;

	/**
	 * Logical full path to the module. The exact definition is implementation defined, but usually this would be a full path to the on-disk file for the module.
	 */
	private String path;

	/**
	 * True if the module is optimized.
	 */
	private Boolean isOptimized;

	/**
	 * True if the module is considered 'user code' by a debugger that supports 'Just My Code'.
	 */
	private Boolean isUserCode;

	/**
	 * Version of Module.
	 */
	private String version;

	/**
	 * User-understandable description of if symbols were found for the module (ex: 'Symbols Loaded', 'Symbols not found', etc.)
	 */
	private String symbolStatus;

	/**
	 * Logical full path to the symbol file. The exact definition is implementation defined.
	 */
	private String symbolFilePath;

	/**
	 * Module created or modified, encoded as a RFC 3339 timestamp.
	 */
	private String dateTimeStamp;

	/**
	 * Address range covered by this module.
	 */
	private String addressRange;

	public Object getId() {
		return id;
	}

	public void setId(Object id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getPath() {
		return path;
	}

	public void setPath(String path) {
		this.path = path;
	}

	public Boolean getIsOptimized() {
		return isOptimized;
	}

	public void setIsOptimized(Boolean isOptimized) {
		this.isOptimized = isOptimized;
	}

	public Boolean getIsUserCode() {
		return isUserCode;
	}

	public void setIsUserCode(Boolean isUserCode) {
		this.isUserCode = isUserCode;
	}

	public String getVersion() {
		return version;
	}

	public void setVersion(String version) {
		this.version = version;
	}

	public String getSymbolStatus() {
		return symbolStatus;
	}

	public void setSymbolStatus(String symbolStatus) {
		this.symbolStatus = symbolStatus;
	}

	public String getSymbolFilePath() {
		return symbolFilePath;
	}

	public void setSymbolFilePath(String symbolFilePath) {
		this.symbolFilePath = symbolFilePath;
	}

	public String getDateTimeStamp() {
		return dateTimeStamp;
	}

	public void setDateTimeStamp(String dateTimeStamp) {
		this.dateTimeStamp = dateTimeStamp;
	}

	public String getAddressRange() {
		return addressRange;
	}

	public void setAddressRange(String addressRange) {
		this.addressRange = addressRange;
	}

	@Override
	public Object toJson() {
		Map<String, Object> json = new LinkedHashMap<>();
		JsonValues.put(json, "id", id);
		JsonValues.put(json, "name", name);
		JsonValues.put(json, "path", path);
		JsonValues.put(json, "isOptimized", isOptimized);
		JsonValues.put(json, "isUserCode", isUserCode);
		JsonValues.put(json, "version", version);
		JsonValues.put(json, "symbolStatus", symbolStatus);
		JsonValues.put(json, "symbolFilePath", symbolFilePath);
		JsonValues.put(json, "dateTimeStamp", dateTimeStamp);
		JsonValues.put(json, "addressRange", addressRange);
		return json;
	}

	/** Reads a Module from a parsed JSON value; null stays null. */
	public static Module fromJson(Object value, String what) throws JsonException {
		if (value == null) {
			return null;
		}
		Map<String, Object> json = JsonValues.object(value, what);
		Module ret = new Module();
		ret.id = JsonValues.any(json.get("id"), what + ".id");
		ret.name = JsonValues.string(json.get("name"), what + ".name");
		ret.path = JsonValues.string(json.get("path"), what + ".path");
		ret.isOptimized = JsonValues.bool(json.get("isOptimized"), what + ".isOptimized");
		ret.isUserCode = JsonValues.bool(json.get("isUserCode"), what + ".isUserCode");
		ret.version = JsonValues.string(json.get("version"), what + ".version");
		ret.symbolStatus = JsonValues.string(json.get("symbolStatus"), what + ".symbolStatus");
		ret.symbolFilePath = JsonValues.string(json.get("symbolFilePath"), what + ".symbolFilePath");
		ret.dateTimeStamp = JsonValues.string(json.get("dateTimeStamp"), what + ".dateTimeStamp");
		ret.addressRange = JsonValues.string(json.get("addressRange"), what + ".addressRange");
		return ret;
	}

}
