package com.cantor.cfsecured.portal.reactive.gateway.threadpools;

import javax.validation.constraints.Min;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.validation.annotation.Validated;

import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

@Configuration
@ConfigurationProperties(prefix = "cpsportal.schedulers")
@Validated
@Slf4j
public class SchedulerConfigurations {
	
	@Min(1)
	@Getter
	@Setter
	private int threadpool_task_scheduler_size = 20;

	@Bean
	public ThreadPoolTaskScheduler taskScheduler() {
		log.debug("ThreadPoolTaskScheduler pool size {}",threadpool_task_scheduler_size);
		ThreadPoolTaskScheduler threadPoolTaskScheduler = new ThreadPoolTaskScheduler();
		threadPoolTaskScheduler.setPoolSize(threadpool_task_scheduler_size);
		threadPoolTaskScheduler.setThreadNamePrefix("ThreadPoolTaskScheduler");
		return threadPoolTaskScheduler;
	}
}
