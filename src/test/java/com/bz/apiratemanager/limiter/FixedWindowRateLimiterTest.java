package com.bz.apiratemanager.limiter;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class FixedWindowRateLimiterTest {

    @Test
    void testBoundaryBurst() {

        FixedWindowRateLimiter limiter =
                new FixedWindowRateLimiter(5, 10000);

        long[] timestamps = {
            9950, 9960, 9970, 9980, 9990,
            10000, 10010, 10020, 10030, 10040
        };

        int allowed = 0;
        int blocked = 0;

        for (int i = 0; i < timestamps.length; i++) {

            boolean result = limiter.allowRequest(
                    "Merchant1", timestamps[i]);

            System.out.println(
                    "Request " + (i + 1) +
                    " | Timestamp: " + timestamps[i] +
                    " | " + (result ? "ALLOWED" : "BLOCKED")
            );

            if (result) {
                allowed++;
            } else {
                blocked++;
            }
        }

        System.out.println("Total Allowed: " + allowed);
        System.out.println("Total Blocked: " + blocked);

        assertEquals(10, allowed);
        assertEquals(0, blocked);

        // Sixth request in the second window must be blocked.
        assertFalse(limiter.allowRequest("Merchant1", 10050));
    }
}