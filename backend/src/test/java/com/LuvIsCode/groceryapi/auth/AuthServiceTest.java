package com.LuvIsCode.groceryapi.auth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.lang.reflect.Proxy;
import java.util.Optional;

import com.LuvIsCode.groceryapi.user.User;
import com.LuvIsCode.groceryapi.user.UserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

class AuthServiceTest {

	private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

	private UserRepository userRepository;
	private User storedUser;
	private AuthService authService;

	@BeforeEach
	void setUp() {
		userRepository = (UserRepository) Proxy.newProxyInstance(
			UserRepository.class.getClassLoader(),
			new Class<?>[] {UserRepository.class},
			(proxy, method, args) -> {
				if ("findByEmail".equals(method.getName()) || "findByEmailIgnoreCase".equals(method.getName())) {
					String email = (String) args[0];
					if (storedUser != null && storedUser.getEmail() != null
						&& storedUser.getEmail().equalsIgnoreCase(email)) {
						return Optional.of(storedUser);
					}
					return Optional.empty();
				}

				Class<?> returnType = method.getReturnType();
				if (returnType.equals(boolean.class)) {
					return false;
				}
				if (returnType.equals(long.class)) {
					return 0L;
				}
				return null;
			}
		);

		SellerProperties sellerProperties = new SellerProperties();
		sellerProperties.setEmail("admin@groceryapp.com");
		sellerProperties.setPassword("admin@123");
		authService = new AuthService(userRepository, passwordEncoder, sellerProperties);
	}

	@Test
	void loginUserReturnsAuthenticatedUserWhenPasswordMatches() {
		storedUser = new User();
		storedUser.setId("user-1");
		storedUser.setEmail("user@groceryapp.com");
		storedUser.setName("Animesh");
		storedUser.setPassword(passwordEncoder.encode("secret123"));

		AuthRequestDto request = new AuthRequestDto();
		request.setEmail("user@groceryapp.com");
		request.setPassword("secret123");

		AuthenticatedPrincipalDto response = authService.loginUser(request);

		assertEquals("user-1", response.id());
		assertEquals("user@groceryapp.com", response.email());
		assertEquals("Animesh", response.name());
	}

	@Test
	void loginUserMatchesEmailIgnoringCase() {
		storedUser = new User();
		storedUser.setId("user-1");
		storedUser.setEmail("User@GroceryApp.com");
		storedUser.setName("Animesh");
		storedUser.setPassword(passwordEncoder.encode("secret123"));

		AuthRequestDto request = new AuthRequestDto();
		request.setEmail("user@groceryapp.com");
		request.setPassword("secret123");

		AuthenticatedPrincipalDto response = authService.loginUser(request);

		assertEquals("user-1", response.id());
		assertEquals("User@GroceryApp.com", response.email());
	}

	@Test
	void loginUserThrowsUnauthorizedWhenPasswordDoesNotMatch() {
		storedUser = new User();
		storedUser.setId("user-1");
		storedUser.setEmail("user@groceryapp.com");
		storedUser.setName("Animesh");
		storedUser.setPassword(passwordEncoder.encode("secret123"));

		AuthRequestDto request = new AuthRequestDto();
		request.setEmail("user@groceryapp.com");
		request.setPassword("wrong-password");

		ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> authService.loginUser(request));

		assertEquals(401, exception.getStatusCode().value());
		assertEquals("not authorized", exception.getReason());
	}

	@Test
	void loginSellerReturnsConfiguredSeller() {
		AuthRequestDto request = new AuthRequestDto();
		request.setEmail("admin@groceryapp.com");
		request.setPassword("admin@123");

		AuthenticatedPrincipalDto response = authService.loginSeller(request);

		assertEquals("seller-admin", response.id());
		assertEquals("admin@groceryapp.com", response.email());
		assertEquals("Seller Admin", response.name());
	}
}
