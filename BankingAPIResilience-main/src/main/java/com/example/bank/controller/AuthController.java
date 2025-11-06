package com.example.bank.controller;

import com.example.bank.config.JwtUtil;
import com.example.bank.model.User;
import com.example.bank.service.UserService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final JwtUtil jwtUtil;
    private final Logger logger = LoggerFactory.getLogger(AuthController.class);

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String password = body.get("password");
        try {
            User user = userService.register(username, password);
            logger.info("User registered: {}", username);
            return ResponseEntity.ok(Map.of("message", "registered"));
        } catch (IllegalArgumentException e) {
            logger.warn("Registration failed for {}: {}", username, e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String password = body.get("password");
        boolean ok = userService.checkCredentials(username, password);
        if (!ok) {
            logger.warn("Login failed for {}", username);
            return ResponseEntity.status(401).body(Map.of("error", "Invalid credentials"));
        }
        String token = jwtUtil.generateToken(username);
        logger.info("Login successful for {}", username);
        return ResponseEntity.ok(Map.of("token", token));
    }
}
