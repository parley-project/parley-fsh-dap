package us.bringardner.fsh.dap.server;

import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

import us.bringardner.parley.dap.DapFraming;
import us.bringardner.parley.io.ILineReader;

/**
 * DAP's base protocol, for the two connection classes ({@link DapConnection2} on the adapter side,
 * the client's {@code DapClient}): each message is a header part (lines of "Name: value", of which
 * Content-Length is required), a blank line, and Content-Length bytes of UTF-8 JSON.
 * <p>
 * Reading keeps what it has read so far. A read time-out can come at any point of a message (the
 * adapter's processor sets a short one to look for a stopping server, a client waits a limited
 * time), and the next {@link #read} carries on with the same message instead of starting in the
 * middle of it. One codec for each connection, used by one thread at a time.
 * <p>
 * The header handling mirrors {@link DapFraming}, which reads plain streams and can't carry on
 * after a time-out.
 */
public class DapFrameCodec {

	private static final String CONTENT_LENGTH = "content-length";

	private int length = -1;
	private byte [] body;
	private int bodyRead;
	private boolean inHeader;

	/**
	 * Reads the next message.
	 * @param reader the connection's reader; the standard line readers are input streams too, so the body is read as bytes
	 * @return the JSON of the message, or null if the stream ended between messages
	 * @throws java.net.SocketTimeoutException if no complete message arrived in time (the part read is kept)
	 * @throws IOException if the stream ends inside a message or the header is bad
	 */
	public String read(ILineReader reader) throws IOException {
		if( !(reader instanceof InputStream) ) {
			throw new IOException("The connection's reader can't read bytes: "+reader.getClass().getName());
		}
		InputStream in = (InputStream) reader;

		if( body == null ) {
			if( !readHeader(reader) ) {
				return null;
			}
		}
		while( bodyRead < length ) {
			int n = in.read(body, bodyRead, length-bodyRead);
			if( n < 0 ) {
				reset();
				throw new EOFException("The stream ended inside a DAP message");
			}
			bodyRead += n;
		}
		String ret = new String(body, 0, length, StandardCharsets.UTF_8);
		reset();
		return ret;
	}

	/** Reads header lines up to the blank line. False if the stream ended before a message started. */
	private boolean readHeader(ILineReader reader) throws IOException {
		while( true ) {
			String line = reader.readLine();
			if( line == null ) {
				if( !inHeader ) {
					return false;
				}
				reset();
				throw new EOFException("The stream ended inside a DAP header");
			}
			inHeader = true;
			if( line.isEmpty() ) {
				break;
			}
			int colon = line.indexOf(':');
			if( colon < 0 ) {
				reset();
				throw new IOException("Bad DAP header line: "+line);
			}
			String name = line.substring(0, colon).trim().toLowerCase(Locale.ROOT);
			if( name.equals(CONTENT_LENGTH) ) {
				try {
					length = Integer.parseInt(line.substring(colon+1).trim());
				} catch (NumberFormatException e) {
					reset();
					throw new IOException("Bad Content-Length: "+line);
				}
			}
			// other headers (Content-Type) are allowed and ignored
		}
		if( length < 0 ) {
			reset();
			throw new IOException("DAP message without Content-Length");
		}
		if( length > DapFraming.DEFAULT_MAX_MESSAGE ) {
			int l = length;
			reset();
			throw new IOException("DAP message of "+l+" bytes is larger than "+DapFraming.DEFAULT_MAX_MESSAGE);
		}
		body = new byte[length];
		bodyRead = 0;
		return true;
	}

	private void reset() {
		length = -1;
		body = null;
		bodyRead = 0;
		inHeader = false;
	}

	/**
	 * The text to send for a message: its Content-Length header, the blank line and the JSON. The
	 * length is the number of UTF-8 bytes. Sent in one write, so messages can't mix.
	 */
	public static String frame(String json) {
		int bytes = json.getBytes(StandardCharsets.UTF_8).length;
		return "Content-Length: "+bytes+"\r\n\r\n"+json;
	}

}
