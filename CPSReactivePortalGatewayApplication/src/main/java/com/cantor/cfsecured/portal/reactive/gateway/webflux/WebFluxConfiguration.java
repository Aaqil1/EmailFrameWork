package com.cantor.cfsecured.portal.reactive.gateway.webflux;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;

import org.apache.commons.lang3.StringUtils;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.reactive.config.EnableWebFlux;
import org.springframework.web.reactive.config.WebFluxConfigurer;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;

import lombok.Data;

@Configuration
@ConfigurationProperties(prefix = "cpsportal.webflux")
@EnableWebFlux
@Data
@Validated
public class WebFluxConfiguration implements WebFluxConfigurer {

	@NotBlank
	private String resource_path;
	
	@Pattern(regexp = "classpath|filesystem", flags = Pattern.Flag.CASE_INSENSITIVE)
	private String resource_path_type;


	@Bean
	RouterFunction<ServerResponse> staticResourceRouter(){
		if( StringUtils.equals(resource_path_type,"classpath")) {
			return RouterFunctions.resources("/**", new ClassPathResource(resource_path));
		} else if( StringUtils.equals(resource_path_type,"filesystem")) {
			return RouterFunctions.resources("/**", new FileSystemResource(resource_path));
		}
		throw new IllegalArgumentException("Invalid resource_path_type "+resource_path_type);
	}
}
