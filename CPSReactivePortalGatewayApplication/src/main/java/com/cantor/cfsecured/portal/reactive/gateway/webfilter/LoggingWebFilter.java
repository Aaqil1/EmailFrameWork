package com.cantor.cfsecured.portal.reactive.gateway.webfilter;

import org.apache.commons.lang3.StringUtils;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;

import com.cantor.cfsecured.portal.reactive.gateway.constants.CPSPortalConstants;

import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

//TODO 
// 1. break this up and write to a separate output
//    right now, only is invoked on routed requests.  not failures, etc.
// 2. Clean up the DoNotLog crap.

@Component
@Order(Ordered.LOWEST_PRECEDENCE) // want to catch all enhanced headers being sent to backend.
@Slf4j
public class LoggingWebFilter implements WebFilter {

	public static final String DoNotLog_Attribute = "LoggingWebFilter.Do_Not_Log";

	@Override
	public Mono<Void> filter(ServerWebExchange serverWebExchange, WebFilterChain webFilterChain) {
		log.debug("LoggingWebFilter = {} {}", serverWebExchange.getRequest().getURI().toString(),
				serverWebExchange.getRequest().getHeaders().get(CPSPortalConstants.Header_RequestId));

		decideFilter(serverWebExchange);
		logRequestDetails(serverWebExchange);

		return webFilterChain.filter(serverWebExchange)
				.doAfterSuccessOrError((r, t) -> logResponseDetails(serverWebExchange));
	}

	protected static void decideFilter(ServerWebExchange serverWebExchange) {
		// TODO cleanup
		if (StringUtils.startsWith(serverWebExchange.getRequest().getURI().getPath(), "/health")) {
			serverWebExchange.getAttributes().put(DoNotLog_Attribute, DoNotLog_Attribute);
		}
	}

	protected static void logResponseDetails(ServerWebExchange serverWebExchange) {
		if (serverWebExchange.getAttribute(DoNotLog_Attribute) == null) {
			log.info("Response Code {} -> {}",
					serverWebExchange.getRequest().getHeaders().get(CPSPortalConstants.Header_RequestId),
					serverWebExchange.getResponse().getStatusCode());

			for (String attr : serverWebExchange.getAttributes().keySet()) {
				log.debug("RESPONSE ATTRIBUTE INFO {} -> \"{}\" {}",
						serverWebExchange.getRequest().getHeaders().get(CPSPortalConstants.Header_RequestId), attr,
						serverWebExchange.getAttributes().get(attr));
			}

			for (String header : serverWebExchange.getResponse().getHeaders().keySet()) {
				log.info("Response Header {} -> {} {}",
						serverWebExchange.getResponse().getHeaders().get(CPSPortalConstants.Header_RequestId), header,
						serverWebExchange.getResponse().getHeaders().get(header));
			}
			
			//response cookies
			for (String att : serverWebExchange.getResponse().getCookies().keySet()) {
				log.info("Response Cookies {} -> \"{}\" {}",
						serverWebExchange.getResponse().getHeaders().get(CPSPortalConstants.Header_RequestId), att,
						serverWebExchange.getResponse().getCookies().get(att));
			}
		}
	}

	protected static void logRequestDetails(ServerWebExchange serverWebExchange) {
		if (serverWebExchange.getAttribute(DoNotLog_Attribute) == null) {
			log.info("Request Details {} -> {} {}",
					serverWebExchange.getRequest().getHeaders().get(CPSPortalConstants.Header_RequestId),
					serverWebExchange.getRequest().getMethodValue(), serverWebExchange.getRequest().getURI());
			// sslinfo sessionid
			log.info("Required SslInfo {} -> {}",
					serverWebExchange.getRequest().getHeaders().get(CPSPortalConstants.Header_RequestId),
					serverWebExchange.getRequest().getSslInfo().getSessionId());
			// query parameters
			if (serverWebExchange.getRequest().getQueryParams().size() > 0) {
				for (String attr : serverWebExchange.getRequest().getQueryParams().keySet()) {
					log.info("Required Query Params {} -> \"{}\" {}",
							serverWebExchange.getRequest().getHeaders().get(CPSPortalConstants.Header_RequestId), attr,
							serverWebExchange.getRequest().getQueryParams().get(attr));
				}
			}
			// remote address
			log.info("Request Remote Address {} -> {}",
					serverWebExchange.getRequest().getHeaders().get(CPSPortalConstants.Header_RequestId),
					serverWebExchange.getRequest().getRemoteAddress().toString());

			for (String attr : serverWebExchange.getAttributes().keySet()) {
				log.debug("REQUEST ATTRIBUTE INFO {} -> \"{}\" {}",
						serverWebExchange.getRequest().getHeaders().get(CPSPortalConstants.Header_RequestId), attr,
						serverWebExchange.getAttributes().get(attr));
			}

			for (String header : serverWebExchange.getRequest().getHeaders().keySet()) {
				log.info("Request Header {} -> {} {}",
						serverWebExchange.getRequest().getHeaders().get(CPSPortalConstants.Header_RequestId), header,
						serverWebExchange.getRequest().getHeaders().get(header));
			}
		}
	}

}
