package us.bringardner.fsh.dap.type;

import java.util.LinkedHashMap;
import java.util.Map;

import us.bringardner.fsh.dap.protocol.JsonFields;
import us.bringardner.parley.json.JsonException;
import us.bringardner.parley.json.JsonConvertible;
import us.bringardner.parley.json.PlainJson;

/**
 * A structured message object. Used to return errors from requests.
 */
public class Message implements JsonConvertible {

	/**
	 * Unique (within a debug adapter implementation) identifier for the message. The purpose of these error IDs is to help extension authors that have the requirement that every user visible error message needs a corresponding error number, so that users or customer support can find information about the specific error more easily.
	 */
	private long id;

	/**
	 * A format string for the message. Embedded variables have the form `{name}`.
	 * If variable name starts with an underscore character, the variable does not contain user data (PII) and can be safely used for telemetry purposes.
	 */
	private String format;

	/**
	 * An object used as a dictionary for looking up the variables in the format string.
	 */
	private Map<String, String> variables;

	/**
	 * If true send to telemetry.
	 */
	private Boolean sendTelemetry;

	/**
	 * If true show user.
	 */
	private Boolean showUser;

	/**
	 * A url where additional information about this message can be found.
	 */
	private String url;

	/**
	 * A label that is presented to the user as the UI for opening the url.
	 */
	private String urlLabel;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getFormat() {
		return format;
	}

	public void setFormat(String format) {
		this.format = format;
	}

	public Map<String, String> getVariables() {
		return variables;
	}

	public void setVariables(Map<String, String> variables) {
		this.variables = variables;
	}

	public Boolean getSendTelemetry() {
		return sendTelemetry;
	}

	public void setSendTelemetry(Boolean sendTelemetry) {
		this.sendTelemetry = sendTelemetry;
	}

	public Boolean getShowUser() {
		return showUser;
	}

	public void setShowUser(Boolean showUser) {
		this.showUser = showUser;
	}

	public String getUrl() {
		return url;
	}

	public void setUrl(String url) {
		this.url = url;
	}

	public String getUrlLabel() {
		return urlLabel;
	}

	public void setUrlLabel(String urlLabel) {
		this.urlLabel = urlLabel;
	}

	@Override
	public Object toJson() {
		Map<String, Object> json = new LinkedHashMap<>();
		PlainJson.put(json, "id", id);
		PlainJson.put(json, "format", format);
		PlainJson.put(json, "variables", variables);
		PlainJson.put(json, "sendTelemetry", sendTelemetry);
		PlainJson.put(json, "showUser", showUser);
		PlainJson.put(json, "url", url);
		PlainJson.put(json, "urlLabel", urlLabel);
		return json;
	}

	/** Reads a Message from a parsed JSON value; null stays null. */
	public static Message fromJson(Object value, String what) throws JsonException {
		if (value == null) {
			return null;
		}
		Map<String, Object> json = PlainJson.object(value, what);
		Message ret = new Message();
		ret.id = JsonFields.readRequiredLong(json.get("id"), what + ".id");
		ret.format = PlainJson.string(json.get("format"), what + ".format");
		ret.variables = PlainJson.map(json.get("variables"), what + ".variables", PlainJson::string);
		ret.sendTelemetry = PlainJson.bool(json.get("sendTelemetry"), what + ".sendTelemetry");
		ret.showUser = PlainJson.bool(json.get("showUser"), what + ".showUser");
		ret.url = PlainJson.string(json.get("url"), what + ".url");
		ret.urlLabel = PlainJson.string(json.get("urlLabel"), what + ".urlLabel");
		return ret;
	}

}
