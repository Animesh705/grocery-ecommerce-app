package com.LuvIsCode.groceryapi.auth;

import java.util.Set;

public final class SellerRoutes {

	public static final Set<String> PROTECTED_ROUTES = Set.of(
		"/api/seller/is-auth",
		"/api/seller/products",
		"/api/seller/product/add",
		"/api/product/add",
		"/api/product/stock",
		"/api/order/seller"
	);

	private SellerRoutes() {
	}
}
