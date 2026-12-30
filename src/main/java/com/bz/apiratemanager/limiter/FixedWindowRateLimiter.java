package com.bz.apiratemanager.limiter;

import java.util.HashMap;
import java.util.Map;

public class FixedWindowRateLimiter implements RateLimiter {
	
	private int limit;
    private long windowSize;

    private Map<String, WindowData> merchants = new HashMap<>();

    public FixedWindowRateLimiter(int limit, long windowSize) {
        this.limit = limit;
        this.windowSize = windowSize;
    }

    private static class WindowData {
        long windowId;
        int count;

        WindowData(long windowId) {
            this.windowId = windowId;
            this.count = 0;
        }
    }

	@Override
	public boolean allowRequest(String merchantId, long timestamp) {
		// TODO Auto-generated method stub
		long currentWindow = timestamp / windowSize;

        WindowData data = merchants.get(merchantId);

        if (data == null) {
            data = new WindowData(currentWindow);
            merchants.put(merchantId, data);
        }

        if (data.windowId != currentWindow) {
            data.windowId = currentWindow;
            data.count = 0;
        }

        if (data.count < limit) {
            data.count++;
            return true;
        }
        System.out.println(
        	    "FIXED WINDOW DEBUG: timestamp=" + timestamp +
        	    ", windowId=" + currentWindow +
        	    ", count=" + data.count
        	);
		return false;
	}

}