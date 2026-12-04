package us.bringardner.fsh.dap.type;

import java.util.LinkedHashMap;
import java.util.Map;

import us.bringardner.fsh.dap.protocol.JsonFields;
import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValue;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * Represents a single disassembled instruction.
 */
public class DisassembledInstruction implements JsonValue {

	/**
	 * The address of the instruction. Treated as a hex value if prefixed with `0x`, or as a decimal value otherwise.
	 */
	private String address;

	/**
	 * Raw bytes representing the instruction and its operands, in an implementation-defined format.
	 */
	private String instructionBytes;

	/**
	 * Text representing the instruction and its operands, in an implementation-defined format.
	 */
	private String instruction;

	/**
	 * Name of the symbol that corresponds with the location of this instruction, if any.
	 */
	private String symbol;

	/**
	 * Source location that corresponds to this instruction, if any.
	 * Should always be set (if available) on the first instruction returned,
	 * but can be omitted afterwards if this instruction maps to the same source file as the previous instruction.
	 */
	private Source location;

	/**
	 * The line within the source location that corresponds to this instruction, if any.
	 */
	private Long line;

	/**
	 * The column within the line that corresponds to this instruction, if any.
	 */
	private Long column;

	/**
	 * The end line of the range that corresponds to this instruction, if any.
	 */
	private Long endLine;

	/**
	 * The end column of the range that corresponds to this instruction, if any.
	 */
	private Long endColumn;

	/**
	 * A hint for how to present the instruction in the UI.
	 * 
	 * A value of `invalid` may be used to indicate this instruction is 'filler' and cannot be reached by the program. For example, unreadable memory addresses may be presented is 'invalid.'
	 */
	private String presentationHint;

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	public String getInstructionBytes() {
		return instructionBytes;
	}

	public void setInstructionBytes(String instructionBytes) {
		this.instructionBytes = instructionBytes;
	}

	public String getInstruction() {
		return instruction;
	}

	public void setInstruction(String instruction) {
		this.instruction = instruction;
	}

	public String getSymbol() {
		return symbol;
	}

	public void setSymbol(String symbol) {
		this.symbol = symbol;
	}

	public Source getLocation() {
		return location;
	}

	public void setLocation(Source location) {
		this.location = location;
	}

	public Long getLine() {
		return line;
	}

	public void setLine(Long line) {
		this.line = line;
	}

	public Long getColumn() {
		return column;
	}

	public void setColumn(Long column) {
		this.column = column;
	}

	public Long getEndLine() {
		return endLine;
	}

	public void setEndLine(Long endLine) {
		this.endLine = endLine;
	}

	public Long getEndColumn() {
		return endColumn;
	}

	public void setEndColumn(Long endColumn) {
		this.endColumn = endColumn;
	}

	public String getPresentationHint() {
		return presentationHint;
	}

	public void setPresentationHint(String presentationHint) {
		this.presentationHint = presentationHint;
	}

	@Override
	public Object toJson() {
		Map<String, Object> json = new LinkedHashMap<>();
		JsonValues.put(json, "address", address);
		JsonValues.put(json, "instructionBytes", instructionBytes);
		JsonValues.put(json, "instruction", instruction);
		JsonValues.put(json, "symbol", symbol);
		JsonValues.put(json, "location", location);
		JsonValues.put(json, "line", line);
		JsonValues.put(json, "column", column);
		JsonValues.put(json, "endLine", endLine);
		JsonValues.put(json, "endColumn", endColumn);
		JsonValues.put(json, "presentationHint", presentationHint);
		return json;
	}

	/** Reads a DisassembledInstruction from a parsed JSON value; null stays null. */
	public static DisassembledInstruction fromJson(Object value, String what) throws JsonException {
		if (value == null) {
			return null;
		}
		Map<String, Object> json = JsonValues.object(value, what);
		DisassembledInstruction ret = new DisassembledInstruction();
		ret.address = JsonValues.string(json.get("address"), what + ".address");
		ret.instructionBytes = JsonValues.string(json.get("instructionBytes"), what + ".instructionBytes");
		ret.instruction = JsonValues.string(json.get("instruction"), what + ".instruction");
		ret.symbol = JsonValues.string(json.get("symbol"), what + ".symbol");
		ret.location = Source.fromJson(json.get("location"), what + ".location");
		ret.line = JsonFields.readLong(json.get("line"), what + ".line");
		ret.column = JsonFields.readLong(json.get("column"), what + ".column");
		ret.endLine = JsonFields.readLong(json.get("endLine"), what + ".endLine");
		ret.endColumn = JsonFields.readLong(json.get("endColumn"), what + ".endColumn");
		ret.presentationHint = JsonValues.string(json.get("presentationHint"), what + ".presentationHint");
		return ret;
	}

}
