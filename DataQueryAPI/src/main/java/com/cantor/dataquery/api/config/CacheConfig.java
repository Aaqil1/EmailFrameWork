package com.cantor.dataquery.api.config;

import java.util.concurrent.TimeUnit;

import com.cantor.dataquery.api.constants.AppConstants;
import com.google.common.cache.CacheBuilder;

import lombok.extern.slf4j.Slf4j;

import org.springframework.cache.Cache;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.guava.GuavaCache;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableCaching
@Slf4j
public class CacheConfig {
	public static final String VIEW_PARAMS_MAP = AppConstants.VIEW_PARAMS_MAP;

	@Bean
	public Cache cacheDataServers() {
		return new GuavaCache(VIEW_PARAMS_MAP,
				CacheBuilder.newBuilder().expireAfterWrite(AppConstants.CACHE_EXPIRATION_TIME, TimeUnit.MINUTES).build()
				);
	}

}
