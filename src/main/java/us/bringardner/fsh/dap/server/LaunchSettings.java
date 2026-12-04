package us.bringardner.fsh.dap.server;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import us.bringardner.fsh.dap.request.Launch;
import us.bringardner.parley.files.FileSource;
import us.bringardner.parley.files.FileSourceFactory;

/**
 * What a `launch` request asks for, checked. The arguments are the ones the adapter understands:
 * <ul>
 * <li>`program`: the script, a path on the adapter's machine (any file system FileSource knows). Required.</li>
 * <li>`args`: a list of strings, the script's $1, $2 ...</li>
 * <li>`cwd`: the folder the script starts in, on the adapter's machine; it must exist.</li>
 * <li>`env`: an object of names and values, the variables the script has besides the adapter's
 *     environment (these win). They are what the user wrote for the script; the client's own
 *     environment is never sent.</li>
 * <li>`stopOnEntry`: stop before the first statement.</li>
 * <li>`noDebug`: run without debugging (the standard argument).</li>
 * </ul>
 * Any other key stays in the request's additionalProperties and is ignored.
 */
public final class LaunchSettings {

	/** The request can't be run; the message says why, for the user. */
	public static final class Invalid extends Exception {
		private static final long serialVersionUID = 1L;

		public Invalid(String message) {
			super(message);
		}
	}

	private final String program;
	private final String script;
	private final String arguments;
	private final String workingDirectory;
	private final Map<String, String> environment;
	private final boolean stopOnEntry;
	private final boolean noDebug;

	private LaunchSettings(String program, String script, String arguments, String workingDirectory,
			Map<String, String> environment, boolean stopOnEntry, boolean noDebug) {
		this.program = program;
		this.script = script;
		this.arguments = arguments;
		this.workingDirectory = workingDirectory;
		this.environment = environment;
		this.stopOnEntry = stopOnEntry;
		this.noDebug = noDebug;
	}

	/**
	 * Checks the request and reads the script, so the breakpoints the client sets next are for the
	 * text that will run.
	 * @throws Invalid an argument is missing, of the wrong type or can't be used
	 */
	public static LaunchSettings from(Launch launch) throws Invalid {
		Map<String, Object> extra = launch.getAdditionalProperties();
		if( extra == null ) {
			throw new Invalid("launch needs the argument 'program', the script to run.");
		}

		String program = string(extra, "program", true);
		String arguments = arguments(extra.get("args"));
		boolean stopOnEntry = bool(extra, "stopOnEntry");
		String cwd = string(extra, "cwd", false);
		if( cwd != null ) {
			checkDirectory(cwd);
		}
		Map<String, String> environment = environment(extra.get("env"));
		boolean noDebug = Boolean.TRUE.equals(launch.getNoDebug());

		return new LaunchSettings(program, readScript(program), arguments, cwd, environment, stopOnEntry, noDebug);
	}

	/**
	 * The same settings with the script read again, as a restart needs: the file may have been
	 * edited since it was launched.
	 * @throws Invalid the script can't be read
	 */
	public LaunchSettings fresh() throws Invalid {
		return new LaunchSettings(program, readScript(program), arguments, workingDirectory, environment, stopOnEntry, noDebug);
	}

	private static String string(Map<String, Object> arguments, String name, boolean required) throws Invalid {
		Object value = arguments.get(name);
		if( value == null ) {
			if( required ) {
				throw new Invalid("launch needs the argument '"+name+"'.");
			}
			return null;
		}
		if( !(value instanceof String) || ((String) value).isBlank() ) {
			throw new Invalid("The launch argument '"+name+"' must be a text that is not empty.");
		}
		return (String) value;
	}

	private static boolean bool(Map<String, Object> arguments, String name) throws Invalid {
		Object value = arguments.get(name);
		if( value == null ) {
			return false;
		}
		if( !(value instanceof Boolean) ) {
			throw new Invalid("The launch argument '"+name+"' must be true or false.");
		}
		return (Boolean) value;
	}

	/**
	 * The script's arguments as ScriptRun takes them: one text, separated by white space. An
	 * argument that has white space in it, or none, would not arrive as it was sent.
	 */
	private static String arguments(Object value) throws Invalid {
		if( value == null ) {
			return "";
		}
		if( !(value instanceof List) ) {
			throw new Invalid("The launch argument 'args' must be a list of texts.");
		}
		StringBuilder ret = new StringBuilder();
		for(Object arg : (List<?>) value) {
			if( !(arg instanceof String) ) {
				throw new Invalid("The launch argument 'args' must be a list of texts.");
			}
			String text = (String) arg;
			if( text.isEmpty() || !text.equals(text.trim()) || text.split("\\s+").length != 1 ) {
				throw new Invalid("An argument of the script can't be empty or have white space in it (the script's arguments are separated by white space): '"+text+"'");
			}
			if( ret.length() > 0 ) {
				ret.append(' ');
			}
			ret.append(text);
		}
		return ret.toString();
	}

	/** The `env` object: names that can be variable names, and text values. */
	private static Map<String, String> environment(Object value) throws Invalid {
		Map<String, String> ret = new LinkedHashMap<>();
		if( value == null ) {
			return ret;
		}
		if( !(value instanceof Map) ) {
			throw new Invalid("The launch argument 'env' must be an object of names and texts.");
		}
		for(Map.Entry<?, ?> e : ((Map<?, ?>) value).entrySet()) {
			String name = String.valueOf(e.getKey());
			if( name.isEmpty() || name.indexOf('=') >= 0 ) {
				throw new Invalid("The launch argument 'env' has a name that is not a variable name: '"+name+"'");
			}
			if( !(e.getValue() instanceof String) ) {
				throw new Invalid("The launch argument 'env' needs a text for the variable "+name+".");
			}
			ret.put(name, (String) e.getValue());
		}
		return ret;
	}

	private static void checkDirectory(String cwd) throws Invalid {
		try {
			FileSource dir = FileSourceFactory.getDefaultFactory().createFileSource(cwd);
			if( !dir.isDirectory() ) {
				throw new Invalid("The launch argument 'cwd' is not a folder that exists: "+cwd);
			}
		} catch (IOException e) {
			throw new Invalid("The launch argument 'cwd' can't be used: "+cwd+" ("+e.getMessage()+")");
		}
	}

	private static String readScript(String program) throws Invalid {
		try {
			FileSource file = FileSourceFactory.getDefaultFactory().createFileSource(program);
			if( !file.exists() ) {
				throw new Invalid("The program does not exist: "+program);
			}
			if( !file.isFile() ) {
				throw new Invalid("The program is not a file: "+program);
			}
			try (InputStream in = file.getInputStream()) {
				return new String(in.readAllBytes(), StandardCharsets.UTF_8);
			}
		} catch (IOException e) {
			throw new Invalid("The program can't be read: "+program+" ("+e.getMessage()+")");
		}
	}

	/** The script's path, as sent; it is the script's $0. */
	public String getProgram() {
		return program;
	}

	/** The script's text, as it was when launch was asked. */
	public String getScript() {
		return script;
	}

	/** The script's arguments, separated by white space. */
	public String getArguments() {
		return arguments;
	}

	/** The folder the script starts in, or null for the adapter's own. */
	public String getWorkingDirectory() {
		return workingDirectory;
	}

	/** The variables the script has besides the adapter's environment; empty for none. */
	public Map<String, String> getEnvironment() {
		return environment;
	}

	public boolean isStopOnEntry() {
		return stopOnEntry;
	}

	public boolean isNoDebug() {
		return noDebug;
	}
}
