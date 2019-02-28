package com.cantor.cpstools.sqlrunner.formatter;

import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Types;
import java.text.DecimalFormat;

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
	
	default String getColumnValueAsString(ResultSet rs, int column) throws SQLException {
		String stringValue = rs.getString(column);
		ResultSetMetaData rsmd = rs.getMetaData();
		if( rsmd.getColumnType(column) == Types.NUMERIC ) {
			DecimalFormat df = new DecimalFormat();
			return df.format(rs.getDouble(column));
		}
		return stringValue;
	}
}
