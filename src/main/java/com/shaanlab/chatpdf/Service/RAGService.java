package com.shaanlab.chatpdf.Service;

import com.shaanlab.chatpdf.dto.Answer;
import com.shaanlab.chatpdf.dto.Passage;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.ai.vectorstore.pinecone.PineconeVectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import org.springframework.ai.document.Document;
import java.beans.Expression;
import java.util.ArrayList;
import java.util.List;

@Service
public class RAGService {
	private final PineconeVectorStore vectorStore;
	private final ChatClient chatClient;
	private final Resource systemPrompt;
	private final Resource userPrompt;
	private final int TOP_K = 4;

	public RAGService(PineconeVectorStore vectorStore, ChatClient.Builder chatClientBuilder, @Value("classpath:prompts/system-prompt.st") Resource systemPrompt, @Value("classpath:prompts/user-prompt.st")  Resource userPrompt) {
		this.vectorStore = vectorStore;
		this.chatClient = chatClientBuilder.build();
		this.systemPrompt = systemPrompt;
		this.userPrompt = userPrompt;
	}

	public List<Document> search(Long userId, String documentId , String question){
		FilterExpressionBuilder filterExpressionBuilder = new FilterExpressionBuilder();
		SearchRequest searchRequest = SearchRequest.builder()
				.query(question)
				.topK(TOP_K)
				.filterExpression(filterExpressionBuilder.eq("documentId",documentId).build())
				.build();
		String namespace = "user- "+userId;
		List<Document> passage = vectorStore.similaritySearch(searchRequest,namespace);
		return passage;
	}

	public Answer answer(String question, List<Document> passage){
		if(passage.isEmpty()){
			return new Answer("I could not find this in PDF !!" , List.of());
		}
		String context = prepareContext(passage);
		Answer answer = chatClient.prompt()
				.system(systemPrompt)
				.user(user->user
						.text(userPrompt)
						.param("context",context)
						.param("question",question)
				)
				.call()
				.entity(Answer.class);

		return answer;
	}


	public List<Passage> documentToPassage(List<Document> passage){
		List<Passage> passageList = new ArrayList<>();
		int rank = 1;
		for(Document document : passage){
			int pageNumber = ((Number) document.getMetadata().get("page")).intValue();
			int chunkIndex = ((Number) document.getMetadata().get("chunkIndex")).intValue();

			Double score = document.getScore();
			String text = document.getText();
			Passage currPass = new Passage(rank,pageNumber,chunkIndex,score,text);
			rank+=1;
			passageList.add(currPass);
		}
		return passageList;
	}

	private String prepareContext(List<Document> passages) {

		StringBuilder context = new StringBuilder();

		for (Document passage : passages) {

			int page =
					((Number) passage.getMetadata().get("page"))
							.intValue();

			int chunkIndex =
					((Number) passage.getMetadata().get("chunkIndex"))
							.intValue();

			String text = passage.getText();

			context.append("Page: ")
					.append(page)
					.append(", Chunk Index: ")
					.append(chunkIndex)
					.append("\n")
					.append(text)
					.append("\n\n");
		}

		return context.toString();
	}
}


















