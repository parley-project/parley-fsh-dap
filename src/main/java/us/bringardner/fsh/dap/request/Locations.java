package us.bringardner.fsh.dap.request;

import java.io.IOException;

import us.bringardner.fsh.dap.base.AbstractDapRequest;
import us.bringardner.parley.net.server.ICommandProcessor;
import us.bringardner.parley.net.server.IRequestContext;
import java.util.Map;
import us.bringardner.fsh.dap.protocol.JsonFields;
import us.bringardner.parley.json.JsonException;
import us.bringardner.parley.json.PlainJson;

/**
 * Looks up information about a location reference previously returned by the debug adapter.
 */
public class Locations extends AbstractDapRequest {
	/**
	 *{"seq":1,"type":"request","command":"locations","arguments":{"locationReference":1}}
	 */

	private static final long serialVersionUID = 1L;
	public static final String NAME = "locations";

	/**
	 * Location reference to resolve.
	 */
	private long locationReference;

	public Locations() {
		super(NAME);
	}




	@Override
	public void execute(ICommandProcessor processor, IRequestContext context) throws IOException {
		throw new UnsupportedOperationException(NAME + " is not implemented");
	}

	public long getLocationReference() {
		return locationReference;
	}

	public void setLocationReference(long locationReference) {
		this.locationReference = locationReference;
	}

	@Override
	protected void writeBody(Map<String, Object> body) {
		PlainJson.put(body, "locationReference", locationReference);
	}

	@Override
	protected void readBody(Map<String, Object> body) throws JsonException {
		locationReference = JsonFields.readRequiredLong(body.get("locationReference"), "arguments.locationReference");
	}

	@Override
	protected boolean bodyRequired() {
		return true;
	}

}
