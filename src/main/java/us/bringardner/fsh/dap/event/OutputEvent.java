package us.bringardner.fsh.dap.event;

import java.util.Map;

import us.bringardner.fsh.dap.base.BaseEvent;
import us.bringardner.fsh.dap.protocol.JsonFields;
import us.bringardner.fsh.dap.type.Source;
import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * The event indicates that the target has produced some output.
 */
public class OutputEvent extends BaseEvent {

	/**
	 * The output category. If not specified or if the category is not understood by the client, `console` is assumed.
	 */
	private String category;

	/**
	 * The output to report.
	 * 
	 * ANSI escape sequences may be used to influence text color and styling if `supportsANSIStyling` is present in both the adapter's `Capabilities` and the client's `InitializeRequestArguments`. A client may strip any unrecognized ANSI sequences.
	 * 
	 * If the `supportsANSIStyling` capabilities are not both true, then the client should display the output literally.
	 */
	private String output;

	/**
	 * Support for keeping an output log organized by grouping related messages.
	 */
	private String group;

	/**
	 * If an attribute `variablesReference` exists and its value is > 0, the output contains objects which can be retrieved by passing `variablesReference` to the `variables` request as long as execution remains suspended. See 'Lifetime of Object References' in the Overview section for details.
	 */
	private Long variablesReference;

	/**
	 * The source location where the output was produced.
	 */
	private Source source;

	/**
	 * The source location's line where the output was produced.
	 */
	private Long line;

	/**
	 * The position in `line` where the output was produced. It is measured in UTF-16 code units and the client capability `columnsStartAt1` determines whether it is 0- or 1-based.
	 */
	private Long column;

	/**
	 * Additional data to report. For the `telemetry` category the data is sent to telemetry, for the other categories the data is shown in JSON format.
	 */
	private Object data;

	/**
	 * A reference that allows the client to request the location where the new value is declared. For example, if the logged value is function pointer, the adapter may be able to look up the function's location. This should be present only if the adapter is likely to be able to resolve the location.
	 * 
	 * This reference shares the same lifetime as the `variablesReference`. See 'Lifetime of Object References' in the Overview section for details.
	 */
	private Long locationReference;

	/** The name of the event on the wire. */
	public static final String NAME = "output";

	public OutputEvent() {
		super(NAME);
	}

	public String getCategory() {
		return category;
	}

	public void setCategory(String category) {
		this.category = category;
	}

	public String getOutput() {
		return output;
	}

	public void setOutput(String output) {
		this.output = output;
	}

	public String getGroup() {
		return group;
	}

	public void setGroup(String group) {
		this.group = group;
	}

	public Long getVariablesReference() {
		return variablesReference;
	}

	public void setVariablesReference(Long variablesReference) {
		this.variablesReference = variablesReference;
	}

	public Source getSource() {
		return source;
	}

	public void setSource(Source source) {
		this.source = source;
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

	public Object getData() {
		return data;
	}

	public void setData(Object data) {
		this.data = data;
	}

	public Long getLocationReference() {
		return locationReference;
	}

	public void setLocationReference(Long locationReference) {
		this.locationReference = locationReference;
	}

	@Override
	protected void writeBody(Map<String, Object> body) {
		JsonValues.put(body, "category", category);
		JsonValues.put(body, "output", output);
		JsonValues.put(body, "group", group);
		JsonValues.put(body, "variablesReference", variablesReference);
		JsonValues.put(body, "source", source);
		JsonValues.put(body, "line", line);
		JsonValues.put(body, "column", column);
		JsonValues.put(body, "data", data);
		JsonValues.put(body, "locationReference", locationReference);
	}

	@Override
	protected void readBody(Map<String, Object> body) throws JsonException {
		category = JsonValues.string(body.get("category"), "body.category");
		output = JsonValues.string(body.get("output"), "body.output");
		group = JsonValues.string(body.get("group"), "body.group");
		variablesReference = JsonFields.readLong(body.get("variablesReference"), "body.variablesReference");
		source = Source.fromJson(body.get("source"), "body.source");
		line = JsonFields.readLong(body.get("line"), "body.line");
		column = JsonFields.readLong(body.get("column"), "body.column");
		data = JsonValues.any(body.get("data"), "body.data");
		locationReference = JsonFields.readLong(body.get("locationReference"), "body.locationReference");
	}

	@Override
	protected boolean bodyRequired() {
		return true;
	}

}
