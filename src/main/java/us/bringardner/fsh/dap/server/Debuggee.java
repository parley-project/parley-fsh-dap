package us.bringardner.fsh.dap.server;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import us.bringardner.fsh.ShellContext;
import us.bringardner.fsh.dap.base.BaseMessage;
import us.bringardner.fsh.dap.event.ExitedEvent;
import us.bringardner.fsh.dap.event.OutputEvent;
import us.bringardner.fsh.dap.event.StoppedEvent;
import us.bringardner.fsh.dap.event.TerminatedEvent;
import us.bringardner.fsh.dap.type.DataBreakpoint;
import us.bringardner.fsh.dap.type.Source;
import us.bringardner.fsh.dap.type.SourceBreakpoint;
import us.bringardner.fsh.debug.Breakpoint;
import us.bringardner.fsh.debug.DebugSession;
import us.bringardner.fsh.debug.ScriptRun;
import us.bringardner.fsh.debug.Watchpoint;

/**
 * The script a client launched, run by parley-fsh-debug's ScriptRun (and a DebugSession unless
 * the launch was `noDebug`). It is made by `launch`, started by `configurationDone` (so the
 * breakpoints the client sets in between are in place before the first line runs) and ended by
 * the script, `terminate` or `disconnect`.
 * <p>
 * By default the script's console is its own: its stdout and stderr become `output` events and
 * its stdin is empty. A host (fshdb) can give it the process's own console instead (see
 * {@link #Debuggee(LaunchSettings, InputStream, PrintStream, PrintStream)}): the script reads and
 * writes there, and what it writes is also copied to the debugger as `output` events. When it
 * ends, what is left of its output goes out, then `exited` with its exit code, then `terminated`.
 * After {@link #close()} (the client is going) no more events are sent.
 * <p>
 * A script a client launched belongs to its session and ends with it. A script a host made
 * ({@link #isHosted()}) is run by the host, and a debugger can {@link #attach(DebuggeePeer)} to
 * it and {@link #detach()} from it, one at a time; the script goes on when the debugger goes.
 */
public class Debuggee implements ScriptRun.Listener, DebugSession.Listener {

	/** The script is run on one thread; this is the id the events give it. */
	public static final long THREAD_ID = 1;

	/** The `sourceReference` that asks for the script's text. */
	public static final long PROGRAM_REFERENCE = 1;

	private static final System.Logger LOG = System.getLogger(Debuggee.class.getName());

	// the debugger the events go to; null while none is attached
	private volatile DebuggeePeer peer;
	// made by a host and not by a launch: it outlives the debugger that attached to it
	private final boolean hosted;
	// the host's console (null: none), kept so the script can be made again on it
	private final InputStream hostIn;
	private final PrintStream hostStdout;
	private final PrintStream hostStderr;
	private final LaunchSettings settings;
	private final DapOutputStream out;
	private final DapOutputStream err;
	private final ScriptRun run;
	private final DebugSession debug;
	// the line (0-based) the script stops at before it runs, with stopOnEntry; -1 for none
	private volatile int entryLine;
	private volatile Breakpoint entryBreakpoint;

	// the breakpoints the client set, by line (0-based); read on the script's thread
	private final Map<Integer, Breakpoint> breakpoints = new ConcurrentHashMap<>();
	// the script's lines, to say which ones a breakpoint can be on
	private final String[] lines;
	// why the next stop happens, when a request caused it ("step" or "pause"); null for a breakpoint
	private volatile String nextStopReason;
	// the first stop of a stopOnEntry launch is the entry's
	private volatile boolean entryStopped;
	// the data breakpoints the client set (the engine's watchpoints), with the id each was answered with
	private final Map<Watchpoint, Long> watchIds = new ConcurrentHashMap<>();
	private static final java.util.concurrent.atomic.AtomicLong WATCH_ID = new java.util.concurrent.atomic.AtomicLong(1_000_000_000L);
	// the access that is stopping the script, between the engine's watchpointHit and its paused
	private volatile Watchpoint watchHit;
	private volatile String watchText;
	// what the client can look at while the script is stopped; null while it runs
	private volatile StopState stop;

