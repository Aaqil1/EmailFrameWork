package com.cantor.cfsecured.portal.reactive.gateway.webfilter;

import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;

import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

/** WebFlux does not have WelcomePage support.  This is a workaround to make us act a little
 * like a web-server.
 * 
 *  Inspiration = https://stackoverflow.com/questions/45147280/spring-webflux-how-to-forward-to-index-html-to-serve-static-content
 *  
 *  Issue Tracker = https://github.com/spring-projects/spring-boot/issues/9785
 *  
 * @author eg71525
 *
 */
@Component
@Slf4j
public class LoginPageWorkaroundWebFilter implements WebFilter {
	
	
	@Override
	public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
		String path = exchange.getRequest().getURI().getPath();
		if (exchange.getRequest().getURI().getPath().equals("/portal-core/auth/local/")) {
			log.info("Assuming URL needs to be rewritten to include index.html - {}", path);
			return chain.filter(
					exchange.mutate().request(exchange.getRequest().mutate().path(path+"/index.html").build()).build());
		}

		return chain.filter(exchange);
	}
}
