package us.bringardner.fsh.dap.protocol;

public interface DAP {
	enum Type {unknown,request,response,event}
	public static final int DEFAULT_PORT = 4711;
	
}
