package com.shaanlab.chatpdf.dto;

import java.util.List;

public record Answer(
		String text,
		List<Citation> citations
) {
}
