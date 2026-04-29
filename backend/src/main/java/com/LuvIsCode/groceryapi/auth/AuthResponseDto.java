package com.LuvIsCode.groceryapi.auth;

public record AuthResponseDto(
	boolean success,
	AuthenticatedPrincipalDto user
) {

	public static AuthResponseDto success(AuthenticatedPrincipalDto user) {
		return new AuthResponseDto(true, user);
	}
}
