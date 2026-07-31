package com.dmcustoms.app.jwt.core;

import org.jspecify.annotations.Nullable;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationConverter;
import org.springframework.security.web.authentication.preauth.PreAuthenticatedAuthenticationToken;

import com.dmcustoms.app.jwt.serializer.AccessTokenDeserializer;
import com.dmcustoms.app.jwt.serializer.RefreshTokenDeserializer;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class JwtAuthenticationConverter implements AuthenticationConverter {
	
	private final AccessTokenDeserializer accessTokenDeserializer;
	
	private final RefreshTokenDeserializer refreshTokenDeserializer;

	@Override
	public @Nullable Authentication convert(HttpServletRequest request) {
		String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);
		if (authorization != null && authorization.startsWith("Bearer ")) {
			String token = authorization.replace("Bearer ", "");
			Token accessToken = this.accessTokenDeserializer.apply(token);
			if (accessToken != null)
				return new PreAuthenticatedAuthenticationToken(accessToken, token);
			Token refreshToken = this.refreshTokenDeserializer.apply(token);
			if (refreshToken != null)
				return new PreAuthenticatedAuthenticationToken(refreshToken, token);
		}
		return null;
	}

}
