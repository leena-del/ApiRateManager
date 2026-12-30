package com.bz.apiratemanager.limiter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class NaiveRateLimiter implements RateLimiter {

    private int limit;
    private long windowSize;

    private Map<String, List<Long>> merchantRequests =
            new HashMap<>();

    public NaiveRateLimiter(int limit, long windowSize) {
        this.limit = limit;
        this.windowSize = windowSize;
    }

    @Override
    public synchronized boolean allowRequest(
            String merchantId, long timestamp) {

        List<Long> requests = merchantRequests.get(merchantId);

        if (requests == null) {
            requests = new ArrayList<>();
            merchantRequests.put(merchantId, requests);
        }

        // Remove requests outside the current time window
        requests.removeIf(time ->
                time <= timestamp - windowSize);

        // Check the number of recent requests
        if (requests.size() < limit) {
            requests.add(timestamp);
            return true;
        }

        return false;
    }
}
