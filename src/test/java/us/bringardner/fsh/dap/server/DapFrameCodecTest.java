package us.bringardner.fsh.dap.server;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.util.LinkedList;
import java.util.Deque;

import org.junit.jupiter.api.Test;

import us.bringardner.parley.io.CRLFLineReader;

/** The framing without a socket: the input is a script of pieces and read time-outs. */
class DapFrameCodecTest {

	/** An input that gives its pieces in order; TIMEOUT between pieces is a read time-out; the end is end of stream. */
	private static final class Script extends InputStream {

		static final String TIMEOUT = null;

		private final Deque<byte []> pieces = new LinkedList<>();
		private byte [] current;
		private int pos;

		Script(String ... script) {
			for (String s : script) {
				pieces.add(s == TIMEOUT ? null : s.getBytes(StandardCharsets.UTF_8));
			}
		}

		@Override
		public int read() throws IOException {
			byte [] one = new byte[1];
			int n = read(one, 0, 1);
			return n < 0 ? -1 : one[0] & 0xff;
		}

		@Override
		public int read(byte[] b, int off, int len) throws IOException {
			while( current == null || pos >= current.length ) {
				if( pieces.isEmpty() ) {
					return -1;
				}
				byte [] next = pieces.poll();
				if( next == null ) {
					throw new SocketTimeoutException("script time-out");
				}
				current = next;
				pos = 0;
			}
			int n = Math.min(len, current.length-pos);
			System.arraycopy(current, pos, b, off, n);
			pos += n;
			return n;
		}
	}

	private static CRLFLineReader reader(String ... script) {
		return new CRLFLineReader(new Script(script));
	}

	@Test
	void readsMessagesOneAfterTheOther() throws IOException {
		DapFrameCodec codec = new DapFrameCodec();
		CRLFLineReader in = reader("Content-Length: 7\r\n\r\n{\"a\":1}Content-Length: 2\r\n\r\n{}");
		assertEquals("{\"a\":1}", codec.read(in));
		assertEquals("{}", codec.read(in));
		assertNull(codec.read(in));
	}

	@Test
	void aTimeOutInTheHeaderKeepsWhatWasRead() throws IOException {
		DapFrameCodec codec = new DapFrameCodec();
		CRLFLineReader in = reader("Content-Len", Script.TIMEOUT, "gth: 2\r\n\r\n{}");
		assertThrows(SocketTimeoutException.class, () -> codec.read(in));
		assertEquals("{}", codec.read(in));
	}

	@Test
	void aTimeOutBetweenHeaderAndBodyKeepsTheHeader() throws IOException {
		DapFrameCodec codec = new DapFrameCodec();
		CRLFLineReader in = reader("Content-Length: 7\r\n\r\n", Script.TIMEOUT, "{\"a\":1}");
		assertThrows(SocketTimeoutException.class, () -> codec.read(in));
		assertEquals("{\"a\":1}", codec.read(in));
	}

	@Test
	void aTimeOutInTheBodyKeepsWhatWasRead() throws IOException {
		DapFrameCodec codec = new DapFrameCodec();
		CRLFLineReader in = reader("Content-Length: 7\r\n\r\n{\"a", Script.TIMEOUT, Script.TIMEOUT, "\":1}");
		assertThrows(SocketTimeoutException.class, () -> codec.read(in));
		assertThrows(SocketTimeoutException.class, () -> codec.read(in));
		assertEquals("{\"a\":1}", codec.read(in));
	}

	@Test
	void theStreamEndingInsideAMessageIsAnError() {
		DapFrameCodec codec = new DapFrameCodec();
		CRLFLineReader in = reader("Content-Length: 7\r\n\r\n{\"a");
		assertThrows(EOFException.class, () -> codec.read(in));
	}

	@Test
	void theStreamEndingInsideTheHeaderIsAnError() {
		DapFrameCodec codec = new DapFrameCodec();
		CRLFLineReader in = reader("Content-Length: 7");
		assertThrows(EOFException.class, () -> codec.read(in));
	}

	@Test
	void afterAnErrorTheNextMessageStartsClean() throws IOException {
		DapFrameCodec codec = new DapFrameCodec();
		CRLFLineReader in = reader("not a header\r\n", "Content-Length: 2\r\n\r\n{}");
		assertThrows(IOException.class, () -> codec.read(in));
		assertEquals("{}", codec.read(in));
	}

	@Test
	void frameCountsBytesNotCharacters() {
		assertEquals("Content-Length: 2\r\n\r\n{}", DapFrameCodec.frame("{}"));
		String json = "{\"n\":\"é\"}";
		assertEquals(json.length() + 1, json.getBytes(StandardCharsets.UTF_8).length);
		assertEquals("Content-Length: " + (json.length() + 1) + "\r\n\r\n" + json, DapFrameCodec.frame(json));
	}

	@Test
	void aFramedMessageReadsBack() throws IOException {
		String json = "{\"text\":\"café 中文\"}";
		assertEquals(json, new DapFrameCodec().read(reader(DapFrameCodec.frame(json))));
	}
}
