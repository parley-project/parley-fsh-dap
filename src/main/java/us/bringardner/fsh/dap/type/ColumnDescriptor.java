package us.bringardner.fsh.dap.type;

import java.util.LinkedHashMap;
import java.util.Map;

import us.bringardner.fsh.dap.protocol.JsonFields;
import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValue;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * A `ColumnDescriptor` specifies what module attribute to show in a column of the modules view, how to format it,
 * and what the column's label should be.
 * It is only used if the underlying UI actually supports this level of customization.
 */
public class ColumnDescriptor implements JsonValue {

	/**
	 * Name of the attribute rendered in this column.
	 */
	private String attributeName;

	/**
	 * Header UI label of column.
	 */
	private String label;

	/**
	 * Format to use for the rendered values in this column. TBD how the format strings looks like.
	 */
	private String format;

	/**
	 * Datatype of values in this column. Defaults to `string` if not specified.
	 */
	private String type;

	/**
	 * Width of this column in characters (hint only).
	 */
	private Long width;

	public String getAttributeName() {
		return attributeName;
	}

	public void setAttributeName(String attributeName) {
		this.attributeName = attributeName;
	}

	public String getLabel() {
		return label;
	}

	public void setLabel(String label) {
		this.label = label;
	}

	public String getFormat() {
		return format;
	}

	public void setFormat(String format) {
		this.format = format;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public Long getWidth() {
		return width;
	}

	public void setWidth(Long width) {
		this.width = width;
	}

	@Override
	public Object toJson() {
		Map<String, Object> json = new LinkedHashMap<>();
		JsonValues.put(json, "attributeName", attributeName);
		JsonValues.put(json, "label", label);
		JsonValues.put(json, "format", format);
		JsonValues.put(json, "type", type);
		JsonValues.put(json, "width", width);
		return json;
	}

	/** Reads a ColumnDescriptor from a parsed JSON value; null stays null. */
	public static ColumnDescriptor fromJson(Object value, String what) throws JsonException {
		if (value == null) {
			return null;
		}
		Map<String, Object> json = JsonValues.object(value, what);
		ColumnDescriptor ret = new ColumnDescriptor();
		ret.attributeName = JsonValues.string(json.get("attributeName"), what + ".attributeName");
		ret.label = JsonValues.string(json.get("label"), what + ".label");
		ret.format = JsonValues.string(json.get("format"), what + ".format");
		ret.type = JsonValues.string(json.get("type"), what + ".type");
		ret.width = JsonFields.readLong(json.get("width"), what + ".width");
		return ret;
	}

}
