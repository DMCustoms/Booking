package com.dmcustoms.app.jwt.filter;

import java.io.IOException;
import java.nio.file.AccessDeniedException;
import java.util.Date;

import org.springframework.http.HttpMethod;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.web.authentication.preauth.PreAuthenticatedAuthenticationToken;
import org.springframework.security.web.context.RequestAttributeSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

import com.dmcustoms.app.entity.DeactivatedToken;
import com.dmcustoms.app.entity.User;
import com.dmcustoms.app.jwt.types.JwtAuthorities;
import com.dmcustoms.app.repository.DeactivatedTokenRepository;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
public class LogoutFilter extends OncePerRequestFilter {
	
	private final RequestMatcher requestMatcher = PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.POST, "/api/auth/logout");
	
	private final SecurityContextRepository securityContextRepository = new RequestAttributeSecurityContextRepository();
	
	private final DeactivatedTokenRepository deactivatedTokenRepository;

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		if (requestMatcher.matches(request)) {
			SecurityContext securityContext = this.securityContextRepository.loadDeferredContext(request).get();
			Authentication authentication = securityContext != null ? securityContext.getAuthentication() : null;
			if (authentication != null && authentication instanceof PreAuthenticatedAuthenticationToken
					&& authentication.getPrincipal() instanceof User user
					&& user.getToken().getAuthorities().contains(JwtAuthorities.JWT_LOGOUT)) {
				deactivatedTokenRepository.save(new DeactivatedToken(user.getToken().getId(), Date.from(user.getToken().getExpiresAt())));
				return;
			}
			log.error("Caused issue in LogoutFilter.class");
			throw new AccessDeniedException("Caused issue in LogoutFilter.class");
		}
		filterChain.doFilter(request, response);
	}

}
