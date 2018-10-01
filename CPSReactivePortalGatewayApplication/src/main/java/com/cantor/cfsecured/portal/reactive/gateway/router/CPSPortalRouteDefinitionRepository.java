package com.cantor.cfsecured.portal.reactive.gateway.router;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import javax.annotation.PostConstruct;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.cloud.gateway.event.RefreshRoutesEvent;
import org.springframework.cloud.gateway.filter.FilterDefinition;
import org.springframework.cloud.gateway.handler.predicate.PredicateDefinition;
import org.springframework.cloud.gateway.route.RouteDefinition;
import org.springframework.cloud.gateway.route.RouteDefinitionRepository;
import org.springframework.cloud.gateway.support.NotFoundException;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.ApplicationEventPublisherAware;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

// inspired by InMemoryRouteDefinitionRepository
//
// Refactor/cleanup at some point.

@Component
@Slf4j
public class CPSPortalRouteDefinitionRepository implements RouteDefinitionRepository, ApplicationEventPublisherAware {
	
	private ApplicationEventPublisher applicationEventPublisher;
	
	private Map<String, RouteDefinition> routes;

	private final String loadFiltersSql = "select * from filter_definition";
	
	private final String loadPredicatesSql = "select * from predicate_definition";
	
	private final String loadRoutesSql = ""
			+ "select r.route_id, r.route_uri_and_pred, r.route_order, 'filter' arg_type, rf.filter_id id, rf.filter_order ordering\r\n" + 
			"from route_definition r, route_filters rf\r\n" + 
			"where rf.filter_order >= 0 and r.route_order >= 0\r\n" + 
			"and r.route_id=rf.route_id \r\n" + 
			"UNION\r\n" + 
			"select r.route_id, r.route_uri_and_pred, r.route_order, 'filter' arg_type, rf.filter_id id, rf.filter_order ordering\r\n" + 
			"from route_definition r, route_filters rf\r\n" + 
			"where rf.filter_order >= 0 and r.route_order >= 0\r\n" + 
			"and rf.route_id='*' AND NOT EXISTS (select 1 from route_filters ff where ff.route_id=r.route_id and ff.filter_id=rf.filter_id and ff.filter_order < 0 )\r\n" + 
			"UNION\r\n" + 
			"select r.route_id, r.route_uri_and_pred, r.route_order, 'predicate' arg_type, rp.pred_id id, rp.pred_order ordering\r\n" + 
			"from route_definition r, route_predicates rp\r\n" + 
			"where rp.pred_order >= 0 and r.route_order >= 0\r\n" + 
			"and r.route_id=rp.route_id \r\n" + 
			"UNION\r\n" + 
			"select r.route_id, r.route_uri_and_pred, r.route_order, 'predicate' arg_type, rp.pred_id id, rp.pred_order ordering\r\n" + 
			"from route_definition r, route_predicates rp\r\n" + 
			"where rp.pred_order >= 0 and r.route_order >= 0\r\n" + 
			"and r.route_id=rp.route_id \r\n" + 
			"and rp.route_id='*' AND NOT EXISTS (select 1 from route_predicates pp where pp.route_id=r.route_id and pp.pred_id=rp.pred_id and rp.pred_order < 0 ) \r\n" + 
			"order by route_order, route_id, arg_type, ordering, id";			
	
	@Autowired
	@Qualifier("PortalProxyJdbcTemplate")
	protected JdbcTemplate jdbcTemplate;

	@Override
	public void setApplicationEventPublisher(ApplicationEventPublisher applicationEventPublisher) {
		this.applicationEventPublisher = applicationEventPublisher;
	}
	
	public CPSPortalRouteDefinitionRepository() { 
		log.debug("New CPSPortalRouteDefinitionRepository");
	}
	
	@Override
	public Flux<RouteDefinition> getRouteDefinitions() {
		return Flux.fromIterable(routes.values());
	}

	@Override
	public Mono<Void> save(Mono<RouteDefinition> route) {
		log.error("CPSPortalRouteDefinitionRepository.save() was called.  Why?");
		return route.flatMap( r -> {
			routes.put(r.getId(), r);
			this.applicationEventPublisher.publishEvent(new RefreshRoutesEvent(this));
			return Mono.empty();
		});
		
	}

