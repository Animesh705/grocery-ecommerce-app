package com.LuvIsCode.groceryapi.user.dto;

public record RegisterUserResponseDto(
	boolean success,
	RegisteredUserDto user
) {

	public static RegisterUserResponseDto success(RegisteredUserDto user) {
		return new RegisterUserResponseDto(true, user);
	}
}
