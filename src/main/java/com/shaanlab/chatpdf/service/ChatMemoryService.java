package com.shaanlab.chatpdf.service;

import com.shaanlab.chatpdf.dto.Answer;
import com.shaanlab.chatpdf.dto.ChatMemoryContext;
import com.shaanlab.chatpdf.dto.ChatMessageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.MessageType;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.rag.Query;
import org.springframework.ai.rag.preretrieval.query.transformation.CompressionQueryTransformer;
import org.springframework.ai.session.*;
import org.springframework.ai.session.compaction.CompactionStrategy;
import org.springframework.ai.session.compaction.CompactionTrigger;
import org.springframework.ai.session.compaction.TurnCountTrigger;
import org.springframework.ai.session.compaction.WindowCompactionStrategy;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ChatMemoryService {

	private  final SessionService sessionService;
	private final CompressionQueryTransformer transformer;

	public ChatMemoryContext getChatMemory(String chatMemorySessionId){
		sessionService.findOrCreate(CreateSessionRequest.builder()
						.id(chatMemorySessionId)
				.build());

		// 100 message -> last 5 message
		CompactionTrigger trigger = new TurnCountTrigger(5);
		CompactionStrategy strategy = WindowCompactionStrategy.builder()
				.lastTurns(5)
				.build();
		sessionService.compact(chatMemorySessionId,trigger,strategy);

		List<Message> messages = sessionService.getActiveMessages(chatMemorySessionId);
		Long version = sessionService.getEventVersion(chatMemorySessionId);
		ChatMemoryContext chatMemoryContext = new ChatMemoryContext(
				chatMemorySessionId,
				version,
				messages
		);

		return chatMemoryContext;
	}

	public void saveChatMemory(ChatMemoryContext chatMemoryContext,
	                           String question,
	                           Answer answer){

		String sessionId = chatMemoryContext.chatMemorySessionId();
		Long version = chatMemoryContext.version();
		SessionEvent userMessage = SessionEvent.builder()
				.sessionId(sessionId)
				.message(new UserMessage(question))
				.build();

		SessionEvent assistantMessage = SessionEvent.builder()
				.sessionId(sessionId)
				.message(new AssistantMessage(answer.text()))
				.metadata("citations",answer.citations())
				.build();


		boolean saved = sessionService.appendEvents(sessionId,
				List.of(userMessage, assistantMessage),
				version
		);

		if(!saved){
			throw new ResponseStatusException(
					HttpStatus.CONFLICT,
					"Conflict Happened while saving messages!!"
			);
		}
	}




	public String rewriteQuestionUsingChatMemory(
			List<Message> oldMessages,
			String question
	){

		if(oldMessages.isEmpty()){
			return question;
		}

		Query query = Query.builder()
				.text(question)
				.history(oldMessages)
				.build();

		Query transform = transformer.transform(query);

		String rewrittenQuestion = transform.text();
		System.out.println("rewritten : "+ rewrittenQuestion);
		return rewrittenQuestion;
	}

	public List<ChatMessageResponse> getChatMemoryMessages(String chatMemorySessionId) {
		EventFilter filter  = EventFilter.builder()
				.eventTypes(Set.of(EventType.MESSAGE))
				.messageTypes(Set.of(
						MessageType.USER,
						MessageType.ASSISTANT
				))
				.excludeSynthetic(true)
				.build();
        List<SessionEvent> sessionEventsList = sessionService.getEvents(chatMemorySessionId,filter);
		List<ChatMessageResponse> chatMessageResponseList = sessionEventsList.stream().map(
				event-> new ChatMessageResponse(event.getMessageType().getValue(),
						event.getMessage().getText(),
						(List<?>) event.getMetadata().getOrDefault("citations",List.of())
				)
		).toList();
		return chatMessageResponseList;
	}
}












