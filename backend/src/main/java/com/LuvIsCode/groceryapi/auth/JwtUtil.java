package com.LuvIsCode.groceryapi.auth;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtUtil {

	private final JwtProperties jwtProperties;
	private final SecretKey secretKey;

	public JwtUtil(JwtProperties jwtProperties) {
		this.jwtProperties = jwtProperties;
		this.secretKey = Keys.hmacShaKeyFor(jwtProperties.getSecret().getBytes(StandardCharsets.UTF_8));
	}

	public String generateToken(String subject, String email, String role, String name) {
		Date now = new Date();
		Date expiry = new Date(now.getTime() + jwtProperties.getExpirationMillis());

		return Jwts.builder()
			.subject(subject)
			.claim("email", email)
			.claim("role", role)
			.claim("name", name)
			.issuedAt(now)
			.expiration(expiry)
			.signWith(secretKey)
			.compact();
	}

	public boolean validateToken(String token) {
		try {
			parseClaims(token);
			return true;
		}
		catch (RuntimeException exception) {
			return false;
		}
	}

	public Claims parseClaims(String token) {
		return Jwts.parser()
			.verifyWith(secretKey)
			.build()
			.parseSignedClaims(token)
			.getPayload();
	}
}
