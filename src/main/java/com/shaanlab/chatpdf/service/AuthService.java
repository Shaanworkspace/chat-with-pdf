package com.shaanlab.chatpdf.service;

import com.shaanlab.chatpdf.entity.User;
import com.shaanlab.chatpdf.repository.UserRepository;
import com.shaanlab.chatpdf.dto.AuthRequest;
import com.shaanlab.chatpdf.dto.AuthResponse;


import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class AuthService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final JwtService jwtService;

	public AuthResponse register(AuthRequest request) {

		if (request.email() == null || request.email().isBlank()
				|| request.password() == null
				|| request.password().length() < 8) {

			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST,
					"Valid email and minimum 8-character password required");
		}

		if (userRepository.existsByEmail(request.email())) {

			throw new ResponseStatusException(
					HttpStatus.CONFLICT,
					"Email already registered");
		}

		String encodedPassword =
				passwordEncoder.encode(request.password());

		User user = new User(request.email(), encodedPassword);

		User savedUser = userRepository.save(user);

		String token = jwtService.generateToken(
				savedUser.getId().toString());

		return new AuthResponse(token);
	}

	public AuthResponse login(AuthRequest request) {

		User user = userRepository.findByEmail(request.email())
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.UNAUTHORIZED,
						"Invalid credentials"));

		boolean matches = request.password() != null
				&& passwordEncoder.matches(
				request.password(), user.getPassword());

		if (!matches) {

			throw new ResponseStatusException(
					HttpStatus.UNAUTHORIZED,
					"Invalid credentials");
		}

		String token = jwtService.generateToken(
				user.getId().toString());

		return new AuthResponse(token);
	}
}
