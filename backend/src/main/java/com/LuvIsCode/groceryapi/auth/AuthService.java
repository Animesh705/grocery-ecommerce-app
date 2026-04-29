package com.LuvIsCode.groceryapi.auth;

import java.util.Locale;

import com.LuvIsCode.groceryapi.user.User;
import com.LuvIsCode.groceryapi.user.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

	private static final String SELLER_ID = "seller-admin";
	private static final String SELLER_NAME = "Seller Admin";

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final String sellerEmail;
	private final String encodedSellerPassword;

	public AuthService(
		UserRepository userRepository,
		PasswordEncoder passwordEncoder,
		SellerProperties sellerProperties
	) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.sellerEmail = normalizeEmail(sellerProperties.getEmail());
		this.encodedSellerPassword = isBcryptHash(sellerProperties.getPassword())
			? sellerProperties.getPassword()
			: passwordEncoder.encode(sellerProperties.getPassword());
	}

	public AuthenticatedPrincipalDto loginUser(AuthRequestDto request) {
		String normalizedEmail = normalizeEmail(request.getEmail());
		User user = userRepository.findByEmailIgnoreCase(normalizedEmail)
			.orElseThrow(() -> unauthorized());

		if (!passwordMatches(request.getPassword(), user.getPassword())) {
			throw unauthorized();
		}

		return new AuthenticatedPrincipalDto(user.getId(), user.getEmail(), user.getName());
	}

	public AuthenticatedPrincipalDto loginSeller(AuthRequestDto request) {
		String normalizedEmail = normalizeEmail(request.getEmail());
		if (!normalizedEmail.equals(sellerEmail)) {
			throw unauthorized();
		}

		if (!passwordEncoder.matches(request.getPassword(), encodedSellerPassword)) {
			throw unauthorized();
		}

		return new AuthenticatedPrincipalDto(SELLER_ID, normalizedEmail, SELLER_NAME);
	}

	private String normalizeEmail(String email) {
		return email.trim().toLowerCase(Locale.ROOT);
	}

	private boolean passwordMatches(String rawPassword, String storedPassword) {
		if (isBcryptHash(storedPassword)) {
			return passwordEncoder.matches(rawPassword, storedPassword);
		}
		return rawPassword.equals(storedPassword);
	}

	private boolean isBcryptHash(String value) {
		return value != null && value.startsWith("$2");
	}

	private ResponseStatusException unauthorized() {
		return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "not authorized");
	}
}
