package us.bringardner.fsh.dap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import us.bringardner.fsh.dap.event.ExitedEvent;
import us.bringardner.fsh.dap.event.InitializedEvent;
import us.bringardner.fsh.dap.request.ConfigurationDone;
import us.bringardner.fsh.dap.request.Initialize;
import us.bringardner.fsh.dap.request.Launch;
import us.bringardner.fsh.dap.request.SetBreakpoints;
import us.bringardner.fsh.dap.request.SetVariable;
import us.bringardner.fsh.dap.request.Threads;
import us.bringardner.fsh.dap.response.ContinueResponse;
import us.bringardner.fsh.dap.response.ErrorResponse;
import us.bringardner.fsh.dap.response.EvaluateResponse;
import us.bringardner.fsh.dap.response.InitializeResponse;
import us.bringardner.fsh.dap.response.StackTraceResponse;
import us.bringardner.fsh.dap.type.Capabilities;
import us.bringardner.fsh.dap.type.CompletionItemType;
import us.bringardner.fsh.dap.type.ExceptionBreakpointsFilter;
import us.bringardner.fsh.dap.type.Source;
import us.bringardner.fsh.dap.type.SourceBreakpoint;
import us.bringardner.fsh.dap.type.StackFrame;
import us.bringardner.parley.json.PlainJson;
import us.bringardner.parley.json.JsonConvertible;

/**
 * Round trip checks for the DAP data model JSON support (write, parse, read back).
 * Holds no resources, so nothing can leak.
 */
class DapRoundTripTest {

	private static String write(JsonConvertible v) {
		return PlainJson.write(v);
	}

	@SuppressWarnings("unchecked")
	private static Map<String, Object> obj(String text) throws Exception {
		return (Map<String, Object>) PlainJson.parse(text);
	}

	@Test
	void exitedEventWithRequiredBody() throws Exception {
		ExitedEvent ex = new ExitedEvent();
		ex.setSeq(5);
		ex.setExitCode(3);
		String s = write(ex);
		assertEquals("{\"seq\":5,\"type\":\"event\",\"event\":\"exited\",\"body\":{\"exitCode\":3}}", s);

		ExitedEvent back = new ExitedEvent();
		back.fromJson(obj(s));
		assertEquals(3, back.getExitCode());
		assertEquals(5, back.getSeq());
		assertEquals("exited", back.getEvent());
	}

	@Test
	void initializedEventHasNoBody() throws Exception {
		String s = write(new InitializedEvent());
		assertFalse(obj(s).containsKey("body"));

		InitializedEvent back = new InitializedEvent();
		back.fromJson(obj(s));
		assertEquals("initialized", back.getEvent());
	}

	@Test
	void continueResponse() throws Exception {
		ContinueResponse cr = new ContinueResponse();
		cr.setSuccess(true);
		cr.setCommand("continue");
		cr.setAllThreadsContinued(Boolean.TRUE);
		String s = write(cr);

		ContinueResponse back = new ContinueResponse();
		back.fromJson(obj(s));
		assertEquals(Boolean.TRUE, back.getAllThreadsContinued());
		assertTrue(back.getSuccess());
		assertEquals("continue", back.getCommand());
	}

	@Test
	void evaluateResponseMapsBodyType() throws Exception {
		EvaluateResponse ev = new EvaluateResponse();
		ev.setSuccess(true);
		ev.setCommand("evaluate");
		ev.setResult("42");
		ev.setBodyType("int");
		String s = write(ev);

		@SuppressWarnings("unchecked")
		Map<String, Object> body = (Map<String, Object>) obj(s).get("body");
		assertEquals("int", body.get("type"));
		assertFalse(body.containsKey("bodyType"));

		EvaluateResponse back = new EvaluateResponse();
		back.fromJson(obj(s));
		assertEquals("int", back.getBodyType());
		assertEquals("42", back.getResult());
	}

	@Test
	void initializeResponseMapsDefaultAndNestedList() throws Exception {
		Capabilities cap = new Capabilities();
		cap.setSupportsConfigurationDoneRequest(Boolean.TRUE);
		ExceptionBreakpointsFilter f = new ExceptionBreakpointsFilter();
		f.setFilter("all");
		f.setLabel("All");
		f.setDefaultValue(Boolean.TRUE);
		List<ExceptionBreakpointsFilter> filters = new ArrayList<>();
		filters.add(f);
		cap.setExceptionBreakpointFilters(filters);

		InitializeResponse ir = new InitializeResponse();
		ir.setSuccess(true);
		ir.setCommand("initialize");
		ir.setCapabilities(cap);
		String s = write(ir);
		assertTrue(s.contains("\"default\":true"));
		assertFalse(s.contains("defaultValue"));

		InitializeResponse back = new InitializeResponse();
		back.fromJson(obj(s));
		Capabilities c2 = back.getCapabilities();
		assertNotNull(c2);
		assertEquals(Boolean.TRUE, c2.getSupportsConfigurationDoneRequest());
		assertNotNull(c2.getExceptionBreakpointFilters());
		assertEquals(1, c2.getExceptionBreakpointFilters().size());
		assertEquals(Boolean.TRUE, c2.getExceptionBreakpointFilters().get(0).getDefaultValue());
		assertEquals("all", c2.getExceptionBreakpointFilters().get(0).getFilter());
	}

