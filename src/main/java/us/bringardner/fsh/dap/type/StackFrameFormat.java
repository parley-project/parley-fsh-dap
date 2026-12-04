package us.bringardner.fsh.dap.type;

import java.util.LinkedHashMap;
import java.util.Map;

import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValue;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * Provides formatting information for a stack frame.
 */
public class StackFrameFormat implements JsonValue {

	/**
	 * Display the value in hex.
	 */
	private Boolean hex;

	/**
	 * Displays parameters for the stack frame.
	 */
	private Boolean parameters;

	/**
	 * Displays the types of parameters for the stack frame.
	 */
	private Boolean parameterTypes;

	/**
	 * Displays the names of parameters for the stack frame.
	 */
	private Boolean parameterNames;

	/**
	 * Displays the values of parameters for the stack frame.
	 */
	private Boolean parameterValues;

	/**
	 * Displays the line number of the stack frame.
	 */
	private Boolean line;

	/**
	 * Displays the module of the stack frame.
	 */
	private Boolean module;

	/**
	 * Includes all stack frames, including those the debug adapter might otherwise hide.
	 */
	private Boolean includeAll;

	public Boolean getHex() {
		return hex;
	}

	public void setHex(Boolean hex) {
		this.hex = hex;
	}

	public Boolean getParameters() {
		return parameters;
	}

	public void setParameters(Boolean parameters) {
		this.parameters = parameters;
	}

	public Boolean getParameterTypes() {
		return parameterTypes;
	}

	public void setParameterTypes(Boolean parameterTypes) {
		this.parameterTypes = parameterTypes;
	}

	public Boolean getParameterNames() {
		return parameterNames;
	}

	public void setParameterNames(Boolean parameterNames) {
		this.parameterNames = parameterNames;
	}

	public Boolean getParameterValues() {
		return parameterValues;
	}

	public void setParameterValues(Boolean parameterValues) {
		this.parameterValues = parameterValues;
	}

	public Boolean getLine() {
		return line;
	}

	public void setLine(Boolean line) {
		this.line = line;
	}

	public Boolean getModule() {
		return module;
	}

	public void setModule(Boolean module) {
		this.module = module;
	}

	public Boolean getIncludeAll() {
		return includeAll;
	}

	public void setIncludeAll(Boolean includeAll) {
		this.includeAll = includeAll;
	}

	@Override
	public Object toJson() {
		Map<String, Object> json = new LinkedHashMap<>();
		JsonValues.put(json, "hex", hex);
		JsonValues.put(json, "parameters", parameters);
		JsonValues.put(json, "parameterTypes", parameterTypes);
		JsonValues.put(json, "parameterNames", parameterNames);
		JsonValues.put(json, "parameterValues", parameterValues);
		JsonValues.put(json, "line", line);
		JsonValues.put(json, "module", module);
		JsonValues.put(json, "includeAll", includeAll);
		return json;
	}

	/** Reads a StackFrameFormat from a parsed JSON value; null stays null. */
	public static StackFrameFormat fromJson(Object value, String what) throws JsonException {
		if (value == null) {
			return null;
		}
		Map<String, Object> json = JsonValues.object(value, what);
		StackFrameFormat ret = new StackFrameFormat();
		ret.hex = JsonValues.bool(json.get("hex"), what + ".hex");
		ret.parameters = JsonValues.bool(json.get("parameters"), what + ".parameters");
		ret.parameterTypes = JsonValues.bool(json.get("parameterTypes"), what + ".parameterTypes");
		ret.parameterNames = JsonValues.bool(json.get("parameterNames"), what + ".parameterNames");
		ret.parameterValues = JsonValues.bool(json.get("parameterValues"), what + ".parameterValues");
		ret.line = JsonValues.bool(json.get("line"), what + ".line");
		ret.module = JsonValues.bool(json.get("module"), what + ".module");
		ret.includeAll = JsonValues.bool(json.get("includeAll"), what + ".includeAll");
		return ret;
	}

}