	private boolean started;
	private volatile boolean closing;
	// how the script ended
	private volatile boolean ended;
	private volatile int exitCode;

	/** The script a client launched: its events go to the client's session, and it ends with it. */
	public Debuggee(DapProcessor dap, LaunchSettings settings) {
		this(settings, false, null, null, null);
		this.peer = dap;
	}

	/**
	 * A script made by a host, with a console of its own (nothing is read from it, and what the
	 * script writes goes only to the debugger).
	 */
	public Debuggee(LaunchSettings settings) {
		this(settings, true, null, null, null);
	}

	/**
	 * A script made by a host, which gives it the host's console: it reads `in`, and what it
	 * writes goes to `stdout` and `stderr` and, while a debugger is attached, is copied to it as
	 * `output` events.
	 * @param in what the script reads (null for nothing)
	 * @param stdout where the script's stdout goes (null for the debugger only)
	 * @param stderr where the script's stderr goes (null for the debugger only)
	 */
	public Debuggee(LaunchSettings settings, InputStream in, PrintStream stdout, PrintStream stderr) {
		this(settings, true, in, stdout, stderr);
	}

	private Debuggee(LaunchSettings settings, boolean hosted, InputStream in, PrintStream stdout, PrintStream stderr) {
		this.hosted = hosted;
		this.settings = settings;
		this.hostIn = in;
		this.hostStdout = stdout;
		this.hostStderr = stderr;
		lines = settings.getScript().split("\n", -1);
		out = new DapOutputStream(DapOutputStream.STDOUT, this::sendEvent);
		err = new DapOutputStream(DapOutputStream.STDERR, this::sendEvent);

		if( settings.isNoDebug() ) {
			debug = null;
		} else {
			debug = new DebugSession(line -> {
				Breakpoint set = breakpoints.get(line);
				// (the entry's stop is once: a loop or a function that comes back to the line is not another entry)
				return set != null ? set : line == entryLine && !entryStopped ? entryBreakpoint : null;
			}, this);
			// the script runs as it is, so its lines are the editor's
			debug.setFirstLine(0);
			debug.setActive(true);
		}
		stopOnEntry(settings.isStopOnEntry());

		run = new ScriptRun(settings.getScript(), this)
				.scriptName(settings.getProgram())
				.arguments(settings.getArguments())
				.workingDirectory(settings.getWorkingDirectory())
				.environment(settings.getEnvironment())
				.console(in != null ? in : new ByteArrayInputStream(new byte[0]),
						new PrintStream(stdout == null ? out : new Tee(stdout, out), true, StandardCharsets.UTF_8),
						new PrintStream(stderr == null ? err : new Tee(stderr, err), true, StandardCharsets.UTF_8))
				.debug(debug);
	}

	/** A stream that writes to the host's console and to the stream that copies it to the debugger. */
	private static final class Tee extends OutputStream {
		private final OutputStream console;
		private final OutputStream copy;

		Tee(OutputStream console, OutputStream copy) {
			this.console = console;
			this.copy = copy;
		}

		@Override
		public void write(int b) throws IOException {
			console.write(b);
			copy.write(b);
		}

		@Override
		public void write(byte[] b, int off, int len) throws IOException {
			console.write(b, off, len);
			copy.write(b, off, len);
		}

		@Override
		public void flush() throws IOException {
			console.flush();
			copy.flush();
		}
	}

	/**
	 * Whether the script stops before its first statement. Only before it has started: a script
	 * that is running can't be stopped at its entry.
	 * @throws IllegalStateException if the script was already started
	 */
	public synchronized void stopOnEntry(boolean stop) {
		if( started ) {
			throw new IllegalStateException("The script was already started");
		}
		int line = stop && debug != null ? firstStatementLine(settings.getScript()) : -1;
		Breakpoint entry = null;
		if( line >= 0 ) {
			entry = new Breakpoint();
			entry.setLine(line);
		}
		entryBreakpoint = entry;
		entryLine = line;
	}

