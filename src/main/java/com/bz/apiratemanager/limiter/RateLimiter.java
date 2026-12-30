package com.bz.apiratemanager.limiter;

public interface RateLimiter {
 boolean allowRequest(String merchantId,long timestamp);
}
