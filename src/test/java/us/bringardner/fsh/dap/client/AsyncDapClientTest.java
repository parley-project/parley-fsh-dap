package us.bringardner.fsh.dap.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import us.bringardner.fsh.dap.base.BaseDapResponse;
import us.bringardner.fsh.dap.base.BaseEvent;
import us.bringardner.fsh.dap.event.ExitedEvent;
import us.bringardner.fsh.dap.event.InitializedEvent;
import us.bringardner.fsh.dap.event.OutputEvent;
import us.bringardner.fsh.dap.event.StoppedEvent;
import us.bringardner.fsh.dap.event.TerminatedEvent;
import us.bringardner.fsh.dap.request.ConfigurationDone;
import us.bringardner.fsh.dap.request.Continue;
import us.bringardner.fsh.dap.request.Disconnect;
import us.bringardner.fsh.dap.request.Initialize;
import us.bringardner.fsh.dap.request.Launch;
import us.bringardner.fsh.dap.request.Scopes;
import us.bringardner.fsh.dap.request.StackTrace;
import us.bringardner.fsh.dap.request.Threads;
import us.bringardner.fsh.dap.response.ConfigurationDoneResponse;
import us.bringardner.fsh.dap.response.ContinueResponse;
import us.bringardner.fsh.dap.response.ErrorResponse;
import us.bringardner.fsh.dap.response.InitializeResponse;
import us.bringardner.fsh.dap.response.LaunchResponse;
import us.bringardner.fsh.dap.response.StackTraceResponse;
import us.bringardner.fsh.dap.response.ThreadsResponse;
import us.bringardner.fsh.dap.server.DapConnection2;
import us.bringardner.fsh.dap.server.DapProcessor;
import us.bringardner.fsh.dap.server.DapServer;

/**
 * The AsyncDapClient, on a real connection to a running adapter that runs real fsh scripts. The
 * point of it is what the blocking DapClient can't do: take an event that comes when no request is
 * waiting, and make requests from other threads.
 */
class AsyncDapClientTest {

	private static final long WAIT = 10;

	@TempDir
	Path folder;

	/** Collects what the listener is told. */
	private static final class Events implements AsyncDapClient.Listener {
		final BlockingQueue<BaseEvent> events = new LinkedBlockingQueue<>();
		final List<Thread> threads = new ArrayList<>();
		final AtomicInteger closedCalls = new AtomicInteger();
		final AtomicReference<Throwable> closedCause = new AtomicReference<>();
		final CountDownLatch closed = new CountDownLatch(1);

		@Override
		public void event(BaseEvent event) {
			synchronized (threads) {
				threads.add(Thread.currentThread());
			}
			events.add(event);
		}

		@Override
		public void closed(Throwable cause) {
			closedCalls.incrementAndGet();
			closedCause.set(cause);
			closed.countDown();
		}

		BaseEvent next() throws InterruptedException {
			BaseEvent ret = events.poll(WAIT, TimeUnit.SECONDS);
			assertNotNull(ret, "no event");
			return ret;
		}

		/** Events up to and including the first of the type. */
		List<BaseEvent> until(Class<? extends BaseEvent> type) throws InterruptedException {
			List<BaseEvent> ret = new ArrayList<>();
			while( true ) {
				BaseEvent event = next();
				ret.add(event);
				if( type.isInstance(event) ) {
					return ret;
				}
			}
		}
	}

	private ServerSocket listener;
	private DapProcessor processor;
	private AsyncDapClient client;
	private final Events events = new Events();

	@BeforeEach
	void start() throws IOException {
		listener = new ServerSocket(0, 1, InetAddress.getLoopbackAddress());
		DapClient plain = new DapClient(new Socket(InetAddress.getLoopbackAddress(), listener.getLocalPort()));
		Socket accepted = listener.accept();
		processor = new DapProcessor();
		processor.setServer(new DapServer());
		processor.setConnection(new DapConnection2(accepted));
		processor.start();
		client = new AsyncDapClient(plain, events);
	}

	@AfterEach
	void stop() throws Exception {
		client.close();
		processor.join(10000);
		processor.getConnection().close();
		listener.close();
		// no thread of the client is left behind
		for(Thread thread : Thread.getAllStackTraces().keySet()) {
			assertFalse(thread.getName().startsWith("dap-client-reader") && thread.isAlive(), "left: "+thread.getName());
		}
	}

	private String script(String text) throws IOException {
		Path file = Files.createTempFile(folder, "script", ".fsh");
		Files.write(file, text.getBytes(StandardCharsets.UTF_8));
		return file.toString();
	}

