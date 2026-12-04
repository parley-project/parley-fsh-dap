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
 * Reads bytes from memory at the provided location.
 */
public class ReadMemory extends AbstractDapRequest {
	/**
	 *{"seq":1,"type":"request","command":"readMemory","arguments":{"memoryReference":"string","count":1}}
	 */

	private static final long serialVersionUID = 1L;
	public static final String NAME = "readMemory";

	/**
	 * Memory reference to the base location from which data should be read.
	 */
	private String memoryReference;

	/**
	 * Offset (in bytes) to be applied to the reference location before reading data. Can be negative.
	 */
	private Long offset;

	/**
	 * Number of bytes to read at the specified location and offset.
	 */
	private long count;

	public ReadMemory() {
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

	public long getCount() {
		return count;
	}

	public void setCount(long count) {
		this.count = count;
	}

	@Override
	protected void writeBody(Map<String, Object> body) {
		JsonValues.put(body, "memoryReference", memoryReference);
		JsonValues.put(body, "offset", offset);
		JsonValues.put(body, "count", count);
	}

	@Override
	protected void readBody(Map<String, Object> body) throws JsonException {
		memoryReference = JsonValues.string(body.get("memoryReference"), "arguments.memoryReference");
		offset = JsonFields.readLong(body.get("offset"), "arguments.offset");
		count = JsonFields.readRequiredLong(body.get("count"), "arguments.count");
	}

	@Override
	protected boolean bodyRequired() {
		return true;
	}

}
