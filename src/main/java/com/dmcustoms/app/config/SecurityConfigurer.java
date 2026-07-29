package com.dmcustoms.app.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfigurer {

	@Bean
	@Profile({"dev", "test"})
	SecurityFilterChain securityFilterChainTest(HttpSecurity http) {
		return http
				.authorizeHttpRequests(auth -> auth
						.requestMatchers("/h2-console/**").permitAll()
						.requestMatchers(HttpMethod.GET, "/api/customer/search").permitAll()
						.requestMatchers(HttpMethod.POST, "/api/customer/book").permitAll()
						.anyRequest().authenticated())
				.csrf(csrf -> csrf.disable())
				.headers(headers -> headers
		            .frameOptions(frameOptions -> frameOptions.sameOrigin())
		        )
				.build();
	}
	
	@Bean
	@Profile("prod")
	SecurityFilterChain securityFilterChainProd(HttpSecurity http) {
		return http
				.authorizeHttpRequests(auth -> auth
						.requestMatchers(HttpMethod.GET, "/api/customer/search").permitAll()
						.requestMatchers(HttpMethod.POST, "/api/customer/book").permitAll()
						.anyRequest().authenticated())
				.csrf(csrf -> csrf.disable())
				.build();
	}
	
}
