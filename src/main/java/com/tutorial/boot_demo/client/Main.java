package com.tutorial.boot_demo.client;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class Main {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String raw = "Cqupt1609!@#";
        System.out.println(encoder.encode(raw));
    }
}