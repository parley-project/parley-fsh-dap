package us.bringardner.fsh.dap.request;

import java.io.IOException;

import us.bringardner.fsh.dap.base.AbstractDapRequest;
import us.bringardner.parley.net.server.ICommandProcessor;
import us.bringardner.parley.net.server.IRequestContext;
import java.util.Map;
import us.bringardner.fsh.dap.protocol.JsonFields;
import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * Modules can be retrieved from the debug adapter with this request which can either return all modules or a range of modules to support paging.
 */
public class Modules extends AbstractDapRequest {
	/**
	 *{"seq":1,"type":"request","command":"modules","arguments":{}}
	 */

	private static final long serialVersionUID = 1L;
	public static final String NAME = "modules";

	/**
	 * The index of the first module to return; if omitted modules start at 0.
	 */
	private Long startModule;

	/**
	 * The number of modules to return. If `moduleCount` is not specified or 0, all modules are returned.
	 */
	private Long moduleCount;

	public Modules() {
		super(NAME);
	}




	@Override
	public void execute(ICommandProcessor processor, IRequestContext context) throws IOException {
		throw new UnsupportedOperationException(NAME + " is not implemented");
	}

	public Long getStartModule() {
		return startModule;
	}

	public void setStartModule(Long startModule) {
		this.startModule = startModule;
	}

	public Long getModuleCount() {
		return moduleCount;
	}

	public void setModuleCount(Long moduleCount) {
		this.moduleCount = moduleCount;
	}

	@Override
	protected void writeBody(Map<String, Object> body) {
		JsonValues.put(body, "startModule", startModule);
		JsonValues.put(body, "moduleCount", moduleCount);
	}

	@Override
	protected void readBody(Map<String, Object> body) throws JsonException {
		startModule = JsonFields.readLong(body.get("startModule"), "arguments.startModule");
		moduleCount = JsonFields.readLong(body.get("moduleCount"), "arguments.moduleCount");
	}

	@Override
	protected boolean bodyRequired() {
		return true;
	}

}
