package us.bringardner.fsh.dap.server;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import us.bringardner.fsh.ShellContext;
import us.bringardner.fsh.dap.type.CompletionItem;
import us.bringardner.fsh.dap.type.CompletionItemType;
import us.bringardner.fsh.dap.type.Scope;
import us.bringardner.fsh.dap.type.Source;
import us.bringardner.fsh.dap.type.StackFrame;
import us.bringardner.fsh.dap.type.Variable;
import us.bringardner.fsh.debug.DebugSession;
import us.bringardner.fsh.debug.DebugVariables;
import us.bringardner.fsh.debug.Watchpoint;

/**
 * What a client can look at while the script is stopped: the frames of the call stack, the scopes
 * of the top frame and the variables in them. The script's thread is waiting while the script is
 * stopped, so nothing changes under it; it is made when the script stops and dropped when the
 * script runs again, and the ids it hands out are good until then (as DAP says).
 * <p>
 * Frame ids are the frame's place in the stack plus one (the top frame is 1). Only the top frame
 * has scopes: fsh keeps the variables of the running function, not of the ones that called it, so
 * a caller's frame has none (an empty list, not an error). A variables reference is made when its
 * scope or its parent value is asked for, and is a plain number for this stop. It stands for
 * where the variables are (a scope, or an array's or an associative array's elements), not for a
 * copy of them, so what {@link #setVariable} changed is seen when the client asks again.
 * <p>
 * The requests run on the session's thread and the script's thread never calls this, but the
 * methods are synchronized so a request that is slow can't see a half-made reference.
 */
public class StopState {

	/** Frame ids start here: the top frame. */
	public static final long TOP_FRAME = 1;

	private final int line;
	private final ShellContext ctx;
	private final Path program;
	private final boolean linesStartAt1;
	private final boolean columnsStartAt1;
	// the one statement of the line Step Into stopped at, or null for the whole line
	private final DebugSession.Statement statement;

	// what a variables reference stands for: a scope, or the elements of the value of the
	// variable named root (then the key of each element down to the value, for one in another)
	private static final class Container {
		static final int SCRIPT = 0;
		static final int SHELL = 1;
		static final int ELEMENTS = 2;
		static final int LOCALS = 3;
		static final int ARGUMENTS = 4;

		// where the variables are: the running function's view (as fsh gives them), the ones
		// outside every function, or the locals of a caller's frame (its index, 1 for the one that called the top)
		static final int FLAT = -1;
		static final int GLOBAL = -2;

		final int kind;
		final String root;
		final List<String> path;
		final int frame;

		Container(int kind, String root, List<String> path) {
			this(kind, root, path, FLAT);
		}

		Container(int kind, String root, List<String> path, int frame) {
			this.kind = kind;
			this.root = root;
			this.path = path;
			this.frame = frame;
		}
	}

	// the names and values a container holds now, and whether they are an array's elements
	private static final class Entries {
		final List<String> names = new ArrayList<>();
		final List<Object> values = new ArrayList<>();
		boolean indexed;
	}

	private final Map<Long, Container> references = new HashMap<>();
	private long lastReference;

	/**
	 * @param line the line the script stopped on, 0-based
	 * @param ctx the script's context, whose script thread is waiting
	 * @param program the script's file
	 */
	public StopState(int line, ShellContext ctx, Path program, boolean linesStartAt1, boolean columnsStartAt1) {
		this(line, ctx, program, linesStartAt1, columnsStartAt1, null);
	}

	/**
	 * @param statement the statement Step Into stopped at when its line has others (the top frame then covers just
	 * that statement: its column and end column), or null for the whole line
	 */
	public StopState(int line, ShellContext ctx, Path program, boolean linesStartAt1, boolean columnsStartAt1,
			DebugSession.Statement statement) {
		this.statement = statement;
		this.line = line;
		this.ctx = ctx;
		this.program = program;
		this.linesStartAt1 = linesStartAt1;
		this.columnsStartAt1 = columnsStartAt1;
	}

	/** The line the script stopped on, 0-based. */
	public int getLine() {
		return line;
	}

	/** A line number as the client counts them, from the engine's 0-based one. */
	public long clientLine(int line0) {
		return line0 + (linesStartAt1 ? 1 : 0);
	}

