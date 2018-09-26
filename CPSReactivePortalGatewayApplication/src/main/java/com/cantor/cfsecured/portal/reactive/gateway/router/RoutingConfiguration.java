package com.cantor.cfsecured.portal.reactive.gateway.router;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RoutingConfiguration {
	
	@Bean
	public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
		// @formatter:off
		
		// cheesy workaround while I reverse entineer the RouteDefinitionRepository
		// since no fracking documentation exists for it.
		
		String testing = System.getProperty("testingHost", "http://localhost:12343");
		String css = System.getProperty("cssHost", "http://njcfsapp-vd7.ny.cantor.com:11111");
		String gridapi = System.getProperty("gridApiHost", "http://in-tcs-007:8081");
		String gridui = System.getProperty("gridUIHost", "http://localhost:8502");
				
		return builder.routes()
				.route("testing", r -> r.path("/testing/**")
						.filters(f -> f.preserveHostHeader().secureHeaders()) 
						.uri(testing))
				.route("CSS", r -> r.path("/css/**")
						.filters(f -> f.preserveHostHeader().secureHeaders()) 
						.uri(css))
				.route("GridAPI", r -> r.path("/api/grid/**")
						.filters(f -> f.preserveHostHeader().secureHeaders()) 
						.uri(gridapi))
				.route("GridUI", r -> r.path("/ui/grid/**")
						.filters(f -> f.preserveHostHeader().secureHeaders()) 
						.uri(gridui))
				.build();
		// @formatter:on
	}
	
}
