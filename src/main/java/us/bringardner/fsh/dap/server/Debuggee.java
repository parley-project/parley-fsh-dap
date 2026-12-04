package us.bringardner.fsh.dap.server;

import java.io.ByteArrayInputStream;
import java.io.IOException;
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
import us.bringardner.fsh.dap.request.Initialize;
import us.bringardner.fsh.dap.event.StoppedEvent;
import us.bringardner.fsh.dap.event.TerminatedEvent;
import us.bringardner.fsh.dap.type.Source;
import us.bringardner.fsh.dap.type.SourceBreakpoint;
import us.bringardner.fsh.debug.Breakpoint;
import us.bringardner.fsh.debug.DebugSession;
import us.bringardner.fsh.debug.ScriptRun;

/**
 * The script a client launched, run by parley-fsh-debug's ScriptRun (and a DebugSession unless
 * the launch was `noDebug`). It is made by `launch`, started by `configurationDone` (so the
 * breakpoints the client sets in between are in place before the first line runs) and ended by
 * the script, `terminate` or `disconnect`.
 * <p>
 * The script's console is its own: its stdout and stderr become `output` events and its stdin is
 * empty. When it ends, what is left of its output goes out, then `exited` with its exit code, then
 * `terminated`. After {@link #close()} (the client is going) no more events are sent.
 */
public class Debuggee implements ScriptRun.Listener, DebugSession.Listener {

	/** The script is run on one thread; this is the id the events give it. */
	public static final long THREAD_ID = 1;

	/** The `sourceReference` that asks for the script's text. */
	public static final long PROGRAM_REFERENCE = 1;

	private static final System.Logger LOG = System.getLogger(Debuggee.class.getName());

	private final DapProcessor dap;
	private final LaunchSettings settings;
	private final DapOutputStream out;
	private final DapOutputStream err;
	private final ScriptRun run;
	private final DebugSession debug;
	// the line (0-based) the script stops at before it runs, with stopOnEntry; -1 for none
	private final int entryLine;

	// the breakpoints the client set, by line (0-based); read on the script's thread
	private final Map<Integer, Breakpoint> breakpoints = new ConcurrentHashMap<>();
	// the script's lines, to say which ones a breakpoint can be on
	private final String[] lines;
	// why the next stop happens, when a request caused it ("step" or "pause"); null for a breakpoint
	private volatile String nextStopReason;
	// the first stop of a stopOnEntry launch is the entry's
	private volatile boolean entryStopped;
	// what the client can look at while the script is stopped; null while it runs
	private volatile StopState stop;

	private boolean started;
	private volatile boolean closing;

	public Debuggee(DapProcessor dap, LaunchSettings settings) {
		this.dap = dap;
		this.settings = settings;
		lines = settings.getScript().split("\n", -1);
		out = new DapOutputStream(DapOutputStream.STDOUT, this::sendEvent);
		err = new DapOutputStream(DapOutputStream.STDERR, this::sendEvent);

		if( settings.isNoDebug() ) {
			debug = null;
			entryLine = -1;
		} else {
			entryLine = settings.isStopOnEntry() ? firstStatementLine(settings.getScript()) : -1;
			Breakpoint entry = null;
			if( entryLine >= 0 ) {
				entry = new Breakpoint();
				entry.setLine(entryLine);
			}
			Breakpoint entryBreakpoint = entry;
			debug = new DebugSession(line -> {
				Breakpoint set = breakpoints.get(line);
				// (the entry's stop is once: a loop or a function that comes back to the line is not another entry)
				return set != null ? set : line == entryLine && !entryStopped ? entryBreakpoint : null;
			}, this);
			// the script runs as it is, so its lines are the editor's
			debug.setFirstLine(0);
			debug.setActive(true);
		}

		run = new ScriptRun(settings.getScript(), this)
				.scriptName(settings.getProgram())
				.arguments(settings.getArguments())
				.workingDirectory(settings.getWorkingDirectory())
				.environment(settings.getEnvironment())
				.console(new ByteArrayInputStream(new byte[0]),
						new PrintStream(out, true, StandardCharsets.UTF_8),
						new PrintStream(err, true, StandardCharsets.UTF_8))
				.debug(debug);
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
			} else if( sb.getLogMessage() != null && !sb.getLogMessage().isBlank() ) {
				why = "Log points are not supported.";
			} else {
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
		if( closing ) {
			return;
		}
		try {
			dap.send(event);
		} catch (IOException e) {
			// the client has gone: the script ends by itself or when the session does
			LOG.log(System.Logger.Level.DEBUG, "An event was not sent: "+e);
		}
	}

	// ---- ScriptRun.Listener: the script ended

	@Override
	public void finished(ScriptRun run, int exitCode, ShellContext ctx, Exception error) {
		stop = null;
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
	}

	// ---- DebugSession.Listener

	@Override
	public void paused(int line, ShellContext ctx, Map<String, Object> variables) {
		Initialize init = dap.getInitialize();
		boolean linesStartAt1 = init == null || init.getLinesStartAt1() == null || init.getLinesStartAt1();
		boolean columnsStartAt1 = init == null || init.getColumnsStartAt1() == null || init.getColumnsStartAt1();
		stop = new StopState(line, ctx, programPath(), linesStartAt1, columnsStartAt1);

		StoppedEvent event = new StoppedEvent();
		Breakpoint hit = breakpoints.get(line);
		String requested = nextStopReason;
		nextStopReason = null;
		if( entryLine >= 0 && !entryStopped && line == entryLine ) {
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
	public void statement(int line, String text) {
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
