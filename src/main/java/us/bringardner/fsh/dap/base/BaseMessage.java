package us.bringardner.fsh.dap.base;

import java.util.LinkedHashMap;
import java.util.Map;

import us.bringardner.fsh.dap.protocol.DAP.Type;
import us.bringardner.fsh.dap.protocol.JsonFields;
import us.bringardner.fsh.dap.protocol.ProtocolMessage;
import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * Common state of every DAP message: the sequence number and the message type.
 * Each subclass supplies its own type (request, response or event).
 * <p>
 * A message is JSON like {"seq":1,"type":"event","event":"exited","body":{...}}.
 * This class writes and reads seq and type. A subclass adds its own top level
 * members in writeHeader/readHeader, and its body members (the arguments of a
 * request, the body of a response or event) in writeBody/readBody.
 */
public abstract class BaseMessage implements ProtocolMessage {

	private long seq = -1;
	private Type type;

	protected BaseMessage(Type type) {
		this.type = type;
	}

	@Override
	public long getSeq() {
		return seq;
	}

	@Override
	public void setSeq(long seq) {
		this.seq = seq;
	}

	@Override
	public Type getType() {
		return type;
	}

	@Override
	public void setType(Type type) {
		this.type = type;
	}

	/** The name of the member that holds the body: "body", or "arguments" for a request. */
	protected String bodyName() {
		return "body";
	}

	/** True if the protocol requires the body member even when it has no members. */
	protected boolean bodyRequired() {
		return false;
	}

	/** Add the members of this message that sit beside seq and type. */
	protected void writeHeader(Map<String, Object> json) {
	}

	protected void readHeader(Map<String, Object> json) throws JsonException {
	}

	/** Add the members of the body. Leave out the ones that are null. */
	protected void writeBody(Map<String, Object> body) {
	}

	protected void readBody(Map<String, Object> body) throws JsonException {
	}

	@Override
	public Object toJson() {
		Map<String, Object> json = new LinkedHashMap<>();
		json.put("seq", seq);
		JsonValues.put(json, "type", type == null ? null : type.name());
		writeHeader(json);
		Map<String, Object> body = new LinkedHashMap<>();
		writeBody(body);
		if (!body.isEmpty() || bodyRequired()) {
			json.put(bodyName(), body);
		}
		return json;
	}

	@Override
	public void fromJson(Map<String, Object> json) throws JsonException {
		Long value = JsonFields.readLong(json.get("seq"), "seq");
		if (value != null) {
			seq = value;
		}
		String text = JsonValues.string(json.get("type"), "type");
		if (text != null) {
			try {
				type = Type.valueOf(text);
			} catch (IllegalArgumentException e) {
				type = Type.unknown;
			}
		}
		readHeader(json);
		Object body = json.get(bodyName());
		if (body != null) {
			readBody(JsonValues.object(body, bodyName()));
		}
	}

}
