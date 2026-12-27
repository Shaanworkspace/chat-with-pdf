package com.shaanlab.chatpdf.controller;

import com.shaanlab.chatpdf.service.AskService;
import com.shaanlab.chatpdf.dto.Answer;
import com.shaanlab.chatpdf.dto.AskRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AskController {

	private final AskService askService;

	@PostMapping("/ask")
	public Answer ask(
			@AuthenticationPrincipal Long userId,
			@RequestBody AskRequest request) {

		Answer answer = askService.ask(userId, request);

		return answer;
	}
}
