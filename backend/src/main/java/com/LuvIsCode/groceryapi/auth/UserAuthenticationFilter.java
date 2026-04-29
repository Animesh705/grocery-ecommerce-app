package com.LuvIsCode.groceryapi.auth;

import java.io.IOException;
import java.util.List;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import io.jsonwebtoken.Claims;

@Component
public class UserAuthenticationFilter extends OncePerRequestFilter {

	private final JwtUtil jwtUtil;
	private final CookieUtil cookieUtil;

	public UserAuthenticationFilter(JwtUtil jwtUtil, CookieUtil cookieUtil) {
		this.jwtUtil = jwtUtil;
		this.cookieUtil = cookieUtil;
	}

	@Override
	protected void doFilterInternal(
		HttpServletRequest request,
		HttpServletResponse response,
		FilterChain filterChain
	) throws ServletException, IOException {
		if (SecurityContextHolder.getContext().getAuthentication() != null) {
			filterChain.doFilter(request, response);
			return;
		}

		String token = cookieUtil.extractCookieValue(request, CookieUtil.USER_COOKIE_NAME);
		if (token != null && jwtUtil.validateToken(token)) {
			Claims claims = jwtUtil.parseClaims(token);
			if ("USER".equals(claims.get("role", String.class))) {
				UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
					claims.getSubject(),
					null,
					List.of(new SimpleGrantedAuthority("ROLE_USER"))
				);
				SecurityContextHolder.getContext().setAuthentication(authentication);
			}
		}

		filterChain.doFilter(request, response);
	}

	@Override
	protected boolean shouldNotFilter(HttpServletRequest request) {
		return SellerRoutes.PROTECTED_ROUTES.contains(request.getServletPath());
	}
}
