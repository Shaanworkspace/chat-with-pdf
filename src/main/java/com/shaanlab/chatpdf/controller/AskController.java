package com.shaanlab.chatpdf.controller;

import com.shaanlab.chatpdf.service.AskService;
import com.shaanlab.chatpdf.service.RAGService;
import com.shaanlab.chatpdf.dto.Answer;
import com.shaanlab.chatpdf.dto.AskRequest;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class AskController {

	private final AskService askService;
	private final RAGService ragService;

	public AskController(AskService askService, RAGService ragService) {
		this.askService = askService;
		this.ragService = ragService;
	}

	@PostMapping("/ask")
	public Answer ask(
			@AuthenticationPrincipal Long userId,
			@RequestBody AskRequest request) {

		Answer answer = askService.ask(userId, request);

		return answer;
	}
}
