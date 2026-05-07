package com.exposure.auth.config;

import com.exposure.common.jwt.ExposureJwtSupport;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JwtBeansConfiguration {

	@Bean
	public ExposureJwtSupport exposureJwtSupport(
			@Value("${jwt.secret}") String secret,
			@Value("${jwt.expiration:259200000}") long expirationMs) {
		return new ExposureJwtSupport(secret, expirationMs);
	}
}
