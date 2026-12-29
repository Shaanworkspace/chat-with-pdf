package com.shaanlab.chatpdf.service;

import com.shaanlab.chatpdf.dto.Answer;
import com.shaanlab.chatpdf.dto.AskRequest;
import com.shaanlab.chatpdf.dto.ChatMemoryContext;
import com.shaanlab.chatpdf.dto.Citation;
import com.shaanlab.chatpdf.entity.ChatSession;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.document.Document;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AskService {
	private final RAGService ragService;
	private final ChatMemoryService chatMemoryService;
	private final ChatSessionService chatSessionService;


	public Answer ask(Long userId, AskRequest askRequest){

		ChatSession currentChatSession = chatSessionService.getChatSession(askRequest.chatSessionId(),userId);
		String question = askRequest.question();
		String documentId = currentChatSession.getDocumentId();

		String chatMemorySessionId = "chat-session-"+currentChatSession.getChatSessionId();

		ChatMemoryContext currChatMemoryContext = chatMemoryService.getChatMemory(chatMemorySessionId);

		String reWrittenQuestion = chatMemoryService.rewriteQuestionUsingChatMemory(currChatMemoryContext.messages()
				,question);

		List<Document> passage = ragService.search(userId, documentId,reWrittenQuestion);

		Answer answer = ragService.answer(reWrittenQuestion, passage);

		if (answer == null
				|| answer.citations() == null
				|| answer.citations().isEmpty()) {

			return new Answer(
					"I could not find this in the PDF.",
					List.of()
			);
		}

		if (!hasValidCitations(answer, passage)) {
			return notFound();
		}

		chatMemoryService.saveChatMemory(currChatMemoryContext,question,answer);
		return answer;
	}

	private Answer notFound() {

		return new Answer(
				"Mismatched citations received.",
				List.of()
		);
	}
	private boolean hasValidCitations(
			Answer answer,
			List<Document> passages) {

		Set<Citation> validCitations = new HashSet<>();

		for (Document passage : passages) {

			int page =
					((Number) passage.getMetadata().get("page"))
							.intValue();

			int chunkIndex =
					((Number) passage.getMetadata().get("chunkIndex"))
							.intValue();

			Citation citation =
					new Citation(page, chunkIndex);

			validCitations.add(citation);
		}

		return validCitations.containsAll(answer.citations());
	}
}
