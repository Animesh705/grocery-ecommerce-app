package com.LuvIsCode.groceryapi.controller;

import com.LuvIsCode.groceryapi.user.dto.RegisterUserRequestDto;
import com.LuvIsCode.groceryapi.user.dto.RegisterUserResponseDto;
import com.LuvIsCode.groceryapi.user.service.RegisterUserCommand;
import com.LuvIsCode.groceryapi.user.service.UserService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class UserController {

	private final UserService userService;

	public UserController(UserService userService) {
		this.userService = userService;
	}

	@PostMapping("/register")
	@ResponseStatus(HttpStatus.CREATED)
	public RegisterUserResponseDto register(@Valid @RequestBody RegisterUserRequestDto request) {
		RegisterUserCommand command = new RegisterUserCommand();
		command.setName(request.getName());
		command.setEmail(request.getEmail());
		command.setPassword(request.getPassword());
		return userService.register(command);
	}
}
