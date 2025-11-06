package com.example.bank.config;

import io.github.resilience4j.ratelimiter.RateLimiterConfig;
import io.github.resilience4j.ratelimiter.RateLimiterRegistry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
public class Resilience4jConfig {

    // Provide a registry that will be used to create per-user rate limiters on-demand
    @Bean
    public RateLimiterRegistry rateLimiterRegistry() {
        RateLimiterConfig config = RateLimiterConfig.custom()
                .limitForPeriod(3)          // 3 calls
                .limitRefreshPeriod(Duration.ofSeconds(10)) // per 10 seconds
                .timeoutDuration(Duration.ofMillis(0)) // do not wait
                .build();
        return RateLimiterRegistry.of(config);
    }
}