	/**
	 * The script made again, for a restart: a hosted script on the same console, the script read
	 * again, stopped before its first statement, with this one's breakpoints and data breakpoints
	 * (see {@link #inherit(Debuggee)}). It is not started and no debugger is attached to it.
	 * @throws LaunchSettings.Invalid if the script can't be read again
	 * @throws IllegalStateException if the script was not made by a host
	 */
	public Debuggee forRestart() throws LaunchSettings.Invalid {
		if( !hosted ) {
			throw new IllegalStateException("The script was launched by a client");
		}
		Debuggee next = new Debuggee(settings.fresh(), true, hostIn, hostStdout, hostStderr);
		next.stopOnEntry(true);
		next.inherit(this);
		return next;
	}

	/** True if a host made the script: it goes on when the debugger that attached to it goes. */
	public boolean isHosted() {
		return hosted;
	}

	// ---- the debugger

	/**
	 * A debugger takes over the script's events and breakpoints.
	 * @throws IllegalStateException if one is attached
	 */
	public synchronized void attach(DebuggeePeer debugger) {
		if( peer != null ) {
			throw new IllegalStateException("A debugger is attached");
		}
		if( debug != null ) {
			debug.setActive(true);
		}
		peer = debugger;
	}

	/** True while a debugger is attached to a hosted script. */
	public boolean isAttached() {
		return peer != null;
	}

	/**
	 * The debugger goes and the script goes on: its breakpoints are gone, a stop it was at ends
	 * and no more events are sent. A script that has not started is left as it is for the next
	 * debugger.
	 */
	public synchronized void detach() {
		peer = null;
		breakpoints.clear();
		watchIds.clear();
		watchHit = null;
		nextStopReason = null;
		if( debug != null ) {
			debug.getWatchpoints().clear();
			// (not active: no breakpoint, step or pause stops it; and a stop it is at ends)
			debug.setActive(false);
			debug.resume();
		}
	}

	/** The first line (0-based) that is not empty and not a comment, or -1. */
	private static int firstStatementLine(String script) {
		String[] lines = script.split("\n", -1);
		for(int idx=0; idx < lines.length; idx++) {
			String text = lines[idx].trim();
			if( !text.isEmpty() && !text.startsWith("#") ) {
				return idx;
			}
		}
		return -1;
	}

	public LaunchSettings getSettings() {
		return settings;
	}

	/** Runs the script, on its own thread. */
	public synchronized void start() {
		if( started ) {
			throw new IllegalStateException("The script was already started");
		}
		started = true;
		run.start();
	}

	/** True once {@link #start()} was called. */
	public synchronized boolean isStarted() {
		return started;
	}

	/** True from {@link #start()} until the script has ended. */
	public synchronized boolean isRunning() {
		return started && run.isRunning();
	}

	/**
	 * Stops the script, if it is running. It ends as a stopped script does: the end is told with
	 * `exited` and `terminated`.
	 * @return false if the script wasn't running
	 */
	public synchronized boolean terminate() {
		if( !isRunning() ) {
			return false;
		}
		run.cancel();
		return true;
	}

	/**
	 * The client is going: stops the script and waits for it to end. No event is sent from now on.
	 */
	public void close() {
		closing = true;
		boolean wasStarted;
		synchronized (this) {
			wasStarted = started;
			if( wasStarted ) {
				run.cancel();
			}
		}
		if( wasStarted ) {
			try {
				if( !run.join(10000) ) {
					LOG.log(System.Logger.Level.WARNING, "The script did not end after it was cancelled");
				}
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
			}
		}
	}

	// ---- breakpoints

	/** The script's file, as an absolute path. */
	public Path programPath() {
		return Path.of(settings.getProgram()).toAbsolutePath().normalize();
	}

	/** The script as a DAP source: its path and name, and the reference that asks for its text. */
	public Source getSource() {
		Source ret = new Source();
		Path path = programPath();
		ret.setPath(path.toString());
		ret.setName(path.getFileName() == null ? path.toString() : path.getFileName().toString());
		ret.setSourceReference(PROGRAM_REFERENCE);
		return ret;
	}

