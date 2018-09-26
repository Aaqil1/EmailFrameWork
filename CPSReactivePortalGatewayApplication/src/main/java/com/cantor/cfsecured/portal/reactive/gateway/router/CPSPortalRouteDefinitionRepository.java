package com.cantor.cfsecured.portal.reactive.gateway.router;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.cloud.gateway.route.RouteDefinition;
import org.springframework.cloud.gateway.support.NotFoundException;
import org.springframework.context.ApplicationEventPublisher;

import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

//
// IN PROGRESS
// IN PROGRESS
// IN PROGRESS
// IN PROGRESS
// IN PROGRESS
//
// inspired by InMemoryRouteDefinitionRepository
//

//@Component
@Slf4j
public class CPSPortalRouteDefinitionRepository { // implements RouteDefinitionRepository, ApplicationEventPublisherAware {
	
	private ApplicationEventPublisher publisher;
	
	private final Map<String, RouteDefinition> routes = Collections.synchronizedMap(new LinkedHashMap<String, RouteDefinition>());
	
	// TODO Implement Refresh
	public CPSPortalRouteDefinitionRepository() {
		log.error("CREATING CPSPortalRouteDefinitionRepository");
	}
	
	//@Override
	public Flux<RouteDefinition> getRouteDefinitions() {
		return Flux.fromIterable(routes.values());
	}

	//@Override
	public Mono<Void> save(Mono<RouteDefinition> route) {
		log.error("CPSPortalRouteDefinitionRepository.save() was called.  Why?");
		return route.flatMap( r -> {
			routes.put(r.getId(), r);
			return Mono.empty();
		});
		//this.publisher.publishEvent(new RefreshRoutesEvent(this));
	}

	//@Override
	public Mono<Void> delete(Mono<String> routeId) {
		log.error("CPSPortalRouteDefinitionRepository.delete() was called.  Why?");
		return routeId.flatMap(id -> {
			if (routes.containsKey(id)) {
				routes.remove(id);
				return Mono.empty();
			}
			return Mono.error(new NotFoundException("RouteDefinition not found: "+routeId));
		});
		//this.publisher.publishEvent(new RefreshRoutesEvent(this));
	}

	//@Override
	public void setApplicationEventPublisher(ApplicationEventPublisher publisher) {
		this.publisher = publisher;
	}
}
