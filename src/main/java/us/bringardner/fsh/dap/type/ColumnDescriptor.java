package us.bringardner.fsh.dap.type;

import java.util.LinkedHashMap;
import java.util.Map;

import us.bringardner.fsh.dap.protocol.JsonFields;
import us.bringardner.parley.json.JsonException;
import us.bringardner.parley.json.JsonConvertible;
import us.bringardner.parley.json.PlainJson;

/**
 * A `ColumnDescriptor` specifies what module attribute to show in a column of the modules view, how to format it,
 * and what the column's label should be.
 * It is only used if the underlying UI actually supports this level of customization.
 */
public class ColumnDescriptor implements JsonConvertible {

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
		PlainJson.put(json, "attributeName", attributeName);
		PlainJson.put(json, "label", label);
		PlainJson.put(json, "format", format);
		PlainJson.put(json, "type", type);
		PlainJson.put(json, "width", width);
		return json;
	}

	/** Reads a ColumnDescriptor from a parsed JSON value; null stays null. */
	public static ColumnDescriptor fromJson(Object value, String what) throws JsonException {
		if (value == null) {
			return null;
		}
		Map<String, Object> json = PlainJson.object(value, what);
		ColumnDescriptor ret = new ColumnDescriptor();
		ret.attributeName = PlainJson.string(json.get("attributeName"), what + ".attributeName");
		ret.label = PlainJson.string(json.get("label"), what + ".label");
		ret.format = PlainJson.string(json.get("format"), what + ".format");
		ret.type = PlainJson.string(json.get("type"), what + ".type");
		ret.width = JsonFields.readLong(json.get("width"), what + ".width");
		return ret;
	}

}
