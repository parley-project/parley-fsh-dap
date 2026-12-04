package us.bringardner.fsh.dap.request;

import us.bringardner.fsh.dap.server.DapProcessor;
import us.bringardner.fsh.dap.response.SetExceptionBreakpointsResponse;
import java.io.IOException;

import us.bringardner.fsh.dap.base.AbstractDapRequest;
import us.bringardner.parley.net.server.ICommandProcessor;
import us.bringardner.parley.net.server.IRequestContext;
import java.util.List;
import java.util.Map;
import us.bringardner.fsh.dap.type.ExceptionFilterOptions;
import us.bringardner.fsh.dap.type.ExceptionOptions;
import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * The request configures the debugger's response to thrown exceptions. Each of the `filters`, `filterOptions`, and `exceptionOptions` in the request are independent configurations to a debug adapter indicating a kind of exception to catch. An exception thrown in a program should result in a `stopped` event from the debug adapter (with reason `exception`) if any of the configured filters match.
 */
public class SetExceptionBreakpoints extends AbstractDapRequest {
	/**
	 *{"seq":1,"type":"request","command":"setExceptionBreakpoints","arguments":{"filters":["string"]}}
	 */

	private static final long serialVersionUID = 1L;
	public static final String NAME = "setExceptionBreakpoints";

	/**
	 * Set of exception filters specified by their ID. The set of all possible exception filters is defined by the `exceptionBreakpointFilters` capability. The `filter` and `filterOptions` sets are additive.
	 */
	private List<String> filters;

	/**
	 * Set of exception filters and their options. The set of all possible exception filters is defined by the `exceptionBreakpointFilters` capability. This attribute is only honored by a debug adapter if the corresponding capability `supportsExceptionFilterOptions` is true. The `filter` and `filterOptions` sets are additive.
	 */
	private List<ExceptionFilterOptions> filterOptions;

	/**
	 * Configuration options for selected exceptions.
	 * The attribute is only honored by a debug adapter if the corresponding capability `supportsExceptionOptions` is true.
	 */
	private List<ExceptionOptions> exceptionOptions;

	public SetExceptionBreakpoints() {
		super(NAME);
	}




	@Override
	public void execute(ICommandProcessor processor, IRequestContext context) throws IOException {
		DapProcessor dap = dapProcessor(processor);
		// fsh has no exceptions to stop at (the capabilities list no filters): there is nothing to set
		boolean any = (filters != null && !filters.isEmpty())
				|| (filterOptions != null && !filterOptions.isEmpty())
				|| (exceptionOptions != null && !exceptionOptions.isEmpty());
		if( any ) {
			dap.sendError(DapProcessor.ERROR_INVALID_ARGUMENTS, "invalidArguments",
					"There are no exception breakpoints to set.", true);
			return;
		}
		SetExceptionBreakpointsResponse response = new SetExceptionBreakpointsResponse();
		response.setRequest(this);
		response.setSuccess(true);
		dap.send(response);
	}

	public List<String> getFilters() {
		return filters;
	}

	public void setFilters(List<String> filters) {
		this.filters = filters;
	}

	public List<ExceptionFilterOptions> getFilterOptions() {
		return filterOptions;
	}

	public void setFilterOptions(List<ExceptionFilterOptions> filterOptions) {
		this.filterOptions = filterOptions;
	}

	public List<ExceptionOptions> getExceptionOptions() {
		return exceptionOptions;
	}

	public void setExceptionOptions(List<ExceptionOptions> exceptionOptions) {
		this.exceptionOptions = exceptionOptions;
	}

	@Override
	protected void writeBody(Map<String, Object> body) {
		JsonValues.put(body, "filters", filters);
		JsonValues.put(body, "filterOptions", filterOptions);
		JsonValues.put(body, "exceptionOptions", exceptionOptions);
	}

	@Override
	protected void readBody(Map<String, Object> body) throws JsonException {
		filters = JsonValues.list(body.get("filters"), "arguments.filters", JsonValues::string);
		filterOptions = JsonValues.list(body.get("filterOptions"), "arguments.filterOptions", ExceptionFilterOptions::fromJson);
		exceptionOptions = JsonValues.list(body.get("exceptionOptions"), "arguments.exceptionOptions", ExceptionOptions::fromJson);
	}

	@Override
	protected boolean bodyRequired() {
		return true;
	}

}
