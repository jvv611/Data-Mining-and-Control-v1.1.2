package com.exposure.common.config;

import com.exposure.common.auth.AuthAspect;
import com.exposure.common.jwt.ExposureJwtSupport;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.data.redis.core.StringRedisTemplate;

@AutoConfiguration
@EnableAspectJAutoProxy
public class ExposureCommonAutoConfiguration {

	@Bean
	public ExposureJwtSupport exposureJwtSupport(
			@Value("${jwt.secret}") String secret,
			@Value("${jwt.expiration:259200000}") long expirationMs) {
		return new ExposureJwtSupport(secret, expirationMs);
	}

	@Bean
	public AuthAspect authAspect(ExposureJwtSupport exposureJwtSupport,
			@org.springframework.beans.factory.annotation.Autowired(required = false) StringRedisTemplate redis) {
		return new AuthAspect(exposureJwtSupport, redis);
	}
}
