package com.cantor.cfsecured.portal.reactive.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.scheduling.annotation.EnableScheduling;

import lombok.extern.slf4j.Slf4j;

@EnableDiscoveryClient
@SpringBootApplication
@EnableScheduling
@Slf4j
public class CPSReactivePortalGatewayApplication {
	public static void main(String[] args) {
		if(System.getProperty("reactor.netty.http.server.accessLogEnabled") == null) {
			log.debug("reactor.netty.http.server.accessLogEnabled changed to TRUE");
			System.setProperty("reactor.netty.http.server.accessLogEnabled","true");
		}
		SpringApplication.run(CPSReactivePortalGatewayApplication.class, args);
	}
}