package com.LuvIsCode.groceryapi.user.dto;

import com.LuvIsCode.groceryapi.user.User;
import com.fasterxml.jackson.annotation.JsonProperty;

public record RegisteredUserDto(
	@JsonProperty("_id")
	String id,
	String email,
	String name
) {

	public static RegisteredUserDto from(User user) {
		return new RegisteredUserDto(user.getId(), user.getEmail(), user.getName());
	}
}
