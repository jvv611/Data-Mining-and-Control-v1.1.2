package com.tutorial.boot_demo.model;

public class PasswordResetRequest {
    private String userName;
    private String newPassword;
    private String email;
    private String realName;

    // 构造函数、getter和setter省略，但它们是必需的
    // 确保你有无参构造函数和标准的getter/setter方法

    // 例如


    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getNewPassword() {
        return newPassword;
    }

    public void setNewPassword(String newPassword) {
        this.newPassword = newPassword;
    }
// newPassword的getter和setter也类似

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRealName() {
        return realName;
    }

    public void setRealName(String realName) {
        this.realName = realName;
    }
}