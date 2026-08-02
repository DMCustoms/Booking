package com.dmcustoms.app.config;

import java.text.ParseException;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;

import com.dmcustoms.app.jwt.core.JwtAuthenticationConfigurer;
import com.dmcustoms.app.jwt.serializer.AccessTokenDeserializer;
import com.dmcustoms.app.jwt.serializer.AccessTokenSerializer;
import com.dmcustoms.app.jwt.serializer.RefreshTokenDeserializer;
import com.dmcustoms.app.jwt.serializer.RefreshTokenSerializer;
import com.dmcustoms.app.repository.DeactivatedTokenRepository;
import com.dmcustoms.app.repository.UserRepository;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.crypto.DirectDecrypter;
import com.nimbusds.jose.crypto.DirectEncrypter;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jose.jwk.OctetSequenceKey;

@Configuration
@EnableWebSecurity
public class SecurityConfigurer {
	
	@Bean
	JwtAuthenticationConfigurer jwtAuthenticationConfigurer(@Value("${app.jwt.secret.access}") String accessTokenKey,
			@Value("${app.jwt.secret.refresh}") String refreshTokenKey, 
			DeactivatedTokenRepository deactivatedTokenRepository, UserRepository userRepository, AuthenticationManager authenticationManager)
				throws JOSEException, ParseException {
		return new JwtAuthenticationConfigurer(
				new RefreshTokenSerializer(new DirectEncrypter(OctetSequenceKey.parse(refreshTokenKey))), 
				new RefreshTokenDeserializer(new DirectDecrypter(OctetSequenceKey.parse(refreshTokenKey))), 
				new AccessTokenSerializer(new MACSigner(OctetSequenceKey.parse(accessTokenKey))), 
				new AccessTokenDeserializer(new MACVerifier(OctetSequenceKey.parse(accessTokenKey))), 
				deactivatedTokenRepository, userRepository, authenticationManager);
	}
	
	@Bean
	AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
		return authenticationConfiguration.getAuthenticationManager();
	}
	
	@Bean
	PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}
	
	@Bean
	UserDetailsService userDetailsService(UserRepository userRepository) {
		return email -> {
			return userRepository.findUserByEmail(email).orElseThrow(() -> 
				new UsernameNotFoundException("User with email " + email + " not found")
			);
		};
	}

	@Bean
	@Profile("dev")
	SecurityFilterChain securityFilterChainTest(HttpSecurity http, JwtAuthenticationConfigurer jwtAuthenticationConfigurer) {
		return http
				.with(jwtAuthenticationConfigurer, Customizer.withDefaults())
				.sessionManagement(sessionManagement -> sessionManagement.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				.authorizeHttpRequests(auth -> auth
						.requestMatchers("/h2-console/**").permitAll()
						.requestMatchers(HttpMethod.GET, "/api/customer/search").permitAll()
						.requestMatchers(HttpMethod.POST, "/api/customer/book").permitAll()
						.requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()
						.requestMatchers(HttpMethod.POST, "/api/auth/refresh").authenticated()
						.requestMatchers(HttpMethod.POST, "/api/auth/logout").authenticated()
						.requestMatchers(HttpMethod.GET, "/api/admin/bookings").hasRole("ADMIN")
						.requestMatchers(HttpMethod.PATCH, "/api/admin/change").hasRole("ADMIN")
						.anyRequest().denyAll())
				.csrf(csrf -> csrf.disable())
				.headers(headers -> headers
		            .frameOptions(frameOptions -> frameOptions.sameOrigin())
		        )
				.cors(cors -> cors.configurationSource(request -> {
					CorsConfiguration config = new CorsConfiguration();
					config.setAllowedOriginPatterns(List.of("*"));
					config.setAllowedMethods(List.of("*"));
					config.setAllowedHeaders(List.of("*"));
					config.setAllowCredentials(true);
					return config;
					
				}))
				.build();
	}
	
	@Bean
	@Profile({"prod", "test"})
	SecurityFilterChain securityFilterChainProd(HttpSecurity http, JwtAuthenticationConfigurer jwtAuthenticationConfigurer) {
		return http
				.with(jwtAuthenticationConfigurer, Customizer.withDefaults())
				.sessionManagement(sessionManagement -> sessionManagement.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				.authorizeHttpRequests(auth -> auth
						.requestMatchers(HttpMethod.GET, "/api/customer/search").permitAll()
						.requestMatchers(HttpMethod.POST, "/api/customer/book").permitAll()
						.requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()
						.requestMatchers(HttpMethod.POST, "/api/auth/refresh").authenticated()
						.requestMatchers(HttpMethod.POST, "/api/auth/logout").authenticated()
						.requestMatchers(HttpMethod.GET, "/api/admin/bookings").hasRole("ADMIN")
						.requestMatchers(HttpMethod.PATCH, "/api/admin/change").hasRole("ADMIN")
						.anyRequest().denyAll())
				.csrf(csrf -> csrf.disable())
				.build();
	}
	
}
