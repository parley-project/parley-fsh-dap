package us.bringardner.fsh.dap.request;

import us.bringardner.fsh.dap.server.DapProcessor;
import us.bringardner.fsh.dap.server.Debuggee;
import us.bringardner.fsh.dap.response.SetBreakpointsResponse;
import java.io.IOException;

import us.bringardner.fsh.dap.base.AbstractDapRequest;
import us.bringardner.parley.net.server.ICommandProcessor;
import us.bringardner.parley.net.server.IRequestContext;
import java.util.List;
import java.util.Map;
import us.bringardner.fsh.dap.type.Source;
import us.bringardner.fsh.dap.type.SourceBreakpoint;
import us.bringardner.fsh.dap.protocol.JsonFields;
import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * Sets multiple breakpoints for a single source and clears all previous breakpoints in that source.
 */
public class SetBreakpoints extends AbstractDapRequest {
	/**
	 *{"seq":1,"type":"request","command":"setBreakpoints","arguments":{"source":{}}}
	 */

	private static final long serialVersionUID = 1L;
	public static final String NAME = "setBreakpoints";

	/**
	 * The source location of the breakpoints; either `source.path` or `source.sourceReference` must be specified.
	 */
	private Source source;

	/**
	 * The code locations of the breakpoints.
	 */
	private List<SourceBreakpoint> breakpoints;

	/**
	 * Deprecated: The code locations of the breakpoints.
	 */
	private List<Long> lines;

	/**
	 * A value of true indicates that the underlying source has been modified which results in new breakpoint locations.
	 */
	private Boolean sourceModified;

	public SetBreakpoints() {
		super(NAME);
	}




	@Override
	public void execute(ICommandProcessor processor, IRequestContext context) throws IOException {
		DapProcessor dap = dapProcessor(processor);
		Debuggee debuggee = dap.getDebuggee();
		if( debuggee == null ) {
			dap.sendError(DapProcessor.ERROR_NOT_LAUNCHED, "notLaunched", "No program was launched.", true);
			return;
		}
		if( source == null || source.getPath() == null ) {
			dap.sendError(DapProcessor.ERROR_INVALID_ARGUMENTS, "invalidArguments",
					"The source needs a path: the program is the only source there is.", true);
			return;
		}
		List<SourceBreakpoint> asked = breakpoints;
		if( asked == null && lines != null ) {
			// (the old way to ask: lines only)
			asked = new java.util.ArrayList<>();
			for(Long line : lines) {
				SourceBreakpoint sb = new SourceBreakpoint();
				sb.setLine(line);
				asked.add(sb);
			}
		}

		List<us.bringardner.fsh.dap.type.Breakpoint> answers;
		if( debuggee.isProgram(source) ) {
			answers = debuggee.setBreakpoints(source, asked, dap.linesStartAt1());
		} else {
			// not the script that runs: there is nowhere to stop in it
			answers = new java.util.ArrayList<>();
			for(SourceBreakpoint sb : asked == null ? List.<SourceBreakpoint>of() : asked) {
				us.bringardner.fsh.dap.type.Breakpoint answer = new us.bringardner.fsh.dap.type.Breakpoint();
				answer.setSource(source);
				answer.setLine(sb.getLine());
				answer.setVerified(false);
				answer.setMessage("This is not the program that runs.");
				answers.add(answer);
			}
		}

		SetBreakpointsResponse response = new SetBreakpointsResponse();
		response.setRequest(this);
		response.setSuccess(true);
		response.setBreakpoints(answers);
		dap.send(response);
	}

	public Source getSource() {
		return source;
	}

	public void setSource(Source source) {
		this.source = source;
	}

	public List<SourceBreakpoint> getBreakpoints() {
		return breakpoints;
	}

	public void setBreakpoints(List<SourceBreakpoint> breakpoints) {
		this.breakpoints = breakpoints;
	}

	public List<Long> getLines() {
		return lines;
	}

	public void setLines(List<Long> lines) {
		this.lines = lines;
	}

	public Boolean getSourceModified() {
		return sourceModified;
	}

	public void setSourceModified(Boolean sourceModified) {
		this.sourceModified = sourceModified;
	}

	@Override
	protected void writeBody(Map<String, Object> body) {
		JsonValues.put(body, "source", source);
		JsonValues.put(body, "breakpoints", breakpoints);
		JsonValues.put(body, "lines", lines);
		JsonValues.put(body, "sourceModified", sourceModified);
	}

	@Override
	protected void readBody(Map<String, Object> body) throws JsonException {
		source = Source.fromJson(body.get("source"), "arguments.source");
		breakpoints = JsonValues.list(body.get("breakpoints"), "arguments.breakpoints", SourceBreakpoint::fromJson);
		lines = JsonValues.list(body.get("lines"), "arguments.lines", JsonFields::readLong);
		sourceModified = JsonValues.bool(body.get("sourceModified"), "arguments.sourceModified");
	}

	@Override
	protected boolean bodyRequired() {
		return true;
	}

}
