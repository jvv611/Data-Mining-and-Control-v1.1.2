package com.exposure.auth.web;

import com.exposure.auth.service.AuthLoginService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class AuthController {

	private final AuthLoginService authLoginService;

	public AuthController(AuthLoginService authLoginService) {
		this.authLoginService = authLoginService;
	}

	public record PasswordLoginRequest(String username, String password) {
	}

	public record WechatLoginRequest(String code) {
	}

	public record SmsLoginRequest(String phone, String smsCode) {
	}

	@PostMapping("/login")
	public ResponseEntity<?> loginPassword(@RequestBody PasswordLoginRequest body) {
		return authLoginService.loginPassword(body.username(), body.password())
				.map(ResponseEntity::ok)
				.orElse(ResponseEntity.status(401).body(Map.of("error", "invalid_credentials")));
	}

	@PostMapping("/login/wechat")
	public ResponseEntity<?> loginWechat(@RequestBody WechatLoginRequest body) {
		Map<String, Object> res = authLoginService.loginWechatStub(body.code());
		if (res.containsKey("error")) {
			return ResponseEntity.badRequest().body(res);
		}
		return ResponseEntity.ok(res);
	}

	@PostMapping("/login/sms")
	public ResponseEntity<?> loginSms(@RequestBody SmsLoginRequest body) {
		Map<String, Object> res = authLoginService.loginSmsStub(body.phone(), body.smsCode());
		if (res.containsKey("error")) {
			return ResponseEntity.badRequest().body(res);
		}
		return ResponseEntity.ok(res);
	}
}
