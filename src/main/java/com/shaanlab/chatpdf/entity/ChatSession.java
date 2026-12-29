package com.shaanlab.chatpdf.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Data
@NoArgsConstructor
public class ChatSession {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long chatSessionId;

	@Column(nullable = false)
	private Long userId;

	@Column(nullable = false)
	private String documentId;

	private Instant createdAt;

	public ChatSession(Long userId, String documentId) {
		this.userId = userId;
		this.documentId = documentId;
		this.createdAt = Instant.now();
	}
}
