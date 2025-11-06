package com.example.bank.controller;

import com.example.bank.service.AccountService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/account")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;
    private final Logger logger = LoggerFactory.getLogger(AccountController.class);

    @GetMapping("/balance")
    public ResponseEntity<?> balance(Authentication authentication) {
        String username = (String) authentication.getPrincipal();
        BigDecimal bal = accountService.getBalance(username);
        return ResponseEntity.ok(Map.of("username", username, "balance", bal));
    }

    @PostMapping("/deposit")
    public ResponseEntity<?> deposit(Authentication authentication, @RequestBody Map<String, Object> body) {
        String username = (String) authentication.getPrincipal();
        BigDecimal amount = new BigDecimal(body.get("amount").toString());
        try {
            accountService.deposit(username, amount);
            return ResponseEntity.ok(Map.of("message", "deposited", "amount", amount));
        } catch (Exception e) {
            logger.error("Deposit failed for {}: {}", username, e.getMessage());
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/withdraw")
    public ResponseEntity<?> withdraw(Authentication authentication, @RequestBody Map<String, Object> body) {
        String username = (String) authentication.getPrincipal();
        BigDecimal amount = new BigDecimal(body.get("amount").toString());
        try {
            accountService.withdraw(username, amount);
            return ResponseEntity.ok(Map.of("message", "withdrawn", "amount", amount));
        } catch (io.github.resilience4j.ratelimiter.RequestNotPermitted ex) {
            logger.warn("Rate limit exceeded for user {}", username);
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(Map.of("error", "Too many requests - try later"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            logger.error("Withdraw failed for {}: {}", username, e.getMessage());
            return ResponseEntity.status(500).body(Map.of("error", "Internal error"));
        }
    }
}
