package com.shaanlab.chatpdf.dto;

import java.util.List;

public record ChatMessageResponse(
		String role,
		String text,
		List<?> citations
) {
}
