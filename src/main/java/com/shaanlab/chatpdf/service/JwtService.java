package com.shaanlab.chatpdf.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Service
public class JwtService {

	private final SecretKey key;

	public JwtService(@Value("${app.jwt.secret-key}") String key) {
		this.key = Keys.hmacShaKeyFor(
				Decoders.BASE64.decode(key)
		);
	}

	public String generateToken(String subject){
		Date now = new Date();
		Date expiryDate = new Date(now.getTime()+3600000L);
		String token = Jwts.builder()
				.subject(subject)
				.issuedAt(now)
				.expiration(expiryDate)
				.signWith(key)
				.compact();
		return token;
	}

	public Long getUserId(String jwtToken){

		Claims payload = Jwts.parser()
				.verifyWith(key)
				.build()
				.parseSignedClaims(jwtToken)
				.getPayload();

		Long userId = Long.valueOf(payload.getSubject());

		return userId;
	}
}









