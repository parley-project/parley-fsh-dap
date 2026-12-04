package us.bringardner.fsh.dap.response;

import java.util.List;
import java.util.Map;

import us.bringardner.fsh.dap.base.BaseDapResponse;
import us.bringardner.fsh.dap.type.DisassembledInstruction;
import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * Response to `disassemble` request.
 */
public class DisassembleResponse extends BaseDapResponse {

	/**
	 * The list of disassembled instructions.
	 */
	private List<DisassembledInstruction> instructions;

	public List<DisassembledInstruction> getInstructions() {
		return instructions;
	}

	public void setInstructions(List<DisassembledInstruction> instructions) {
		this.instructions = instructions;
	}

	@Override
	protected void writeBody(Map<String, Object> body) {
		JsonValues.put(body, "instructions", instructions);
	}

	@Override
	protected void readBody(Map<String, Object> body) throws JsonException {
		instructions = JsonValues.list(body.get("instructions"), "body.instructions", DisassembledInstruction::fromJson);
	}

}
