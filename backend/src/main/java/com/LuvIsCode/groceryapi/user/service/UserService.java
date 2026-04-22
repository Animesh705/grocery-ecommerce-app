package com.LuvIsCode.groceryapi.user.service;

import java.util.HashMap;

import com.LuvIsCode.groceryapi.user.User;
import com.LuvIsCode.groceryapi.user.UserRepository;
import com.LuvIsCode.groceryapi.user.dto.RegisterUserResponseDto;
import com.LuvIsCode.groceryapi.user.dto.RegisteredUserDto;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UserService {

	private final UserRepository userRepository;

	public UserService(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	public RegisterUserResponseDto register(RegisterUserCommand command) {
		String normalizedEmail = command.getEmail().trim().toLowerCase();
		if (userRepository.findByEmail(normalizedEmail).isPresent()) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
		}

		User user = new User();
		user.setName(command.getName().trim());
		user.setEmail(normalizedEmail);
		user.setPassword(command.getPassword());
		user.setCartItems(new HashMap<>());

		return RegisterUserResponseDto.success(RegisteredUserDto.from(userRepository.save(user)));
	}
}
