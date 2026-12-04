package us.bringardner.fsh.dap.server;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** DapConnection2 on a real loopback connection: the test is the DAP client. */
class DapConnection2Test {

	private ServerSocket listener;
	private Socket client;
	private DapConnection2 server;
	private OutputStream toServer;

	@BeforeEach
	void connect() throws IOException {
		listener = new ServerSocket(0, 1, InetAddress.getLoopbackAddress());
		client = new Socket(InetAddress.getLoopbackAddress(), listener.getLocalPort());
		Socket accepted = listener.accept();
		server = new DapConnection2(accepted);
		server.setTimeout(5000);
		toServer = client.getOutputStream();
	}

	@AfterEach
	void disconnect() throws IOException {
		try {
			server.close();
		} finally {
			try {
				client.close();
			} finally {
				listener.close();
			}
		}
	}

	private static byte [] bytes(String s) {
		return s.getBytes(StandardCharsets.UTF_8);
	}

	private void send(String text) throws IOException {
		toServer.write(bytes(text));
		toServer.flush();
	}

	private static String framed(String json) {
		return "Content-Length: "+bytes(json).length+"\r\n\r\n"+json;
	}

	@Test
	void readsOneMessage() throws IOException {
		String json = "{\"seq\":1,\"type\":\"request\",\"command\":\"initialize\"}";
		send(framed(json));
		assertEquals(json, server.readLine());
	}

	@Test
	void readsMessagesSentTogether() throws IOException {
		String a = "{\"seq\":1}";
		String b = "{\"seq\":2,\"type\":\"request\"}";
		send(framed(a)+framed(b));
		assertEquals(a, server.readLine());
		assertEquals(b, server.readLine());
	}

	@Test
	void otherHeadersAndAnyCaseAreAccepted() throws IOException {
		String json = "{\"seq\":3}";
		send("content-TYPE: application/json; charset=utf-8\r\nCONTENT-length:  "+bytes(json).length+" \r\n\r\n"+json);
		assertEquals(json, server.readLine());
	}

	@Test
	void lengthIsInBytesAndTextIsUtf8() throws IOException {
		String json = "{\"name\":\"café 中文\"}";
		send(framed(json));
		assertEquals(json, server.readLine());
	}

	@Test
	void aTimeOutInTheHeaderKeepsWhatWasRead() throws IOException {
		String json = "{\"seq\":4}";
		server.setTimeout(100);
		send("Content-Len");
		assertThrows(SocketTimeoutException.class, () -> server.readLine());
		send("gth: "+bytes(json).length+"\r\n\r\n"+json);
		assertEquals(json, server.readLine());
	}

	@Test
	void aTimeOutBetweenHeaderAndBodyKeepsTheHeader() throws IOException {
		String json = "{\"seq\":5,\"type\":\"request\",\"command\":\"next\"}";
		server.setTimeout(100);
		send("Content-Length: "+bytes(json).length+"\r\n\r\n");
		assertThrows(SocketTimeoutException.class, () -> server.readLine());
		send(json);
		assertEquals(json, server.readLine());
	}

	@Test
	void aTimeOutInsideTheBodyKeepsWhatWasRead() throws IOException {
		String json = "{\"seq\":6,\"text\":\"a longer body than the part sent first\"}";
		byte [] all = bytes(framed(json));
		int cut = all.length-10;
		server.setTimeout(100);
		toServer.write(all, 0, cut);
		toServer.flush();
		assertThrows(SocketTimeoutException.class, () -> server.readLine());
		assertThrows(SocketTimeoutException.class, () -> server.readLine());
		toServer.write(all, cut, all.length-cut);
		toServer.flush();
		assertEquals(json, server.readLine());
	}

	@Test
	void aClosedConnectionBetweenMessagesIsNull() throws IOException {
		String json = "{\"seq\":7}";
		send(framed(json));
		client.shutdownOutput();
		assertEquals(json, server.readLine());
		assertNull(server.readLine());
	}

	@Test
	void aClosedConnectionInsideAMessageIsAnError() throws IOException {
		send("Content-Length: 50\r\n\r\n{\"seq\":8");
		client.shutdownOutput();
		assertThrows(EOFException.class, () -> server.readLine());
	}

	@Test
	void aClosedConnectionInsideTheHeaderIsAnError() throws IOException {
		send("Content-Length: 5");
		client.shutdownOutput();
		assertThrows(EOFException.class, () -> server.readLine());
	}

	@Test
	void aHeaderWithoutContentLengthIsAnError() throws IOException {
		send("Content-Type: x\r\n\r\n{}");
		IOException e = assertThrows(IOException.class, () -> server.readLine());
		assertTrue(e.getMessage().contains("Content-Length"), e.getMessage());
	}

	@Test
	void aBadHeaderLineIsAnError() throws IOException {
		send("this is not a header\r\n\r\n");
		assertThrows(IOException.class, () -> server.readLine());
	}

	@Test
	void aBadLengthIsAnError() throws IOException {
		send("Content-Length: lots\r\n\r\n");
		assertThrows(IOException.class, () -> server.readLine());
	}

	@Test
	void anErrorDoesNotLeaveAHalfReadMessage() throws IOException {
		// (the session ends after a framing error; this only checks that no state is left behind)
		send("this is not a header\r\n");
		assertThrows(IOException.class, () -> server.readLine());
		String json = "{\"seq\":9}";
		send(framed(json));
		assertEquals(json, server.readLine());
	}

	@Test
	void writeLineSendsTheHeaderAndTheBody() throws IOException {
		String json = "{\"seq\":10,\"text\":\"café\"}";
		server.writeLine(json);
		byte [] body = bytes(json);
		String expected = "Content-Length: "+body.length+"\r\n\r\n"+json;
		byte [] got = readExactly(client.getInputStream(), bytes(expected).length);
		assertEquals(expected, new String(got, StandardCharsets.UTF_8));
	}

	@Test
	void whatWriteLineSendsCanBeReadBack() throws IOException {
		// the client side is another DapConnection2
		Socket accepted2;
		try (ServerSocket l2 = new ServerSocket(0, 1, InetAddress.getLoopbackAddress());
				Socket c2 = new Socket(InetAddress.getLoopbackAddress(), l2.getLocalPort())) {
			accepted2 = l2.accept();
			DapConnection2 a = new DapConnection2(accepted2);
			DapConnection2 b = new DapConnection2(c2);
			try {
				a.setTimeout(5000);
				b.setTimeout(5000);
				String json = "{\"seq\":11,\"body\":\"ü\"}";
				a.writeLine(json);
				a.writeLine(json);
				assertEquals(json, b.readLine());
				assertEquals(json, b.readLine());
			} finally {
				a.close();
				b.close();
			}
		}
	}

	private static byte [] readExactly(InputStream in, int count) throws IOException {
		byte [] ret = new byte[count];
		int n = 0;
		while( n < count ) {
			int r = in.read(ret, n, count-n);
			if( r < 0 ) {
				throw new EOFException("got "+n+" of "+count);
			}
			n += r;
		}
		return ret;
	}
}
