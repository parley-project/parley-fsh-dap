package us.bringardner.fsh.dap.server;

import java.io.IOException;

import us.bringardner.fsh.dap.base.BaseMessage;

/**
 * The debugger a {@link Debuggee} talks to: where its events go and how the debugger counts lines
 * and columns. The session of a connection ({@link DapProcessor}) is one.
 */
public interface DebuggeePeer {

	/** Sends an event (or a response) to the debugger. */
	void send(BaseMessage message) throws IOException;

	/** True if the debugger counts lines from 1, as DAP says unless it asks for 0. */
	boolean linesStartAt1();

	/** True if the debugger counts columns from 1, as DAP says unless it asks for 0. */
	boolean columnsStartAt1();
}
