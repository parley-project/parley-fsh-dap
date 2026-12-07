package us.bringardner.fsh.dap.server;

import java.io.IOException;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

import us.bringardner.fsh.dap.protocol.DAP;
import us.bringardner.parley.core.BuildInfo;
import us.bringardner.parley.net.IConnection;
import us.bringardner.parley.net.IConnectionFactory;
import us.bringardner.parley.net.IProcessor;
import us.bringardner.parley.net.IProcessorFactory;
import us.bringardner.parley.net.server.PropertiesUserRegistry;
import us.bringardner.parley.net.server.BlockingServer;

public class DapServer extends BlockingServer {
	
	
	private static final String VERSION = null;
	private static final String USAGE = null;

	@Override
	public IProcessorFactory getProcessorFactory() {
		return new IProcessorFactory() {
			
			@Override
			public IProcessor getProcessor() {
				return new DapProcessor();
			}
		};
	}
	
	
	
	@Override
	public IConnectionFactory getConnectionFactory() {
		return new IConnectionFactory() {
			
			@Override
			public IConnection getConnection(Socket proxy) throws IOException {				
				return new DapConnection2(proxy);
			}
		}; 				
	}
	
	public static int run(String[] args) {
		
		List<String> first = new ArrayList<>();
		String listen = null;
		String attach = null;
		boolean suspend = false;
		int i = 0;
		for(; i < args.length; i++) {
			String a = args[i];
			if( a.equals("-h") || a.equals("--help")) {
				System.out.print(USAGE);
				return 0;
			} else if( a.equals("--version") || a.equals("-v")) {
				System.out.println("fshdb "+VERSION);
				System.out.println(BuildInfo.versionReport("parley-fsh-debug"));
				return 0;
			} else if( a.equals("-e") && i+1 < args.length) {
				first.add(args[++i]);
			} else if( a.equals("-x") && i+1 < args.length) {
				//first.addAll(commandsOf(args[++i]));
			} else if( a.equals("--listen") && i+1 < args.length) {
				listen = args[++i];
			} else if( a.equals("--attach") && i+1 < args.length) {
				attach = args[++i];
			} else if( a.equals("--suspend")) {
				suspend = true;
			} else if( a.equals("--")) {
				i++;
				break;
			} else if( a.startsWith("-") && !a.equals("-")) {
				System.err.print("fshdb: unknown option "+a+"\n"+USAGE);
				return 2;
			} else {
				break;
			}
		}
		if( attach != null ) {
			if( listen != null || suspend || i < args.length ) {
				System.err.print("fshdb: --attach takes no script (it debugs the other fshdb's)\n"+USAGE);
				return 2;
			}
			//return attach(attach, first);
		}
		if( i >= args.length ) {
			System.err.print(USAGE);
			return 2;
		}
		//ScriptFile script = new ScriptFile(args[i]);
		//script.load();
		StringBuilder scriptArgs = new StringBuilder();
		for(int j=i+1; j < args.length; j++) {
			if( scriptArgs.length() > 0 ) {
				scriptArgs.append(' ');
			}
			scriptArgs.append(args[j]);
		}

		if( listen != null ) {
			// the script has this console to itself; a debugger attaches over DAP
			//DebugEngine engine = new DebugEngine(script, System.in, System.out, System.err);
			if( scriptArgs.length() > 0 ) {
				//engine.setArguments(scriptArgs.toString());
			}
			//DapHost host = new DapHost(engine, DapHost.parseAddress(listen), suspend, System.err);
		
		}
		if( suspend ) {
			System.err.println("fshdb: --suspend goes with --listen");
			return 2;
		}

		return 0;
			
	}
	
	public static void main(String[] args) throws IOException {
		// takes a path as an arg
		
		
		
		
		//------------------------------------------
		DapServer svr = new DapServer();
		svr.setDaemon(false);
		svr.setPort(DAP.DEFAULT_PORT);
		svr.setUserRegistry(new PropertiesUserRegistry());
		
		svr.start();
		svr.startAndWait(3000);
		System.out.println("Server started");
		
	}

}
