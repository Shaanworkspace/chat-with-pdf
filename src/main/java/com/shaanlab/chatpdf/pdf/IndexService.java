package com.shaanlab.chatpdf.pdf;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.pinecone.PineconeVectorStore;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class IndexService {

	private final PineconeVectorStore vectorStore;

	public IndexService(PineconeVectorStore vectorStore) {
		this.vectorStore = vectorStore;
	}

	public void index(Long userId, List<Document> chunks){
		String namespace = "user- "+userId;
		 vectorStore.add(chunks,namespace);
	}
}