	@Test
	void stackTraceWithNestedSource() throws Exception {
		StackFrame fr = new StackFrame();
		fr.setId(1);
		fr.setName("main");
		fr.setLine(10);
		fr.setColumn(2);
		Source src = new Source();
		src.setPath("/tmp/a.fsh");
		fr.setSource(src);
		List<StackFrame> frames = new ArrayList<>();
		frames.add(fr);

		StackTraceResponse st = new StackTraceResponse();
		st.setSuccess(true);
		st.setCommand("stackTrace");
		st.setStackFrames(frames);
		String s = write(st);

		StackTraceResponse back = new StackTraceResponse();
		back.fromJson(obj(s));
		assertNotNull(back.getStackFrames());
		assertEquals(1, back.getStackFrames().size());
		StackFrame f2 = back.getStackFrames().get(0);
		assertEquals("main", f2.getName());
		assertEquals(10, f2.getLine());
		assertNotNull(f2.getSource());
		assertEquals("/tmp/a.fsh", f2.getSource().getPath());
	}

	@Test
	void enumWireValue() {
		assertEquals("method", CompletionItemType.METHOD.toString());
		assertEquals(CompletionItemType.METHOD, CompletionItemType.fromValue("method"));
		assertEquals("\"method\"", PlainJson.write(CompletionItemType.METHOD));
	}

	@Test
	void errorResponseWithoutBody() throws Exception {
		ErrorResponse er = new ErrorResponse();
		er.fromJson(obj("{\"seq\":9,\"type\":\"response\",\"request_seq\":4,\"success\":false,\"command\":\"launch\",\"message\":\"boom\"}"));
		assertFalse(er.getSuccess());
		assertEquals("boom", er.getMessage());
		assertEquals(4, er.getRequestSeq());
	}

	@Test
	void initializeRequestTypedArguments() throws Exception {
		Initialize in = new Initialize();
		in.fromJson(obj("{\"seq\":1,\"type\":\"request\",\"command\":\"initialize\",\"arguments\":{\"clientID\":\"fshstudio\",\"adapterID\":\"fsh\",\"linesStartAt1\":true}}"));
		assertEquals("initialize", in.getCommand());
		assertEquals("fshstudio", in.getClientID());
		assertEquals("fsh", in.getAdapterID());
		assertEquals(Boolean.TRUE, in.getLinesStartAt1());

		Map<String, Object> m = obj(write(in));
		assertEquals("request", m.get("type"));
		@SuppressWarnings("unchecked")
		Map<String, Object> args = (Map<String, Object>) m.get("arguments");
		assertEquals("fsh", args.get("adapterID"));
		assertFalse(args.containsKey("clientName"));
	}

	@Test
	void launchKeepsAdditionalProperties() throws Exception {
		Launch l = new Launch();
		l.fromJson(obj("{\"seq\":2,\"type\":\"request\",\"command\":\"launch\",\"arguments\":{\"noDebug\":false,\"__restart\":{\"a\":1},\"program\":\"/tmp/a.fsh\",\"args\":[\"x\"]}}"));
		assertEquals(Boolean.FALSE, l.getNoDebug());
		assertNotNull(l.getRestart());
		assertNotNull(l.getAdditionalProperties());
		assertEquals("/tmp/a.fsh", l.getAdditionalProperties().get("program"));
		assertFalse(l.getAdditionalProperties().containsKey("noDebug"));

		@SuppressWarnings("unchecked")
		Map<String, Object> args = (Map<String, Object>) obj(write(l)).get("arguments");
		assertEquals("/tmp/a.fsh", args.get("program"));
		assertEquals(Boolean.FALSE, args.get("noDebug"));
		assertTrue(args.containsKey("__restart"));
		assertFalse(args.containsKey("restart"));
	}

	@Test
	void setBreakpointsWithNestedTypes() throws Exception {
		SetBreakpoints sb = new SetBreakpoints();
		Source src = new Source();
		src.setPath("/tmp/a.fsh");
		SourceBreakpoint bp = new SourceBreakpoint();
		bp.setLine(7);
		bp.setCondition("x > 1");
		List<SourceBreakpoint> bps = new ArrayList<>();
		bps.add(bp);
		sb.setSource(src);
		sb.setBreakpoints(bps);

		SetBreakpoints back = new SetBreakpoints();
		back.fromJson(obj(write(sb)));
		assertEquals("/tmp/a.fsh", back.getSource().getPath());
		assertEquals(1, back.getBreakpoints().size());
		assertEquals(7, back.getBreakpoints().get(0).getLine());
		assertEquals("x > 1", back.getBreakpoints().get(0).getCondition());
	}

	@Test
	void requestsWithoutArguments() throws Exception {
		assertFalse(obj(write(new Threads())).containsKey("arguments"));
		// Optional arguments: omitted when empty, and reading a message without them works.
		ConfigurationDone cd = new ConfigurationDone();
		assertFalse(obj(write(cd)).containsKey("arguments"));
		cd.fromJson(obj("{\"seq\":3,\"type\":\"request\",\"command\":\"configurationDone\"}"));
		assertEquals("configurationDone", cd.getCommand());
	}

	@Test
	void argumentNameClashesUseArgPrefix() throws Exception {
		SetVariable sv = new SetVariable();
		sv.fromJson(obj("{\"seq\":4,\"type\":\"request\",\"command\":\"setVariable\",\"arguments\":{\"variablesReference\":3,\"name\":\"x\",\"value\":\"5\"}}"));
		assertEquals("x", sv.getArgName());
		assertEquals("setVariable", sv.getName());
		assertEquals("5", sv.getValue());
		@SuppressWarnings("unchecked")
		Map<String, Object> args = (Map<String, Object>) obj(write(sv)).get("arguments");
		assertEquals("x", args.get("name"));
	}
}
