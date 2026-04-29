package com.LuvIsCode.groceryapi.exception;

import java.util.Map;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record ApiErrorResponse(
	boolean success,
	String message,
	Map<String, String> errors
) {

	public static ApiErrorResponse of(String message, Map<String, String> errors) {
		return new ApiErrorResponse(false, message, errors);
	}
}
