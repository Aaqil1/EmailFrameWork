package com.cantor.cfsecured.portal.reactive.gateway.session;

import java.util.concurrent.ConcurrentHashMap;

import javax.annotation.PostConstruct;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.session.ReactiveMapSessionRepository;
import org.springframework.session.ReactiveSessionRepository;
import org.springframework.session.Session;
import org.springframework.session.config.annotation.web.server.EnableSpringWebSession;
import org.springframework.validation.annotation.Validated;

import lombok.extern.slf4j.Slf4j;

@Profile({ "default", "development" })
@Configuration
@ConfigurationProperties(prefix = "cpsportal.websession")
@EnableSpringWebSession
@Slf4j
@Validated
public class LocalWebSessionConfiguration {
	
	@PostConstruct
	public void nastyLog() {
		log.warn("\n\n\n**********\n**********\n**********LocalWebSessionConfiguration in use - never use this outside of development!\n**********\n**********\n");
	}
	
    @Bean
    public ReactiveSessionRepository sessionRepository() {
        return new ReactiveMapSessionRepository(new ConcurrentHashMap<String,Session>());
    }
}
