package us.bringardner.fsh.dap.response;

import java.util.List;
import java.util.Map;

import us.bringardner.fsh.dap.base.BaseDapResponse;
import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * Response to `dataBreakpointInfo` request.
 */
public class DataBreakpointInfoResponse extends BaseDapResponse {

	/**
	 * An identifier for the data on which a data breakpoint can be registered with the `setDataBreakpoints` request or null if no data breakpoint is available. If a `variablesReference` or `frameId` is passed, the `dataId` is valid in the current suspended state, otherwise it's valid indefinitely. See 'Lifetime of Object References' in the Overview section for details. Breakpoints set using the `dataId` in the `setDataBreakpoints` request may outlive the lifetime of the associated `dataId`.
	 */
	private Object dataId;

	/**
	 * UI string that describes on what data the breakpoint is set on or why a data breakpoint is not available.
	 */
	private String description;

	/**
	 * Attribute lists the available access types for a potential data breakpoint. A UI client could surface this information.
	 */
	private List<String> accessTypes;

	/**
	 * Attribute indicates that a potential data breakpoint could be persisted across sessions.
	 */
	private Boolean canPersist;

	public Object getDataId() {
		return dataId;
	}

	public void setDataId(Object dataId) {
		this.dataId = dataId;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public List<String> getAccessTypes() {
		return accessTypes;
	}

	public void setAccessTypes(List<String> accessTypes) {
		this.accessTypes = accessTypes;
	}

	public Boolean getCanPersist() {
		return canPersist;
	}

	public void setCanPersist(Boolean canPersist) {
		this.canPersist = canPersist;
	}

	@Override
	protected void writeBody(Map<String, Object> body) {
		JsonValues.put(body, "dataId", dataId);
		JsonValues.put(body, "description", description);
		JsonValues.put(body, "accessTypes", accessTypes);
		JsonValues.put(body, "canPersist", canPersist);
	}

	@Override
	protected void readBody(Map<String, Object> body) throws JsonException {
		dataId = JsonValues.any(body.get("dataId"), "body.dataId");
		description = JsonValues.string(body.get("description"), "body.description");
		accessTypes = JsonValues.list(body.get("accessTypes"), "body.accessTypes", JsonValues::string);
		canPersist = JsonValues.bool(body.get("canPersist"), "body.canPersist");
	}

	@Override
	protected boolean bodyRequired() {
		return true;
	}

}
