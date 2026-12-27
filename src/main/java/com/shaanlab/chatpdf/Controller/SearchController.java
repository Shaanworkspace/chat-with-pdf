package com.shaanlab.chatpdf.Controller;

import com.shaanlab.chatpdf.Service.RAGService;
import com.shaanlab.chatpdf.dto.Passage;
import com.shaanlab.chatpdf.dto.SearchQuery;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class SearchController {
	private final RAGService ragService;

	public SearchController(RAGService ragService) {
		this.ragService = ragService;
	}

	@PostMapping("/api/search")
	public List<Passage> search(@AuthenticationPrincipal Long userId, @RequestBody SearchQuery searchQuery){
		String documentId = searchQuery.documentId();
		String question = searchQuery.question();
		List<Document> documentList = ragService.search(userId, documentId, question);
        List<Passage> passageList = ragService.documentToPassage(documentList);
		return passageList;
	}
}










