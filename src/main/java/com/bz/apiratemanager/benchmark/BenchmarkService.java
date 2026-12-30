package com.bz.apiratemanager.benchmark;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.bz.apiratemanager.limiter.*;
import java.util.function.Supplier;

import org.springframework.stereotype.Service;
@Service
public class BenchmarkService {

    public List<BenchmarkResult> compareAlgorithms(
            int limit, long windowSize, int totalRequests) {

        // Create one common dataset
        List<BenchMarkRequest> requests = new ArrayList<>();
        
        for (int i = 0; i < totalRequests; i++) {
        	requests.add(
        			new BenchMarkRequest("Merchant1", i * 10L)
        			);
        }
        // Three warm-up passes give the JVM JIT compiler time to optimize each limiter.
        for (int warmupRound = 0; warmupRound < 3; warmupRound++) {
            warmUp(new NaiveRateLimiter(limit, windowSize), requests);
            warmUp(new FixedWindowRateLimiter(limit, windowSize), requests);
            warmUp(new SlidingWindowRateLimiter(limit, windowSize), requests);
            warmUp(new TokenBucketRateLimiter(
                    limit, (double) limit / (windowSize / 1000.0)), requests);
        }


        List<BenchmarkResult> results = new ArrayList<>();
        
        
        results.add(runRepeatedBenchmark(
                "Naive Rate Limiter",
                () -> new NaiveRateLimiter(limit, windowSize),
                requests, 7));

        results.add(runRepeatedBenchmark(
                "Fixed Window",
                () -> new FixedWindowRateLimiter(limit, windowSize),
                requests, 7));

        results.add(runRepeatedBenchmark(
                "Sliding Window",
                () -> new SlidingWindowRateLimiter(limit, windowSize),
                requests, 7));

        results.add(runRepeatedBenchmark(
                "Token Bucket",
                () -> new TokenBucketRateLimiter(
                        limit,
                        (double) limit / (windowSize / 1000.0)),
                requests, 7));
        

        return results;
    }
    
    private BenchmarkResult runRepeatedBenchmark(
            String name,
            Supplier<RateLimiter> limiterFactory,
            List<BenchMarkRequest> requests,
            int rounds) {

        long totalTime = 0;
        double totalLatency = 0;
        double totalThroughput = 0;
        long totalP95 = 0;
        long totalP99 = 0;
        long totalMemory = 0;
        long maximumLatency = 0;

        int allowed = 0;
        int blocked = 0;

        for (int i = 0; i < rounds; i++) {

            BenchmarkResult result = runBenchmark(
                    name,
                    limiterFactory.get(),
                    requests);

            totalTime += result.getExecutionTimeNanos();
            totalLatency += result.getAverageLatencyNanos();
            totalThroughput += result.getThroughput();
            totalP95 += result.getP95LatencyNanos();
            totalP99 += result.getP99LatencyNanos();
            totalMemory += result.getMemoryUsedBytes();

            maximumLatency = Math.max(
                    maximumLatency,
                    result.getMaxLatencyNanos());

            allowed = result.getAllowedRequests();
            blocked = result.getBlockedRequests();
        }

        BenchmarkResult average = new BenchmarkResult(name);

        average.setTotalRequests(requests.size());
        average.setAllowedRequests(allowed);
        average.setBlockedRequests(blocked);

        average.setExecutionTimeNanos(totalTime / rounds);
        average.setAverageLatencyNanos(totalLatency / rounds);
        average.setThroughput(totalThroughput / rounds);

        average.setP95LatencyNanos(totalP95 / rounds);
        average.setP99LatencyNanos(totalP99 / rounds);

        average.setMaxLatencyNanos(maximumLatency);
        average.setMemoryUsedBytes(totalMemory / rounds);

        return average;
    }

    private void warmUp(RateLimiter limiter, List<BenchMarkRequest> requests) {
		// TODO Auto-generated method stub

    	    for (BenchMarkRequest request : requests) {
    	        limiter.allowRequest(
    	                request.getMerchantId(),
    	                request.getTimestamp());
    	    }
		
	}
    

	private BenchmarkResult runBenchmark(
            String name,
            RateLimiter limiter,
            List<BenchMarkRequest> requests) {

        BenchmarkResult result = new BenchmarkResult(name);

        List<Long> latencies = new ArrayList<>();

        int allowed = 0;
        int blocked = 0;

        long startTime = System.nanoTime();

        // This is a coarse heap-used delta, not exact per-request allocation.
        // Coarse heap-used delta; this is not exact allocation profiling.
        long memoryBefore = usedMemory();

        for (BenchMarkRequest request : requests) {

            long requestStart = System.nanoTime();

            boolean accepted = limiter.allowRequest(
                    request.getMerchantId(),
                    request.getTimestamp());

            long requestEnd = System.nanoTime();

            latencies.add(requestEnd - requestStart);

            if (accepted) {
                allowed++;
            } else {
                blocked++;
            }
        }

        long endTime = System.nanoTime();

        long memoryAfter = usedMemory();

        long executionTime = endTime - startTime;

        Collections.sort(latencies);

        double averageLatency = latencies.stream()
                .mapToLong(Long::longValue)
                .average()
                .orElse(0);

        long p95 = percentile(latencies, 95);
        long p99 = percentile(latencies, 99);

        long maxLatency = latencies.isEmpty()
                ? 0 : latencies.get(latencies.size() - 1);

        double throughput = executionTime > 0
                ? requests.size() /
                  (executionTime / 1_000_000_000.0)
                : 0;

        result.setTotalRequests(requests.size());
        result.setAllowedRequests(allowed);
        result.setBlockedRequests(blocked);
        result.setExecutionTimeNanos(executionTime);
        result.setAverageLatencyNanos(averageLatency);
        result.setThroughput(throughput);
        result.setP95LatencyNanos(p95);
        result.setP99LatencyNanos(p99);
        result.setMaxLatencyNanos(maxLatency);
        result.setMemoryUsedBytes(
                Math.max(0, memoryAfter - memoryBefore));

        return result;
    }

    private long percentile(List<Long> values, int percentile) {

        if (values.isEmpty()) {
            return 0;
        }

        int index = (int) Math.ceil(
                percentile / 100.0 * values.size()) - 1;

        return values.get(index);
    }

    private long usedMemory() {

        Runtime runtime = Runtime.getRuntime();

        return runtime.totalMemory() - runtime.freeMemory();
    }
}