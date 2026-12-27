package com.shaanlab.chatpdf.Controller;

import com.shaanlab.chatpdf.Entity.User;
import com.shaanlab.chatpdf.Repository.UserRepository;
import com.shaanlab.chatpdf.Service.AuthService;
import com.shaanlab.chatpdf.Service.JwtService;
import com.shaanlab.chatpdf.dto.AuthRequest;
import com.shaanlab.chatpdf.dto.AuthResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
	private final JwtService jwtService;
	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final AuthService authService;

	@PostMapping("/register")
	public AuthResponse register(@RequestBody AuthRequest request) {

		AuthResponse response = authService.register(request);

		return response;
	}

	@PostMapping("/login")
	public AuthResponse login(@RequestBody AuthRequest request) {

		AuthResponse response = authService.login(request);

		return response;
	}
}
