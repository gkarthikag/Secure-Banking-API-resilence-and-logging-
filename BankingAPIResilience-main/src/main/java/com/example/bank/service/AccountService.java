package com.example.bank.service;

import com.example.bank.model.Account;
import com.example.bank.model.User;
import com.example.bank.repository.AccountRepository;
import io.github.resilience4j.ratelimiter.RateLimiter;
import io.github.resilience4j.ratelimiter.RateLimiterRegistry;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.function.Supplier;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;
    private final RateLimiterRegistry rateLimiterRegistry;
    private final Logger logger = LoggerFactory.getLogger(AccountService.class);

    public BigDecimal getBalance(String username) {
        Account acc = accountRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Account not found"));
        return acc.getBalance();
    }

    public void deposit(String username, BigDecimal amount) {
        Account acc = accountRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Account not found"));
        acc.setBalance(acc.getBalance().add(amount));
        accountRepository.save(acc);
        logger.info("DEPOSIT: user={}, amount={}", username, amount);
    }

    public void withdraw(String username, BigDecimal amount) throws Exception {
        // Use a per-user RateLimiter from Registry (created on-demand)
        String rlName = "withdraw-" + username;
        RateLimiter rateLimiter = rateLimiterRegistry.rateLimiter(rlName);

        Supplier<Void> supplier = () -> {
            Account acc = accountRepository.findByUsername(username)
                    .orElseThrow(() -> new IllegalArgumentException("Account not found"));
            if (acc.getBalance().compareTo(amount) < 0) {
                throw new IllegalArgumentException("Insufficient funds");
            }
            acc.setBalance(acc.getBalance().subtract(amount));
            accountRepository.save(acc);
            logger.info("WITHDRAW: user={}, amount={}", username, amount);
            return null;
        };

        // Execute decorated supplier (this will throw RequestNotPermitted if rate limit exceeded)
        RateLimiter.decorateSupplier(rateLimiter, supplier).get();
    }
}