	/** True if the source is the script that was launched. */
	public boolean isProgram(Source source) {
		if( source == null || source.getPath() == null ) {
			return false;
		}
		try {
			Path given = Path.of(source.getPath()).toAbsolutePath().normalize();
			Path mine = programPath();
			if( given.equals(mine) ) {
				return true;
			}
			return java.nio.file.Files.exists(given) && java.nio.file.Files.isSameFile(given, mine);
		} catch (IOException | RuntimeException e) {
			return false;
		}
	}

	/** True if the script is run by a debug session: false for a launch with `noDebug`. */
	public boolean isDebugging() {
		return debug != null;
	}

	/**
	 * Replaces the breakpoints the client set in the script with these (as `setBreakpoints` says).
	 * A line with a condition stops where it is true; a hit condition is a whole number N (or
	 * `>= N`) and stops at hit N and every one after it, as the engine does. A breakpoint that
	 * can't stop the script (no statement on its line, a log message, a hit condition of another
	 * kind, or `noDebug`) is answered as not verified, with why.
	 *
	 * @param linesStartAt1 how the client counts lines
	 * @return one answer for each breakpoint, in the same order
	 */
	public List<us.bringardner.fsh.dap.type.Breakpoint> setBreakpoints(Source source, List<SourceBreakpoint> asked, boolean linesStartAt1) {
		breakpoints.clear();
		List<us.bringardner.fsh.dap.type.Breakpoint> ret = new ArrayList<>();
		if( asked == null ) {
			return ret;
		}
		for(SourceBreakpoint sb : asked) {
			us.bringardner.fsh.dap.type.Breakpoint answer = new us.bringardner.fsh.dap.type.Breakpoint();
			answer.setSource(source);
			answer.setLine(sb.getLine());
			ret.add(answer);
			String why = null;
			int line = StopState.engineLine(sb.getLine(), linesStartAt1);
			Breakpoint bp = new Breakpoint();
			bp.setLine(line);
			if( debug == null ) {
				why = "The script runs with noDebug.";
			} else if( line < 0 || line >= lines.length || !isStatementLine(lines[line]) ) {
				why = "There is no statement on line "+sb.getLine()+".";
			} else {
				if( sb.getLogMessage() != null && !sb.getLogMessage().isBlank() ) {
					bp.setLogMessage(logMessage(sb.getLogMessage()));
				}
				if( sb.getCondition() != null && !sb.getCondition().isBlank() ) {
					bp.setConditional(true);
					bp.setCondition(sb.getCondition().trim());
				}
				if( sb.getHitCondition() != null && !sb.getHitCondition().isBlank() ) {
					int count = hitCount(sb.getHitCondition());
					if( count < 1 ) {
						why = "The hit condition must be a whole number, or >= and a whole number: "+sb.getHitCondition();
					} else {
						bp.setHitCount(true);
						bp.setHitCount(count);
					}
				}
			}
			answer.setId((long) bp.getId());
			if( why != null ) {
				answer.setVerified(false);
				answer.setMessage(why);
			} else {
				// (the first hit is number 1)
				bp.reset();
				breakpoints.put(line, bp);
				answer.setVerified(true);
			}
		}
		return ret;
	}

	/**
	 * Takes the breakpoints and data breakpoints of the script this one replaces (a restart), so
	 * the client does not have to set them again. Hit counts start again.
	 */
	public void inherit(Debuggee old) {
		for(Map.Entry<Integer, Breakpoint> e : old.breakpoints.entrySet()) {
			Breakpoint bp = e.getValue();
			bp.reset();
			breakpoints.put(e.getKey(), bp);
		}
		if( debug == null ) {
			return;
		}
		for(Map.Entry<Watchpoint, Long> e : old.watchIds.entrySet()) {
			Watchpoint was = e.getKey();
			Watchpoint wp = new Watchpoint(was.getVariable(), was.isRead(), was.isWrite());
			wp.setEnabled(was.isEnabled());
			watchIds.put(wp, e.getValue());
			debug.getWatchpoints().add(wp);
		}
	}

