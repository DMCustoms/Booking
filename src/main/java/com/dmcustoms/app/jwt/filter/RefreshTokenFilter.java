package com.dmcustoms.app.jwt.filter;

import java.io.IOException;
import java.nio.file.AccessDeniedException;

import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.web.authentication.preauth.PreAuthenticatedAuthenticationToken;
import org.springframework.security.web.context.RequestAttributeSecurityContextRepository;

import com.dmcustoms.app.dto.AccessTokenDTO;
import com.dmcustoms.app.entity.User;
import com.dmcustoms.app.jwt.core.Token;
import com.dmcustoms.app.jwt.factory.AccessTokenFactory;
import com.dmcustoms.app.jwt.serializer.AccessTokenSerializer;
import com.dmcustoms.app.jwt.types.JwtAuthorities;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@RequiredArgsConstructor
public class RefreshTokenFilter extends OncePerRequestFilter {
	
	private final RequestMatcher requestMatcher = PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.POST, "/api/auth/refresh");
	
	private final SecurityContextRepository securityContextRepository = new RequestAttributeSecurityContextRepository();

	private final AccessTokenFactory accessTokenFactory = new AccessTokenFactory();

	private final AccessTokenSerializer accessTokenSerializer;

	private final ObjectMapper objectMapper = new ObjectMapper();

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		if (requestMatcher.matches(request)) {
			SecurityContext securityContext = this.securityContextRepository.loadDeferredContext(request).get();
			Authentication authentication = securityContext != null ? securityContext.getAuthentication() : null;
			if (authentication != null && authentication instanceof PreAuthenticatedAuthenticationToken
					&& authentication.getPrincipal() instanceof User user
					&& user.getToken().getAuthorities().contains(JwtAuthorities.JWT_REFRESH)) {
				Token accessToken = this.accessTokenFactory.apply(user.getToken());
				response.setStatus(HttpServletResponse.SC_OK);
				response.setContentType(MediaType.APPLICATION_JSON_VALUE);
				this.objectMapper.writeValue(response.getWriter(),
						new AccessTokenDTO(this.accessTokenSerializer.apply(accessToken),
								accessToken.getExpiresAt().toString()));
				return;
			}
			log.error("Caused issue in RefreshTokenFilter.class");
			throw new AccessDeniedException("Caused issue in RefreshTokenFilter.class");
		}
		filterChain.doFilter(request, response);
	}

}
