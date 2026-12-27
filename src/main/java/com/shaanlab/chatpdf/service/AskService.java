package com.shaanlab.chatpdf.service;

import com.shaanlab.chatpdf.dto.Answer;
import com.shaanlab.chatpdf.dto.AskRequest;
import com.shaanlab.chatpdf.dto.Citation;
import org.springframework.ai.document.Document;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class AskService {
	private final RAGService ragService;

	public AskService( RAGService ragService) {
		this.ragService = ragService;
	}


	public Answer ask(Long userId, AskRequest askRequest){
		String question = askRequest.question();
		String documentId = askRequest.documentId();

		List<Document> passage = ragService.search(userId, documentId,question);

		Answer answer = ragService.answer(question, passage);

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
