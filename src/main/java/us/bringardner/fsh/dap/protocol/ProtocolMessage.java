package us.bringardner.fsh.dap.protocol;

import java.util.Map;

import us.bringardner.parley.json.JsonException;
import us.bringardner.parley.json.JsonConvertible;

public interface ProtocolMessage extends JsonConvertible {
	
		
	 /**
	   * Sequence number of the message (also known as message ID). The `seq` for
	   * the first message sent by a client or debug adapter is 1, and for each
	   * subsequent message is 1 greater than the previous message sent by that
	   * actor. `seq` can be used to order requests, responses, and events, and to
	   * associate requests with their corresponding responses. For protocol
	   * messages of type `request` the sequence number can be used to cancel the
	   * request.
	   */
	
	public long getSeq() ;
	public void setSeq(long seq) ;
	public DAP.Type getType() ;
	public void setType(DAP.Type type) ;

	/**
	 * Fill this message from a parsed JSON object (the whole message, as
	 * returned by PlainJson.parse). Writing is toJson().
	 */
	public void fromJson(Map<String, Object> json) throws JsonException;
	
	
}
