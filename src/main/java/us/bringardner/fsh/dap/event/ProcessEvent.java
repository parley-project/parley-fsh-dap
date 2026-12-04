package us.bringardner.fsh.dap.event;

import java.util.Map;

import us.bringardner.fsh.dap.base.BaseEvent;
import us.bringardner.fsh.dap.protocol.JsonFields;
import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * The event indicates that the debugger has begun debugging a new process. Either one that it has launched, or one that it has attached to.
 */
public class ProcessEvent extends BaseEvent {

	/**
	 * The logical name of the process. This is usually the full path to process's executable file. Example: /home/example/myproj/program.js.
	 */
	private String name;

	/**
	 * The process ID of the debugged process, as assigned by the operating system. This property should be omitted for logical processes that do not map to operating system processes on the machine.
	 */
	private Long systemProcessId;

	/**
	 * If true, the process is running on the same computer as the debug adapter.
	 */
	private Boolean isLocalProcess;

	/**
	 * Describes how the debug engine started debugging this process.
	 */
	private String startMethod;

	/**
	 * The size of a pointer or address for this process, in bits. This value may be used by clients when formatting addresses for display.
	 */
	private Long pointerSize;

	/** The name of the event on the wire. */
	public static final String NAME = "process";

	public ProcessEvent() {
		super(NAME);
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public Long getSystemProcessId() {
		return systemProcessId;
	}

	public void setSystemProcessId(Long systemProcessId) {
		this.systemProcessId = systemProcessId;
	}

	public Boolean getIsLocalProcess() {
		return isLocalProcess;
	}

	public void setIsLocalProcess(Boolean isLocalProcess) {
		this.isLocalProcess = isLocalProcess;
	}

	public String getStartMethod() {
		return startMethod;
	}

	public void setStartMethod(String startMethod) {
		this.startMethod = startMethod;
	}

	public Long getPointerSize() {
		return pointerSize;
	}

	public void setPointerSize(Long pointerSize) {
		this.pointerSize = pointerSize;
	}

	@Override
	protected void writeBody(Map<String, Object> body) {
		JsonValues.put(body, "name", name);
		JsonValues.put(body, "systemProcessId", systemProcessId);
		JsonValues.put(body, "isLocalProcess", isLocalProcess);
		JsonValues.put(body, "startMethod", startMethod);
		JsonValues.put(body, "pointerSize", pointerSize);
	}

	@Override
	protected void readBody(Map<String, Object> body) throws JsonException {
		name = JsonValues.string(body.get("name"), "body.name");
		systemProcessId = JsonFields.readLong(body.get("systemProcessId"), "body.systemProcessId");
		isLocalProcess = JsonValues.bool(body.get("isLocalProcess"), "body.isLocalProcess");
		startMethod = JsonValues.string(body.get("startMethod"), "body.startMethod");
		pointerSize = JsonFields.readLong(body.get("pointerSize"), "body.pointerSize");
	}

	@Override
	protected boolean bodyRequired() {
		return true;
	}

}
