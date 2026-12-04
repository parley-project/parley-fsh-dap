package us.bringardner.fsh.dap.response;

import java.util.Map;

import us.bringardner.fsh.dap.base.BaseDapResponse;
import us.bringardner.fsh.dap.protocol.JsonFields;
import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * Response to `readMemory` request.
 */
public class ReadMemoryResponse extends BaseDapResponse {

	/**
	 * The address of the first byte of data returned.
	 * Treated as a hex value if prefixed with `0x`, or as a decimal value otherwise.
	 */
	private String address;

	/**
	 * The number of unreadable bytes encountered after the last successfully read byte.
	 * This can be used to determine the number of bytes that should be skipped before a subsequent `readMemory` request succeeds.
	 */
	private Long unreadableBytes;

	/**
	 * The bytes read from memory, encoded using base64. If the decoded length of `data` is less than the requested `count` in the original `readMemory` request, and `unreadableBytes` is zero or omitted, then the client should assume it's reached the end of readable memory.
	 */
	private String data;

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	public Long getUnreadableBytes() {
		return unreadableBytes;
	}

	public void setUnreadableBytes(Long unreadableBytes) {
		this.unreadableBytes = unreadableBytes;
	}

	public String getData() {
		return data;
	}

	public void setData(String data) {
		this.data = data;
	}

	@Override
	protected void writeBody(Map<String, Object> body) {
		JsonValues.put(body, "address", address);
		JsonValues.put(body, "unreadableBytes", unreadableBytes);
		JsonValues.put(body, "data", data);
	}

	@Override
	protected void readBody(Map<String, Object> body) throws JsonException {
		address = JsonValues.string(body.get("address"), "body.address");
		unreadableBytes = JsonFields.readLong(body.get("unreadableBytes"), "body.unreadableBytes");
		data = JsonValues.string(body.get("data"), "body.data");
	}

}
