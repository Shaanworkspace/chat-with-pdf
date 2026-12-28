package com.shaanlab.chatpdf.dto;

import org.springframework.ai.chat.messages.Message;

import java.util.List;

public record ChatMemoryContext(String chatMemorySessionId,
                                long version,
                                List<Message> messages) {
}
