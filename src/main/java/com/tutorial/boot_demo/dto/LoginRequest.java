package com.tutorial.boot_demo.dto;

public class LoginRequest {
    private String username;
    private String password;

    // 必须有无参构造函数（JSON 反序列化需要）
    public LoginRequest() {}

    // Getters 和 Setters
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
