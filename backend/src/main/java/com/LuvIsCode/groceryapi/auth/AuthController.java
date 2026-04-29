package com.LuvIsCode.groceryapi.auth;

import jakarta.validation.Valid;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
public class AuthController {

	private final AuthService authService;
	private final JwtUtil jwtUtil;
	private final CookieUtil cookieUtil;

	public AuthController(AuthService authService, JwtUtil jwtUtil, CookieUtil cookieUtil) {
		this.authService = authService;
		this.jwtUtil = jwtUtil;
		this.cookieUtil = cookieUtil;
	}

	@PostMapping("/user/login")
	public ResponseEntity<?> loginUser(@Valid @RequestBody AuthRequestDto request) {
		try {
			AuthenticatedPrincipalDto user = authService.loginUser(request);
			String token = jwtUtil.generateToken(user.id(), user.email(), "USER", user.name());

			return ResponseEntity.ok()
				.header(HttpHeaders.SET_COOKIE, cookieUtil.createAuthCookie(CookieUtil.USER_COOKIE_NAME, token).toString())
				.body(AuthResponseDto.success(user));
		}
		catch (ResponseStatusException exception) {
			return unauthorizedWithClearedCookie(CookieUtil.USER_COOKIE_NAME);
		}
	}

	@PostMapping("/seller/login")
	public ResponseEntity<?> loginSeller(@Valid @RequestBody AuthRequestDto request) {
		try {
			AuthenticatedPrincipalDto seller = authService.loginSeller(request);
			String token = jwtUtil.generateToken(seller.id(), seller.email(), "SELLER", seller.name());

			return ResponseEntity.ok()
				.header(
					HttpHeaders.SET_COOKIE,
					cookieUtil.createAuthCookie(CookieUtil.SELLER_COOKIE_NAME, token).toString()
				)
				.body(AuthResponseDto.success(seller));
		}
		catch (ResponseStatusException exception) {
			return unauthorizedWithClearedCookie(CookieUtil.SELLER_COOKIE_NAME);
		}
	}

	private ResponseEntity<UnauthorizedLoginResponse> unauthorizedWithClearedCookie(String cookieName) {
		return ResponseEntity.status(401)
			.header(HttpHeaders.SET_COOKIE, cookieUtil.createExpiredCookie(cookieName).toString())
			.body(new UnauthorizedLoginResponse(false, "not authorized"));
	}

	private record UnauthorizedLoginResponse(boolean success, String message) {
	}
}