	/** The engine's 0-based line from the client's. */
	public static int engineLine(long clientLine, boolean linesStartAt1) {
		return (int) (clientLine - (linesStartAt1 ? 1 : 0));
	}

	/** How many frames there are: the functions and sourced files running, and the script. */
	public synchronized int frameCount() {
		return ctx.callFrames.size() + 1;
	}

	/** The call stack, innermost first: the frame of the line the script stopped on, the callers, then the script. */
	public synchronized List<StackFrame> frames() {
		List<String[]> calls = new ArrayList<>(ctx.callFrames);
		int count = calls.size();
		List<StackFrame> ret = new ArrayList<>();
		for(int idx=0; idx <= count; idx++) {
			String name = idx < count ? calls.get(count-1-idx)[0] : "main";
			String file = idx < count ? calls.get(count-1-idx)[1] : null;
			long frameLine;
			if( idx == 0 ) {
				frameLine = clientLine(line);
			} else {
				// the line of the call, in the frame that made it (fsh counts from 1)
				frameLine = clientLine(callLine(calls.get(count-idx)[2])-1);
			}
			StackFrame frame = new StackFrame();
			frame.setId(TOP_FRAME+idx);
			frame.setName(name);
			frame.setSource(sourceOf(file));
			frame.setLine(frameLine);
			frame.setColumn(columnsStartAt1 ? 1 : 0);
			if( idx == 0 && statement != null ) {
				// (the statement's range, on the line: the end column is just past it)
				int base = columnsStartAt1 ? 1 : 0;
				frame.setColumn(statement.column+base);
				frame.setEndLine(frameLine);
				frame.setEndColumn((long) statement.column+statement.length+base);
			}
			ret.add(frame);
		}
		return ret;
	}

	private static int callLine(String text) {
		try {
			return Math.max(1, Integer.parseInt(text.trim()));
		} catch (RuntimeException e) {
			return 1;
		}
	}

	private Source sourceOf(String file) {
		Path path = program;
		if( file != null && !file.isEmpty() && !file.equals("main") ) {
			try {
				path = Path.of(file).toAbsolutePath().normalize();
			} catch (RuntimeException e) {
				// the script's own
			}
		}
		Source ret = new Source();
		ret.setPath(path.toString());
		Path name = path.getFileName();
		ret.setName(name == null ? path.toString() : name.toString());
		return ret;
	}

	/**
	 * The scopes of a frame: the script's own variables and fsh's (its shell variables, the
	 * environment and $0).
	 * @return null if there is no such frame; none for a caller's frame
	 */
	public synchronized List<Scope> scopes(long frameId) {
		if( frameId < TOP_FRAME || frameId >= TOP_FRAME+frameCount() ) {
			return null;
		}
		List<Scope> ret = new ArrayList<>();
		int idx = (int) (frameId-TOP_FRAME);
		if( idx != 0 ) {
			// a caller: the locals and arguments of its call, or (the script itself, or a sourced file) the variables outside the functions
			int count = ctx.callFrames.size();
			if( idx < count ) {
				ShellContext.FrameVariables fv = frameVariables(idx);
				if( fv.function ) {
					ret.add(scope("Locals", "locals", new Container(Container.LOCALS, null, List.of(), idx)));
					if( !fv.arguments.isEmpty() ) {
						ret.add(scope("Arguments", null, new Container(Container.ARGUMENTS, null, List.of(), idx)));
					}
					return ret;
				}
			}
			ret.add(scope("Script", "locals", new Container(Container.SCRIPT, null, List.of(), Container.GLOBAL)));
			ret.add(scope("Shell", null, new Container(Container.SHELL, null, List.of(), Container.GLOBAL)));
			return ret;
		}
		ret.add(scope("Script", "locals", new Container(Container.SCRIPT, null, List.of())));
		ret.add(scope("Shell", null, new Container(Container.SHELL, null, List.of())));
		return ret;
	}

	private Scope scope(String name, String hint, Container container) {
		Scope ret = new Scope();
		ret.setName(name);
		ret.setPresentationHint(hint);
		ret.setVariablesReference(reference(container));
		ret.setNamedVariables((long) entries(container).names.size());
		ret.setExpensive(false);
		return ret;
	}

