package com.LuvIsCode.groceryapi.product.dto;

public record AddProductResponseDto(
	boolean success,
	String message
) {

	public static AddProductResponseDto productAdded() {
		return new AddProductResponseDto(true, "product added");
	}
}
