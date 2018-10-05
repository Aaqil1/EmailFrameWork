package com.cantor.dataquery.api.config;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.flyway.FlywayDataSource;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

import com.cantor.dataquery.api.constants.AppConstants;

import lombok.extern.slf4j.Slf4j;

@Configuration
@Slf4j
public class DatabaseConfiguration {

	@Bean("dataSourcePortal")
	@ConfigurationProperties(prefix = "spring.portal-db")
	@FlywayDataSource
	public DataSource dataSourcePortalDB() {
		return DataSourceBuilder.create().build();
	}

	@Bean("jdbcTemplatePortal")
	public JdbcTemplate jdbcTemplatePortal(@Qualifier("dataSourcePortal") DataSource ds) {
		JdbcTemplate jdbcTemplate = new JdbcTemplate(ds);
		jdbcTemplate.setMaxRows(AppConstants.JDBC_TEMPLATE_MAX_ROWS);
		jdbcTemplate.setQueryTimeout(AppConstants.JDBC_TEMPLATE_QUERY_TIMEOUT);
		return jdbcTemplate;
	}

	@Bean("dataSourceCPBDW")
	@ConfigurationProperties(prefix = "spring.cpb-dw-db")
	public DataSource dataSourceCPBDW() {
		return DataSourceBuilder.create().build();
	}

	@Bean("jdbcTemplateCPBDW")
	public JdbcTemplate jdbcTemplateCPBDW(@Qualifier("dataSourceCPBDW") DataSource ds) {
		JdbcTemplate jdbcTemplate = new JdbcTemplate(ds);
		jdbcTemplate.setMaxRows(AppConstants.JDBC_TEMPLATE_MAX_ROWS);
		jdbcTemplate.setQueryTimeout(AppConstants.JDBC_TEMPLATE_QUERY_TIMEOUT);
		return jdbcTemplate;
	}

	@Bean("dataSourceP3Sybase")
	@ConfigurationProperties(prefix = "spring.p3-sybase-db")
	public DataSource dataSourceP3SYBASE() {
		return DataSourceBuilder.create().build();
	}

	@Bean("jdbcTemplateP3Sybase")
	public JdbcTemplate jdbcTemplateP3Sybase(@Qualifier("dataSourceP3Sybase") DataSource ds) {
		JdbcTemplate jdbcTemplate = new JdbcTemplate(ds);
		jdbcTemplate.setMaxRows(AppConstants.JDBC_TEMPLATE_MAX_ROWS);
		jdbcTemplate.setQueryTimeout(AppConstants.JDBC_TEMPLATE_QUERY_TIMEOUT);
		return jdbcTemplate;
	}

}