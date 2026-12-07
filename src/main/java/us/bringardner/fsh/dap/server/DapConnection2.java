package us.bringardner.fsh.dap.server;

import java.io.IOException;
import java.net.Socket;

import us.bringardner.parley.net.SocketConnection;

/**
 * A {@link SocketConnection} for DAP's base protocol, on the adapter's side. To the command processor one
 * DAP message is one "line": {@link #readLine()} returns the JSON of the next message (null when
 * the client closed the connection) and {@link #writeLine(String)} sends a JSON message with its
 * header, so a command answers with <code>processor.reply(PlainJson.write(message))</code>.
 * <p>
 * The framing, including carrying on with a message after a read time-out, is in
 * {@link DapFrameCodec}.
 */
public class DapConnection2 extends SocketConnection {

	private final DapFrameCodec codec = new DapFrameCodec();

	public DapConnection2(Socket proxy) throws IOException {
		super(proxy,true);
	}

	/**
	 * @return the JSON of the next message, or null if the client closed the connection between messages
	 * @throws java.net.SocketTimeoutException if no complete message arrived in time (the part read is kept)
	 * @throws IOException if the stream ends inside a message or the header is bad
	 */
	@Override
	public String readLine() throws IOException {
		return codec.read(openReader());
	}

	/** Sends one JSON message with its Content-Length header, in one write. */
	@Override
	public void writeLine(String json) throws IOException {
		write(DapFrameCodec.frame(json));
	}

}
