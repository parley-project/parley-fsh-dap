package us.bringardner.fsh.dap.client;

import java.io.IOException;

import us.bringardner.fsh.dap.response.ErrorResponse;

/** The adapter answered a request with an error response; it is {@link #getResponse()}. */
public class DapErrorException extends IOException {

	private static final long serialVersionUID = 1L;

	private final transient ErrorResponse response;

	public DapErrorException(ErrorResponse response) {
		super(response.getCommand()+" failed: "+text(response));
		this.response = response;
	}

	private static String text(ErrorResponse response) {
		if( response.getError() != null && response.getError().getFormat() != null ) {
			return response.getError().getFormat();
		}
		return String.valueOf(response.getMessage());
	}

	public ErrorResponse getResponse() {
		return response;
	}

	/** The error's id (the adapter's number for what went wrong), or 0 if it gave none. */
	public long getErrorId() {
		return response.getError() == null ? 0 : response.getError().getId();
	}
}
