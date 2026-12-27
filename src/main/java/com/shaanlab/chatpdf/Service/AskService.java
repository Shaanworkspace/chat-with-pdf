package com.shaanlab.chatpdf.Service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class AskService {
	private final ChatClient chatClient;

	public AskService(ChatClient.Builder chatClientBuilder) {
		this.chatClient = chatClientBuilder.build();
	}


	public String ask(String question){
		ChatClient.ChatClientRequestSpec prompt = chatClient.prompt()
				.user(u -> u
						.text("Answer this according to the details mention in my Northwind Store:{question}")
						.param("question",question));

		System.out.println(prompt.toString());

		ChatClient.CallResponseSpec responseSpec = prompt.call();

        return responseSpec.content();
	}
}
