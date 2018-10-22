package com.business.user.service.userdetails;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.circuitbreaker.EnableCircuitBreaker;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestTemplate;

@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
@EnableCircuitBreaker
public class UserDetailsApplication {


    /*
    // Use in case if don't want to use feign client
    // Put URL http://USERREPOSITORYSERVICE into the parameter of "RestTemplate"
    // That's all!!
    // @Autowired
    // RestTemplate restTemplate;
    @LoadBalanced
    @Bean
    RestTemplate restTemplate() {
        return new RestTemplate();
    }
    */

    public static void main(String[] args) {
        SpringApplication.run(UserDetailsApplication.class, args);
    }
}
