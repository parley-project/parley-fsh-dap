package us.bringardner.fsh.dap.response;

import java.util.Map;

import us.bringardner.fsh.dap.base.BaseDapResponse;
import us.bringardner.fsh.dap.type.ExceptionDetails;
import us.bringardner.parley.json.JsonException;
import us.bringardner.parley.json.PlainJson;

/**
 * Response to `exceptionInfo` request.
 */
public class ExceptionInfoResponse extends BaseDapResponse {

	/**
	 * ID of the exception that was thrown.
	 */
	private String exceptionId;

	/**
	 * Descriptive text for the exception.
	 */
	private String description;

	/**
	 * Mode that caused the exception notification to be raised.
	 */
	private String breakMode;

	/**
	 * Detailed information about the exception.
	 */
	private ExceptionDetails details;

	public String getExceptionId() {
		return exceptionId;
	}

	public void setExceptionId(String exceptionId) {
		this.exceptionId = exceptionId;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getBreakMode() {
		return breakMode;
	}

	public void setBreakMode(String breakMode) {
		this.breakMode = breakMode;
	}

	public ExceptionDetails getDetails() {
		return details;
	}

	public void setDetails(ExceptionDetails details) {
		this.details = details;
	}

	@Override
	protected void writeBody(Map<String, Object> body) {
		PlainJson.put(body, "exceptionId", exceptionId);
		PlainJson.put(body, "description", description);
		PlainJson.put(body, "breakMode", breakMode);
		PlainJson.put(body, "details", details);
	}

	@Override
	protected void readBody(Map<String, Object> body) throws JsonException {
		exceptionId = PlainJson.string(body.get("exceptionId"), "body.exceptionId");
		description = PlainJson.string(body.get("description"), "body.description");
		breakMode = PlainJson.string(body.get("breakMode"), "body.breakMode");
		details = ExceptionDetails.fromJson(body.get("details"), "body.details");
	}

	@Override
	protected boolean bodyRequired() {
		return true;
	}

}
