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
 * Obtains information on a possible data breakpoint that could be set on an expression or variable.
 */
public class DataBreakpointInfo extends AbstractDapRequest {
	/**
	 *{"seq":1,"type":"request","command":"dataBreakpointInfo","arguments":{"name":"string"}}
	 */

	private static final long serialVersionUID = 1L;
	public static final String NAME = "dataBreakpointInfo";

	/**
	 * Reference to the variable container if the data breakpoint is requested for a child of the container. The `variablesReference` must have been obtained in the current suspended state. See 'Lifetime of Object References' in the Overview section for details.
	 */
	private Long variablesReference;

	/**
	 * The name of the variable's child to obtain data breakpoint information for.
	 * If `variablesReference` isn't specified, this can be an expression, or an address if `asAddress` is also true.
	 * JSON name: "name"
	 */
	private String argName;

	/**
	 * When `name` is an expression, evaluate it in the scope of this stack frame. If not specified, the expression is evaluated in the global scope. When `variablesReference` is specified, this property has no effect.
	 */
	private Long frameId;

	/**
	 * If specified, a debug adapter should return information for the range of memory extending `bytes` number of bytes from the address or variable specified by `name`. Breakpoints set using the resulting data ID should pause on data access anywhere within that range.
	 * 
	 * Clients may set this property only if the `supportsDataBreakpointBytes` capability is true.
	 */
	private Long bytes;

	/**
	 * If `true`, the `name` is a memory address and the debugger should interpret it as a decimal value, or hex value if it is prefixed with `0x`.
	 * 
	 * Clients may set this property only if the `supportsDataBreakpointBytes`
	 * capability is true.
	 */
	private Boolean asAddress;

	/**
	 * The mode of the desired breakpoint. If defined, this must be one of the `breakpointModes` the debug adapter advertised in its `Capabilities`.
	 */
	private String mode;

	public DataBreakpointInfo() {
		super(NAME);
	}




	@Override
	public void execute(ICommandProcessor processor, IRequestContext context) throws IOException {
		throw new UnsupportedOperationException(NAME + " is not implemented");
	}

	public Long getVariablesReference() {
		return variablesReference;
	}

	public void setVariablesReference(Long variablesReference) {
		this.variablesReference = variablesReference;
	}

	public String getArgName() {
		return argName;
	}

	public void setArgName(String argName) {
		this.argName = argName;
	}

	public Long getFrameId() {
		return frameId;
	}

	public void setFrameId(Long frameId) {
		this.frameId = frameId;
	}

	public Long getBytes() {
		return bytes;
	}

	public void setBytes(Long bytes) {
		this.bytes = bytes;
	}

	public Boolean getAsAddress() {
		return asAddress;
	}

	public void setAsAddress(Boolean asAddress) {
		this.asAddress = asAddress;
	}

	public String getMode() {
		return mode;
	}

	public void setMode(String mode) {
		this.mode = mode;
	}

	@Override
	protected void writeBody(Map<String, Object> body) {
		JsonValues.put(body, "variablesReference", variablesReference);
		JsonValues.put(body, "name", argName);
		JsonValues.put(body, "frameId", frameId);
		JsonValues.put(body, "bytes", bytes);
		JsonValues.put(body, "asAddress", asAddress);
		JsonValues.put(body, "mode", mode);
	}

	@Override
	protected void readBody(Map<String, Object> body) throws JsonException {
		variablesReference = JsonFields.readLong(body.get("variablesReference"), "arguments.variablesReference");
		argName = JsonValues.string(body.get("name"), "arguments.name");
		frameId = JsonFields.readLong(body.get("frameId"), "arguments.frameId");
		bytes = JsonFields.readLong(body.get("bytes"), "arguments.bytes");
		asAddress = JsonValues.bool(body.get("asAddress"), "arguments.asAddress");
		mode = JsonValues.string(body.get("mode"), "arguments.mode");
	}

	@Override
	protected boolean bodyRequired() {
		return true;
	}

}
