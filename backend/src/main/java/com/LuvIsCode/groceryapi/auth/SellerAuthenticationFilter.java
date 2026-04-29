package com.LuvIsCode.groceryapi.auth;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import io.jsonwebtoken.Claims;

@Component
public class SellerAuthenticationFilter extends OncePerRequestFilter {

	private final JwtUtil jwtUtil;
	private final CookieUtil cookieUtil;

	public SellerAuthenticationFilter(
		JwtUtil jwtUtil,
		CookieUtil cookieUtil
	) {
		this.jwtUtil = jwtUtil;
		this.cookieUtil = cookieUtil;
	}

	@Override
	protected void doFilterInternal(
		HttpServletRequest request,
		HttpServletResponse response,
		FilterChain filterChain
	) throws ServletException, IOException {
		SellerToken sellerToken = resolveSellerToken(request);
		if (sellerToken == null) {
			filterChain.doFilter(request, response);
			return;
		}

		Claims claims = sellerToken.claims();
		AuthenticatedPrincipalDto seller = new AuthenticatedPrincipalDto(
			claims.getSubject(),
			claims.get("email", String.class),
			claims.get("name", String.class)
		);
		UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
			seller,
			null,
			List.of(new SimpleGrantedAuthority("ROLE_SELLER"))
		);
		SecurityContextHolder.getContext().setAuthentication(authentication);
		response.setHeader(
			HttpHeaders.SET_COOKIE,
			cookieUtil.createAuthCookie(CookieUtil.SELLER_COOKIE_NAME, sellerToken.token()).toString()
		);
		filterChain.doFilter(request, response);
	}

	@Override
	protected boolean shouldNotFilter(HttpServletRequest request) {
		return !SellerRoutes.PROTECTED_ROUTES.contains(request.getServletPath());
	}

	private SellerToken resolveSellerToken(HttpServletRequest request) {
		List<String> tokens = extractSellerTokens(request);
		for (String token : tokens) {
			try {
				Claims claims = jwtUtil.parseClaims(token);
				if ("SELLER".equals(claims.get("role", String.class))) {
					return new SellerToken(token, claims);
				}
			}
			catch (RuntimeException exception) {
				// Try the next credential source before letting Spring Security reject the request.
			}
		}
		return null;
	}

	private List<String> extractSellerTokens(HttpServletRequest request) {
		List<String> tokens = new ArrayList<>();
		String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);
		if (authorization != null && authorization.startsWith("Bearer ")) {
			String bearerToken = authorization.substring(7).trim();
			if (!bearerToken.isBlank()) {
				tokens.add(bearerToken);
			}
		}

		String cookieToken = cookieUtil.extractCookieValue(request, CookieUtil.SELLER_COOKIE_NAME);
		if (cookieToken != null && !cookieToken.isBlank() && !tokens.contains(cookieToken)) {
			tokens.add(cookieToken);
		}

		return tokens;
	}

	private record SellerToken(String token, Claims claims) {
	}
}
