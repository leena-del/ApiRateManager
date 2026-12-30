package com.bz.apiratemanager.service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;

import com.bz.apiratemanager.limiter.RateLimiter;
import com.bz.apiratemanager.limiter.FixedWindowRateLimiter;
import com.bz.apiratemanager.limiter.SlidingWindowRateLimiter;
import com.bz.apiratemanager.limiter.TokenBucketRateLimiter;

@Service
public class RateLimiterService {

    private final Map<String, RateLimiter> limiters =
            new ConcurrentHashMap<>();

    private RateLimiter createLimiter(String algorithm) {

        switch (algorithm.toUpperCase()) {

            case "FIXED_WINDOW":
                return new FixedWindowRateLimiter(5, 10000);

            case "SLIDING_WINDOW":
                return new SlidingWindowRateLimiter(5, 10000);

            case "TOKEN_BUCKET":
                return new TokenBucketRateLimiter(5, 0.5);

            default:
                throw new IllegalArgumentException(
                        "Invalid algorithm: " + algorithm);
        }
    }

    public boolean allowRequest(
            String merchantId, String algorithm) {

        RateLimiter limiter = limiters.computeIfAbsent(
                algorithm.toUpperCase(),
                this::createLimiter
        );

        return limiter.allowRequest(
                merchantId,
                System.currentTimeMillis()
        );
    }
}