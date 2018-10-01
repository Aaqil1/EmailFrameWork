package com.cantor.cfsecured.portal.reactive.gateway.session;

import java.util.ArrayList;
import java.util.List;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

import org.apache.commons.lang3.builder.ReflectionToStringBuilder;
import org.apache.commons.lang3.math.NumberUtils;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.data.redis.connection.RedisPassword;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.session.data.redis.config.annotation.web.server.EnableRedisWebSession;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.server.session.CookieWebSessionIdResolver;
import org.springframework.web.server.session.WebSessionIdResolver;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.extern.slf4j.Slf4j;

@Profile("!default")
@Configuration
@ConfigurationProperties(prefix = "cpsportal.websession")
@EnableRedisWebSession( maxInactiveIntervalInSeconds = 43200 ) //12hr
@Slf4j
@Validated
public class WebSessionConfiguration {
	
	@ToString
	@Data
	@Validated
	public static final class Redis {
		@Pattern(regexp = "standalone|cluster|sentinel", flags = Pattern.Flag.CASE_INSENSITIVE)
		private String type;

		// TODO - change to InetAddress or something and validate on creation?
		@NotEmpty
		private List<String> host_and_port = new ArrayList<String>();

		@Min(0) @Max(16)
		private int database;
		
		@ToString.Exclude
		private String password;
	}
	
	@Getter
	private final Redis redis = new Redis();
	
	@Size(max = 20, min = 4) // ensure uniqueness but not too much.
	@Getter @Setter
	private String cookie_name;
	
	@Bean
	public WebSessionIdResolver cookieSerializer() {
		CookieWebSessionIdResolver serializer = new CookieWebSessionIdResolver();
		serializer.setCookieName(cookie_name);
		//serializer.addCookieInitializer() //available in 5.1! 
		return serializer;
	}
	
	@Bean
	public LettuceConnectionFactory redisConnectionFactory() {
	    RedisStandaloneConfiguration configuration = null;
	    switch(redis.type) {
	    case "standalone":
	    	configuration = new RedisStandaloneConfiguration();
	    	break;
	    case "cluster":
	    case "sentinel":
	    	throw new IllegalArgumentException("redis type not supported (yet): "+redis.type);
	    }
	    
	    //for( String hp : redis.host_and_port ) {
	    //	String[] result = StringUtils.tokenizeToStringArray(hp, ":");
	    	String[] result = StringUtils.tokenizeToStringArray(redis.host_and_port.get(0), ":");
	    	configuration.setHostName(result[0]);
	    	configuration.setPort(NumberUtils.createInteger(result[1]));
	    //}
	    configuration.setDatabase(redis.database);
	    configuration.setPassword(RedisPassword.of(redis.password));
	    
		log.info("Redis Configuration = {}",ReflectionToStringBuilder.toString(configuration));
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