	// what the container holds now
	private Entries entries(Container container) {
		Entries ret = new Entries();
		if( container.kind == Container.ARGUMENTS ) {
			List<Object> arguments = frameVariables(container.frame).arguments;
			for(int idx=0; idx < arguments.size(); idx++) {
				ret.names.add(String.valueOf(idx+1));
				ret.values.add(arguments.get(idx));
			}
			return ret;
		}
		Map<String, Object> all = variablesOf(container.frame);
		if( container.kind == Container.LOCALS ) {
			for(us.bringardner.fsh.debug.Variable v : DebugVariables.list(all)) {
				ret.names.add(v.getName());
				ret.values.add(v.getValue());
			}
			return ret;
		}
		if( container.kind != Container.ELEMENTS ) {
			boolean shell = container.kind == Container.SHELL;
			for(us.bringardner.fsh.debug.Variable v : DebugVariables.list(all, shell, shell)) {
				ret.names.add(v.getName());
				ret.values.add(v.getValue());
			}
			return ret;
		}
		Object value = all.get(container.root);
		for(String key : container.path) {
			value = element(value, key);
		}
		if( value instanceof List<?> ) {
			List<?> list = (List<?>) value;
			ret.indexed = true;
			for(int idx=0; idx < list.size(); idx++) {
				ret.names.add(String.valueOf(idx));
				ret.values.add(list.get(idx));
			}
		} else if( value instanceof Map<?, ?> ) {
			for(Map.Entry<?, ?> e : ((Map<?, ?>) value).entrySet()) {
				ret.names.add(String.valueOf(e.getKey()));
				ret.values.add(e.getValue());
			}
		}
		return ret;
	}

	// the variables of a frame (an index of 1 or more: its call's locals), the ones outside the functions, or the running function's as fsh gives them
	private Map<String, Object> variablesOf(int frame) {
		if( frame == Container.FLAT ) {
			return ctx.getVariables();
		}
		if( frame == Container.GLOBAL ) {
			return ctx.getGlobalVariables();
		}
		return frameVariables(frame).locals;
	}

	// what the call of a caller's frame (1 called the top frame) holds
	private ShellContext.FrameVariables frameVariables(int frame) {
		List<ShellContext.FrameVariables> all = ctx.getFrameVariables();
		int at = all.size()-1-frame;
		if( at < 0 || at >= all.size() ) {
			return new ShellContext.FrameVariables(new java.util.TreeMap<>(), new ArrayList<>(), false);
		}
		return all.get(at);
	}

	// the element of an array (by its index) or an associative array (by its key), or null
	private static Object element(Object value, String key) {
		if( value instanceof List<?> ) {
			try {
				int idx = Integer.parseInt(key);
				List<?> list = (List<?>) value;
				return idx >= 0 && idx < list.size() ? list.get(idx) : null;
			} catch (NumberFormatException e) {
				return null;
			}
		}
		if( value instanceof Map<?, ?> ) {
			for(Map.Entry<?, ?> e : ((Map<?, ?>) value).entrySet()) {
				if( String.valueOf(e.getKey()).equals(key) ) {
					return e.getValue();
				}
			}
		}
		return null;
	}

	private long reference(Container container) {
		long ref = ++lastReference;
		references.put(ref, container);
		return ref;
	}

	/**
	 * The variables a reference stands for.
	 * @param filter "indexed" for the elements of an array only, "named" for the others only, or null
	 * @param start the first one, or null for the first
	 * @param count how many, or null or 0 for all
	 * @return null if the reference is not one of this stop's
	 */
	public synchronized List<Variable> variables(long reference, String filter, Long start, Long count) {
		Container container = references.get(reference);
		if( container == null ) {
			return null;
		}
		Entries entries = entries(container);
		List<Variable> ret = new ArrayList<>();
		boolean wanted = filter == null
				|| (filter.equals("indexed") && entries.indexed)
				|| (filter.equals("named") && !entries.indexed);
		if( !wanted ) {
			return ret;
		}
		int from = start == null ? 0 : (int) Math.max(0, Math.min(start, entries.names.size()));
		int to = count == null || count <= 0 ? entries.names.size() : (int) Math.min(entries.names.size(), (long) from+count);
		for(int idx=from; idx < to; idx++) {
			ret.add(variable(container, entries.names.get(idx), entries.values.get(idx)));
		}
		return ret;
	}

