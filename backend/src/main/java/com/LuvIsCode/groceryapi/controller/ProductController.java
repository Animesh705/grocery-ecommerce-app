package com.LuvIsCode.groceryapi.controller;

import com.LuvIsCode.groceryapi.auth.AuthenticatedPrincipalDto;
import com.LuvIsCode.groceryapi.product.dto.AddProductRequestDto;
import com.LuvIsCode.groceryapi.product.dto.AddProductResponseDto;
import com.LuvIsCode.groceryapi.product.service.ProductService;

import jakarta.validation.Valid;

import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/seller")
@PreAuthorize("hasRole('SELLER')")
public class ProductController {

	private final ProductService productService;

	public ProductController(ProductService productService) {
		this.productService = productService;
	}

	@PostMapping(
		value = {"/products", "/product/add"},
		consumes = MediaType.MULTIPART_FORM_DATA_VALUE
	)
	public AddProductResponseDto addProduct(
		@Valid @ModelAttribute AddProductRequestDto request,
		@AuthenticationPrincipal AuthenticatedPrincipalDto seller
	) {
		productService.addProduct(request, seller);
		return AddProductResponseDto.productAdded();
	}
}
