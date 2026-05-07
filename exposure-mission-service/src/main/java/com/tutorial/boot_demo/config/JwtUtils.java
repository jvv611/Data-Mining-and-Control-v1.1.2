package com.tutorial.boot_demo.config;

import com.exposure.common.jwt.ExposureJwtSupport;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.springframework.stereotype.Component;

@Component
public class JwtUtils {

	private final ExposureJwtSupport exposureJwtSupport;

	public JwtUtils(ExposureJwtSupport exposureJwtSupport) {
		this.exposureJwtSupport = exposureJwtSupport;
	}

	public String generateToken(String username) {
		return exposureJwtSupport.generateToken(username);
	}

	public Claims parseToken(String token) {
		return exposureJwtSupport.parseValid(token)
				.orElseThrow(() -> new JwtException("invalid token"));
	}
}
