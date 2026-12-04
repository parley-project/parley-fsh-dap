package us.bringardner.fsh.dap.server;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.function.Consumer;

import us.bringardner.fsh.dap.event.OutputEvent;

/**
 * A stream of the debuggee's console (its stdout or stderr) whose lines become `output` events of
 * that category. A line goes out when its end arrives, with the line end, and what is left when
 * the script ends goes out in {@link #finish()}.
 */
public class DapOutputStream extends OutputStream {

	/** The categories an `output` event has for the streams of a console. */
	public static final String STDOUT = "stdout";
	public static final String STDERR = "stderr";

	private final String category;
	private final Consumer<OutputEvent> events;
	private final ByteArrayOutputStream line = new ByteArrayOutputStream();

	/**
	 * @param category {@link #STDOUT} or {@link #STDERR}
	 * @param events where the events go
	 */
	public DapOutputStream(String category, Consumer<OutputEvent> events) {
		this.category = category;
		this.events = events;
	}

	@Override
	public synchronized void write(int b) {
		line.write(b);
		if( b == '\n' ) {
			emit();
		}
	}

	@Override
	public synchronized void write(byte[] b, int off, int len) {
		for(int idx=off; idx < off+len; idx++) {
			write(b[idx]);
		}
	}

	/** The end of the script: the last line, if it had no line end, goes out as it is. */
	public synchronized void finish() {
		if( line.size() > 0 ) {
			emit();
		}
	}

	private void emit() {
		OutputEvent event = new OutputEvent();
		event.setCategory(category);
		event.setOutput(new String(line.toByteArray(), StandardCharsets.UTF_8));
		line.reset();
		events.accept(event);
	}
}
