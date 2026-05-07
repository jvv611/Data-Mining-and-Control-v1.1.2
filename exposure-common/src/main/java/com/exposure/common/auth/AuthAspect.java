package com.exposure.common.auth;

import com.exposure.common.jwt.ExposureJwtSupport;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.io.IOException;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Optional;

@Aspect
public class AuthAspect {

	private final ExposureJwtSupport jwtSupport;
	private final StringRedisTemplate redis;

	@Value("${exposure.auth.redis-session-check:false}")
	private boolean redisSessionCheck;

	public AuthAspect(ExposureJwtSupport jwtSupport,
			@org.springframework.beans.factory.annotation.Autowired(required = false) StringRedisTemplate redis) {
		this.jwtSupport = jwtSupport;
		this.redis = redis;
	}

	@Around("@annotation(com.exposure.common.auth.RequireLogin) || @within(com.exposure.common.auth.RequireLogin)")
	public Object requireLogin(ProceedingJoinPoint pjp) throws Throwable {
		HttpServletRequest request = currentRequest();
		if (request == null) {
			return pjp.proceed();
		}
		String auth = request.getHeader("Authorization");
		Optional<Claims> claims = jwtSupport.parseValid(auth);
		if (claims.isEmpty()) {
			deny(HttpStatus.UNAUTHORIZED, "未登录或 Token 无效");
			return null;
		}
		String subject = claims.get().getSubject();
		if (redisSessionCheck && redis != null) {
			String key = "auth:session:" + subject;
			String cached = redis.opsForValue().get(key);
			if (cached == null || cached.isBlank()) {
				deny(HttpStatus.UNAUTHORIZED, "会话已失效");
				return null;
			}
		}
		return pjp.proceed();
	}

	@Around("@annotation(com.exposure.common.auth.RequirePermission) || @within(com.exposure.common.auth.RequirePermission)")
	public Object requirePermission(ProceedingJoinPoint pjp) throws Throwable {
		Method method = ((MethodSignature) pjp.getSignature()).getMethod();
		RequirePermission ann = method.getAnnotation(RequirePermission.class);
		if (ann == null) {
			ann = method.getDeclaringClass().getAnnotation(RequirePermission.class);
		}
		if (ann == null || ann.value().length == 0) {
			return pjp.proceed();
		}
		HttpServletRequest request = currentRequest();
		if (request == null) {
			return pjp.proceed();
		}
		Optional<Claims> claims = jwtSupport.parseValid(request.getHeader("Authorization"));
		if (claims.isEmpty()) {
			deny(HttpStatus.UNAUTHORIZED, "未登录或 Token 无效");
			return null;
		}
		String permStr = Optional.ofNullable(claims.get().get("perms", String.class)).orElse("");
		var granted = Arrays.asList(permStr.split(","));
		boolean ok = Arrays.stream(ann.value()).anyMatch(granted::contains);
		if (!ok) {
			deny(HttpStatus.FORBIDDEN, "权限不足");
			return null;
		}
		return pjp.proceed();
	}

	private HttpServletRequest currentRequest() {
		var attrs = RequestContextHolder.getRequestAttributes();
		if (attrs instanceof ServletRequestAttributes sra) {
			return sra.getRequest();
		}
		return null;
	}

	private void deny(HttpStatus status, String msg) throws IOException {
		var attrs = RequestContextHolder.getRequestAttributes();
		if (attrs instanceof ServletRequestAttributes sra) {
			HttpServletResponse response = sra.getResponse();
			if (response != null) {
				response.setStatus(status.value());
				response.setContentType("application/json;charset=UTF-8");
				response.getWriter().write("{\"error\":\"" + msg + "\"}");
			}
		}
	}
}
