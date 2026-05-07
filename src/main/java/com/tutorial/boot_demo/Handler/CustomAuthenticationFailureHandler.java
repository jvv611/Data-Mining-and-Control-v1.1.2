package com.tutorial.boot_demo.Handler;

import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class CustomAuthenticationFailureHandler implements AuthenticationFailureHandler {

    @Override
    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
                                        AuthenticationException exception) throws IOException, ServletException {
        String errorMessage = "无效的用户名或密码";  // 统一错误信息

        // 对错误信息进行URL编码
        errorMessage = URLEncoder.encode(errorMessage, StandardCharsets.UTF_8.toString());

        // 将错误信息作为参数传递给登录页面
        String redirectUrl = request.getContextPath() + "/login?error=" + errorMessage;
        System.out.println("Redirecting to: " + redirectUrl);  // 添加日志

        // 记录异常信息
        System.out.println("Authentication failed: " + exception.getMessage());
        exception.printStackTrace();

        response.sendRedirect(redirectUrl);
    }
}
