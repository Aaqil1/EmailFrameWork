package com.cantor.cfsecured.portal.reactive.gateway.session;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.session.data.redis.config.annotation.web.server.EnableRedisWebSession;
import org.springframework.web.server.session.CookieWebSessionIdResolver;
import org.springframework.web.server.session.WebSessionIdResolver;

import lombok.extern.slf4j.Slf4j;

@Configuration
@EnableRedisWebSession
@Slf4j
public class WebSessionConfiguration {
	@Bean
	public WebSessionIdResolver cookieSerializer() {
		log.error("CookieWebSessionIdResolver");
		CookieWebSessionIdResolver serializer = new CookieWebSessionIdResolver();
		serializer.setCookieName("RCFPSSESSION");
		return serializer;
	}
	
	@Bean
	public LettuceConnectionFactory redisConnectionFactory() {
	    RedisStandaloneConfiguration configuration = new RedisStandaloneConfiguration();
	    configuration.setHostName("njcfsapp-vd2");
	    configuration.setPort(6379);
		
		return new LettuceConnectionFactory(configuration);
	}

	////////////////////////////////////////////////////////
	//These are completely commented out...
	//Replaced by Spring Reactive Redis Session.
	//Keeping temporarily until proven not needed.
	//////////////////////////////////////////////////////
    //
	// Requires useage of @EnableSpringWebSession up above
	// 
	//	@Bean
	//	//public ReactiveSessionRepository<? extends Session> reactiveSessionRepository() {
	//	public ReactiveSessionRepository<? extends Session> reactiveSessionRepository() {
	//    	log.error("reactiveSessionRepository");
	//    	IndexedCollection<CPSMapSession> sessions = new ConcurrentIndexedCollection<CPSMapSession>(DiskPersistence.onPrimaryKeyInFile(CPSMapSession.Session_ID, new File("sessions.dat")));
	//
	//    	return new CPSReactiveMapSessionRepository( sessions );
	//    }
}
