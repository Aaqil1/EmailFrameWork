package com.cantor.cpstools.sqlrunner.output;

import java.io.OutputStream;

public interface ViewOutput {

	public void incrementResultCount();
	
	public void setResultCount(int count);
	
	public int getResultCount();
	
	public OutputStream getOutputStream();
	
	public byte[] getViewData();

}
