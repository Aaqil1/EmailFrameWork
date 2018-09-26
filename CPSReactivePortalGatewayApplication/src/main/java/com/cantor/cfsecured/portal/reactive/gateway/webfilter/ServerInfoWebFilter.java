package com.cantor.cfsecured.portal.reactive.gateway.webfilter;

import java.util.Collections;
import java.util.UUID;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;

import com.cantor.cfsecured.portal.reactive.gateway.constants.CPSPortalConstants;

import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

/**
 * Add request ID to all requests to the backend and all responses.
 * Spring Sleuth may be a better choice.  TBD.
 * 
 * @author EG71525
 *
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
@Slf4j
public class ServerInfoWebFilter implements WebFilter {
	@Override
	public Mono<Void> filter(ServerWebExchange serverWebExchange, WebFilterChain webFilterChain) {
		log.debug("Adding Request ID to Request and Response...");
		
		String reqId = UUID.randomUUID().toString(); 

		// request
		ServerHttpRequest req = serverWebExchange.getRequest().mutate()
				.header(CPSPortalConstants.Header_RequestId, reqId).build();

		// response
		serverWebExchange.getResponse().getHeaders().put(CPSPortalConstants.Header_RequestId,
				Collections.singletonList(reqId));

		return webFilterChain.filter( serverWebExchange.mutate().request(req).build() );
	}
}
