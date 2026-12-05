package us.bringardner.fsh.dap.response;

import java.util.Map;

import us.bringardner.fsh.dap.base.BaseDapResponse;
import us.bringardner.parley.json.JsonException;
import us.bringardner.parley.json.PlainJson;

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
		PlainJson.put(body, "content", content);
		PlainJson.put(body, "mimeType", mimeType);
	}

	@Override
	protected void readBody(Map<String, Object> body) throws JsonException {
		content = PlainJson.string(body.get("content"), "body.content");
		mimeType = PlainJson.string(body.get("mimeType"), "body.mimeType");
	}

	@Override
	protected boolean bodyRequired() {
		return true;
	}

}
