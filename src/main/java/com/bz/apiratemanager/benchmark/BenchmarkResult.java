package com.bz.apiratemanager.benchmark;
public class BenchmarkResult {

    private String algorithmName;

    private int totalRequests;
    private int allowedRequests;
    private int blockedRequests;

    private long executionTimeNanos;
    private double averageLatencyNanos;
    private double throughput;

    private long p95LatencyNanos;
    private long p99LatencyNanos;
    private long maxLatencyNanos;

    private long memoryUsedBytes;

    public BenchmarkResult(String algorithmName) {
        this.algorithmName = algorithmName;
    }

    public String getAlgorithmName() {
        return algorithmName;
    }

    public void setAlgorithmName(String algorithmName) {
        this.algorithmName = algorithmName;
    }

    public int getTotalRequests() {
        return totalRequests;
    }

    public void setTotalRequests(int totalRequests) {
        this.totalRequests = totalRequests;
    }

    public int getAllowedRequests() {
        return allowedRequests;
    }

    public void setAllowedRequests(int allowedRequests) {
        this.allowedRequests = allowedRequests;
    }

    public int getBlockedRequests() {
        return blockedRequests;
    }

    public void setBlockedRequests(int blockedRequests) {
        this.blockedRequests = blockedRequests;
    }

    public long getExecutionTimeNanos() {
        return executionTimeNanos;
    }

    public void setExecutionTimeNanos(long executionTimeNanos) {
        this.executionTimeNanos = executionTimeNanos;
    }

    public double getAverageLatencyNanos() {
        return averageLatencyNanos;
    }

    public void setAverageLatencyNanos(double averageLatencyNanos) {
        this.averageLatencyNanos = averageLatencyNanos;
    }

    public double getThroughput() {
        return throughput;
    }

    public void setThroughput(double throughput) {
        this.throughput = throughput;
    }

    public long getP95LatencyNanos() {
        return p95LatencyNanos;
    }

    public void setP95LatencyNanos(long p95LatencyNanos) {
        this.p95LatencyNanos = p95LatencyNanos;
    }

    public long getP99LatencyNanos() {
        return p99LatencyNanos;
    }

    public void setP99LatencyNanos(long p99LatencyNanos) {
        this.p99LatencyNanos = p99LatencyNanos;
    }

    public long getMaxLatencyNanos() {
        return maxLatencyNanos;
    }

    public void setMaxLatencyNanos(long maxLatencyNanos) {
        this.maxLatencyNanos = maxLatencyNanos;
    }

    public long getMemoryUsedBytes() {
        return memoryUsedBytes;
    }

    public void setMemoryUsedBytes(long memoryUsedBytes) {
        this.memoryUsedBytes = memoryUsedBytes;
    }
}