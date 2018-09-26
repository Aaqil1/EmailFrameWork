package com.cantor.cfsecured.portal.reactive.gateway.security;

import java.util.Collection;
import java.util.Collections;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.ReactiveAuthenticationManager;
import org.springframework.security.authentication.ReactiveAuthenticationManagerAdapter;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.web.server.SecurityWebFiltersOrder;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.context.WebSessionServerSecurityContextRepository;
import org.springframework.security.web.server.util.matcher.ServerWebExchangeMatchers;

import com.cantor.cfsecured.portal.reactive.gateway.ldap.CantorADLdapService;
import com.cantor.cfsecured.portal.reactive.gateway.user.CPSPortalMapReactiveUserDetailsService;
import com.cantor.cfsecured.portal.reactive.gateway.user.CPSPortalUser;
import com.cantor.cfsecured.portal.reactive.gateway.webfilter.AuthenticationHeadersWebFilter;

import lombok.extern.slf4j.Slf4j;

@Configuration
@Slf4j
public class SecurityConfiguration {

	@Autowired
	private CantorADLdapService adLdap;

	@Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
	
	@Bean
	SecurityWebFilterChain springWebFilterChain(ServerHttpSecurity http) throws Exception {
		//@formatter:off
		return http
   		  	.csrf().disable()
            .headers()
               	.hsts().disable().and()
            .authorizeExchange()
  				.pathMatchers("/health/**","/actuator/health/**").permitAll()
               	.pathMatchers("/portal-core/public/**").permitAll()
               	.pathMatchers("/portal-core/auth/**").permitAll()
               	.pathMatchers("/favicon.ico").permitAll()
  				.anyExchange().authenticated()
  				.and()
  			/*.exceptionHandling()
	  		    .accessDeniedHandler((exchange, exception) -> Mono.error(exception))
	  		    .and()*/
	  		.requestCache()
	  			.and()
  		    .formLogin()
	  			.loginPage("/portal-core/auth/local/login.html")
	  			.requiresAuthenticationMatcher(ServerWebExchangeMatchers.pathMatchers(HttpMethod.POST, "/portal-core/auth/login"))
	  			.securityContextRepository(new WebSessionServerSecurityContextRepository())
	  			.and()
	  		.logout()
	  			.requiresLogout(ServerWebExchangeMatchers.pathMatchers(HttpMethod.GET, "/portal-core/auth/logout"))
	  			.and()
	  		.httpBasic().disable()
	  		.addFilterAt(new AuthenticationHeadersWebFilter(), SecurityWebFiltersOrder.LAST)
	  		.build();
        //@formatter:on
	}

	@Bean
	ReactiveAuthenticationManager authManager(CPSPortalMapReactiveUserDetailsService cpsUDS) throws Exception {
		// executes authenticationManager.authenticate() on the Schedulers.elastic() scheduler
		return new ReactiveAuthenticationManagerAdapter(new CustomActiveDirectoryAuthenticationManager(cpsUDS));
	}
    
	public class CustomActiveDirectoryAuthenticationManager implements AuthenticationManager{
		UserDetailsService uds;
		
		CustomActiveDirectoryAuthenticationManager(UserDetailsService uds) {
			this.uds = uds;
		}
		
	    @Override
	    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
	        String username = authentication.getName();  // EMAIL ADDRESS
	        String password = authentication.getCredentials().toString();
	        log.info("Authenticating: {}",username);

	        // lookup the user first in LDAP because the entered email address needs to be searched across
	        // multiple attributes
	        CPSPortalUser ud = (CPSPortalUser) this.uds.loadUserByUsername(username);
	        
	        // actually login with the proper userPrincipalName attribute value, as thats required by AS
	        boolean success = adLdap.bindAsUser(ud.getUserPrincipalName(),password);
	        log.info("Authentication success: {}",success);
	        if(!success) {
	        	throw new BadCredentialsException("Bad Credentials for: "+username);
	        }

	        // TODO - Entitlements Integration goes here.
	        GrantedAuthority ga = new SimpleGrantedAuthority("ROLE_USER");
	        return new UsernamePasswordAuthenticationToken(ud, password, (Collection<GrantedAuthority>) Collections.singleton(ga));
	    }

	}
}
