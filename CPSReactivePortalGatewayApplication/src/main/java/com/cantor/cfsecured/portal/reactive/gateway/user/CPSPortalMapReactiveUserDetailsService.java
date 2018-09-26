package com.cantor.cfsecured.portal.reactive.gateway.user;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.ReactiveUserDetailsService;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

import com.cantor.cfsecured.portal.reactive.gateway.ldap.LdapSearchService;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;

import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Component
@Slf4j
//Inspiration from Spring MapReactiveUserDetailsService
//
// makes a semi-non-blocking service out of LDAP or DB.
// 
public class CPSPortalMapReactiveUserDetailsService  implements ReactiveUserDetailsService, UserDetailsService  {
	private LoadingCache<String, UserDetails> users;
	
	@Autowired
	private LdapSearchService adLdapSearch;

	public CPSPortalMapReactiveUserDetailsService() {
		this.users = null;
	}
	
	public CPSPortalMapReactiveUserDetailsService(LoadingCache<String, UserDetails> loadingCache) {
		this.users = loadingCache;
	}

	@Override
	public Mono<UserDetails> findByUsername(String username) {
		return Mono.fromCallable(() -> {
			return loadUserByUsername(username);
		}).subscribeOn(Schedulers.elastic()).publishOn(Schedulers.parallel());
	}

	private static String getKey(String username) {
		return username.toLowerCase();
	}

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		String key = getKey(username);
		UserDetails result = null;
		try {
			result = getCache().get(key);
		} catch (ExecutionException e) {
			log.error(e.toString(),e);
		} catch (UsernameNotFoundException unfe) {
			log.error(unfe.toString());
		}
		return result;
	}
	
	private LoadingCache<String,UserDetails> getCache() {
		if( this.users == null ) {
			synchronized(this) {
				if( this.users == null ) {
					this.users = CacheBuilder.newBuilder()
			        		.maximumSize(1000)
			            	.expireAfterWrite(2, TimeUnit.MINUTES)
			            	.build(new CacheLoader<String, UserDetails>() {
			            		public UserDetails load(String key) throws Exception {
			            			log.info("Loading Cache key {}", key);
			            			UserDetails ud = adLdapSearch.getCPSPortalUserByUserPrincipalName(key);
			            			if(ud == null) {
			            				log.error("User/key {} not found in AD", key);
			            				throw new UsernameNotFoundException(key);  // TODO?
			            			}
			            			log.info("Loaded User AD/LDAP Details: {}",ud);
			            			return ud;
			      	             }
			            	});
				}
			}
		}
		return this.users;
		
	}
}
