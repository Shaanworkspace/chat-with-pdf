package com.shaanlab.chatpdf.Controller;

import com.shaanlab.chatpdf.Service.AskService;
import com.shaanlab.chatpdf.Service.RAGService;
import com.shaanlab.chatpdf.dto.Answer;
import com.shaanlab.chatpdf.dto.AskRequest;
import com.shaanlab.chatpdf.dto.AskResponse;
import com.shaanlab.chatpdf.dto.Citation;
import org.springframework.ai.document.Document;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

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
	public Answer ask(@AuthenticationPrincipal Long userId, @RequestBody AskRequest askRequest){
        String question = askRequest.question();
		String documentId = askRequest.documentId();

		System.out.println(question+ "   "+documentId);

		List<Document> passage = ragService.search(userId, documentId,question);

		Answer answer = ragService.answer(question, passage);

		if (answer.citations().isEmpty()) {
			return notFound();
		}

		if (!hasValidCitations(answer, passage)) {
			return notFound();
		}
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
