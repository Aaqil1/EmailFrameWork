package com.cantor.cfsecured.portal.reactive.gateway.threadpools;

import java.util.concurrent.Executors;

import javax.validation.constraints.NotBlank;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import lombok.Data;
import reactor.core.scheduler.Scheduler;
import reactor.core.scheduler.Schedulers;

@Configuration
@ConfigurationProperties(prefix = "cpsportal.schedulers")
@Data
public class ThreadPoolConfigurations {
	
	@NotBlank
	private int ldap_scheduler_size;
	
	@Bean("ldapScheduler")
	public Scheduler ldapScheduler() {
	    return Schedulers.fromExecutor(Executors.newFixedThreadPool(ldap_scheduler_size));
	}
}
