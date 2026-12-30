package com.bz.apiratemanager.visualizer;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;

/**
 * Isolated teaching simulator. It never calls payment services or writes to PostgreSQL.
 * Time is supplied by React as a virtual timestamp in milliseconds.
 */
@Service
public class VisualizerService {
    private static final int LIMIT = 5;
    private static final long WINDOW_MS = 10_000L;
    private static final int BUCKET_CAPACITY = 5;
    private static final double REFILL_PER_SECOND = 0.5;

    private final Map<String, FixedState> fixedStates = new ConcurrentHashMap<>();
    private final Map<String, SlidingState> slidingStates = new ConcurrentHashMap<>();
    private final Map<String, BucketState> bucketStates = new ConcurrentHashMap<>();

    private static class FixedState {
        long windowId;
        int count;
        FixedState(long windowId) { this.windowId = windowId; }
    }
    private static class SlidingState {
        long windowId;
        int currentCount;
        int previousCount;
        SlidingState(long windowId) { this.windowId = windowId; }
    }
    private static class BucketState {
        double tokens = BUCKET_CAPACITY;
        long lastRefill;
        BucketState(long timestamp) { this.lastRefill = timestamp; }
    }

    public synchronized Map<String, Object> step(VisualizerStepRequest request) {
        validate(request);
        String algorithm = normalizeAlgorithm(request.getAlgorithm());
        String key = key(request, algorithm);
        long now = request.getTimestamp();
        Map<String, Object> out = base(algorithm, request, now);

        switch (algorithm) {
            case "FIXED_WINDOW" -> fixedWindow(key, now, out, true);
            case "SLIDING_WINDOW" -> slidingWindow(key, now, out, true);
            case "TOKEN_BUCKET" -> tokenBucket(key, now, out, true);
            default -> throw new IllegalArgumentException("Unsupported algorithm: " + algorithm);
        }
        out.put("eventType", "REQUEST");
        return out;
    }

    /** Advances algorithm state without generating or counting an incoming request. */
    public synchronized Map<String, Object> advance(VisualizerStepRequest request) {
        validate(request);
        String algorithm = normalizeAlgorithm(request.getAlgorithm());
        String key = key(request, algorithm);
        long now = request.getTimestamp();
        Map<String, Object> out = base(algorithm, request, now);

        switch (algorithm) {
            case "FIXED_WINDOW" -> fixedWindow(key, now, out, false);
            case "SLIDING_WINDOW" -> slidingWindow(key, now, out, false);
            case "TOKEN_BUCKET" -> tokenBucket(key, now, out, false);
            default -> throw new IllegalArgumentException("Unsupported algorithm: " + algorithm);
        }
        out.put("eventType", "TIME_ADVANCE");
        out.put("accepted", null);
        out.put("explanation", "Virtual time advanced. No incoming request was sent or counted. " + out.get("explanation"));
        return out;
    }

    private void fixedWindow(String key, long now, Map<String, Object> out, boolean incomingRequest) {
        long windowId = Math.floorDiv(now, WINDOW_MS);
        FixedState state = fixedStates.computeIfAbsent(key, k -> new FixedState(windowId));
        boolean reset = state.windowId != windowId;
        if (reset) { state.windowId = windowId; state.count = 0; }
        int before = state.count;
        boolean accepted = incomingRequest && state.count < LIMIT;
        if (accepted) state.count++;
        out.put("accepted", incomingRequest ? accepted : null);
        out.put("windowId", windowId);
        out.put("windowStart", windowId * WINDOW_MS);
        out.put("windowEnd", (windowId + 1) * WINDOW_MS);
        out.put("elapsedInWindowMs", Math.floorMod(now, WINDOW_MS));
        out.put("millisecondsUntilReset", WINDOW_MS - Math.floorMod(now, WINDOW_MS));
        out.put("countBefore", before);
        out.put("currentCount", state.count);
        out.put("remaining", Math.max(0, LIMIT - state.count));
        out.put("reset", reset);
        out.put("stateLabel", state.count + " / " + LIMIT + " requests used");
        out.put("explanation", reset
                ? "A new fixed window began; the counter was reset to zero."
                : incomingRequest ? "The fixed-window counter was " + before + " before this request. " + decision(accepted)
                : "Window counter remains " + state.count + " / " + LIMIT + ".");
    }

