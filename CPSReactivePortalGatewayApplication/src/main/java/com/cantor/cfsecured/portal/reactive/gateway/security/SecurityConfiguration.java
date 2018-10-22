package com.cantor.cfsecured.portal.reactive.gateway.security;

import java.net.URI;
import java.util.Collections;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.ReactiveAuthenticationManager;
import org.springframework.security.authentication.ReactiveAuthenticationManagerAdapter;
import org.springframework.security.config.web.server.SecurityWebFiltersOrder;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.server.DefaultServerRedirectStrategy;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.authentication.RedirectServerAuthenticationEntryPoint;
import org.springframework.security.web.server.context.WebSessionServerSecurityContextRepository;
import org.springframework.security.web.server.util.matcher.ServerWebExchangeMatchers;
import org.springframework.util.Assert;
import org.springframework.web.server.ServerWebExchange;

import com.cantor.cfsecured.portal.reactive.gateway.ldap.CustomActiveDirectoryAuthenticationManager;
import com.cantor.cfsecured.portal.reactive.gateway.webfilter.AuthenticationHeadersWebFilter;

import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Configuration
@ConfigurationProperties(prefix = "cpsportal.security")
//@Validated
@Slf4j
public class SecurityConfiguration {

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
               	.pathMatchers("/logout").permitAll()
               	.pathMatchers("/login").permitAll()
               	.pathMatchers("/favicon.ico").permitAll()
               	.pathMatchers("/css/**").hasAuthority("ROLE_CSS")
               	.anyExchange().hasRole("USER")
  				.and()
  			/*.exceptionHandling()
	  		    .accessDeniedHandler((exchange, exception) -> Mono.error(exception))
	  		    .and()*/
	  		.requestCache()
	  			.and()
  		    .formLogin()
	  			.loginPage("/portal-core/auth/local/login.html")
	  			.authenticationEntryPoint(getRedirectServerAuthenticationEntryPointForWill("/portal-core/auth/local/login.html"))
  				//.loginPage("/portal-core/auth/local/index.html")
	  			.requiresAuthenticationMatcher(ServerWebExchangeMatchers.pathMatchers(HttpMethod.POST, "/portal-core/auth/local/login"))
	  			.securityContextRepository(new WebSessionServerSecurityContextRepository())
	  			.and()
	  		.logout()
	  			.requiresLogout(ServerWebExchangeMatchers.pathMatchers(HttpMethod.POST, "/portal-core/auth/logout"))
	  			.and()
	  		.httpBasic().disable()
	  		.addFilterAt(new AuthenticationHeadersWebFilter(), SecurityWebFiltersOrder.LAST)
	  		.build();
        //@formatter:on
	}

	// https://github.com/spring-projects/spring-security/issues/5565
	// Reactive Spring Security does not use an AuthenticationProvider. You can create a Bean of type ReactiveAuthenticationManager instead.
	@Bean
	ReactiveAuthenticationManager authManager(CustomActiveDirectoryAuthenticationManager adAm) throws Exception {
		// executes authenticationManager.authenticate() on the Schedulers.elastic() scheduler
		return new ReactiveAuthenticationManagerAdapter(
			new ProviderManager( 
				Collections.singletonList(adAm)
			)
		);
	}
	
	private RedirectServerAuthenticationEntryPoint getRedirectServerAuthenticationEntryPointForWill(String loginPage) {
		RedirectServerAuthenticationEntryPoint red = new RedirectServerAuthenticationEntryPoint(loginPage);
		red.setRedirectStrategy(new ServerRedirectStrategyForWill());
		return red;
	}
	
	private class ServerRedirectStrategyForWill extends DefaultServerRedirectStrategy {
		@Override
		public Mono<Void> sendRedirect(ServerWebExchange exchange, URI location) {
			Assert.notNull(exchange, "exchange cannot be null");
			Assert.notNull(location, "location cannot be null");
			HttpHeaders h = exchange.getRequest().getHeaders();

			for( MediaType m : h.getAccept() ) {
				if(m.includes(MediaType.TEXT_HTML) || 
						m.includes(MediaType.APPLICATION_XHTML_XML)) {
					log.error("MediaType {} on URL {} is login page compatible",m,exchange.getRequest().getURI());
					
					return super.sendRedirect(exchange, location);
				}
			}

			return Mono.fromRunnable(() -> {
				log.error("Request {} is NOT login page compatible",exchange.getRequest().getURI());
				exchange.getResponse().setStatusCode(HttpStatus.FORBIDDEN);
			});
		}
	}
}
