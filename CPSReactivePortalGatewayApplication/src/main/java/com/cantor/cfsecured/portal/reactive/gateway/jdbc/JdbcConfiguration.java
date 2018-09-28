package com.cantor.cfsecured.portal.reactive.gateway.jdbc;

import javax.sql.DataSource;

import org.springframework.boot.autoconfigure.flyway.FlywayDataSource;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JdbcConfiguration {
	
    @Bean("PortalProxyDataSource")
    @ConfigurationProperties(prefix="cpsportal.portaldb" )
    @FlywayDataSource
    public DataSource portalDataSource() {
        return DataSourceBuilder.create().build();
    }
}
