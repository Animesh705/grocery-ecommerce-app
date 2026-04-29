package com.LuvIsCode.groceryapi.controller;

import com.LuvIsCode.groceryapi.auth.AuthResponseDto;
import com.LuvIsCode.groceryapi.auth.AuthenticatedPrincipalDto;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@PreAuthorize("hasRole('SELLER')")
public class SellerController {

	@GetMapping("/seller/is-auth")
	public AuthResponseDto isSellerAuthenticated(@AuthenticationPrincipal AuthenticatedPrincipalDto seller) {
		return AuthResponseDto.success(seller);
	}

	@PostMapping("/product/add")
	public ProtectedRouteResponse addProduct() {
		return new ProtectedRouteResponse(true, "product added");
	}

	@PostMapping("/product/stock")
	public ProtectedRouteResponse updateProductStock() {
		return new ProtectedRouteResponse(true, "seller authorized");
	}

	@GetMapping("/order/seller")
	public ProtectedRouteResponse getSellerOrders() {
		return new ProtectedRouteResponse(true, "seller authorized");
	}

	private record ProtectedRouteResponse(boolean success, String message) {
	}
}
