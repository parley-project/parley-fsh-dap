package us.bringardner.fsh.dap.response;

import java.util.List;
import java.util.Map;

import us.bringardner.fsh.dap.base.BaseDapResponse;
import us.bringardner.fsh.dap.protocol.JsonFields;
import us.bringardner.fsh.dap.type.Module;
import us.bringardner.parley.json.JsonException;
import us.bringardner.parley.json.PlainJson;

/**
 * Response to `modules` request.
 */
public class ModulesResponse extends BaseDapResponse {

	/**
	 * All modules or range of modules.
	 */
	private List<Module> modules;

	/**
	 * The total number of modules available.
	 */
	private Long totalModules;

	public List<Module> getModules() {
		return modules;
	}

	public void setModules(List<Module> modules) {
		this.modules = modules;
	}

	public Long getTotalModules() {
		return totalModules;
	}

	public void setTotalModules(Long totalModules) {
		this.totalModules = totalModules;
	}

	@Override
	protected void writeBody(Map<String, Object> body) {
		PlainJson.put(body, "modules", modules);
		PlainJson.put(body, "totalModules", totalModules);
	}

	@Override
	protected void readBody(Map<String, Object> body) throws JsonException {
		modules = PlainJson.list(body.get("modules"), "body.modules", Module::fromJson);
		totalModules = JsonFields.readLong(body.get("totalModules"), "body.totalModules");
	}

	@Override
	protected boolean bodyRequired() {
		return true;
	}

}
