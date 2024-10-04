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

	private static boolean execCommand(Connection conn, String command, ViewExecution ve, ViewMetaData vm)
			throws Exception {
		
		int rsType  = vm.getViewDataSource().getResultSetType();
		int rsConcurr = vm.getViewDataSource().getResultSetConcurrency();
		
		Statement statement = conn.createStatement(rsType, rsConcurr);
		boolean hadResult = false;

		log.info("Executing Command:\n---Begin---\n{}\n---End---", command);
		boolean hasResultSet = false;
		ResultSet rs = null;
		try {
			if (vm.getMultyRs() != null && TRUE_STRING.equals(vm.getMultyRs())) {
				boolean nextResultSet = true;
				PreparedStatement pstmt = conn.prepareStatement(command, ResultSet.TYPE_SCROLL_INSENSITIVE,
						ResultSet.CONCUR_READ_ONLY);
				ResultSet procRs = pstmt.executeQuery();
				int counter = 1;
				while (nextResultSet) {
					if (vm.getProcessHeaders() != null && YES.equalsIgnoreCase(vm.getProcessHeaders())) {
						if (counter % 2 == 0) {
							ve.getOutputFormatter().processResults(procRs, ve, vm);
						} else {
							procRs.next();
							String header = procRs.getString(vm.getHeaderColumnName());
							vm.setViewTitle(header);
						}
					} else {
						ve.getOutputFormatter().processResults(procRs, ve, vm);
					}

					if (!pstmt.getMoreResults()) {
						nextResultSet = false;
					} else {
						procRs = pstmt.getResultSet();
					}
					counter++;
				}
				procRs.close();
				pstmt.close();
				hasResultSet = true;
			} else {
				hasResultSet = statement.execute(command);
				rs = statement.getResultSet();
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

		if (hasResultSet && rs != null && rs.isBeforeFirst()) {
			ve.getOutputFormatter().processResults(rs, ve, vm);
			hadResult = true;
			log.info("Results processed for this command");
		} else {
			log.info("No Results for this command");
		}

		try {
			rs.close();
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

}
