package com.cantor.cfsecured.portal.reactive.gateway.session;

import java.io.File;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import javax.annotation.PostConstruct;

import org.apache.commons.lang3.builder.ReflectionToStringBuilder;
import org.mapdb.DB;
import org.mapdb.DBMaker;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.session.ReactiveMapSessionRepository;
import org.springframework.session.ReactiveSessionRepository;
import org.springframework.session.Session;
import org.springframework.session.config.annotation.web.server.EnableSpringWebSession;
import org.springframework.validation.annotation.Validated;

import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

@Profile({ "default", "development" })
@Configuration
@ConfigurationProperties(prefix = "cpsportal.websession")
@EnableSpringWebSession
@Slf4j
@Validated
public class LocalWebSessionConfiguration {

	private Map<String, Session> sessionMap;
	private DB mapdb;

	@Setter
	@Getter
	private boolean persistent_local_session = true;

	@PostConstruct
	public void initAndNastyLog() {
		log.warn(
				"\n\n\n**********\n**********\n**********LocalWebSessionConfiguration in use - NEVER USE THIS outside of development!\n**********\n**********\n");

		if (persistent_local_session) {
			File dbFile = new File(System.getProperty("java.io.tmpdir"), System.getProperty("user.name")+"-session.db");
			if (!initMapDB(dbFile)) {
				sessionMap = null;
			}
		}

		if (sessionMap == null) {
			log.warn("Using ConcurrentHashMap for session storage. NO PERSISTENCE ACROSS RESTARTS");
			sessionMap = new ConcurrentHashMap<String, Session>();
		}
	}

	@SuppressWarnings("unchecked")
	private boolean initMapDB(File dbFile) {
		boolean result = false;
		try {
			mapdb = DBMaker.fileDB(dbFile).closeOnJvmShutdown().checksumHeaderBypass().fileMmapEnable().make();
			sessionMap = (Map<String, Session>) mapdb.hashMap("map").createOrOpen();
			log.warn("Using MapDB for session persistence across restarts - {}, {}", dbFile, ReflectionToStringBuilder.toString(mapdb));
			result = true;
		} catch (Exception ex) {
			log.error("Error initializing MapDB! {}", ex.toString(), ex);
			log.error("YOU MAY NEED TO MANUALLY DELETE FILE {} AFTER JVM SHUTDOWN", dbFile);
		}
		return result;
	}

	@SuppressWarnings("rawtypes")
	@Bean
	public ReactiveSessionRepository sessionRepository() {
		return new ReactiveMapSessionRepository(sessionMap);
	}
}
