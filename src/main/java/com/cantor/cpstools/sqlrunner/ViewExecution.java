package com.cantor.cpstools.sqlrunner;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.cantor.cpstools.sqlrunner.formatter.OutputFormatter;
import com.cantor.cpstools.sqlrunner.output.ViewOutput;

import lombok.Builder;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

/** multiple views to single output.  ex: multiple tables in 1 email, multiple worksheets in XLS, etc **/
@Data
@Builder
@Slf4j
public class ViewExecution {
	private final List<ViewMetaData> viewMetaDatas = new ArrayList<ViewMetaData>();
	private OutputFormatter outputFormatter;
	private String outputGroup;
	private String outputFormat;
	private ViewOutput viewOutput;
	private ProcessInfo processInfo;
	
	public static final String YES = "Y";
	public static final String TRUE_STRING = "true";
	
	public void run() throws Exception {
		
		getOutputFormatter().init(this);
		for( ViewMetaData vmd: this.getViewMetaDatas() ) {
			Connection conn = vmd.getViewDataSource().getConnection();
			boolean autoCommit = vmd.getViewDataSource().isAutoCommit();

			String[] queries = vmd.getViewQueries();
			boolean anyResults = false;
			log.info("Executing queries for view {}......",vmd.getId() );
			
			for( String command: queries) {
				try {
					boolean results = execCommand(conn, command.toString(), this, vmd );
					anyResults = anyResults || results;
					if (!autoCommit) {
						conn.commit();
					}
				} catch (IOException e) {
					log.error(e.toString(), e);
					conn.rollback();
					throw new IOException(String.format("Error executing '%s': %s", command, e.getMessage()), e);
				}
			}
			if( !anyResults && ! vmd.isHideEmptyOutput() ) {
				getOutputFormatter().outputEmptyMessage(this, vmd);
			}
			log.info("DONE executing queries for view {}......",vmd.getId() );
		}
		getOutputFormatter().close(this);
	}

	private boolean execCommand(Connection conn, String command, ViewExecution ve, ViewMetaData vm)
			throws Exception {
		
		int rsType  = vm.getViewDataSource().getResultSetType();
		int rsConcurr = vm.getViewDataSource().getResultSetConcurrency();

		log.info("Executing Command (MultyRs={}):\n---Begin---\n{}\n---End---", vm.getMultyRs(), command);

		PreparedStatement statement = conn.prepareStatement(command, rsType, rsConcurr);
		boolean hadResult = false;
		ResultSet nextRS = null;
		try {
			statement.execute();
			nextRS = statement.getResultSet();
			if(nextRS == null) {
				// in some cases the first result is null but resaults do exist.  this is a workaround for that
				nextRS = getNextNonNullResultSetForStatement(statement);
			}
			log.info("First ResultSet for processing: {}, column list {}", nextRS, colList(nextRS));

			while(nextRS != null) {
				if (vm.getProcessHeaders() != null && YES.equalsIgnoreCase(vm.getProcessHeaders()) && columnExists(nextRS, vm.getHeaderColumnName())) {
					nextRS.next();
					String header = nextRS.getString(vm.getHeaderColumnName());
					vm.setViewTitle(header);
				} else {
					ve.getOutputFormatter().processResults(nextRS, ve, vm);
				}
				if (vm.getMultyRs() != null && TRUE_STRING.equals(vm.getMultyRs())) {
					//if multiple RS support is enabled then process the next set of results until no more are returned/
					nextRS = getNextNonNullResultSetForStatement(statement);
					log.info("Next ResultSet for processing: {}, column list {}", nextRS, colList(nextRS));
				}
			}
		} catch (SQLException e) {
			log.error("Error {}", e.toString(), e);
			if (vm.getViewDataSource().isStopOnError()) {
				throw new SQLException(e.getMessage(), e);
			}
		}

		if (vm.getViewDataSource().isAutoCommit() && !conn.getAutoCommit()) {
			conn.commit();
		}

		if (nextRS != null) {
			ve.getOutputFormatter().processResults(nextRS, ve, vm);
			hadResult = true;
			log.info("Results processed for this command");
		} else {
			log.info("No Results for this command");
		}

		try {
			nextRS.close();
		} catch (Exception e) {
			// Ignore to workaround a bug in Jakarta DBCP
		}
		
		try {
			statement.close();
		} catch (Exception e) {
			// Ignore to workaround a bug in Jakarta DBCP
		} 
		return hadResult;
	}

	private boolean columnExists(ResultSet rs, String columnLabel) {
		if(rs == null) return false;
		try {
			if ( rs.findColumn(columnLabel) >= 0 ) return true;
		} catch (SQLException ignored) { }
		return false;
    }

	// assumption, the current RS pointer is to be discarded
	private ResultSet getNextNonNullResultSetForStatement(Statement statement) {
		int trycount=0;
		try {
			int stmtUpdateCount = statement.getUpdateCount();
			boolean moreResults = statement.getMoreResults();
			while( !((!moreResults) && stmtUpdateCount == -1) && trycount++ < 1000) {
				ResultSet rs = statement.getResultSet();
				if(rs!=null) return rs;
				stmtUpdateCount = statement.getUpdateCount();
				moreResults = statement.getMoreResults();
			}
		} catch (SQLException e) {
			log.debug("Caught SQLException: {}", e.toString());
		}
		return null;
    }

	private static String colList (ResultSet rs) throws SQLException {
		if(rs == null) return "";
		StringBuilder sb = new StringBuilder();
		for( int i=1; i<=rs.getMetaData().getColumnCount(); i++ ) {
			if(!sb.isEmpty()) sb.append(", ");
			sb.append(rs.getMetaData().getColumnName(i));
		}
		return sb.toString();
	}
}
