package com.LuvIsCode.groceryapi.user.service;

import java.util.HashMap;

import com.LuvIsCode.groceryapi.user.User;
import com.LuvIsCode.groceryapi.user.UserRepository;
import com.LuvIsCode.groceryapi.user.dto.RegisterUserResponseDto;
import com.LuvIsCode.groceryapi.user.dto.RegisteredUserDto;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UserService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;

	public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
	}

	public RegisterUserResponseDto register(RegisterUserCommand command) {
		String normalizedEmail = command.getEmail().trim().toLowerCase();
		if (userRepository.findByEmailIgnoreCase(normalizedEmail).isPresent()) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
		}

		User user = new User();
		user.setName(command.getName().trim());
		user.setEmail(normalizedEmail);
		user.setPassword(passwordEncoder.encode(command.getPassword()));
		user.setCartItems(new HashMap<>());

		return RegisterUserResponseDto.success(RegisteredUserDto.from(userRepository.save(user)));
	}
}