	@Override
	public Mono<Void> delete(Mono<String> routeId) {
		log.error("CPSPortalRouteDefinitionRepository.delete() was called.  Why?");
		return routeId.flatMap(id -> {
			if (routes.containsKey(id)) {
				routes.remove(id);
				this.applicationEventPublisher.publishEvent(new RefreshRoutesEvent(this));
				return Mono.empty();
			}
			return Mono.error(new NotFoundException("RouteDefinition not found: "+routeId));
		});
		
	}
	
	@Scheduled( fixedDelayString = "${cpsportal.router.routes-refresh-interval-seconds}000", initialDelayString="${cpsportal.router.routes-refresh-interval-seconds}000" ) 
	@PostConstruct
	private void load() {
		try {
			log.info("Loading new routes and associated filters/predicates.");
			
			Map<String, FilterDefinition> filters = jdbcTemplate.query(loadFiltersSql, new ResultSetExtractor<Map<String,FilterDefinition>>(){
			    @Override
			    public Map<String,FilterDefinition> extractData(ResultSet rs) throws SQLException,DataAccessException {
			        Map<String,FilterDefinition> mapRet= new ConcurrentHashMap<String,FilterDefinition>();
			        while(rs.next() ) {
				        String filterDef = rs.getString("filter_name") + ( StringUtils.isNotEmpty(rs.getString("filter_args")) ? "="+rs.getString("filter_args") : "" );
			        	mapRet.put(rs.getString("filter_id"), new FilterDefinition(filterDef));
			        }
			        return mapRet;
			    }
			});
	
			Map<String, PredicateDefinition> predicates = jdbcTemplate.query(loadPredicatesSql, new ResultSetExtractor<Map<String,PredicateDefinition>>(){
			    @Override
			    public Map<String,PredicateDefinition> extractData(ResultSet rs) throws SQLException,DataAccessException {
			        Map<String,PredicateDefinition> mapRet= new ConcurrentHashMap<String,PredicateDefinition>();
			        while(rs.next() ) {
				        String filterDef = rs.getString("pred_name") + ( StringUtils.isNotEmpty(rs.getString("pred_args")) ? "="+rs.getString("pred_args") : "" );
			        	mapRet.put(rs.getString("pred_id"), new PredicateDefinition(filterDef));
			        }
			        return mapRet;
			    }
			});
			
			Map<String,RouteDefinition> r = jdbcTemplate.query(loadRoutesSql, new ResultSetExtractor<Map<String,RouteDefinition>>(){
			    @Override
			    public Map<String,RouteDefinition> extractData(ResultSet rs) throws SQLException,DataAccessException {
			        Map<String,RouteDefinition> mapRet= new ConcurrentHashMap<String,RouteDefinition>();
			        while(rs.next()){
			        	String routeId = rs.getString("route_id");
			        	RouteDefinition r = mapRet.get(routeId);
			        	if( r == null ) {
			        		String uri = rs.getString("route_uri_and_pred");
			        		String def = routeId+"="+uri;
			        		r = new RouteDefinition(def);
			        		mapRet.put(routeId, r);
			        	}
			        	
			        	String argtype = rs.getString("arg_type"); 
			        	switch(argtype) {
			        	case "predicate":
			        		PredicateDefinition pd = predicates.get(rs.getString("id"));
			        		r.getPredicates().add(pd);
			        		break;
			        	case "filter":
			        		FilterDefinition fd = filters.get(rs.getString("id"));
			        		r.getFilters().add(fd);
			        		break;
			        	default:
			        		throw new IllegalArgumentException("Unknown arg_type "+argtype);
			        	}
			        }
			        return mapRet;
			    }
			});
			
			if( r.isEmpty() ) {
				log.error("Ignoring empty routes in load() and silently using existing ones");
				return;
			}
			log.info("Setting RouteDefinitions = {}", r);
			this.routes = r;
		} finally {
			// even publish on failures
			log.debug("Publishing RefreshRoutesEvent event");
			this.applicationEventPublisher.publishEvent(new RefreshRoutesEvent(this));
		}
	}

}