	/**
	 * Replaces the data breakpoints the client set with these (as `setDataBreakpoints` says): a
	 * variable the script stops at when it reads it, writes it (sets or unsets it) or either. A
	 * `dataId` is a variable's name, as `dataBreakpointInfo` gives it. A breakpoint that can't stop
	 * the script (not a variable, a condition or hit condition, an access of another kind, or
	 * `noDebug`) is answered as not verified, with why.
	 *
	 * @return one answer for each breakpoint, in the same order
	 */
	public List<us.bringardner.fsh.dap.type.Breakpoint> setDataBreakpoints(List<DataBreakpoint> asked) {
		List<us.bringardner.fsh.dap.type.Breakpoint> ret = new ArrayList<>();
		if( debug != null ) {
			debug.getWatchpoints().clear();
		}
		watchIds.clear();
		if( asked == null ) {
			return ret;
		}
		for(DataBreakpoint db : asked) {
			us.bringardner.fsh.dap.type.Breakpoint answer = new us.bringardner.fsh.dap.type.Breakpoint();
			ret.add(answer);
			String access = db.getAccessType() == null ? "write" : db.getAccessType();
			String why = null;
			if( debug == null ) {
				why = "The script runs with noDebug.";
			} else if( db.getDataId() == null || !Watchpoint.isValidName(db.getDataId()) ) {
				why = "'"+db.getDataId()+"' is not a variable.";
			} else if( !access.equals("read") && !access.equals("write") && !access.equals("readWrite") ) {
				why = "The access type must be read, write or readWrite: "+access;
			} else if( (db.getCondition() != null && !db.getCondition().isBlank())
					|| (db.getHitCondition() != null && !db.getHitCondition().isBlank()) ) {
				why = "A data breakpoint has no condition or hit condition.";
			}
			if( why != null ) {
				answer.setVerified(false);
				answer.setMessage(why);
				continue;
			}
			Watchpoint wp = new Watchpoint(db.getDataId(), !access.equals("write"), !access.equals("read"));
			long id = WATCH_ID.incrementAndGet();
			watchIds.put(wp, id);
			debug.getWatchpoints().add(wp);
			answer.setId(id);
			answer.setVerified(true);
		}
		return ret;
	}

	// the engine says $name and ${name}; a client writes {name} (or {name[1]}): both are variables
	private static String logMessage(String text) {
		return text.replaceAll("(?<!\\$)\\{([A-Za-z_][A-Za-z0-9_]*(?:\\[[^\\]]*\\])?)\\}", "\\${$1}");
	}

	// a line a statement can start on: not empty and not a comment
	private static boolean isStatementLine(String text) {
		String t = text.trim();
		return !t.isEmpty() && !t.startsWith("#");
	}

	// N or >= N (the engine stops at hit N and every one after it); -1 for anything else
	private static int hitCount(String text) {
		String t = text.trim();
		if( t.startsWith(">=") ) {
			t = t.substring(2).trim();
		}
		try {
			return t.matches("[0-9]{1,9}") ? Integer.parseInt(t) : -1;
		} catch (NumberFormatException e) {
			return -1;
		}
	}

	// ---- the script stopped: look at it, and let it run again

	/** True if the script is stopped (at a breakpoint, a step, the entry or a pause). */
	public boolean isStopped() {
		return stop != null;
	}

	/** What the client can look at, or null while the script runs. */
	public StopState getStop() {
		return stop;
	}

	/** Runs on until the next breakpoint. */
	public void resume() {
		nextStopReason = null;
		debug.resume();
	}

	/** Runs the rest of the line, and stops at the next one (the functions it calls run). */
	public void stepOver() {
		nextStopReason = "step";
		debug.stepOver();
	}

	/** Stops at the next statement, in a function it calls too. */
	public void stepIn() {
		nextStopReason = "step";
		debug.stepInto();
	}

	/** Runs to the end of the function, and stops in its caller. */
	public void stepOut() {
		nextStopReason = "step";
		debug.stepToReturn();
	}

	/** Stops the running script at its next statement. */
	public void pause() {
		nextStopReason = "pause";
		debug.suspend();
	}

