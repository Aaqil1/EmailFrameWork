package com.cantor.cfsecured.portal.reactive.gateway.webfilter;

import java.util.UUID;

import org.springframework.core.annotation.Order;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;

import com.cantor.cfsecured.portal.reactive.gateway.constants.CPSPortalConstants;
import com.cantor.cfsecured.portal.reactive.gateway.user.CPSPortalAnonymousUser;
import com.cantor.cfsecured.portal.reactive.gateway.user.CPSPortalUser;
import com.cantor.cfsecured.portal.reactive.gateway.utils.CPSPortalUtils;

import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

//explicitly added in security config. dont declare as @Component here.
//@Component

@Slf4j
@Order(10)
public class AuthenticationHeadersWebFilter implements WebFilter {
	
	private final CPSPortalAnonymousUser anon = CPSPortalAnonymousUser.builder().build();
	
	@Override
	public Mono<Void> filter(ServerWebExchange serverWebExchange, WebFilterChain webFilterChain) {

		log.debug("AuthenticationHeadersWebFilter = {} {}",
				serverWebExchange.getRequest().getURI().toString(),
				serverWebExchange.getRequest().getHeaders().get(CPSPortalConstants.Header_RequestId));
		
		ServerHttpRequest.Builder mutate = serverWebExchange.getRequest().mutate();

		return serverWebExchange.getPrincipal()
				.switchIfEmpty(
						Mono.just(
								//UUID.randomUUID() is probably overkill?
							new AnonymousAuthenticationToken(UUID.randomUUID().toString(),anon,anon.getAuthorities())
				)).map(principal -> {
			log.debug("Mapping Principal...{}",principal);
			if (principal instanceof Authentication) {
	            Authentication authentication = (Authentication) principal;
	            Object principal1 = authentication.getPrincipal();
	            if (principal1 instanceof CPSPortalUser) {
	            	CPSPortalUser user = (CPSPortalUser) principal1;
	            	log.debug("Mapping Principal TYPE CPSPortalUser");
	                mutate.header(CPSPortalConstants.Header_LoginId, CPSPortalUtils.stripNonAscii(user.getUsername()))
					.header(CPSPortalConstants.Header_UserFirstName, CPSPortalUtils.stripNonAscii(user.getFirstName()))
					.header(CPSPortalConstants.Header_UserLastName, CPSPortalUtils.stripNonAscii(user.getLastName()))
					.header(CPSPortalConstants.Header_UserEmail, CPSPortalUtils.stripNonAscii(user.getEmailAddress()))
					.header(CPSPortalConstants.Header_UserTelephoneNum, CPSPortalUtils.stripNonAscii(user.getTelephoneNum()))
					.header(CPSPortalConstants.Header_UserWorkTitle, CPSPortalUtils.stripNonAscii(user.getWorkTitle()))
					.header(CPSPortalConstants.Header_UserCountry, CPSPortalUtils.stripNonAscii(user.getCountry()))
					.header(CPSPortalConstants.Header_UserStreetAddr, CPSPortalUtils.stripNonAscii(user.getStreetAddr()))
					.header(CPSPortalConstants.Header_UserCompanyName, CPSPortalUtils.stripNonAscii(user.getCompanyName()));
	            } else if (principal1 instanceof CPSPortalAnonymousUser) {
	            	UserDetails user = (UserDetails) principal1;
	            	mutate.header(CPSPortalConstants.Header_LoginId, CPSPortalUtils.stripNonAscii(user.getUsername()));
	            } else if (principal1 instanceof UserDetails) {
	            	UserDetails user = (UserDetails) principal1;
	            	log.error("Principal not a CPSPortalUser!  Setting {} only = {}",CPSPortalConstants.Header_LoginId, user.getUsername());
	            	mutate.header(CPSPortalConstants.Header_LoginId, CPSPortalUtils.stripNonAscii(user.getUsername()));
	            } else {
	            	log.error("No clue what this Authentication is.  Continuing. {}",principal1);
	            }
	            log.debug("Done adding headers");
	        }
	        return mutate;
	    }).flatMap(builder -> webFilterChain.filter(serverWebExchange.mutate().request(builder.build()).build()));
	}	
}
