package com.shaanlab.chatpdf.controller;

import com.shaanlab.chatpdf.dto.ChatMessageResponse;
import com.shaanlab.chatpdf.dto.ChatSessionResponse;
import com.shaanlab.chatpdf.dto.CreateChatSessionRequest;
import com.shaanlab.chatpdf.dto.UploadResponse;
import com.shaanlab.chatpdf.service.ChatSessionService;
import com.shaanlab.chatpdf.service.DocumentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.security.NoSuchAlgorithmException;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/chats")
public class ChatSessionController {
	private final ChatSessionService chatSessionService;


	@PostMapping("/create")
	@ResponseStatus(HttpStatus.CREATED)
	public ChatSessionResponse createChatSession(@AuthenticationPrincipal Long userId,
	                                             @RequestParam("file") MultipartFile file) throws IOException, NoSuchAlgorithmException {

		//1. client can upload doc except pdf (handle)
		if(!"application/pdf".equals(file.getContentType())){
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST,
					"Please upload PDF file"
			);
		}
		ChatSessionResponse chatSessionResponse = chatSessionService.createChatSession(userId, file);
		return chatSessionResponse;
	}

	@GetMapping
	public List<ChatSessionResponse> getChatSessions(@AuthenticationPrincipal Long userId){
		List<ChatSessionResponse> chatSessionResponseList  = chatSessionService.getChatSessions(userId);
		return chatSessionResponseList;
	}

	@GetMapping("/{chatSessionId}/messages")
	public List<ChatMessageResponse> getChatSessionMessages(@PathVariable Long chatSessionId, @AuthenticationPrincipal Long userId){
		List<ChatMessageResponse> messageResponses = chatSessionService.getChatSessionMessages(chatSessionId,userId);
		return messageResponses;
	}


}











