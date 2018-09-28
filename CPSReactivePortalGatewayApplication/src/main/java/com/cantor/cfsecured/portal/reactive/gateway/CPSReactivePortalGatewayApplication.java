package com.cantor.cfsecured.portal.reactive.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class CPSReactivePortalGatewayApplication {
	public static void main(String[] args) {
		SpringApplication.run(CPSReactivePortalGatewayApplication.class, args);
	}
}