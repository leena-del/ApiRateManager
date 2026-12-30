package com.bz.apiratemanager.limiter;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class FixedWindowTest {

    @Test
    void testFixedWindowRateLimiter() {

        FixedWindowRateLimiter limiter =
                new FixedWindowRateLimiter(3, 5000);

        assertTrue(limiter.allowRequest("Merchant1", 0));
        assertTrue(limiter.allowRequest("Merchant1", 1000));
        assertTrue(limiter.allowRequest("Merchant1", 2000));

        // Fourth request should be blocked
        assertFalse(limiter.allowRequest("Merchant1", 3000));

        // New window starts at 5000 ms
        assertTrue(limiter.allowRequest("Merchant1", 6000));
        assertTrue(limiter.allowRequest("Merchant1", 7000));
    }

    @Test
    void testDifferentMerchants() {

        FixedWindowRateLimiter limiter =
                new FixedWindowRateLimiter(2, 5000);

        assertTrue(limiter.allowRequest("Merchant1", 0));
        assertTrue(limiter.allowRequest("Merchant1", 1000));

        // Merchant1 has reached its limit
        assertFalse(limiter.allowRequest("Merchant1", 2000));

        // Merchant2 has an independent counter
        assertTrue(limiter.allowRequest("Merchant2", 2000));
    }
}


