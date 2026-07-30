package com.dmcustoms.app.jwt.factory;

import java.time.Duration;
import java.time.Instant;
import java.util.Arrays;
import java.util.UUID;
import java.util.function.Function;

import org.springframework.security.core.Authentication;

import com.dmcustoms.app.jwt.core.Token;
import com.dmcustoms.app.jwt.types.JwtAuthorities;

public class RefreshTokenFactory implements Function<Authentication, Token> {

	private final Duration ttl = Duration.ofDays(30);
	
	@Override
	public Token apply(Authentication authentication) {
		Instant now = Instant.now();
		return new Token(UUID.randomUUID(), authentication.getName(), Arrays.asList(new JwtAuthorities[] {JwtAuthorities.JWT_REFRESH, JwtAuthorities.JWT_LOGOUT}), now, now.plus(this.ttl));
	}

}
