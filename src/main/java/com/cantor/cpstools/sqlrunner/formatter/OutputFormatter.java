package com.cantor.cpstools.sqlrunner.formatter;

import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Types;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;

import org.apache.commons.lang3.StringUtils;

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

    default boolean isNumeric(int sqlType) {
        return (Types.TINYINT == sqlType || Types.BIGINT == sqlType || Types.DECIMAL == sqlType ||
                Types.DOUBLE == sqlType || Types.FLOAT == sqlType || Types.INTEGER == sqlType ||
                Types.NUMERIC == sqlType || Types.REAL == sqlType || Types.SMALLINT == sqlType );
    }

    default int getDecimalPlaces(int sqlType) {
        if( sqlType == Types.TINYINT || sqlType == Types.BIGINT || sqlType == Types.INTEGER || sqlType == Types.SMALLINT ) {
            return 0;
        } else if( sqlType == Types.DECIMAL || sqlType == Types.NUMERIC ) {
            return 2; // could be anything, but 2 is a reasonable default
        } else if( sqlType == Types.DOUBLE || sqlType == Types.FLOAT || sqlType == Types.REAL ) {
            return 2; // maybe needs different value later so separate logic
        }
        return 2; // default fallback
    }

    // DbUtils or something might be better
	default String getColumnValueAsString(ResultSet rs, int column) throws SQLException {
		String stringValue = rs.getString(column);
		if( StringUtils.isBlank(stringValue)) return "";
		ResultSetMetaData rsmd = rs.getMetaData();
		if( isNumeric(rsmd.getColumnType(column)) ) {
            int decimalPlaces = getDecimalPlaces(rsmd.getColumnType(column));
			Double v = rs.getDouble(column);
            DecimalFormat df = new DecimalFormat();
            df.setMinimumFractionDigits(decimalPlaces);
            df.setMaximumFractionDigits(decimalPlaces);
			return df.format(v);
		} else if( rsmd.getColumnType(column) == Types.BOOLEAN || rsmd.getColumnType(column) == Types.BIT ) {
			Boolean v = rs.getBoolean(column);
			return Boolean.toString(v);
		} else if( rsmd.getColumnType(column) == Types.DATE ) {
			java.sql.Date v = rs.getDate(column);
			if( v == null ) return "";
			DateFormat df = new SimpleDateFormat("yyyy-MMM-dd");
			return df.format(v);
		} else if( rsmd.getColumnType(column) == Types.TIME ) {
			java.sql.Time v = rs.getTime(column);
			if( v == null ) return "";
			DateFormat df = new SimpleDateFormat("HH:mm:ss");
			return df.format(v);
		} else if( rsmd.getColumnType(column) == Types.TIMESTAMP ) {
			java.sql.Timestamp v = rs.getTimestamp(column);
			if( v == null ) return "";
			DateFormat df = new SimpleDateFormat("yyyy-MMM-dd HH:mm:ss");
			return df.format(v);
		}
		return stringValue;
	}
}
