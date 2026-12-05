package us.bringardner.fsh.dap.type;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import us.bringardner.parley.json.JsonException;
import us.bringardner.parley.json.JsonConvertible;
import us.bringardner.parley.json.PlainJson;

/**
 * Detailed information about an exception that has occurred.
 */
public class ExceptionDetails implements JsonConvertible {

	/**
	 * Message contained in the exception.
	 */
	private String message;

	/**
	 * Short type name of the exception object.
	 */
	private String typeName;

	/**
	 * Fully-qualified type name of the exception object.
	 */
	private String fullTypeName;

	/**
	 * An expression that can be evaluated in the current scope to obtain the exception object.
	 */
	private String evaluateName;

	/**
	 * Stack trace at the time the exception was thrown.
	 */
	private String stackTrace;

	/**
	 * Details of the exception contained by this exception, if any.
	 */
	private List<ExceptionDetails> innerException;

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

	public String getTypeName() {
		return typeName;
	}

	public void setTypeName(String typeName) {
		this.typeName = typeName;
	}

	public String getFullTypeName() {
		return fullTypeName;
	}

	public void setFullTypeName(String fullTypeName) {
		this.fullTypeName = fullTypeName;
	}

	public String getEvaluateName() {
		return evaluateName;
	}

	public void setEvaluateName(String evaluateName) {
		this.evaluateName = evaluateName;
	}

	public String getStackTrace() {
		return stackTrace;
	}

	public void setStackTrace(String stackTrace) {
		this.stackTrace = stackTrace;
	}

	public List<ExceptionDetails> getInnerException() {
		return innerException;
	}

	public void setInnerException(List<ExceptionDetails> innerException) {
		this.innerException = innerException;
	}

	@Override
	public Object toJson() {
		Map<String, Object> json = new LinkedHashMap<>();
		PlainJson.put(json, "message", message);
		PlainJson.put(json, "typeName", typeName);
		PlainJson.put(json, "fullTypeName", fullTypeName);
		PlainJson.put(json, "evaluateName", evaluateName);
		PlainJson.put(json, "stackTrace", stackTrace);
		PlainJson.put(json, "innerException", innerException);
		return json;
	}

	/** Reads a ExceptionDetails from a parsed JSON value; null stays null. */
	public static ExceptionDetails fromJson(Object value, String what) throws JsonException {
		if (value == null) {
			return null;
		}
		Map<String, Object> json = PlainJson.object(value, what);
		ExceptionDetails ret = new ExceptionDetails();
		ret.message = PlainJson.string(json.get("message"), what + ".message");
		ret.typeName = PlainJson.string(json.get("typeName"), what + ".typeName");
		ret.fullTypeName = PlainJson.string(json.get("fullTypeName"), what + ".fullTypeName");
		ret.evaluateName = PlainJson.string(json.get("evaluateName"), what + ".evaluateName");
		ret.stackTrace = PlainJson.string(json.get("stackTrace"), what + ".stackTrace");
		ret.innerException = PlainJson.list(json.get("innerException"), what + ".innerException", ExceptionDetails::fromJson);
		return ret;
	}

}
