package com.filters;

import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * RateLimitFilter — controls how fast tests send requests to the API.
 * <p>
 * WHAT IT DOES:
 * Acts as a throttle BEFORE each request is sent.
 * Ensures test suite doesn't exceed the API's rate limit.
 * Tracks requests per second (RPS) and waits if limit is about to be hit.
 * Also reads the Retry-After header on 429 responses and waits accordingly.
 * <p>
 * WHY NEED THIS IN TESTS?
 * APIs enforce rate limits (e.g., 10 requests/second).
 * Parallel test runs can easily trigger 429 Too Many Requests.
 * This filter prevents that by spacing requests out automatically.
 * <p>
 * TWO-LEVEL PROTECTION:
 * 1. PRE-SEND throttle: enforce minimum gap between requests (client-side)
 * 2. POST-RECEIVE: if 429 received, read Retry-After and wait (server-side)
 * <p>
 * THREAD SAFETY:
 * AtomicInteger + AtomicLong for counter/timestamp — no synchronized blocks needed.
 * Semaphore controls concurrent request count (max N requests at a time).
 * <p>
 * DESIGN PATTERN: Token Bucket (simplified) + Filter Chain
 * <p>
 * USAGE:
 * // Allow max 5 requests per second
 * builder.addFilter(new RateLimitFilter(5, 1));
 * <p>
 * // Allow max 10 requests per second, max 3 concurrent
 * builder.addFilter(new RateLimitFilter(10, 1, 3));
 */
public class RateLimitFilter implements Filter {

    private static final Logger logger = LogManager.getLogger(RateLimitFilter.class);

    // Rate limit config
    private final int maxRequestsPerWindow;  // e.g., 10 (requests)
    private final long windowSeconds;          // e.g., 1 (per second)
    private final long minGapBetweenMs;        // minimum ms between any two requests

    // Thread-safe counters — AtomicXxx = no synchronized needed
    private final AtomicInteger requestCount = new AtomicInteger(0);
    private final AtomicLong windowStartTime = new AtomicLong(System.currentTimeMillis());
    private final AtomicLong lastRequestTime = new AtomicLong(0);

    // Controls max concurrent requests (optional — null = no limit)
    private final Semaphore concurrencyLimiter;

    /**
     * Create filter with request-per-window rate limit.
     * Minimum gap between requests = windowMs / maxRequests.
     *
     * @param maxRequestsPerWindow Max requests allowed in the time window
     * @param windowSeconds        Time window size in seconds (usually 1)
     */
    public RateLimitFilter(int maxRequestsPerWindow, long windowSeconds) {
        this(maxRequestsPerWindow, windowSeconds, 0);
    }

    /**
     * Create filter with rate limit AND concurrency limit.
     *
     * @param maxRequestsPerWindow Max requests in window
     * @param windowSeconds        Window size in seconds
     * @param maxConcurrent        Max concurrent in-flight requests (0 = unlimited)
     */
    public RateLimitFilter(int maxRequestsPerWindow, long windowSeconds, int maxConcurrent) {
        this.maxRequestsPerWindow = maxRequestsPerWindow;
        this.windowSeconds = windowSeconds;

        // Calculate minimum gap: if 10 req/sec, min gap = 1000/10 = 100ms
        long windowMs = windowSeconds * 1000L;
        this.minGapBetweenMs = windowMs / maxRequestsPerWindow;

        // Semaphore for concurrency control (null if unlimited)
        this.concurrencyLimiter = maxConcurrent > 0 ? new Semaphore(maxConcurrent, true) : null;

        logger.info("RateLimitFilter: max {}/{} sec, min gap: {}ms, concurrency: {}",
                maxRequestsPerWindow, windowSeconds, minGapBetweenMs,
                maxConcurrent > 0 ? maxConcurrent : "unlimited");
    }

