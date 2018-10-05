package com.cantor.cfsecured.portal.reactive.gateway.router;

import java.net.URI;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RequestPredicates;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;

@Configuration
public class StaticRouterFunctions {

	@Bean
	RouterFunction<ServerResponse> loginFunction() {
		return RouterFunctions.route(RequestPredicates.GET("/login"), req ->
			ServerResponse.temporaryRedirect(URI.create("/portal-core/auth/local/login.html")).build());
	}

	
	@Bean
	RouterFunction<ServerResponse> logoutFunction() {
		return RouterFunctions.route(RequestPredicates.GET("/logout"), req ->
			ServerResponse.temporaryRedirect(URI.create("/portal-core/auth/logout")).build());
	}
}
