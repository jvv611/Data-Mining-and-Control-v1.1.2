package com.tutorial.boot_demo.model;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

public class CustomUserDetails implements UserDetails {

    private final User user;

    public CustomUserDetails(User user) {
        this.user = user;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // 将 userType 转换为角色，例如：userType 为 "ADMIN" 时，角色应为 "ROLE_ADMIN"
        return Collections.singleton(new SimpleGrantedAuthority("ROLE_" + user.getUserType()));
    }

    @Override
    public String getPassword() {
        return user.getPassword();
    }

    @Override
    public String getUsername() {
        return user.getUserName();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true; // 可以根据业务逻辑实现
    }

    @Override
    public boolean isAccountNonLocked() {
        return true; // 可以根据业务逻辑实现
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true; // 可以根据业务逻辑实现
    }

    @Override
    public boolean isEnabled() {
        return true; // 可以根据业务逻辑实现
    }

    // 添加 getter 用于访问自定义属性，例如 whiteListPer
    public Integer getWhiteListPer() {
        return user.getWhiteListPer();
    }
}