	/** The variable for a value in a container: a structured value gets a reference for its elements. */
	private Variable variable(Container in, String name, Object value) {
		Variable ret = new Variable();
		ret.setName(name);
		ret.setValue(display(value));
		ret.setType(typeOf(value));
		ret.setEvaluateName(evaluateName(in, name));
		if( (value instanceof List<?> && !((List<?>) value).isEmpty()) || (value instanceof Map<?, ?> && !((Map<?, ?>) value).isEmpty()) ) {
			String root = in.kind == Container.ELEMENTS ? in.root : name;
			List<String> path = new ArrayList<>();
			if( in.kind == Container.ELEMENTS ) {
				path.addAll(in.path);
				path.add(name);
			}
			ret.setVariablesReference(reference(new Container(Container.ELEMENTS, root, path, in.frame)));
			if( value instanceof List<?> ) {
				ret.setIndexedVariables((long) ((List<?>) value).size());
			} else {
				ret.setNamedVariables((long) ((Map<?, ?>) value).size());
			}
		}
		return ret;
	}

	// what to evaluate to get the variable again: its name, or ${name[key]} for an element
	private static String evaluateName(Container in, String name) {
		if( in.kind != Container.ELEMENTS ) {
			return name.startsWith("$") || Watchpoint.isValidName(name) ? name : null;
		}
		return in.path.isEmpty() ? "${"+in.root+"["+name+"]}" : null;
	}

	/**
	 * The variable a data breakpoint on a variable of this stop watches: its own name for one of
	 * the scopes, and for an element of an array or an associative array the array's (the engine
	 * sees an element's access as the array's).
	 * @param reference the container the variable is in
	 * @return null if the reference is not one of this stop's or the name is not a variable's
	 */
	public synchronized String watchName(long reference, String name) {
		Container container = references.get(reference);
		if( container == null ) {
			return null;
		}
		String ret = container.kind == Container.ELEMENTS ? container.root : Watchpoint.normalize(name);
		return Watchpoint.isValidName(ret) ? ret : null;
	}

	// ---- evaluate and setVariable

	/**
	 * What text is worth, for a watch, a hover or the console: a variable's name gives its value (an
	 * array's or associative array's with its elements behind a reference); other text with a $ in
	 * it (such as ${a[1]} or $((n+1))) is expanded as the shell expands it. Nothing of the script
	 * changes, and text that would run a command is refused (DebugVariables.valueOf).
	 *
	 * @throws IllegalArgumentException with why there's no value
	 */
	public synchronized Variable evaluate(String text) {
		String t = text == null ? "" : text.trim();
		if( Watchpoint.isValidName(t) && !t.contains("[") ) {
			String name = Watchpoint.normalize(t);
			Map<String, Object> all = ctx.getVariables();
			if( !all.containsKey(name) ) {
				throw new IllegalArgumentException(name+" isn't set");
			}
			return variable(new Container(Container.SCRIPT, null, List.of()), name, all.get(name));
		}
		String value = DebugVariables.valueOf(ctx, t);
		Variable ret = new Variable();
		ret.setValue(value);
		ret.setType("string");
		return ret;
	}

	/**
	 * What text is worth in a frame: in the top frame as evaluate(text) says; in a caller's frame
	 * only a variable's name, looked up as fsh does (the frame's own locals, then those of the calls
	 * that made it, then the variables outside the functions).
	 *
	 * @throws IllegalArgumentException with why there's no value, or if there is no such frame
	 */
	public synchronized Variable evaluate(long frameId, String text) {
		int idx = (int) (frameId-TOP_FRAME);
		if( idx < 0 || idx >= frameCount() ) {
			throw new IllegalArgumentException("There is no frame "+frameId+".");
		}
		if( idx == 0 ) {
			return evaluate(text);
		}
		String t = text == null ? "" : text.trim();
		if( !Watchpoint.isValidName(t) || t.contains("[") ) {
			throw new IllegalArgumentException("In a caller's frame only a variable's name can be evaluated.");
		}
		String name = Watchpoint.normalize(t);
		int count = ctx.callFrames.size();
		for(int frame=idx; frame < count; frame++) {
			ShellContext.FrameVariables fv = frameVariables(frame);
			if( fv.function && fv.locals.containsKey(name) ) {
				return variable(new Container(Container.LOCALS, null, List.of(), frame), name, fv.locals.get(name));
			}
		}
		Map<String, Object> globals = ctx.getGlobalVariables();
		if( !globals.containsKey(name) ) {
			throw new IllegalArgumentException(name+" isn't set");
		}
		return variable(new Container(Container.SCRIPT, null, List.of(), Container.GLOBAL), name, globals.get(name));
	}

