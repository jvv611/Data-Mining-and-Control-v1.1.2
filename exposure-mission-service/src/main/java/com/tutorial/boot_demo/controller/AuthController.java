package com.tutorial.boot_demo.controller;

import com.tutorial.boot_demo.config.JwtUtils;
import com.tutorial.boot_demo.dto.LoginRequest;
import com.tutorial.boot_demo.dto.UserDTO;
import com.tutorial.boot_demo.model.User;
import com.tutorial.boot_demo.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

import com.tutorial.boot_demo.config.JwtUtils;
import com.tutorial.boot_demo.dto.LoginRequest;
import com.tutorial.boot_demo.dto.UserDTO;
import com.tutorial.boot_demo.model.User;
import com.tutorial.boot_demo.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@RestController
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private UserService userService;

    private static final Logger logger = LoggerFactory.getLogger(MissionController.class);

    private static final int MAX_LOGIN_ATTEMPTS = 5;//最大邓弗鲁允许失败次数
    private static final long LOCK_DURATION = 5 * 60 * 1000; // 5分钟（毫秒）

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody LoginRequest loginRequest) {
        Map<String, Object> responseBody = new HashMap<>();

        // 查找用户
        User user = userService.findByUsername(loginRequest.getUsername());
        logger.info(String.valueOf(user));
        System.out.println(user);
        if (user == null) {
            responseBody.put("status", "error");
            responseBody.put("message", "该用户不存在");
            logger.info("该用户不存在");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(responseBody);
        }

        // 检查是否被锁定
        if (user.getLockTime() != null) {
            long timeSinceLock = new Date().getTime() - user.getLockTime().getTime();
            if (timeSinceLock < LOCK_DURATION) {
                long remainingSeconds = (LOCK_DURATION - timeSinceLock) / 1000;
                long remainingMinutes = (remainingSeconds + 59) / 60; // 向上取整到分钟
                responseBody.put("status", "error");
                responseBody.put("message", "账号锁定！请 " + remainingMinutes + " 分钟后尝试。");
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(responseBody);
            } else {
                // 锁定时间已过，解锁并重置尝试次数
                user.setLockTime(null);
                user.setLoginAttempts(0);
                userService.updateUser(user);
            }
        }

        try {
            // 手动认证
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getUsername(),
                            loginRequest.getPassword()
                    )
            );

            // 认证成功，重置尝试次数
            user.setLoginAttempts(0);
            userService.updateUser(user);

            // 生成 Token
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            String token = jwtUtils.generateToken(userDetails.getUsername());

            // 获取用户信息
            User updatedUser = userService.findByUsername(userDetails.getUsername());
            UserDTO userDTO = UserDTO.from(updatedUser);

            // 返回响应
            responseBody.put("status", "success");
            responseBody.put("token", token);
            responseBody.put("user", userDTO);
            return ResponseEntity.ok(responseBody);

        } catch (BadCredentialsException e) {
            // 密码错误，增加尝试次数
            int attempts = user.getLoginAttempts() + 1;
            user.setLoginAttempts(attempts);

            if (attempts >= MAX_LOGIN_ATTEMPTS) {
                user.setLockTime(new Date());
                responseBody.put("status", "error");
                responseBody.put("message", "密码输入错误过多，请五分钟后尝试。");
                userService.updateUser(user);
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(responseBody);
            }

            userService.updateUser(user);
            responseBody.put("status", "error");
            responseBody.put("message", "无效的密码！剩余次数： " + (MAX_LOGIN_ATTEMPTS - attempts) + " 次。");
            return ResponseEntity.status(HttpStatus.OK).body(responseBody);
        }
    }
}

//@RestController
//public class AuthController {
//    @Autowired
//    private AuthenticationManager authenticationManager;
//
//    @Autowired
//    private JwtUtils jwtUtils;
//
//    @Autowired
//    private UserService userService;
//
//    @PostMapping("/login")
//    public ResponseEntity<Map<String, Object>> login(@RequestBody LoginRequest loginRequest) {
//
//
//        // 手动认证
//        Authentication authentication = authenticationManager.authenticate(
//                new UsernamePasswordAuthenticationToken(
//                        loginRequest.getUsername(),
//                        loginRequest.getPassword()
//                )
//        );
//
//        // 生成 Token
//        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
//        String token = jwtUtils.generateToken(userDetails.getUsername());
//
//        // 获取用户信息
//        User user = userService.findByUsername(userDetails.getUsername());
//        UserDTO userDTO = UserDTO.from(user);
//
//        // 返回响应
//        Map<String, Object> responseBody = new HashMap<>();
//        responseBody.put("status", "success");
//        responseBody.put("token", token);
//        responseBody.put("user", userDTO);
//        return ResponseEntity.ok(responseBody);
//    }
//}

