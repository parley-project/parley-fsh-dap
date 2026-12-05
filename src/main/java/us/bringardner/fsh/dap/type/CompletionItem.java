package us.bringardner.fsh.dap.type;

import java.util.LinkedHashMap;
import java.util.Map;

import us.bringardner.fsh.dap.protocol.JsonFields;
import us.bringardner.parley.json.JsonException;
import us.bringardner.parley.json.JsonConvertible;
import us.bringardner.parley.json.PlainJson;

/**
 * `CompletionItems` are the suggestions returned from the `completions` request.
 */
public class CompletionItem implements JsonConvertible {

	/**
	 * The label of this completion item. By default this is also the text that is inserted when selecting this completion.
	 */
	private String label;

	/**
	 * If text is returned and not an empty string, then it is inserted instead of the label.
	 */
	private String text;

	/**
	 * A string that should be used when comparing this item with other items. If not returned or an empty string, the `label` is used instead.
	 */
	private String sortText;

	/**
	 * A human-readable string with additional information about this item, like type or symbol information.
	 */
	private String detail;

	/**
	 * The item's type. Typically the client uses this information to render the item in the UI with an icon.
	 */
	private String type;

	/**
	 * Start position (within the `text` attribute of the `completions` request) where the completion text is added. The position is measured in UTF-16 code units and the client capability `columnsStartAt1` determines whether it is 0- or 1-based. If the start position is omitted the text is added at the location specified by the `column` attribute of the `completions` request.
	 */
	private Long start;

	/**
	 * Length determines how many characters are overwritten by the completion text and it is measured in UTF-16 code units. If missing the value 0 is assumed which results in the completion text being inserted.
	 */
	private Long length;

	/**
	 * Determines the start of the new selection after the text has been inserted (or replaced). `selectionStart` is measured in UTF-16 code units and must be in the range 0 and length of the completion text. If omitted the selection starts at the end of the completion text.
	 */
	private Long selectionStart;

	/**
	 * Determines the length of the new selection after the text has been inserted (or replaced) and it is measured in UTF-16 code units. The selection can not extend beyond the bounds of the completion text. If omitted the length is assumed to be 0.
	 */
	private Long selectionLength;

	public String getLabel() {
		return label;
	}

	public void setLabel(String label) {
		this.label = label;
	}

	public String getText() {
		return text;
	}

	public void setText(String text) {
		this.text = text;
	}

	public String getSortText() {
		return sortText;
	}

	public void setSortText(String sortText) {
		this.sortText = sortText;
	}

	public String getDetail() {
		return detail;
	}

	public void setDetail(String detail) {
		this.detail = detail;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public Long getStart() {
		return start;
	}

	public void setStart(Long start) {
		this.start = start;
	}

	public Long getLength() {
		return length;
	}

	public void setLength(Long length) {
		this.length = length;
	}

	public Long getSelectionStart() {
		return selectionStart;
	}

	public void setSelectionStart(Long selectionStart) {
		this.selectionStart = selectionStart;
	}

	public Long getSelectionLength() {
		return selectionLength;
	}

	public void setSelectionLength(Long selectionLength) {
		this.selectionLength = selectionLength;
	}

	@Override
	public Object toJson() {
		Map<String, Object> json = new LinkedHashMap<>();
		PlainJson.put(json, "label", label);
		PlainJson.put(json, "text", text);
		PlainJson.put(json, "sortText", sortText);
		PlainJson.put(json, "detail", detail);
		PlainJson.put(json, "type", type);
		PlainJson.put(json, "start", start);
		PlainJson.put(json, "length", length);
		PlainJson.put(json, "selectionStart", selectionStart);
		PlainJson.put(json, "selectionLength", selectionLength);
		return json;
	}

	/** Reads a CompletionItem from a parsed JSON value; null stays null. */
	public static CompletionItem fromJson(Object value, String what) throws JsonException {
		if (value == null) {
			return null;
		}
		Map<String, Object> json = PlainJson.object(value, what);
		CompletionItem ret = new CompletionItem();
		ret.label = PlainJson.string(json.get("label"), what + ".label");
		ret.text = PlainJson.string(json.get("text"), what + ".text");
		ret.sortText = PlainJson.string(json.get("sortText"), what + ".sortText");
		ret.detail = PlainJson.string(json.get("detail"), what + ".detail");
		ret.type = PlainJson.string(json.get("type"), what + ".type");
		ret.start = JsonFields.readLong(json.get("start"), what + ".start");
		ret.length = JsonFields.readLong(json.get("length"), what + ".length");
		ret.selectionStart = JsonFields.readLong(json.get("selectionStart"), what + ".selectionStart");
		ret.selectionLength = JsonFields.readLong(json.get("selectionLength"), what + ".selectionLength");
		return ret;
	}

}
