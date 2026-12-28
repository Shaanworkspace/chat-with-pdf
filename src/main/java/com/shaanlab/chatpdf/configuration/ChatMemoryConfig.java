package com.shaanlab.chatpdf.configuration;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.rag.preretrieval.query.transformation.CompressionQueryTransformer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ChatMemoryConfig {
	@Bean
	public CompressionQueryTransformer compressionQueryTransformer(ChatClient.Builder chatClientBuilder){
		CompressionQueryTransformer transformer = CompressionQueryTransformer.builder()
				.chatClientBuilder(chatClientBuilder)
				.build();
		return transformer;
	}
}
