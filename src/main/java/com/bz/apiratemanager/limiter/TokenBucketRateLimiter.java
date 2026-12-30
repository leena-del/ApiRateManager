package com.bz.apiratemanager.limiter;

import java.util.HashMap;
import java.util.Map;

public class TokenBucketRateLimiter implements RateLimiter {

    private int capacity;
    private double refillRate;

    private Map<String, BucketData> merchants = new HashMap<>();

    public TokenBucketRateLimiter(int capacity, double refillRate) {
        this.capacity = capacity;
        this.refillRate = refillRate;
    }

    private static class BucketData {
        double tokens;
        long lastRefillTime;

        BucketData(int capacity, long timestamp) {
            this.tokens = capacity;
            this.lastRefillTime = timestamp;
        }
    }

    @Override
    public synchronized boolean allowRequest(String merchantId, long timestamp) {

        BucketData bucket = merchants.get(merchantId);

        if (bucket == null) {
            bucket = new BucketData(capacity, timestamp);
            merchants.put(merchantId, bucket);
        }

        long elapsedTime = timestamp - bucket.lastRefillTime;

        if (elapsedTime > 0) {

            double newTokens =
                    (elapsedTime / 1000.0) * refillRate;

            bucket.tokens = Math.min(
                    capacity,
                    bucket.tokens + newTokens
            );

            bucket.lastRefillTime = timestamp;
        }

        if (bucket.tokens >= 1) {
            bucket.tokens--;
            return true;
        }

        return false;
    }
}