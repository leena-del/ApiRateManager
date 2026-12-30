package com.bz.apiratemanager.visualizer;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class VisualizerServiceTest {
    private VisualizerStepRequest request(String algorithm, long timestamp) {
        VisualizerStepRequest request = new VisualizerStepRequest();
        request.setSessionId("test-session");
        request.setMerchantId("Merchant1");
        request.setAlgorithm(algorithm);
        request.setTimestamp(timestamp);
        return request;
    }

    @Test
    void fixedWindowBlocksSixthRequestAndResetsAtBoundary() {
        VisualizerService service = new VisualizerService();
        for (int i = 0; i < 5; i++)
            assertEquals(true, service.step(request("FIXED_WINDOW", 100)).get("accepted"));
        assertEquals(false, service.step(request("FIXED_WINDOW", 100)).get("accepted"));
        assertEquals(true, service.step(request("FIXED_WINDOW", 10_000)).get("accepted"));
    }

    @Test
    void tokenBucketRefillsHalfTokenPerSecond() {
        VisualizerService service = new VisualizerService();
        for (int i = 0; i < 5; i++)
            assertEquals(true, service.step(request("TOKEN_BUCKET", 0)).get("accepted"));
        assertEquals(false, service.step(request("TOKEN_BUCKET", 0)).get("accepted"));
        assertEquals(false, service.step(request("TOKEN_BUCKET", 1_000)).get("accepted"));
        assertEquals(true, service.step(request("TOKEN_BUCKET", 2_000)).get("accepted"));
    }

    @Test
    void slidingWindowReportsWeightedPreviousCount() {
        VisualizerService service = new VisualizerService();
        for (int i = 0; i < 5; i++)
            service.step(request("SLIDING_WINDOW", 0));
        var result = service.step(request("SLIDING_WINDOW", 15_000));
        assertEquals(5, result.get("previousCount"));
        assertEquals(0.5, result.get("previousWindowWeight"));
        assertEquals(3.5, result.get("estimatedCount"));
    }
    @Test
    void advancingTimeRefillsTokensWithoutCreatingARequest() {
        VisualizerService service = new VisualizerService();
        for (int i = 0; i < 5; i++)
            service.step(request("TOKEN_BUCKET", 0));

        var state = service.advance(request("TOKEN_BUCKET", 2_000));
        assertEquals("TIME_ADVANCE", state.get("eventType"));
        assertNull(state.get("accepted"));
        assertEquals(1.0, state.get("tokensAfter"));

        var nextRequest = service.step(request("TOKEN_BUCKET", 2_000));
        assertEquals(true, nextRequest.get("accepted"));
        assertEquals(0.0, nextRequest.get("tokensAfter"));
    }

    @Test
    void advancingTenSecondsResetsFixedWindowWithoutSendingARequest() {
        VisualizerService service = new VisualizerService();
        for (int i = 0; i < 5; i++)
            service.step(request("FIXED_WINDOW", 0));

        var state = service.advance(request("FIXED_WINDOW", 10_000));
        assertEquals(0, state.get("currentCount"));
        assertEquals(true, state.get("reset"));
        assertEquals(true, service.step(request("FIXED_WINDOW", 10_000)).get("accepted"));
    }

}