package com.exposure.common.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Optional;

public class ExposureJwtSupport {

	private final String secret;
	private final long expirationMs;

	public ExposureJwtSupport(String secret, long expirationMs) {
		this.secret = secret;
		this.expirationMs = expirationMs;
	}

	private SecretKey key() {
		byte[] bytes = secret.getBytes(StandardCharsets.UTF_8);
		if (bytes.length < 64) {
			byte[] padded = new byte[64];
			System.arraycopy(bytes, 0, padded, 0, Math.min(bytes.length, 64));
			bytes = padded;
		}
		return Keys.hmacShaKeyFor(bytes);
	}

	public String generateToken(String subject) {
		return Jwts.builder()
				.setSubject(subject)
				.setIssuedAt(new Date())
				.setExpiration(new Date(System.currentTimeMillis() + expirationMs))
				.signWith(key())
				.compact();
	}

	public Optional<Claims> parseValid(String bearerToken) {
		if (bearerToken == null || bearerToken.isBlank()) {
			return Optional.empty();
		}
		String token = bearerToken.startsWith("Bearer ") ? bearerToken.substring(7).trim() : bearerToken.trim();
		try {
			Claims claims = Jwts.parserBuilder()
					.setSigningKey(key())
					.build()
					.parseClaimsJws(token)
					.getBody();
			if (claims.getExpiration() != null && claims.getExpiration().before(new Date())) {
				return Optional.empty();
			}
			return Optional.of(claims);
		} catch (Exception e) {
			return Optional.empty();
		}
	}
}
