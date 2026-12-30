package com.bz.apiratemanager.limiter;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class SlidingWindowTest {

    @Test
    void testSlidingWindowRateLimiter() {

        SlidingWindowRateLimiter limiter =
                new SlidingWindowRateLimiter(3, 5000);

        assertTrue(limiter.allowRequest("Merchant1", 0));
        assertTrue(limiter.allowRequest("Merchant1", 1000));
        assertTrue(limiter.allowRequest("Merchant1", 2000));

        // Fourth request should be blocked
        assertFalse(limiter.allowRequest("Merchant1", 3000));
    }

    @Test
    void testDifferentMerchants() {

        SlidingWindowRateLimiter limiter =
                new SlidingWindowRateLimiter(2, 5000);

        assertTrue(limiter.allowRequest("Merchant1", 0));
        assertTrue(limiter.allowRequest("Merchant1", 1000));

        assertFalse(limiter.allowRequest("Merchant1", 2000));

        // A different merchant has its own counter
        assertTrue(limiter.allowRequest("Merchant2", 2000));
    }

    @Test
    void testSlidingWindowWeighting() {

        SlidingWindowRateLimiter limiter =
                new SlidingWindowRateLimiter(5, 10000);

        // Five requests in the previous window
        for (int i = 0; i < 5; i++) {
            assertTrue(limiter.allowRequest("Merchant1", 0));
        }

        // At 5 seconds, previous count is weighted by 0.5.
        // Estimated count = 5 * 0.5 = 2.5
        // Two more requests can be allowed.
        assertTrue(limiter.allowRequest("Merchant1", 15000));
        assertTrue(limiter.allowRequest("Merchant1", 15001));

        // Estimated count is now 4.5.
        // The next request is allowed, making it 5.5.
        assertTrue(limiter.allowRequest("Merchant1", 15002));

        // Now estimated count is 5.5, so this is blocked.
        assertFalse(limiter.allowRequest("Merchant1", 15003));
    }
}


