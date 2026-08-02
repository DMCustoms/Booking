package com.dmcustoms.app.jwt.filter;

import java.io.IOException;
import java.util.Map;

import org.jspecify.annotations.Nullable;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AbstractAuthenticationProcessingFilter;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;

import com.dmcustoms.app.dto.CredentialsDTO;
import com.dmcustoms.app.dto.ErrorResponseDTO;
import com.dmcustoms.app.dto.TokenDTO;
import com.dmcustoms.app.jwt.core.Token;
import com.dmcustoms.app.jwt.factory.AccessTokenFactory;
import com.dmcustoms.app.jwt.factory.RefreshTokenFactory;
import com.dmcustoms.app.jwt.serializer.AccessTokenSerializer;
import com.dmcustoms.app.jwt.serializer.RefreshTokenSerializer;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Slf4j
public class LoginFilter extends AbstractAuthenticationProcessingFilter {
	
	private final RefreshTokenFactory refreshTokenFactory = new RefreshTokenFactory();
	
	private final AccessTokenFactory accessTokenFactory = new AccessTokenFactory();
	
	private final RefreshTokenSerializer refreshTokenSerializer;
	
	private final AccessTokenSerializer accessTokenSerializer;
	
	private final ObjectMapper objectMapper = new ObjectMapper();
	
	public LoginFilter(RefreshTokenSerializer refreshTokenSerializer, AccessTokenSerializer accessTokenSerializer, AuthenticationManager authenticationManager) {
		super(PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.POST, "/api/auth/login"));
		this.refreshTokenSerializer = refreshTokenSerializer;
		this.accessTokenSerializer = accessTokenSerializer;
		setAuthenticationManager(authenticationManager);
	}

	@Override
	public @Nullable Authentication attemptAuthentication(HttpServletRequest request, HttpServletResponse response)
			throws AuthenticationException, IOException, ServletException {
		if (request.getContentType() == null || !request.getContentType().contains(MediaType.APPLICATION_JSON_VALUE)) {
			throw new AuthenticationServiceException("Authentication content type must be application/json");
		}
		CredentialsDTO credentialsDTO;
		try {
			credentialsDTO = objectMapper.readValue(request.getInputStream(), CredentialsDTO.class);
		} catch (JacksonException e) {
			throw new AuthenticationServiceException("Exception while parsing json");
		}
		UsernamePasswordAuthenticationToken authRequest = new UsernamePasswordAuthenticationToken(credentialsDTO.email(), credentialsDTO.password());
		return this.getAuthenticationManager().authenticate(authRequest);
	}

	@Override
	protected void successfulAuthentication(HttpServletRequest request, HttpServletResponse response, FilterChain chain,
			Authentication authResult) throws IOException, ServletException {
		Token refreshToken = this.refreshTokenFactory.apply(authResult);
		Token accessToken = this.accessTokenFactory.apply(refreshToken);
		response.setStatus(HttpServletResponse.SC_OK);
		response.setContentType(MediaType.APPLICATION_JSON_VALUE);
		this.objectMapper.writeValue(response.getWriter(), new TokenDTO(
				this.accessTokenSerializer.apply(accessToken), accessToken.getExpiresAt().toString(),
				this.refreshTokenSerializer.apply(refreshToken), refreshToken.getExpiresAt().toString()));
		return;
	}

	@Override
	protected void unsuccessfulAuthentication(HttpServletRequest request, HttpServletResponse response,
			AuthenticationException failed) throws IOException, ServletException {
		ErrorResponseDTO errorResponse = new ErrorResponseDTO(HttpStatus.UNAUTHORIZED.value(), "Authorization failed", Map.of("Message", failed.getMessage()));
		response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        this.objectMapper.writeValue(response.getWriter(), errorResponse);
		return;
	}

}






























