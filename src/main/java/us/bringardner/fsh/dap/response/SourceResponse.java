package us.bringardner.fsh.dap.response;

import java.util.Map;

import us.bringardner.fsh.dap.base.BaseDapResponse;
import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * Response to `source` request.
 */
public class SourceResponse extends BaseDapResponse {

	/**
	 * Content of the source reference.
	 */
	private String content;

	/**
	 * Content type (MIME type) of the source.
	 */
	private String mimeType;

	public String getContent() {
		return content;
	}

	public void setContent(String content) {
		this.content = content;
	}

	public String getMimeType() {
		return mimeType;
	}

	public void setMimeType(String mimeType) {
		this.mimeType = mimeType;
	}

	@Override
	protected void writeBody(Map<String, Object> body) {
		JsonValues.put(body, "content", content);
		JsonValues.put(body, "mimeType", mimeType);
	}

	@Override
	protected void readBody(Map<String, Object> body) throws JsonException {
		content = JsonValues.string(body.get("content"), "body.content");
		mimeType = JsonValues.string(body.get("mimeType"), "body.mimeType");
	}

	@Override
	protected boolean bodyRequired() {
		return true;
	}

}