	private <T extends BaseDapResponse> T get(CompletableFuture<T> future) throws Exception {
		return future.get(WAIT, TimeUnit.SECONDS);
	}

	private void initialize() throws Exception {
		Initialize request = new Initialize();
		request.setClientID("test");
		request.setAdapterID("fsh");
		get(client.request(request, InitializeResponse.class));
		assertTrue(events.next() instanceof InitializedEvent);
	}

	private Launch launch(String program, boolean stopOnEntry) {
		java.util.Map<String, Object> arguments = new java.util.LinkedHashMap<>();
		arguments.put("program", program);
		arguments.put("stopOnEntry", stopOnEntry);
		Launch ret = new Launch();
		ret.setAdditionalProperties(arguments);
		return ret;
	}

	private StackTrace stackTrace() {
		StackTrace ret = new StackTrace();
		ret.setThreadId(1);
		return ret;
	}

	@Test
	void aRequestIsAnsweredByItsFuture() throws Exception {
		Initialize request = new Initialize();
		request.setClientID("test");
		request.setAdapterID("fsh");
		CompletableFuture<BaseDapResponse> future = client.request(request);
		BaseDapResponse response = get(future);
		assertTrue(response instanceof InitializeResponse);
		assertEquals(Boolean.TRUE, response.getSuccess());
		assertEquals(request.getSeq(), response.getRequestSeq());
		// the event the adapter sends after it
		assertTrue(events.next() instanceof InitializedEvent);
	}

	@Test
	void anEventComesWhenNoRequestIsWaiting() throws Exception {
		initialize();
		get(client.request(launch(script("echo hi\nx=1\n"), true), LaunchResponse.class));
		get(client.request(new ConfigurationDone(), ConfigurationDoneResponse.class));

		// the script stops at its entry and says so; nobody is waiting for it
		StoppedEvent stop = (StoppedEvent) events.until(StoppedEvent.class).get(0);
		assertEquals("entry", stop.getReason());

		// and the output that follows, and the end, one after the other in order
		get(client.request(continueRequest(), ContinueResponse.class));
		List<BaseEvent> rest = events.until(TerminatedEvent.class);
		assertTrue(rest.get(0) instanceof OutputEvent, String.valueOf(rest));
		assertEquals("hi\n", ((OutputEvent) rest.get(0)).getOutput());
		assertTrue(rest.get(rest.size()-2) instanceof ExitedEvent);
	}

	private Continue continueRequest() {
		Continue ret = new Continue();
		ret.setThreadId(1);
		return ret;
	}

	@Test
	void eventsAreDeliveredOnTheReaderThreadNotTheCallers() throws Exception {
		initialize();
		synchronized (events.threads) {
			assertFalse(events.threads.isEmpty());
			for(Thread thread : events.threads) {
				assertTrue(thread.getName().startsWith("dap-client-reader"), thread.getName());
				assertTrue(thread != Thread.currentThread());
			}
		}
	}

	@Test
	void requestsFromManyThreadsEachGetTheirOwnResponse() throws Exception {
		initialize();
		get(client.request(launch(script("x=1\ny=2\n"), true), LaunchResponse.class));
		get(client.request(new ConfigurationDone(), ConfigurationDoneResponse.class));
		events.until(StoppedEvent.class);

		int count = 40;
		CountDownLatch go = new CountDownLatch(1);
		List<Thread> senders = new ArrayList<>();
		List<AbstractRequestAndFuture> made = new ArrayList<>();
		for(int idx=0; idx < count; idx++) {
			final boolean threads = idx % 2 == 0;
			Thread sender = new Thread(() -> {
				try {
					go.await();
					us.bringardner.fsh.dap.base.AbstractDapRequest request = threads ? new Threads() : stackTrace();
					CompletableFuture<BaseDapResponse> future = client.request(request);
					synchronized (made) {
						made.add(new AbstractRequestAndFuture(request, future));
					}
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
				}
			});
			senders.add(sender);
			sender.start();
		}
		go.countDown();
		for(Thread sender : senders) {
			sender.join(10000);
		}
		assertEquals(count, made.size());
		for(AbstractRequestAndFuture item : made) {
			BaseDapResponse response = get(item.future);
			assertEquals(item.request.getSeq(), response.getRequestSeq());
			assertEquals(item.request.getCommand(), response.getCommand());
			assertEquals(Boolean.TRUE, response.getSuccess());
			if( response instanceof ThreadsResponse ) {
				assertEquals(1, ((ThreadsResponse) response).getThreads().size());
			} else {
				assertEquals(1, ((StackTraceResponse) response).getStackFrames().size());
			}
		}
	}