	// One pair of quotes around the text is taken off a single value ("a b" sets a b), so a client
	// can send text with spaces, or an empty one, as it is; an array or an associative array is
	// edited as lines, and its text is left alone. (To set a value that has quotes around it,
	// quote it again.)
	private static String unquoted(Object old, String text) {
		if( old instanceof List<?> || old instanceof Map<?, ?> || text.length() < 2 ) {
			return text;
		}
		char first = text.charAt(0);
		if( (first == '"' || first == '\'') && text.charAt(text.length()-1) == first ) {
			return text.substring(1, text.length()-1);
		}
		return text;
	}

	/**
	 * Sets a variable, or an element of an array or an associative array, to the value the text
	 * says, of the type it has now (a number stays a number; an array's text is an element to a line).
	 * One pair of quotes around a single value's text is taken off.
	 *
	 * @return the variable as it is now, or null if the reference is not one of this stop's
	 * @throws IllegalArgumentException with why it can't be set
	 */
	public synchronized Variable setVariable(long reference, String name, String text) {
		Container container = references.get(reference);
		if( container == null ) {
			return null;
		}
		if( container.frame != Container.FLAT ) {
			throw new IllegalArgumentException("Only the variables of the top frame can be changed.");
		}
		Entries entries = entries(container);
		int idx = entries.names.indexOf(name);
		if( idx < 0 ) {
			throw new IllegalArgumentException("There is no variable "+name+" there.");
		}
		Object old = entries.values.get(idx);
		String problem = DebugVariables.editProblem(old);
		if( problem != null ) {
			throw new IllegalArgumentException(name+" can't be changed as text: "+problem+".");
		}
		Object value = DebugVariables.parseValue(old, unquoted(old, text == null ? "" : text));
		try {
			if( container.kind != Container.ELEMENTS ) {
				DebugVariables.set(ctx, name, value);
			} else {
				setElement(container, name, value);
			}
		} catch (IllegalArgumentException e) {
			throw e;
		} catch (RuntimeException e) {
			throw new IllegalArgumentException(name+" can't be set: "+(e.getMessage() == null ? e.toString() : e.getMessage()));
		}
		Entries now = entries(container);
		int at = now.names.indexOf(name);
		return variable(container, name, at < 0 ? value : now.values.get(at));
	}

	/**
	 * Sets what an expression names: a variable (made if it isn't set yet), or an element of an
	 * array or an associative array as name[key]. The value's text is read as setVariable reads it.
	 *
	 * @return the expression as it is now
	 * @throws IllegalArgumentException with why it can't be set
	 */
	public synchronized Variable setExpression(long frameId, String expression, String text) {
		int idx = (int) (frameId-TOP_FRAME);
		if( idx < 0 || idx >= frameCount() ) {
			throw new IllegalArgumentException("There is no frame "+frameId+".");
		}
		if( idx != 0 ) {
			throw new IllegalArgumentException("Only the variables of the top frame can be changed.");
		}
		String t = expression == null ? "" : expression.trim();
		String key = null;
		int open = t.indexOf('[');
		if( open > 0 ) {
			if( !t.endsWith("]") ) {
				throw new IllegalArgumentException("'"+t+"' is not a variable or an element of one.");
			}
			key = t.substring(open+1, t.length()-1).trim();
			if( key.length() >= 2 && (key.charAt(0) == '"' || key.charAt(0) == '\'') && key.charAt(key.length()-1) == key.charAt(0) ) {
				key = key.substring(1, key.length()-1);
			}
			t = t.substring(0, open);
		}
		if( !Watchpoint.isValidName(t) ) {
			throw new IllegalArgumentException("'"+expression+"' is not a variable or an element of one.");
		}
		String name = Watchpoint.normalize(t);
		Container script = new Container(Container.SCRIPT, null, List.of());
		if( key != null ) {
			Object root = ctx.getVariables().get(name);
			if( !(root instanceof List<?>) && !(root instanceof Map<?, ?>) ) {
				throw new IllegalArgumentException(name+" is not an array.");
			}
			return setVariable(reference(new Container(Container.ELEMENTS, name, List.of())), key, text);
		}
		if( !ctx.getVariables().containsKey(name) ) {
			String value = unquoted(null, text == null ? "" : text);
			try {
				DebugVariables.set(ctx, name, value);
			} catch (IllegalArgumentException e) {
				throw e;
			} catch (RuntimeException e) {
				throw new IllegalArgumentException(name+" can't be set: "+(e.getMessage() == null ? e.toString() : e.getMessage()));
			}
			return variable(script, name, ctx.getVariables().get(name));
		}
		// (one of fsh's own, the environment's or the shell's, is in the Shell scope)
		if( !entries(script).names.contains(name) && entries(new Container(Container.SHELL, null, List.of())).names.contains(name) ) {
			return setVariable(reference(new Container(Container.SHELL, null, List.of())), name, text);
		}
		return setVariable(reference(script), name, text);
	}

