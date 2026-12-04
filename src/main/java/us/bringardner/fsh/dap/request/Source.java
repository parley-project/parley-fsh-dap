package us.bringardner.fsh.dap.request;

import us.bringardner.fsh.dap.server.DapProcessor;
import us.bringardner.fsh.dap.server.Debuggee;
import us.bringardner.fsh.dap.server.StopState;
import us.bringardner.fsh.dap.response.SourceResponse;
import java.io.IOException;

import us.bringardner.fsh.dap.base.AbstractDapRequest;
import us.bringardner.parley.net.server.ICommandProcessor;
import us.bringardner.parley.net.server.IRequestContext;
import java.util.Map;
import us.bringardner.fsh.dap.protocol.JsonFields;
import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * The request retrieves the source code for a given source reference.
 */
public class Source extends AbstractDapRequest {
	/**
	 *{"seq":1,"type":"request","command":"source","arguments":{"sourceReference":1}}
	 */

	private static final long serialVersionUID = 1L;
	public static final String NAME = "source";

	/**
	 * Specifies the source content to load. Either `source.path` or `source.sourceReference` must be specified.
	 */
	private us.bringardner.fsh.dap.type.Source source;

	/**
	 * The reference to the source. This is the same as `source.sourceReference`.
	 * This is provided for backward compatibility since old clients do not understand the `source` attribute.
	 */
	private long sourceReference;

	public Source() {
		super(NAME);
	}




	@Override
	public void execute(ICommandProcessor processor, IRequestContext context) throws IOException {
		DapProcessor dap = dapProcessor(processor);
		Debuggee debuggee = dap.getVisibleDebuggee();
		if( debuggee == null ) {
			dap.sendError(DapProcessor.ERROR_NOT_LAUNCHED, "notLaunched", "No program was launched.", true);
			return;
		}
		// the program is the only source there is: by its path, or by the reference 1
		boolean program = (source != null && debuggee.isProgram(source))
				|| (source == null || source.getPath() == null) && sourceReference == Debuggee.PROGRAM_REFERENCE;
		if( !program ) {
			dap.sendError(DapProcessor.ERROR_INVALID_ARGUMENTS, "invalidArguments",
					"This is not the program that runs.", true);
			return;
		}
		SourceResponse response = new SourceResponse();
		response.setRequest(this);
		response.setSuccess(true);
		response.setContent(debuggee.getSettings().getScript());
		dap.send(response);
	}

	public us.bringardner.fsh.dap.type.Source getSource() {
		return source;
	}

	public void setSource(us.bringardner.fsh.dap.type.Source source) {
		this.source = source;
	}

	public long getSourceReference() {
		return sourceReference;
	}

	public void setSourceReference(long sourceReference) {
		this.sourceReference = sourceReference;
	}

	@Override
	protected void writeBody(Map<String, Object> body) {
		JsonValues.put(body, "source", source);
		JsonValues.put(body, "sourceReference", sourceReference);
	}

	@Override
	protected void readBody(Map<String, Object> body) throws JsonException {
		source = us.bringardner.fsh.dap.type.Source.fromJson(body.get("source"), "arguments.source");
		sourceReference = JsonFields.readRequiredLong(body.get("sourceReference"), "arguments.sourceReference");
	}

	@Override
	protected boolean bodyRequired() {
		return true;
	}

}