	private static final class AbstractRequestAndFuture {
		final us.bringardner.fsh.dap.base.AbstractDapRequest request;
		final CompletableFuture<BaseDapResponse> future;

		AbstractRequestAndFuture(us.bringardner.fsh.dap.base.AbstractDapRequest request, CompletableFuture<BaseDapResponse> future) {
			this.request = request;
			this.future = future;
		}
	}

	@Test
	void anErrorResponseIsAResponseUntypedAndAFailureTyped() throws Exception {
		initialize();
		// nothing is launched: the adapter says so
		BaseDapResponse response = get(client.request(stackTrace()));
		assertTrue(response instanceof ErrorResponse);
		assertEquals(Boolean.FALSE, response.getSuccess());

		ExecutionException e = assertThrows(ExecutionException.class,
				() -> get(client.request(stackTrace(), StackTraceResponse.class)));
		assertTrue(e.getCause() instanceof DapErrorException, String.valueOf(e.getCause()));
		DapErrorException error = (DapErrorException) e.getCause();
		assertEquals(DapProcessor.ERROR_NOT_LAUNCHED, error.getErrorId());
		assertEquals("stackTrace", error.getResponse().getCommand());
		assertTrue(error.getMessage().contains("No program was launched."), error.getMessage());
	}

	@Test
	void aResponseOfAnotherClassFailsTheTypedFuture() throws Exception {
		initialize();
		ExecutionException e = assertThrows(ExecutionException.class,
				() -> get(client.request(new Threads(), StackTraceResponse.class)));
		assertTrue(e.getCause() instanceof IOException);
		assertFalse(e.getCause() instanceof DapErrorException);
	}

	@Test
	void aListenerThatFailsDoesNotStopTheClient() throws Exception {
		AtomicInteger calls = new AtomicInteger();
		DapClient plain = new DapClient(new Socket(InetAddress.getLoopbackAddress(), listener.getLocalPort()));
		Socket accepted = listener.accept();
		DapProcessor other = new DapProcessor();
		other.setServer(new DapServer());
		other.setConnection(new DapConnection2(accepted));
		other.start();
		AsyncDapClient failing = new AsyncDapClient(plain, event -> {
			calls.incrementAndGet();
			throw new IllegalStateException("on purpose");
		});
		try {
			Initialize init = new Initialize();
			init.setClientID("test");
			init.setAdapterID("fsh");
			failing.request(init, InitializeResponse.class).get(WAIT, TimeUnit.SECONDS);
			// the event that follows the response failed in the listener; the client still answers
			failing.request(new Threads(), ThreadsResponse.class).get(WAIT, TimeUnit.SECONDS);
			assertTrue(calls.get() >= 1);
		} finally {
			failing.close();
			other.join(10000);
			other.getConnection().close();
		}
	}

	@Test
	void theAdapterClosingEndsEverything() throws Exception {
		initialize();
		get(client.request(launch(script("x=1\n"), true), LaunchResponse.class));
		get(client.request(new ConfigurationDone(), ConfigurationDoneResponse.class));
		events.until(StoppedEvent.class);

		// the adapter closes the connection after it answers disconnect
		get(client.request(new Disconnect()));
		assertTrue(events.closed.await(WAIT, TimeUnit.SECONDS));
		assertEquals(1, events.closedCalls.get());
		assertNotNull(events.closedCause.get(), "the adapter closed it: that is a cause");
		assertFalse(client.isOpen());

		// a request after the end fails at once
		ExecutionException e = assertThrows(ExecutionException.class, () -> client.request(new Threads()).get(WAIT, TimeUnit.SECONDS));
		assertTrue(e.getCause() instanceof IOException);
	}

	@Test
	void closeFailsTheRequestsWaitingAndTellsTheListenerOnce() throws Exception {
		initialize();
		// a request sent just before the close: it is answered, or it fails because of the close
		CompletableFuture<BaseDapResponse> late = client.request(new Threads());
		client.close();
		try {
			get(late);
		} catch (ExecutionException e) {
			assertTrue(e.getCause() instanceof IOException);
		}
		assertTrue(events.closed.await(WAIT, TimeUnit.SECONDS));
		assertEquals(1, events.closedCalls.get());
		assertNull(events.closedCause.get(), "we closed it: no cause");
		assertFalse(client.isOpen());
		// closing again does nothing
		client.close();
		assertEquals(1, events.closedCalls.get());
	}

	@Test
	void theUnderlyingClientIsTheOneGiven() {
		assertNotNull(client.getClient());
		assertSame(client.getClient(), client.getClient());
	}
}
