package us.bringardner.fsh.dap.type;

import java.util.LinkedHashMap;
import java.util.Map;

import us.bringardner.parley.json.JsonException;
import us.bringardner.parley.json.JsonConvertible;
import us.bringardner.parley.json.PlainJson;

/**
 * Provides formatting information for a stack frame.
 */
public class StackFrameFormat implements JsonConvertible {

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
		PlainJson.put(json, "hex", hex);
		PlainJson.put(json, "parameters", parameters);
		PlainJson.put(json, "parameterTypes", parameterTypes);
		PlainJson.put(json, "parameterNames", parameterNames);
		PlainJson.put(json, "parameterValues", parameterValues);
		PlainJson.put(json, "line", line);
		PlainJson.put(json, "module", module);
		PlainJson.put(json, "includeAll", includeAll);
		return json;
	}

	/** Reads a StackFrameFormat from a parsed JSON value; null stays null. */
	public static StackFrameFormat fromJson(Object value, String what) throws JsonException {
		if (value == null) {
			return null;
		}
		Map<String, Object> json = PlainJson.object(value, what);
		StackFrameFormat ret = new StackFrameFormat();
		ret.hex = PlainJson.bool(json.get("hex"), what + ".hex");
		ret.parameters = PlainJson.bool(json.get("parameters"), what + ".parameters");
		ret.parameterTypes = PlainJson.bool(json.get("parameterTypes"), what + ".parameterTypes");
		ret.parameterNames = PlainJson.bool(json.get("parameterNames"), what + ".parameterNames");
		ret.parameterValues = PlainJson.bool(json.get("parameterValues"), what + ".parameterValues");
		ret.line = PlainJson.bool(json.get("line"), what + ".line");
		ret.module = PlainJson.bool(json.get("module"), what + ".module");
		ret.includeAll = PlainJson.bool(json.get("includeAll"), what + ".includeAll");
		return ret;
	}

}
