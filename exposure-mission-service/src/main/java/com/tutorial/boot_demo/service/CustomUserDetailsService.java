package com.tutorial.boot_demo.service;
import com.tutorial.boot_demo.dao.UserRepository;
import com.tutorial.boot_demo.model.CustomUserDetails;
import com.tutorial.boot_demo.model.User;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public CustomUserDetailsService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
//        return userRepository.findByUserName(username)
//                .map(user -> org.springframework.security.core.userdetails.User.builder()
//                        .username(user.getUserName())
//                        .password(user.getPassword())
//                        .roles(user.getUserType())
//                        .build())
//                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        return userRepository.findByUserName(username)
                .map(CustomUserDetails::new)  // 返回自定义的 CustomUserDetails 实例
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
    }
}
