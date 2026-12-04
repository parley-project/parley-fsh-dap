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
 * Writes bytes to memory at the provided location.
 */
public class WriteMemory extends AbstractDapRequest {
	/**
	 *{"seq":1,"type":"request","command":"writeMemory","arguments":{"memoryReference":"string","data":"string"}}
	 */

	private static final long serialVersionUID = 1L;
	public static final String NAME = "writeMemory";

	/**
	 * Memory reference to the base location to which data should be written.
	 */
	private String memoryReference;

	/**
	 * Offset (in bytes) to be applied to the reference location before writing data. Can be negative.
	 */
	private Long offset;

	/**
	 * Property to control partial writes. If true, the debug adapter should attempt to write memory even if the entire memory region is not writable. In such a case the debug adapter should stop after hitting the first byte of memory that cannot be written and return the number of bytes written in the response via the `offset` and `bytesWritten` properties.
	 * If false or missing, a debug adapter should attempt to verify the region is writable before writing, and fail the response if it is not.
	 */
	private Boolean allowPartial;

	/**
	 * Bytes to write, encoded using base64.
	 */
	private String data;

	public WriteMemory() {
		super(NAME);
	}




	@Override
	public void execute(ICommandProcessor processor, IRequestContext context) throws IOException {
		throw new UnsupportedOperationException(NAME + " is not implemented");
	}

	public String getMemoryReference() {
		return memoryReference;
	}

	public void setMemoryReference(String memoryReference) {
		this.memoryReference = memoryReference;
	}

	public Long getOffset() {
		return offset;
	}

	public void setOffset(Long offset) {
		this.offset = offset;
	}

	public Boolean getAllowPartial() {
		return allowPartial;
	}

	public void setAllowPartial(Boolean allowPartial) {
		this.allowPartial = allowPartial;
	}

	public String getData() {
		return data;
	}

	public void setData(String data) {
		this.data = data;
	}

	@Override
	protected void writeBody(Map<String, Object> body) {
		JsonValues.put(body, "memoryReference", memoryReference);
		JsonValues.put(body, "offset", offset);
		JsonValues.put(body, "allowPartial", allowPartial);
		JsonValues.put(body, "data", data);
	}

	@Override
	protected void readBody(Map<String, Object> body) throws JsonException {
		memoryReference = JsonValues.string(body.get("memoryReference"), "arguments.memoryReference");
		offset = JsonFields.readLong(body.get("offset"), "arguments.offset");
		allowPartial = JsonValues.bool(body.get("allowPartial"), "arguments.allowPartial");
		data = JsonValues.string(body.get("data"), "arguments.data");
	}

	@Override
	protected boolean bodyRequired() {
		return true;
	}

}
