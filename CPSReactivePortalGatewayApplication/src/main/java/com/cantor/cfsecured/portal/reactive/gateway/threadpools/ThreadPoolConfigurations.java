package com.cantor.cfsecured.portal.reactive.gateway.threadpools;

import java.util.concurrent.Executors;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import reactor.core.scheduler.Scheduler;
import reactor.core.scheduler.Schedulers;

@Configuration
public class ThreadPoolConfigurations {
	
	@Bean("ldapScheduler")
	public Scheduler ldapScheduler() {
	    return Schedulers.fromExecutor(Executors.newFixedThreadPool(20));
	}

}
