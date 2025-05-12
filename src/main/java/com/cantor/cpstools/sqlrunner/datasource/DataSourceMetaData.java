package com.cantor.cpstools.sqlrunner.datasource;

import java.sql.Connection;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.util.Iterator;

import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import lombok.extern.slf4j.Slf4j;
import com.sybase.jdbcx.SybDriver;

@Builder
@Slf4j
@ToString
@EqualsAndHashCode
public class DataSourceMetaData {

	@Getter private String id;

	@Getter private String jdbcDriverClass;
	@Getter private String jdbcURL;
	@Getter private String jdbcDbUser;
	@Getter private String jdbcDbPass;
	
	@Getter @Builder.Default boolean autoCommit = true;
	@Getter @Builder.Default boolean stopOnError = true;
	@Getter @Builder.Default int resultSetType = ResultSet.TYPE_FORWARD_ONLY;
	@Getter @Builder.Default int resultSetConcurrency = ResultSet.CONCUR_READ_ONLY;
	
	//TODO pooling or at least caching
	synchronized
	public Connection getConnection() throws Exception {
		log.info("Registering JDBC Driver {}", this.getJdbcDriverClass());
		Driver drv = (Driver)Class.forName(this.getJdbcDriverClass()).getDeclaredConstructor().newInstance();
		log.info("Loaded JDBC Driver {}", drv);
		DriverManager.registerDriver(drv); // older drivers need this?
		log.info("Completed Registering JDBC Driver {}", this.getJdbcDriverClass());

		Connection conn;
		String dbUser = this.getJdbcDbUser();
		String dbPass = this.getJdbcDbPass();
		String jdbcURL = this.getJdbcURL();
		log.info("Connecting to database...");
		if (dbUser == null || dbPass == null) {
			conn = DriverManager.getConnection(jdbcURL);
		} else {
			conn = DriverManager.getConnection(jdbcURL, dbUser, dbPass);
		}
		log.info("Returning connection {}",conn);
		return conn;
	}

}
