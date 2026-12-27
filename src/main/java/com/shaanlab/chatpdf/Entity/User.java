package com.shaanlab.chatpdf.Entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;

@Entity
@Data
@Table(name = "users")
@NoArgsConstructor
public class User {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(unique = true,nullable = false)
	private String email;

	@Column(nullable = false)
	private String password;


	public User(String email, String encodedPassword) {
		this.email = email;
		this.password= encodedPassword;
	}
}
