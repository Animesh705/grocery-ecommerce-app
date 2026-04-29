package com.LuvIsCode.groceryapi.auth;

import com.fasterxml.jackson.annotation.JsonProperty;

public record AuthenticatedPrincipalDto(
	@JsonProperty("_id")
	String id,
	String email,
	String name
) {
}
