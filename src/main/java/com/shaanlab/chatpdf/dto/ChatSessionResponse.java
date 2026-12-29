package com.shaanlab.chatpdf.dto;

import java.time.Instant;

public record ChatSessionResponse(
		Long chatSessionId,
		String documentId,
		Instant createdAt
) {
}
