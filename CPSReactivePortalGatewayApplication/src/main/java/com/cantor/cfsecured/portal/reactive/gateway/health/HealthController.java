package com.cantor.cfsecured.portal.reactive.gateway.health;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.annotation.Secured;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.server.ServerWebExchange;

@Controller
public class HealthController {
	@RequestMapping("/health/**")
	@Secured("permitAll")
	@ResponseBody
	public String health(ServerWebExchange exch) {

		// TODO - might be a good idea to actually check the
		// health of the app...
		exch.getResponse().setStatusCode(HttpStatus.OK);
		return "HEALTHY";
	}

}
