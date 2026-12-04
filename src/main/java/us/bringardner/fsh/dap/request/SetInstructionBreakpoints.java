package us.bringardner.fsh.dap.request;

import java.io.IOException;

import us.bringardner.fsh.dap.base.AbstractDapRequest;
import us.bringardner.parley.net.server.ICommandProcessor;
import us.bringardner.parley.net.server.IRequestContext;
import java.util.List;
import java.util.Map;
import us.bringardner.fsh.dap.type.InstructionBreakpoint;
import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * Replaces all existing instruction breakpoints. Typically, instruction breakpoints would be set from a disassembly window. 
 */
public class SetInstructionBreakpoints extends AbstractDapRequest {
	/**
	 *{"seq":1,"type":"request","command":"setInstructionBreakpoints","arguments":{"breakpoints":[{"instructionReference":"string"}]}}
	 */

	private static final long serialVersionUID = 1L;
	public static final String NAME = "setInstructionBreakpoints";

	/**
	 * The instruction references of the breakpoints
	 */
	private List<InstructionBreakpoint> breakpoints;

	public SetInstructionBreakpoints() {
		super(NAME);
	}




	@Override
	public void execute(ICommandProcessor processor, IRequestContext context) throws IOException {
		throw new UnsupportedOperationException(NAME + " is not implemented");
	}

	public List<InstructionBreakpoint> getBreakpoints() {
		return breakpoints;
	}

	public void setBreakpoints(List<InstructionBreakpoint> breakpoints) {
		this.breakpoints = breakpoints;
	}

	@Override
	protected void writeBody(Map<String, Object> body) {
		JsonValues.put(body, "breakpoints", breakpoints);
	}

	@Override
	protected void readBody(Map<String, Object> body) throws JsonException {
		breakpoints = JsonValues.list(body.get("breakpoints"), "arguments.breakpoints", InstructionBreakpoint::fromJson);
	}

	@Override
	protected boolean bodyRequired() {
		return true;
	}

}