    private void slidingWindow(String key, long now, Map<String, Object> out, boolean incomingRequest) {
        long windowId = Math.floorDiv(now, WINDOW_MS);
        long elapsed = Math.floorMod(now, WINDOW_MS);
        SlidingState state = slidingStates.computeIfAbsent(key, k -> new SlidingState(windowId));
        boolean advanced = windowId != state.windowId;
        if (advanced) {
            long difference = windowId - state.windowId;
            state.previousCount = difference == 1 ? state.currentCount : 0;
            state.currentCount = 0;
            state.windowId = windowId;
        }
        double previousWeight = 1.0 - ((double) elapsed / WINDOW_MS);
        double estimatedBefore = state.previousCount * previousWeight + state.currentCount;
        boolean accepted = incomingRequest && estimatedBefore < LIMIT;
        if (accepted) state.currentCount++;
        double estimatedAfter = state.previousCount * previousWeight + state.currentCount;
        out.put("accepted", incomingRequest ? accepted : null);
        out.put("windowId", windowId);
        out.put("windowStart", windowId * WINDOW_MS);
        out.put("windowEnd", (windowId + 1) * WINDOW_MS);
        out.put("elapsedInWindowMs", elapsed);
        out.put("previousCount", state.previousCount);
        out.put("currentCount", state.currentCount);
        out.put("previousWindowWeight", round(previousWeight));
        out.put("estimatedBefore", round(estimatedBefore));
        out.put("estimatedCount", round(estimatedAfter));
        out.put("remaining", Math.max(0, round(LIMIT - estimatedAfter)));
        out.put("reset", advanced);
        out.put("stateLabel", "Estimated load " + round(estimatedAfter) + " / " + LIMIT);
        out.put("explanation", "Previous window: " + state.previousCount + " × " + round(previousWeight)
                + " weight; current window: " + state.currentCount + ". Estimated total = "
                + round(estimatedAfter) + (incomingRequest ? ". " + decision(accepted) : ". No request was counted."));
    }

    private void tokenBucket(String key, long now, Map<String, Object> out, boolean incomingRequest) {
        BucketState state = bucketStates.computeIfAbsent(key, k -> new BucketState(now));
        long elapsed = Math.max(0L, now - state.lastRefill);
        double beforeRefill = state.tokens;
        state.tokens = Math.min(BUCKET_CAPACITY, state.tokens + (elapsed / 1000.0) * REFILL_PER_SECOND);
        double actualAdded = state.tokens - beforeRefill;
        state.lastRefill = Math.max(state.lastRefill, now);
        double beforeConsume = state.tokens;
        boolean accepted = incomingRequest && state.tokens >= 1.0;
        if (accepted) state.tokens -= 1.0;
        out.put("accepted", incomingRequest ? accepted : null);
        out.put("capacity", BUCKET_CAPACITY);
        out.put("tokensBeforeRefill", round(beforeRefill));
        out.put("refillAdded", round(actualAdded));
        out.put("tokensBeforeConsume", round(beforeConsume));
        out.put("tokensAfter", round(state.tokens));
        out.put("refillRatePerSecond", REFILL_PER_SECOND);
        out.put("elapsedSinceLastRequestMs", elapsed);
        out.put("stateLabel", round(state.tokens) + " / " + BUCKET_CAPACITY + " tokens");
        out.put("explanation", "Elapsed time: " + elapsed + " ms; refill added " + round(actualAdded)
                + " token(s), up to capacity " + BUCKET_CAPACITY + ". "
                + (incomingRequest ? (accepted ? "One token was consumed. " : "Fewer than one token was available; none was consumed. ")
                : "No token was consumed because this was only a time advance. ")
                + (incomingRequest ? decision(accepted) : "Current token balance updated."));
    }

    public synchronized void reset(String sessionId) {
        if (sessionId == null || sessionId.isBlank()) return;
        String prefix = sessionId.trim() + ":";
        fixedStates.keySet().removeIf(k -> k.startsWith(prefix));
        slidingStates.keySet().removeIf(k -> k.startsWith(prefix));
        bucketStates.keySet().removeIf(k -> k.startsWith(prefix));
    }

    private Map<String, Object> base(String algorithm, VisualizerStepRequest request, long now) {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("algorithm", algorithm);
        out.put("merchantId", request.getMerchantId());
        out.put("timestamp", now);
        out.put("limit", LIMIT);
        out.put("windowSizeMs", WINDOW_MS);
        return out;
    }
    private String key(VisualizerStepRequest r, String algorithm) {
        return r.getSessionId().trim() + ":" + r.getMerchantId().trim() + ":" + algorithm;
    }
    private String normalizeAlgorithm(String value) { return value.trim().toUpperCase(); }
    private void validate(VisualizerStepRequest r) {
        if (r == null || r.getSessionId() == null || r.getSessionId().isBlank()) throw new IllegalArgumentException("sessionId is required.");
        if (r.getMerchantId() == null || r.getMerchantId().isBlank()) throw new IllegalArgumentException("merchantId is required.");
        if (r.getAlgorithm() == null || r.getAlgorithm().isBlank()) throw new IllegalArgumentException("algorithm is required.");
        if (r.getTimestamp() < 0) throw new IllegalArgumentException("timestamp must be zero or greater.");
        String a = normalizeAlgorithm(r.getAlgorithm());
        if (!a.equals("FIXED_WINDOW") && !a.equals("SLIDING_WINDOW") && !a.equals("TOKEN_BUCKET"))
            throw new IllegalArgumentException("Algorithm must be FIXED_WINDOW, SLIDING_WINDOW, or TOKEN_BUCKET.");
    }
    private String decision(boolean accepted) { return accepted ? "Request ACCEPTED." : "Request BLOCKED because the rate limit was reached."; }
    private double round(double value) { return Math.round(value * 100.0) / 100.0; }
}