package com.LuvIsCode.groceryapi.exception;

import java.util.Map;

public record ApiErrorResponse(
	boolean success,
	String message,
	Map<String, String> errors
) {

	public static ApiErrorResponse of(String message, Map<String, String> errors) {
		return new ApiErrorResponse(false, message, errors);
	}
}
