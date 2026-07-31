package com.dmcustoms.app.jwt.core;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.access.ExceptionTranslationFilter;
import org.springframework.security.web.authentication.AuthenticationFilter;
import org.springframework.security.web.authentication.preauth.PreAuthenticatedAuthenticationProvider;

import com.dmcustoms.app.jwt.filter.LoginFilter;
import com.dmcustoms.app.jwt.filter.LogoutFilter;
import com.dmcustoms.app.jwt.filter.RefreshTokenFilter;
import com.dmcustoms.app.jwt.serializer.AccessTokenDeserializer;
import com.dmcustoms.app.jwt.serializer.AccessTokenSerializer;
import com.dmcustoms.app.jwt.serializer.RefreshTokenDeserializer;
import com.dmcustoms.app.jwt.serializer.RefreshTokenSerializer;
import com.dmcustoms.app.repository.DeactivatedTokenRepository;
import com.dmcustoms.app.repository.UserRepository;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class JwtAuthenticationConfigurer extends AbstractHttpConfigurer<JwtAuthenticationConfigurer, HttpSecurity> {

	private final RefreshTokenSerializer refreshTokenSerializer;
	
	private final RefreshTokenDeserializer refreshTokenDeserializer;
	
	private final AccessTokenSerializer accessTokenSerializer;
	
	private final AccessTokenDeserializer accessTokenDeserializer;
	
	private final DeactivatedTokenRepository deactivatedTokenRepository;
	
	private final UserRepository userRepository;
	
	private final AuthenticationManager authenticationManager;
	
	@Override
	public void configure(HttpSecurity builder) {
		LoginFilter loginFilter = new LoginFilter(refreshTokenSerializer, accessTokenSerializer, authenticationManager);
		AuthenticationFilter authenticationFilter = new AuthenticationFilter(
				(AuthenticationManager) builder.getSharedObject(AuthenticationManager.class), 
				new JwtAuthenticationConverter(this.accessTokenDeserializer, this.refreshTokenDeserializer));
		authenticationFilter.setSuccessHandler((request, response, authentication) -> {});
		authenticationFilter.setFailureHandler((request, response, exception) ->  response.sendError(HttpServletResponse.SC_FORBIDDEN));
		PreAuthenticatedAuthenticationProvider preAuthenticatedAuthenticationProvider = new PreAuthenticatedAuthenticationProvider();
		preAuthenticatedAuthenticationProvider.setPreAuthenticatedUserDetailsService(
				new TokenAuthenticationUserDetailsService(this.deactivatedTokenRepository, this.userRepository));
		RefreshTokenFilter refreshTokenFilter = new RefreshTokenFilter(accessTokenSerializer);
		LogoutFilter logoutFilter = new LogoutFilter(deactivatedTokenRepository);
		builder.addFilterBefore(loginFilter, ExceptionTranslationFilter.class)
				.addFilterBefore(authenticationFilter, ExceptionTranslationFilter.class)
				.addFilterAfter(refreshTokenFilter, ExceptionTranslationFilter.class)
				.addFilterAfter(logoutFilter, ExceptionTranslationFilter.class)
				.authenticationProvider(preAuthenticatedAuthenticationProvider);
	}

}
