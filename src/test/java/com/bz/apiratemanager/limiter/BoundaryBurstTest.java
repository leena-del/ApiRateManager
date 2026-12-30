package com.bz.apiratemanager.limiter;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class BoundaryBurstTest {

    @Test
    void testBoundaryBurstProblem() {

        int limit = 5;
        long windowSize = 10000;

        FixedWindowRateLimiter fixed =
                new FixedWindowRateLimiter(limit, windowSize);

        SlidingWindowRateLimiter sliding =
                new SlidingWindowRateLimiter(limit, windowSize);

        TokenBucketRateLimiter token =
                new TokenBucketRateLimiter(limit, 0.0);

        long[] timestamps = {
            8000, 8500, 9000, 9500, 9900,
            10000, 10100, 10200, 10300, 10400
        };

        int fixedAllowed = 0;
        int slidingAllowed = 0;
        int tokenAllowed = 0;

        for (long time : timestamps) {

            if (fixed.allowRequest("Merchant1", time)) {
                fixedAllowed++;
            }

            if (sliding.allowRequest("Merchant1", time)) {
                slidingAllowed++;
            }

            if (token.allowRequest("Merchant1", time)) {
                tokenAllowed++;
            }
        }

        System.out.println("Fixed Window Allowed: " + fixedAllowed);
        System.out.println("Sliding Window Allowed: " + slidingAllowed);
        System.out.println("Token Bucket Allowed: " + tokenAllowed);

        assertEquals(10, fixedAllowed);
        assertTrue(slidingAllowed < fixedAllowed);
        assertEquals(5, tokenAllowed);
    }
}