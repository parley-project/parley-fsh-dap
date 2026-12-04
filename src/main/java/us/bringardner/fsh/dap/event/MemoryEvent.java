package us.bringardner.fsh.dap.event;

import java.util.Map;

import us.bringardner.fsh.dap.base.BaseEvent;
import us.bringardner.fsh.dap.protocol.JsonFields;
import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * This event indicates that some memory range has been updated. It should only be sent if the corresponding capability `supportsMemoryEvent` is true.
 * Clients typically react to the event by re-issuing a `readMemory` request if they show the memory identified by the `memoryReference` and if the updated memory range overlaps the displayed range. Clients should not make assumptions how individual memory references relate to each other, so they should not assume that they are part of a single continuous address range and might overlap.
 * Debug adapters can use this event to indicate that the contents of a memory range has changed due to some other request like `setVariable` or `setExpression`. Debug adapters are not expected to emit this event for each and every memory change of a running program, because that information is typically not available from debuggers and it would flood clients with too many events.
 */
public class MemoryEvent extends BaseEvent {

	/**
	 * Memory reference of a memory range that has been updated.
	 */
	private String memoryReference;

	/**
	 * Starting offset in bytes where memory has been updated. Can be negative.
	 */
	private long offset;

	/**
	 * Number of bytes updated.
	 */
	private long count;

	/** The name of the event on the wire. */
	public static final String NAME = "memory";

	public MemoryEvent() {
		super(NAME);
	}

	public String getMemoryReference() {
		return memoryReference;
	}

	public void setMemoryReference(String memoryReference) {
		this.memoryReference = memoryReference;
	}

	public long getOffset() {
		return offset;
	}

	public void setOffset(long offset) {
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
		memoryReference = JsonValues.string(body.get("memoryReference"), "body.memoryReference");
		offset = JsonFields.readRequiredLong(body.get("offset"), "body.offset");
		count = JsonFields.readRequiredLong(body.get("count"), "body.count");
	}

	@Override
	protected boolean bodyRequired() {
		return true;
	}

}
