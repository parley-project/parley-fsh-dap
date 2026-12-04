package us.bringardner.fsh.dap.protocol;

public interface Response extends ProtocolMessage {

	/**
	 * Sequence number of the corresponding request (`request_seq` on the wire).
	 */
	public long getRequestSeq();

	public void setRequestSeq(long requestSeq);

	/**
	 * Outcome of the request. If true, the request was successful and the
	 * `body` attribute may contain the result of the request. If false, the
	 * attribute `message` contains the error in short form and the `body` may
	 * contain additional information (see `ErrorResponse.body.error`).
	 */
	public boolean getSuccess();

	public void setSuccess(boolean success);

	public String getCommand();

	public void setCommand(String command);

	public String getMessage();

	public void setMessage(String message);

}
