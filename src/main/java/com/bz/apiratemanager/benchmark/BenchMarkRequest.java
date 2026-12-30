package com.bz.apiratemanager.benchmark;
public class BenchMarkRequest {

    private String merchantId;
    private long timestamp;

    public BenchMarkRequest(String merchantId, long timestamp) {
        this.merchantId = merchantId;
        this.timestamp = timestamp;
    }

	public String getMerchantId() {
        return merchantId;
    }

    public long getTimestamp() {
        return timestamp;
    }
}