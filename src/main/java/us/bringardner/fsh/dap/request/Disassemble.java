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
 * Disassembles code stored at the provided location.
 */
public class Disassemble extends AbstractDapRequest {
	/**
	 *{"seq":1,"type":"request","command":"disassemble","arguments":{"memoryReference":"string","instructionCount":1}}
	 */

	private static final long serialVersionUID = 1L;
	public static final String NAME = "disassemble";

	/**
	 * Memory reference to the base location containing the instructions to disassemble.
	 */
	private String memoryReference;

	/**
	 * Offset (in bytes) to be applied to the reference location before disassembling. Can be negative.
	 */
	private Long offset;

	/**
	 * Offset (in instructions) to be applied after the byte offset (if any) before disassembling. Can be negative.
	 */
	private Long instructionOffset;

	/**
	 * Number of instructions to disassemble starting at the specified location and offset.
	 * An adapter must return exactly this number of instructions - any unavailable instructions should be replaced with an implementation-defined 'invalid instruction' value.
	 */
	private long instructionCount;

	/**
	 * If true, the adapter should attempt to resolve memory addresses and other values to symbolic names.
	 */
	private Boolean resolveSymbols;

	public Disassemble() {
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

	public Long getInstructionOffset() {
		return instructionOffset;
	}

	public void setInstructionOffset(Long instructionOffset) {
		this.instructionOffset = instructionOffset;
	}

	public long getInstructionCount() {
		return instructionCount;
	}

	public void setInstructionCount(long instructionCount) {
		this.instructionCount = instructionCount;
	}

	public Boolean getResolveSymbols() {
		return resolveSymbols;
	}

	public void setResolveSymbols(Boolean resolveSymbols) {
		this.resolveSymbols = resolveSymbols;
	}

	@Override
	protected void writeBody(Map<String, Object> body) {
		JsonValues.put(body, "memoryReference", memoryReference);
		JsonValues.put(body, "offset", offset);
		JsonValues.put(body, "instructionOffset", instructionOffset);
		JsonValues.put(body, "instructionCount", instructionCount);
		JsonValues.put(body, "resolveSymbols", resolveSymbols);
	}

	@Override
	protected void readBody(Map<String, Object> body) throws JsonException {
		memoryReference = JsonValues.string(body.get("memoryReference"), "arguments.memoryReference");
		offset = JsonFields.readLong(body.get("offset"), "arguments.offset");
		instructionOffset = JsonFields.readLong(body.get("instructionOffset"), "arguments.instructionOffset");
		instructionCount = JsonFields.readRequiredLong(body.get("instructionCount"), "arguments.instructionCount");
		resolveSymbols = JsonValues.bool(body.get("resolveSymbols"), "arguments.resolveSymbols");
	}

	@Override
	protected boolean bodyRequired() {
		return true;
	}

}
