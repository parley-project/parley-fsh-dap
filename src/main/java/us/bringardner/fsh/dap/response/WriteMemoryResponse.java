package us.bringardner.fsh.dap.response;

import java.util.Map;

import us.bringardner.fsh.dap.base.BaseDapResponse;
import us.bringardner.fsh.dap.protocol.JsonFields;
import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * Response to `writeMemory` request.
 */
public class WriteMemoryResponse extends BaseDapResponse {

	/**
	 * Property that should be returned when `allowPartial` is true to indicate the offset of the first byte of data successfully written. Can be negative.
	 */
	private Long offset;

	/**
	 * Property that should be returned when `allowPartial` is true to indicate the number of bytes starting from address that were successfully written.
	 */
	private Long bytesWritten;

	public Long getOffset() {
		return offset;
	}

	public void setOffset(Long offset) {
		this.offset = offset;
	}

	public Long getBytesWritten() {
		return bytesWritten;
	}

	public void setBytesWritten(Long bytesWritten) {
		this.bytesWritten = bytesWritten;
	}

	@Override
	protected void writeBody(Map<String, Object> body) {
		JsonValues.put(body, "offset", offset);
		JsonValues.put(body, "bytesWritten", bytesWritten);
	}

	@Override
	protected void readBody(Map<String, Object> body) throws JsonException {
		offset = JsonFields.readLong(body.get("offset"), "body.offset");
		bytesWritten = JsonFields.readLong(body.get("bytesWritten"), "body.bytesWritten");
	}

}
