package us.bringardner.fsh.dap.type;

import java.util.LinkedHashMap;
import java.util.Map;

import us.bringardner.fsh.dap.protocol.JsonFields;
import us.bringardner.parley.json.JsonException;
import us.bringardner.parley.json.JsonConvertible;
import us.bringardner.parley.json.PlainJson;

/**
 * Represents a single disassembled instruction.
 */
public class DisassembledInstruction implements JsonConvertible {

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
		PlainJson.put(json, "address", address);
		PlainJson.put(json, "instructionBytes", instructionBytes);
		PlainJson.put(json, "instruction", instruction);
		PlainJson.put(json, "symbol", symbol);
		PlainJson.put(json, "location", location);
		PlainJson.put(json, "line", line);
		PlainJson.put(json, "column", column);
		PlainJson.put(json, "endLine", endLine);
		PlainJson.put(json, "endColumn", endColumn);
		PlainJson.put(json, "presentationHint", presentationHint);
		return json;
	}

	/** Reads a DisassembledInstruction from a parsed JSON value; null stays null. */
	public static DisassembledInstruction fromJson(Object value, String what) throws JsonException {
		if (value == null) {
			return null;
		}
		Map<String, Object> json = PlainJson.object(value, what);
		DisassembledInstruction ret = new DisassembledInstruction();
		ret.address = PlainJson.string(json.get("address"), what + ".address");
		ret.instructionBytes = PlainJson.string(json.get("instructionBytes"), what + ".instructionBytes");
		ret.instruction = PlainJson.string(json.get("instruction"), what + ".instruction");
		ret.symbol = PlainJson.string(json.get("symbol"), what + ".symbol");
		ret.location = Source.fromJson(json.get("location"), what + ".location");
		ret.line = JsonFields.readLong(json.get("line"), what + ".line");
		ret.column = JsonFields.readLong(json.get("column"), what + ".column");
		ret.endLine = JsonFields.readLong(json.get("endLine"), what + ".endLine");
		ret.endColumn = JsonFields.readLong(json.get("endColumn"), what + ".endColumn");
		ret.presentationHint = PlainJson.string(json.get("presentationHint"), what + ".presentationHint");
		return ret;
	}

}
