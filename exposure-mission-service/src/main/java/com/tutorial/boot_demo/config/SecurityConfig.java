package com.tutorial.boot_demo.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tutorial.boot_demo.dto.UserDTO;
import com.tutorial.boot_demo.model.User;
import com.tutorial.boot_demo.service.CustomUserDetailsService;
import com.tutorial.boot_demo.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.*;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private final UserService userService;
    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;
    private final CustomUserDetailsService customUserDetailsService;
    private final PasswordEncoder passwordEncoder;

    public SecurityConfig(CustomUserDetailsService customUserDetailsService, PasswordEncoder passwordEncoder,UserService userService) {
        this.customUserDetailsService = customUserDetailsService;
        this.passwordEncoder = passwordEncoder;
        this.userService=userService;
    }

    @Autowired
    public void configureGlobal(AuthenticationManagerBuilder auth) throws Exception {
        auth.userDetailsService(customUserDetailsService).passwordEncoder(passwordEncoder);
    }
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // 启用 CORS 并配置策略
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                // 授权规则
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/register", "/login", "/verifyUser","/resetPassword","/files/**").permitAll()
                        .anyRequest().authenticated()
                )
                // 添加 JWT 过滤器
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                // 禁用 Session 管理
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                // 禁用表单登录（关键修改）
                .formLogin(form -> form.disable())
                // 禁用 CSRF
                .csrf(csrf -> csrf.disable())
                // 配置未认证请求返回 401（替代重定向）
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint((request, response, authException) -> {
                            response.setStatus(HttpStatus.UNAUTHORIZED.value());
                            response.setContentType("application/json");
                            response.getWriter().write(objectMapper.writeValueAsString(
                                    Map.of("status", "error", "message", "Unauthorized")
                            ));
                        })
                );

        return http.build();
    }


    @Bean
    public AuthenticationSuccessHandler customAuthenticationSuccessHandler() {
        return new SimpleUrlAuthenticationSuccessHandler() {
            @Autowired  // 注入 JwtUtils
            private JwtUtils jwtUtils;

            @Override
            public void onAuthenticationSuccess(HttpServletRequest request,
                                                HttpServletResponse response,
                                                Authentication authentication) throws IOException {
                // 生成 Token
                UserDetails userDetails = (UserDetails) authentication.getPrincipal();
                String token = jwtUtils.generateToken(userDetails.getUsername());

                // 获取用户信息
                User user = userService.findByUsername(userDetails.getUsername());
                UserDTO userDTO = UserDTO.from(user);

                // 构建响应 JSON
                Map<String, Object> responseBody = new HashMap<>();
                responseBody.put("status", "success");
                responseBody.put("token", token);  // 返回 Token 给前端
                responseBody.put("user", userDTO);

                response.setContentType("application/json");
                response.getWriter().write(objectMapper.writeValueAsString(responseBody));
            }
        };
    }

    @Bean
    public AuthenticationManager authenticationManager(HttpSecurity http) throws Exception {
        AuthenticationManagerBuilder builder = http.getSharedObject(AuthenticationManagerBuilder.class);
        builder
                .userDetailsService(customUserDetailsService)
                .passwordEncoder(passwordEncoder);
        return builder.build();
    }

    @Bean
    public AuthenticationFailureHandler customAuthenticationFailureHandler() {
        return new SimpleUrlAuthenticationFailureHandler() {
            @Override
            public void onAuthenticationFailure(HttpServletRequest request,
                                                HttpServletResponse response,
                                                org.springframework.security.core.AuthenticationException exception) throws IOException {

                System.out.println("认证失败: " + exception.getMessage());  // 打印日志
                // 设置响应内容类型为 JSON
                response.setContentType("application/json");
                response.setCharacterEncoding("UTF-8");

                // 构建 JSON 响应
                Map<String, String> responseBody = new HashMap<>();
                responseBody.put("status", "error");
                responseBody.put("message", "Login failed: " + exception.getMessage());

                // 将 JSON 响应写入响应体
                ObjectMapper objectMapper = new ObjectMapper();
                response.getWriter().write(objectMapper.writeValueAsString(responseBody));
            }
        };
    }

    // CORS 配置源
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(Arrays.asList("http://localhost:81","https://localhost:8443","https://192.168.143.3","https://8.142.92.82:8083" )); // 允许前端地址
//        config.setAllowedOrigins(Arrays.asList("https://192.168.17.243")); // 允许服务器地址
        config.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(Arrays.asList("*", "Authorization"));
//        config.setAllowedHeaders(Arrays.asList("*"));
        config.setAllowCredentials(true); // 允许携带凭证（如 Cookie）


        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
