package us.bringardner.fsh.dap.type;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import us.bringardner.fsh.dap.protocol.JsonFields;
import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValue;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * A `Source` is a descriptor for source code.
 * It is returned from the debug adapter as part of a `StackFrame` and it is used by clients when specifying breakpoints.
 */
public class Source implements JsonValue {

	/**
	 * The short name of the source. Every source returned from the debug adapter has a name.
	 * When sending a source to the debug adapter this name is optional.
	 */
	private String name;

	/**
	 * The path of the source to be shown in the UI.
	 * It is only used to locate and load the content of the source if no `sourceReference` is specified (or its value is 0).
	 */
	private String path;

	/**
	 * If the value > 0 the contents of the source must be retrieved through the `source` request (even if a path is specified).
	 * Since a `sourceReference` is only valid for a session, it can not be used to persist a source.
	 * The value should be less than or equal to 2147483647 (2^31-1).
	 */
	private Long sourceReference;

	/**
	 * A hint for how to present the source in the UI.
	 * A value of `deemphasize` can be used to indicate that the source is not available or that it is skipped on stepping.
	 */
	private String presentationHint;

	/**
	 * The origin of this source. For example, 'internal module', 'inlined content from source map', etc.
	 */
	private String origin;

	/**
	 * A list of sources that are related to this source. These may be the source that generated this source.
	 */
	private List<Source> sources;

	/**
	 * Additional data that a debug adapter might want to loop through the client.
	 * The client should leave the data intact and persist it across sessions. The client should not interpret the data.
	 */
	private Object adapterData;

	/**
	 * The checksums associated with this file.
	 */
	private List<Checksum> checksums;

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

	public Long getSourceReference() {
		return sourceReference;
	}

	public void setSourceReference(Long sourceReference) {
		this.sourceReference = sourceReference;
	}

	public String getPresentationHint() {
		return presentationHint;
	}

	public void setPresentationHint(String presentationHint) {
		this.presentationHint = presentationHint;
	}

	public String getOrigin() {
		return origin;
	}

	public void setOrigin(String origin) {
		this.origin = origin;
	}

	public List<Source> getSources() {
		return sources;
	}

	public void setSources(List<Source> sources) {
		this.sources = sources;
	}

	public Object getAdapterData() {
		return adapterData;
	}

	public void setAdapterData(Object adapterData) {
		this.adapterData = adapterData;
	}

	public List<Checksum> getChecksums() {
		return checksums;
	}

	public void setChecksums(List<Checksum> checksums) {
		this.checksums = checksums;
	}

	@Override
	public Object toJson() {
		Map<String, Object> json = new LinkedHashMap<>();
		JsonValues.put(json, "name", name);
		JsonValues.put(json, "path", path);
		JsonValues.put(json, "sourceReference", sourceReference);
		JsonValues.put(json, "presentationHint", presentationHint);
		JsonValues.put(json, "origin", origin);
		JsonValues.put(json, "sources", sources);
		JsonValues.put(json, "adapterData", adapterData);
		JsonValues.put(json, "checksums", checksums);
		return json;
	}

	/** Reads a Source from a parsed JSON value; null stays null. */
	public static Source fromJson(Object value, String what) throws JsonException {
		if (value == null) {
			return null;
		}
		Map<String, Object> json = JsonValues.object(value, what);
		Source ret = new Source();
		ret.name = JsonValues.string(json.get("name"), what + ".name");
		ret.path = JsonValues.string(json.get("path"), what + ".path");
		ret.sourceReference = JsonFields.readLong(json.get("sourceReference"), what + ".sourceReference");
		ret.presentationHint = JsonValues.string(json.get("presentationHint"), what + ".presentationHint");
		ret.origin = JsonValues.string(json.get("origin"), what + ".origin");
		ret.sources = JsonValues.list(json.get("sources"), what + ".sources", Source::fromJson);
		ret.adapterData = JsonValues.any(json.get("adapterData"), what + ".adapterData");
		ret.checksums = JsonValues.list(json.get("checksums"), what + ".checksums", Checksum::fromJson);
		return ret;
	}

}
