package com.bz.apiratemanager.benchmark;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.Test;

class BenchmarkTest {

    @Test
    void testAllAlgorithmsBenchmark() {

        BenchmarkService service = new BenchmarkService();

        List<BenchmarkResult> results =
                service.compareAlgorithms(5, 10000, 10000);

        assertEquals(4, results.size());

        for (BenchmarkResult result : results) {

            assertEquals(10000, result.getTotalRequests());

            assertEquals(
                    10000,
                    result.getAllowedRequests()
                    + result.getBlockedRequests()
            );

            assertTrue(result.getExecutionTimeNanos() > 0);
            assertTrue(result.getThroughput() > 0);

            System.out.println("\nAlgorithm: "
                    + result.getAlgorithmName());

            System.out.println("Allowed: "
                    + result.getAllowedRequests());

            System.out.println("Blocked: "
                    + result.getBlockedRequests());

            System.out.println("Execution Time: "
                    + result.getExecutionTimeNanos() + " ns");

            System.out.println("Average Latency: "
                    + result.getAverageLatencyNanos() + " ns");

            System.out.println("Throughput: "
                    + result.getThroughput() + " requests/sec");

            System.out.println("P95 Latency: "
                    + result.getP95LatencyNanos() + " ns");

            System.out.println("P99 Latency: "
                    + result.getP99LatencyNanos() + " ns");

            System.out.println("Maximum Latency: "
                    + result.getMaxLatencyNanos() + " ns");

            System.out.println("Memory Used: "
                    + result.getMemoryUsedBytes() + " bytes");
        }
    }
}
