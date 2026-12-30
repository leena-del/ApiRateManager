package com.bz.apiratemanager.limiter;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class TokenBucketTest {

    @Test
    void testTokenBucketCapacity() {

        TokenBucketRateLimiter limiter =
                new TokenBucketRateLimiter(3, 1.0);

        assertTrue(limiter.allowRequest("Merchant1", 0));
        assertTrue(limiter.allowRequest("Merchant1", 0));
        assertTrue(limiter.allowRequest("Merchant1", 0));

        // Bucket is empty
        assertFalse(limiter.allowRequest("Merchant1", 0));
    }

    @Test
    void testTokenRefill() {

        TokenBucketRateLimiter limiter =
                new TokenBucketRateLimiter(3, 1.0);

        // Consume all three tokens
        assertTrue(limiter.allowRequest("Merchant1", 0));
        assertTrue(limiter.allowRequest("Merchant1", 0));
        assertTrue(limiter.allowRequest("Merchant1", 0));

        assertFalse(limiter.allowRequest("Merchant1", 0));

        // After one second, one token is refilled
        assertTrue(limiter.allowRequest("Merchant1", 1000));

        // No additional token is available yet
        assertFalse(limiter.allowRequest("Merchant1", 1000));
    }

    @Test
    void testDifferentMerchants() {

        TokenBucketRateLimiter limiter =
                new TokenBucketRateLimiter(2, 1.0);

        assertTrue(limiter.allowRequest("Merchant1", 0));
        assertTrue(limiter.allowRequest("Merchant1", 0));

        assertFalse(limiter.allowRequest("Merchant1", 0));

        // Merchant2 has an independent bucket
        assertTrue(limiter.allowRequest("Merchant2", 0));
    }
}