package com.exposure.auth.service;

import com.exposure.common.jwt.ExposureJwtSupport;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Map;
import java.util.Optional;

@Service
public class AuthLoginService {

	private final JdbcTemplate jdbcTemplate;
	private final ExposureJwtSupport jwtSupport;
	private final StringRedisTemplate redis;
	private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

	@Value("${exposure.auth.jdbc-user-query:SELECT user_name, password FROM xlevon.users WHERE user_name = ? LIMIT 1}")
	private String userQuery;

	@Value("${jwt.expiration:259200000}")
	private long jwtExpirationMs;

	public AuthLoginService(JdbcTemplate jdbcTemplate,
			ExposureJwtSupport jwtSupport,
			StringRedisTemplate redis) {
		this.jdbcTemplate = jdbcTemplate;
		this.jwtSupport = jwtSupport;
		this.redis = redis;
	}

	public Optional<Map<String, Object>> loginPassword(String username, String rawPassword) {
		try {
			Map<String, Object> row = jdbcTemplate.queryForMap(userQuery, username);
			String hash = (String) row.get("password");
			if (hash == null) {
				return Optional.empty();
			}
			boolean match = hash.startsWith("$2a$") || hash.startsWith("$2b$")
					? passwordEncoder.matches(rawPassword, hash)
					: rawPassword.equals(hash);
			if (!match) {
				return Optional.empty();
			}
			return Optional.of(issueSession(username));
		} catch (EmptyResultDataAccessException e) {
			return Optional.empty();
		}
	}

	public Map<String, Object> loginWechatStub(String code) {
		if (code == null || code.isBlank()) {
			return Map.of("error", "code_required");
		}
		String virtualUser = "wechat_user_" + Math.abs(code.hashCode());
		return issueSession(virtualUser);
	}

	public Map<String, Object> loginSmsStub(String phone, String smsCode) {
		if (phone == null || phone.length() < 6 || smsCode == null || smsCode.length() < 4) {
			return Map.of("error", "invalid_phone_or_code");
		}
		String virtualUser = "sms_" + phone;
		return issueSession(virtualUser);
	}

	private Map<String, Object> issueSession(String username) {
		String token = jwtSupport.generateToken(username);
		redis.opsForValue().set("auth:session:" + username, token, Duration.ofMillis(jwtExpirationMs));
		return Map.of("token", token, "username", username);
	}
}
