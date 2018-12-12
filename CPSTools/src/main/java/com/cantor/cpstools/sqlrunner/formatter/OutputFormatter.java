package com.cantor.cpstools.sqlrunner.formatter;

import java.sql.ResultSet;
import java.util.regex.Pattern;

import com.cantor.cpstools.sqlrunner.ViewExecution;
import com.cantor.cpstools.sqlrunner.ViewMetaData;

public interface OutputFormatter {

	public static final String dataColumnWithFormatData = "formatMetaData"; 
	
	public void init(ViewExecution ve) throws Exception;
	
	public void processResults(ResultSet results, ViewExecution ve, ViewMetaData vmd) throws Exception;
	
	// this logic is separate from processResults because a view
	// may have multiple queries that execute this outputter multiple times.
	// in that case, the empty message would print N times.  this was the 
	// quick-n-dirty fix.
	public void outputEmptyMessage(ViewExecution ve, ViewMetaData vmd) throws Exception;
	
	public void close(ViewExecution ve) throws Exception;
}
