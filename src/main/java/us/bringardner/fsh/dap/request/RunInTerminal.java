package us.bringardner.fsh.dap.request;

import java.io.IOException;

import us.bringardner.fsh.dap.base.AbstractDapRequest;
import us.bringardner.parley.net.server.ICommandProcessor;
import us.bringardner.parley.net.server.IRequestContext;
import java.util.List;
import java.util.Map;
import us.bringardner.parley.dap.json.JsonException;
import us.bringardner.parley.dap.json.JsonValues;

/**
 * This request is sent from the debug adapter to the client to run a command in a terminal.
 */
public class RunInTerminal extends AbstractDapRequest {
	/**
	 *{"seq":1,"type":"request","command":"runInTerminal","arguments":{"cwd":"string","args":["string"]}}
	 */

	private static final long serialVersionUID = 1L;
	public static final String NAME = "runInTerminal";

	/**
	 * What kind of terminal to launch. Defaults to `integrated` if not specified.
	 */
	private String kind;

	/**
	 * Title of the terminal.
	 */
	private String title;

	/**
	 * Working directory for the command. For non-empty, valid paths this typically results in execution of a change directory command. If `pathFormat` is set to `uri` in the `InitializeRequestArguments`, this must be a file URI.
	 */
	private String cwd;

	/**
	 * List of arguments. The first argument is the command to run.
	 */
	private List<String> args;

	/**
	 * Environment key-value pairs that are added to or removed from the default environment.
	 */
	private Map<String, Object> env;

	/**
	 * This property should only be set if the corresponding capability `supportsArgsCanBeInterpretedByShell` is true. If the client uses an intermediary shell to launch the application, then the client must not attempt to escape characters with special meanings for the shell. The user is fully responsible for escaping as needed and that arguments using special characters may not be portable across shells.
	 */
	private Boolean argsCanBeInterpretedByShell;

	public RunInTerminal() {
		super(NAME);
	}




	@Override
	public void execute(ICommandProcessor processor, IRequestContext context) throws IOException {
		throw new UnsupportedOperationException(NAME + " is not implemented");
	}

	public String getKind() {
		return kind;
	}

	public void setKind(String kind) {
		this.kind = kind;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getCwd() {
		return cwd;
	}

	public void setCwd(String cwd) {
		this.cwd = cwd;
	}

	public List<String> getArgs() {
		return args;
	}

	public void setArgs(List<String> args) {
		this.args = args;
	}

	public Map<String, Object> getEnv() {
		return env;
	}

	public void setEnv(Map<String, Object> env) {
		this.env = env;
	}

	public Boolean getArgsCanBeInterpretedByShell() {
		return argsCanBeInterpretedByShell;
	}

	public void setArgsCanBeInterpretedByShell(Boolean argsCanBeInterpretedByShell) {
		this.argsCanBeInterpretedByShell = argsCanBeInterpretedByShell;
	}

	@Override
	protected void writeBody(Map<String, Object> body) {
		JsonValues.put(body, "kind", kind);
		JsonValues.put(body, "title", title);
		JsonValues.put(body, "cwd", cwd);
		JsonValues.put(body, "args", args);
		JsonValues.put(body, "env", env);
		JsonValues.put(body, "argsCanBeInterpretedByShell", argsCanBeInterpretedByShell);
	}

	@Override
	protected void readBody(Map<String, Object> body) throws JsonException {
		kind = JsonValues.string(body.get("kind"), "arguments.kind");
		title = JsonValues.string(body.get("title"), "arguments.title");
		cwd = JsonValues.string(body.get("cwd"), "arguments.cwd");
		args = JsonValues.list(body.get("args"), "arguments.args", JsonValues::string);
		env = JsonValues.map(body.get("env"), "arguments.env", JsonValues::any);
		argsCanBeInterpretedByShell = JsonValues.bool(body.get("argsCanBeInterpretedByShell"), "arguments.argsCanBeInterpretedByShell");
	}

	@Override
	protected boolean bodyRequired() {
		return true;
	}

}
