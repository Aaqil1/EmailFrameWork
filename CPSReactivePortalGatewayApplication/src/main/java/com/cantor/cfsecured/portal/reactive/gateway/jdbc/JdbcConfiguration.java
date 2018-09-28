package com.cantor.cfsecured.portal.reactive.gateway.jdbc;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.flyway.FlywayDataSource;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
public class JdbcConfiguration {
	
    @Bean("PortalProxyDataSource")
    @ConfigurationProperties(prefix="cpsportal.portaldb" )
    @FlywayDataSource
    public DataSource portalDataSource() {
        return DataSourceBuilder.create().build();
    }
    
    @Bean("PortalProxyJdbcTemplate")
    public JdbcTemplate portalJdbcTemplate(@Qualifier("PortalProxyDataSource") DataSource ds) {
        return new JdbcTemplate(ds);
    }
}