	private void sendEvent(BaseMessage event) {
		DebuggeePeer debugger = peer;
		if( closing || debugger == null ) {
			return;
		}
		try {
			debugger.send(event);
		} catch (IOException e) {
			// the client has gone: the script ends by itself or when the session does
			LOG.log(System.Logger.Level.DEBUG, "An event was not sent: "+e);
		}
	}

	// ---- ScriptRun.Listener: the script ended

	@Override
	public void finished(ScriptRun run, int exitCode, ShellContext ctx, Exception error) {
		stop = null;
		this.exitCode = exitCode;
		out.finish();
		err.finish();
		if( error != null ) {
			OutputEvent event = new OutputEvent();
			event.setCategory(DapOutputStream.STDERR);
			event.setOutput(error.getMessage()+"\n");
			sendEvent(event);
		}
		ExitedEvent exited = new ExitedEvent();
		exited.setExitCode(exitCode);
		sendEvent(exited);
		sendEvent(new TerminatedEvent());
		synchronized (this) {
			// (after the events: whoever waited for the end can then close the connection)
			ended = true;
			notifyAll();
		}
	}

	/** True once the script has ended (not before it started, nor while it runs). */
	public boolean isEnded() {
		return ended;
	}

	/** The script's exit code; 0 until it has ended. */
	public int getExitCode() {
		return exitCode;
	}

	/**
	 * Waits for the script to end.
	 * @param millis how long to wait at most
	 * @return true if it has ended
	 */
	public synchronized boolean waitForEnd(long millis) throws InterruptedException {
		long until = System.currentTimeMillis()+millis;
		while( !ended ) {
			long left = until-System.currentTimeMillis();
			if( left <= 0 ) {
				return false;
			}
			wait(left);
		}
		return true;
	}

	// ---- DebugSession.Listener

	@Override
	public void paused(int line, ShellContext ctx, Map<String, Object> variables) {
		DebuggeePeer debugger = peer;
		boolean linesStartAt1 = debugger == null || debugger.linesStartAt1();
		boolean columnsStartAt1 = debugger == null || debugger.columnsStartAt1();
		stop = new StopState(line, ctx, programPath(), linesStartAt1, columnsStartAt1, debug == null ? null : debug.pausedStatement());

		StoppedEvent event = new StoppedEvent();
		Breakpoint hit = breakpoints.get(line);
		String requested = nextStopReason;
		nextStopReason = null;
		Watchpoint watch = watchHit;
		watchHit = null;
		if( watch != null ) {
			event.setReason("data breakpoint");
			event.setDescription(watchText);
			Long id = watchIds.get(watch);
			if( id != null ) {
				event.setHitBreakpointIds(List.of(id));
			}
		} else if( entryLine >= 0 && !entryStopped && line == entryLine ) {
			entryStopped = true;
			event.setReason("entry");
		} else if( requested == null || (hit != null && hit.isEnabled(false) && !requested.equals("pause")) ) {
			// a breakpoint stopped it, or the step ended on a line that has one
			event.setReason("breakpoint");
			if( hit != null ) {
				event.setHitBreakpointIds(List.of((long) hit.getId()));
			}
		} else {
			event.setReason(requested);
		}
		event.setThreadId(THREAD_ID);
		event.setAllThreadsStopped(true);
		sendEvent(event);
	}

	@Override
	public void watchpointHit(Watchpoint wp, String name, boolean write, Object value) {
		// (the engine's paused() follows, on this thread)
		watchText = DebugSession.describeHit(name, write, value);
		watchHit = wp;
	}

	@Override
	public void statement(int line, String text) {
	}

	@Override
	public void logged(Breakpoint bp, int line, String message) {
		OutputEvent event = new OutputEvent();
		event.setCategory("console");
		event.setOutput(message+"\n");
		sendEvent(event);
	}

	@Override
	public void conditionFailed(Breakpoint bp, int line, Exception error) {
	}

	@Override
	public void resuming() {
		stop = null;
	}

	@Override
	public void terminateRequested() {
		terminate();
	}
}
