package com.LuvIsCode.groceryapi.auth;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;

import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

@Component
public class CookieUtil {

	public static final String USER_COOKIE_NAME = "user_token";
	public static final String SELLER_COOKIE_NAME = "seller_token";

	private final JwtProperties jwtProperties;
	private final CookieProperties cookieProperties;

	public CookieUtil(JwtProperties jwtProperties, CookieProperties cookieProperties) {
		this.jwtProperties = jwtProperties;
		this.cookieProperties = cookieProperties;
	}

	public ResponseCookie createAuthCookie(String cookieName, String token) {
		return ResponseCookie.from(cookieName, token)
			.httpOnly(true)
			.secure(cookieProperties.isSecure())
			.path("/")
			.sameSite("Lax")
			.maxAge(jwtProperties.getExpirationMillis() / 1000)
			.build();
	}

	public ResponseCookie createExpiredCookie(String cookieName) {
		return ResponseCookie.from(cookieName, "")
			.httpOnly(true)
			.secure(cookieProperties.isSecure())
			.path("/")
			.sameSite("Lax")
			.maxAge(0)
			.build();
	}

	public String extractCookieValue(HttpServletRequest request, String cookieName) {
		if (request.getCookies() == null) {
			return null;
		}

		for (Cookie cookie : request.getCookies()) {
			if (cookieName.equals(cookie.getName())) {
				return cookie.getValue();
			}
		}

		return null;
	}
}
