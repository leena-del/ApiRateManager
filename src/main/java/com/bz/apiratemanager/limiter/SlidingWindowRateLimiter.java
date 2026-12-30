package com.bz.apiratemanager.limiter;

import java.util.HashMap;
import java.util.Map;
public class SlidingWindowRateLimiter implements RateLimiter{
	
	
	private int limit;
    private long windowSize;

    private Map<String, WindowData> merchants = new HashMap<>();

    public SlidingWindowRateLimiter(int limit, long windowSize) {
        this.limit = limit;
        this.windowSize = windowSize;
    }

    private static class WindowData {
        long currentWindowId;
        int currentCount;
        int previousCount;

        WindowData(long windowId) {
            this.currentWindowId = windowId;
            this.currentCount = 0;
            this.previousCount = 0;
        }
    }

	@Override
	public boolean allowRequest(String merchantId, long timestamp) {
		// TODO Auto-generated method stub
		
		long currentWindowId = timestamp / windowSize;

        long elapsedTime = timestamp % windowSize;

        WindowData data = merchants.get(merchantId);

        if (data == null) {
            data = new WindowData(currentWindowId);
            merchants.put(merchantId, data);
        }

        if (currentWindowId > data.currentWindowId) {

            long difference = currentWindowId - data.currentWindowId;

            if (difference == 1) {
                data.previousCount = data.currentCount;
            } else {
                data.previousCount = 0;
            }

            data.currentCount = 0;
            data.currentWindowId = currentWindowId;
        }

        double elapsedRatio = (double) elapsedTime / windowSize;

        double estimatedCount =
                data.previousCount * (1 - elapsedRatio)
                + data.currentCount;

        if (estimatedCount < limit) {
            data.currentCount++;
            return true;
        }
		return false;
	}

}