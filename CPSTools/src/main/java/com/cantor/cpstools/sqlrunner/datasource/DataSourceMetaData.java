package com.cantor.cpstools.sqlrunner.datasource;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

@Data
@Builder
@Slf4j
public class DataSourceMetaData {

	@Setter(AccessLevel.NONE) private String id;

	@Setter(AccessLevel.NONE) private String jdbcDriverClass;
	@Setter(AccessLevel.NONE) private String jdbcURL;
	@Setter(AccessLevel.NONE) private String jdbcDbUser;
	@Setter(AccessLevel.NONE) private String jdbcDbPass;
	
	@Setter(AccessLevel.NONE) @Builder.Default boolean autoCommit = true;
	@Setter(AccessLevel.NONE) @Builder.Default boolean stopOnError = true;
	@Setter(AccessLevel.NONE) @Builder.Default int resultSetType = ResultSet.TYPE_FORWARD_ONLY;
	@Setter(AccessLevel.NONE) @Builder.Default int resultSetConcurrency = ResultSet.CONCUR_READ_ONLY;
	
	//TODO pooling or at least caching
	synchronized
	public Connection getConnection() throws Exception {
		Class.forName(this.getJdbcDriverClass());

		Connection conn;
		String dbUser = this.getJdbcDbUser();
		String dbPass = this.getJdbcDbPass();
		String jdbcURL = this.getJdbcURL();
		if (dbUser == null || dbPass == null) {
			conn = DriverManager.getConnection(jdbcURL);
		} else {
			conn = DriverManager.getConnection(jdbcURL, dbUser, dbPass);
		}
		log.info("Returning connection {}",conn);
		return conn;
	}

}
