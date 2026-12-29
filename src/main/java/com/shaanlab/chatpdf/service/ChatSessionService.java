package com.shaanlab.chatpdf.service;

import com.shaanlab.chatpdf.dto.ChatMessageResponse;
import com.shaanlab.chatpdf.dto.ChatSessionResponse;
import com.shaanlab.chatpdf.entity.ChatSession;
import com.shaanlab.chatpdf.repository.ChatSessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.security.NoSuchAlgorithmException;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ChatSessionService {
	private final ChatSessionRepository chatSessionRepository;
	private final ChatMemoryService chatMemoryService;
	private final DocumentService documentService;

	public ChatSessionResponse createChatSession(Long userId, MultipartFile file) throws IOException, NoSuchAlgorithmException {
		String documentId = documentService.uploadChunkStore(userId, file);
		ChatSession chatSession = new ChatSession(userId,documentId);
		ChatSession save = chatSessionRepository.save(chatSession);

		ChatSessionResponse chatSessionResponse = new ChatSessionResponse(save.getChatSessionId(),save.getDocumentId(), save.getCreatedAt());
		return chatSessionResponse;
	}

	public List<ChatSessionResponse> getChatSessions(Long userId) {
		List<ChatSession> chatSessions = chatSessionRepository.findByUserIdOrderByChatSessionIdDesc(userId);

		List<ChatSessionResponse> chatSessionResponseList = chatSessions.stream().map(
				session-> new ChatSessionResponse(session.getChatSessionId(), session.getDocumentId(), session.getCreatedAt())
		).toList();
		return chatSessionResponseList;
	}

	public ChatSession getChatSession(Long chatSessionId, Long userId) {
		ChatSession chatSession = chatSessionRepository.findChatSessionByChatSessionIdAndUserId(chatSessionId,userId).orElseThrow(
				()-> new ResponseStatusException(HttpStatus.NOT_FOUND,"Chat Session Not Found")
		);

		return chatSession;
	}

	public List<ChatMessageResponse> getChatSessionMessages(Long chatSessionId, Long userId) {
		ChatSession chatSession = getChatSession(chatSessionId,userId);

		String chatMemorySessionId = "chat-session-"+chatSession.getChatSessionId();

		List<ChatMessageResponse> chatMessageResponseList = chatMemoryService.getChatMemoryMessages(chatMemorySessionId);
		return chatMessageResponseList;
	}
}