    /**
     * Core filter — throttles request rate before sending.
     * <p>
     * HOW IT WORKS:
     * 1. Check if we're in a new time window — reset counter if yes
     * 2. Check if we've hit the limit for this window — wait for next window if yes
     * 3. Enforce minimum gap between consecutive requests
     * 4. Acquire concurrency semaphore (blocks if too many concurrent requests)
     * 5. Send request
     * 6. On 429 response: wait for Retry-After duration
     * 7. Release semaphore
     *
     * @param requestSpec  Outgoing request
     * @param responseSpec Response assertions
     * @param ctx          Filter chain
     * @return Response (may be delayed due to throttling)
     */
    @Override
    public Response filter(FilterableRequestSpecification requestSpec,
                           FilterableResponseSpecification responseSpec,
                           FilterContext ctx) {

        // Step 1 & 2: Window-based rate limiting
        enforceRateLimit();

        // Step 3: Minimum gap enforcement (avoids burst sending)
        enforceMinGap();

        // Step 4: Concurrency control
        if (concurrencyLimiter != null) {
            try {
                // Wait up to 30 seconds to acquire a slot
                boolean acquired = concurrencyLimiter.tryAcquire(30, TimeUnit.SECONDS);
                if (!acquired) {
                    logger.error("Could not acquire concurrency slot in 30 seconds");
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                logger.warn("Interrupted while waiting for concurrency slot");
            }
        }

        Response response;
        try {
            // Update last request timestamp BEFORE sending
            lastRequestTime.set(System.currentTimeMillis());

            // Step 5: Send request
            response = ctx.next(requestSpec, responseSpec);

            // Step 6: Handle 429 response
            if (response.getStatusCode() == 429) {
                handle429Response(response);
            }

        } finally {
            // Step 7: Always release semaphore (even if exception thrown)
            if (concurrencyLimiter != null) {
                concurrencyLimiter.release();
            }
        }

        return response;
    }

    /**
     * Enforce window-based rate limit.
     * Checks if current window is full; waits for next window if needed.
     * Uses synchronized to prevent race conditions between parallel test threads.
     */
    private synchronized void enforceRateLimit() {
        long now = System.currentTimeMillis();
        long windowMs = windowSeconds * 1000L;
        long windowStart = windowStartTime.get();

        // New window started — reset counter
        if (now - windowStart >= windowMs) {
            requestCount.set(0);
            windowStartTime.set(now);
            logger.debug("Rate limit window reset");
        }

        // Check if limit hit in this window
        int currentCount = requestCount.incrementAndGet();
        if (currentCount > maxRequestsPerWindow) {
            // Wait until end of current window
            long waitMs = windowMs - (now - windowStart);
            if (waitMs > 0) {
                logger.warn("Rate limit reached ({}/{}). Waiting {}ms for next window.",
                        currentCount, maxRequestsPerWindow, waitMs);
                try {
                    Thread.sleep(waitMs + 50); // +50ms buffer
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                // Reset for new window
                requestCount.set(1);
                windowStartTime.set(System.currentTimeMillis());
            }
        }
    }

    /**
     * Enforce minimum gap between consecutive requests.
     * Prevents burst sending even within allowed rate.
     */
    private void enforceMinGap() {
        long now = System.currentTimeMillis();
        long lastRequest = lastRequestTime.get();
        long timeSinceLast = now - lastRequest;

        if (lastRequest > 0 && timeSinceLast < minGapBetweenMs) {
            long waitMs = minGapBetweenMs - timeSinceLast;
            logger.debug("Min gap enforcement: waiting {}ms", waitMs);
            try {
                Thread.sleep(waitMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /**
     * Handle 429 Too Many Requests response.
     * Reads Retry-After header and waits the specified duration.
     *
     * @param response The 429 response from server
     */
    private void handle429Response(Response response) {
        String retryAfterHeader = response.getHeader("Retry-After");
        long waitMs = 5000L; // default: 5 seconds if no header

        if (retryAfterHeader != null) {
            try {
                waitMs = Long.parseLong(retryAfterHeader.trim()) * 1000L;
            } catch (NumberFormatException e) {
                logger.debug("Non-numeric Retry-After header: {}", retryAfterHeader);
            }
        }

        logger.warn("429 Too Many Requests received. Backing off {}ms (Retry-After: {})",
                waitMs, retryAfterHeader);

        try {
            Thread.sleep(waitMs);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Get current request count in this window (for monitoring/debugging).
     *
     * @return Requests sent in current window
     */
    public int getCurrentWindowCount() {
        return requestCount.get();
    }
}