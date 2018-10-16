package com.cantor.dataquery.api.config;

import java.util.Arrays;
import java.util.concurrent.TimeUnit;

import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.guava.GuavaCache;
import org.springframework.cache.support.SimpleCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.cantor.dataquery.api.constants.AppConstants;
import com.google.common.cache.CacheBuilder;

import lombok.extern.slf4j.Slf4j;

@Configuration
@EnableCaching
@Slf4j
public class CacheConfig {
	public static final String VIEW_PARAMS_MAP = AppConstants.VIEW_PARAMS_MAP;

	@Bean
	public CacheManager cacheManager() {
		SimpleCacheManager simpleCacheManager = new SimpleCacheManager();
		GuavaCache viewParamsMapCache = new GuavaCache(VIEW_PARAMS_MAP, CacheBuilder.newBuilder()
				.expireAfterWrite(AppConstants.CACHE_EXPIRATION_TIME, TimeUnit.MINUTES).build());
		simpleCacheManager.setCaches(Arrays.asList(viewParamsMapCache));

		return simpleCacheManager;

	}

}