	/**
	 * The names of the variables a frame can see that start the way the word at the cursor starts
	 * (after a $ or ${ too), as completion items that replace that word.
	 *
	 * @param column where the cursor is, counted as the client counts columns
	 * @throws IllegalArgumentException if there is no such frame
	 */
	public synchronized List<CompletionItem> completions(Long frameId, String text, long column) {
		int idx = frameId == null ? 0 : (int) (frameId-TOP_FRAME);
		if( idx < 0 || idx >= frameCount() ) {
			throw new IllegalArgumentException("There is no frame "+frameId+".");
		}
		String line = text == null ? "" : text;
		int cursor = (int) Math.max(0, Math.min(line.length(), column-(columnsStartAt1 ? 1 : 0)));
		int start = cursor;
		while( start > 0 && (Character.isLetterOrDigit(line.charAt(start-1)) || line.charAt(start-1) == '_') ) {
			start--;
		}
		String prefix = line.substring(start, cursor);
		java.util.TreeSet<String> names = new java.util.TreeSet<>(variablesOf(idx == 0 ? Container.FLAT : idx).keySet());
		if( idx != 0 ) {
			names.addAll(ctx.getGlobalVariables().keySet());
		}
		List<CompletionItem> ret = new ArrayList<>();
		for(String name : names) {
			if( name.startsWith(prefix) ) {
				CompletionItem item = new CompletionItem();
				item.setLabel(name);
				item.setType(CompletionItemType.VARIABLE.getValue());
				item.setStart((long) (start+(columnsStartAt1 ? 1 : 0)));
				item.setLength((long) prefix.length());
				ret.add(item);
			}
		}
		return ret;
	}

	// the root variable is changed in a copy and put back, as a script's own assignment would
	@SuppressWarnings("unchecked")
	private void setElement(Container container, String key, Object value) {
		Object root = ShellContext.copyValue(ctx.getVariables().get(container.root));
		Object target = root;
		for(String step : container.path) {
			target = element(target, step);
		}
		if( target instanceof List<?> ) {
			((List<Object>) target).set(Integer.parseInt(key), value);
		} else if( target instanceof Map<?, ?> ) {
			((Map<Object, Object>) target).put(key, value);
		} else {
			throw new IllegalArgumentException(container.root+" is not an array any more.");
		}
		DebugVariables.set(ctx, container.root, root);
	}

	/** The text a client shows for a value: an array and an associative array only say how many they hold. */
	static String display(Object value) {
		if( value == null ) {
			return "";
		}
		if( value instanceof List<?> ) {
			return "array["+((List<?>) value).size()+"]";
		}
		if( value instanceof Map<?, ?> ) {
			return "associative array["+((Map<?, ?>) value).size()+"]";
		}
		return String.valueOf(value);
	}

	static String typeOf(Object value) {
		if( value == null ) {
			return "unset";
		}
		if( value instanceof List<?> ) {
			return "array";
		}
		if( value instanceof Map<?, ?> ) {
			return "associative array";
		}
		if( value instanceof Boolean ) {
			return "boolean";
		}
		if( value instanceof Number ) {
			return "number";
		}
		return "string";
	}
}
