package com.filters;
import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * ResponseTimeFilter — measures and enforces API response time SLAs.
 *
 * WHAT IT DOES:
 *   Measures the time each API call takes.
 *   Logs a WARNING if response is slower than the SLA threshold.
 *   Fails the test (throws assertion) if response exceeds a hard limit.
 *   Collects statistics: min/max/average response times per endpoint.
 *
 * WHAT IS SLA?
 *   Service Level Agreement — a performance contract.
 *   Example SLAs:
 *     GET /users      → should respond within 1000ms
 *     POST /orders    → should respond within 2000ms
 *     GET /reports    → should respond within 5000ms (heavy computation)
 *
 * TWO THRESHOLDS:
 *   warnThresholdMs  → log WARNING if exceeded (test still passes)
 *   failThresholdMs  → throw AssertionError if exceeded (test FAILS)
 *
 * DESIGN PATTERN: Filter + Strategy (configurable thresholds)
 * THREAD SAFETY: Yes — ConcurrentHashMap + AtomicLong for stats
 *
 * USAGE:
 *   builder.addFilter(new ResponseTimeFilter(1000, 3000));
 *   // warn if >1s, fail if >3s
 */
public class ResponseTimeFilter implements Filter {

    private static final Logger logger = LogManager.getLogger(ResponseTimeFilter.class);

    // Thresholds
    private final long warnThresholdMs;   // log warning if response exceeds this
    private final long failThresholdMs;   // throw AssertionError if response exceeds this
    private final boolean failOnSlaBreak; // whether to throw or just log on fail threshold

    // Statistics collection — endpoint path → accumulated stats
    // ConcurrentHashMap = thread-safe for parallel tests
    private static final ConcurrentHashMap<String, EndpointStats> stats
            = new ConcurrentHashMap<String, EndpointStats>();

    /**
     * Create filter with warn+fail thresholds.
     * Test fails (throws AssertionError) if failThresholdMs exceeded.
     *
     * @param warnThresholdMs Log warning if response exceeds this (ms)
     * @param failThresholdMs Fail test if response exceeds this (ms)
     */
    public ResponseTimeFilter(long warnThresholdMs, long failThresholdMs) {
        this(warnThresholdMs, failThresholdMs, true);
    }

    /**
     * Full constructor.
     *
     * @param warnThresholdMs Warn threshold in ms
     * @param failThresholdMs Fail threshold in ms
     * @param failOnSlaBreak  true = throw on fail threshold, false = only log
     */
    public ResponseTimeFilter(long warnThresholdMs, long failThresholdMs, boolean failOnSlaBreak) {
        this.warnThresholdMs = warnThresholdMs;
        this.failThresholdMs = failThresholdMs;
        this.failOnSlaBreak  = failOnSlaBreak;
        logger.debug("ResponseTimeFilter: warn {}ms, fail {}ms", warnThresholdMs, failThresholdMs);
    }

    /**
     * Core filter — times the request and checks against SLA.
     *
     * HOW IT WORKS:
     *   1. Record start time BEFORE calling ctx.next()
     *   2. Call ctx.next() to send request + get response
     *   3. Record end time AFTER response received
     *   4. Calculate elapsed = end - start
     *   5. Compare to warn/fail thresholds and log/assert accordingly
     *   6. Update endpoint statistics for reporting
     *
     * NOTE: We use our own timer (System.nanoTime) rather than response.getTime()
     * because response.getTime() may not include SSL handshake and filter overhead.
     *
     * @param requestSpec  Outgoing request
     * @param responseSpec Response assertions
     * @param ctx          Filter chain
     * @return Response from server
     */
    @Override
    public Response filter(FilterableRequestSpecification requestSpec,
                           FilterableResponseSpecification responseSpec,
                           FilterContext ctx) {

        // Record start time using nanoTime (more precise than currentTimeMillis)
        long startNanos = System.nanoTime();

        // Send request
        Response response = ctx.next(requestSpec, responseSpec);

        // Calculate elapsed time in milliseconds
        long elapsedMs = (System.nanoTime() - startNanos) / 1_000_000L;

        // Build endpoint key for stats tracking (method + path, not full URI with params)
        String endpoint = requestSpec.getMethod() + " " + extractPath(requestSpec.getURI());

        // Update statistics
        updateStats(endpoint, elapsedMs);

        // Check thresholds and log/fail accordingly
        checkThresholds(endpoint, elapsedMs, response.getStatusCode());

        return response;
    }

    /**
     * Compare elapsed time against thresholds and act accordingly.
     *
     * @param endpoint   Endpoint identifier for logging
     * @param elapsedMs  Measured response time
     * @param statusCode HTTP status code (logged for context)
     */
    private void checkThresholds(String endpoint, long elapsedMs, int statusCode) {
        if (elapsedMs > failThresholdMs) {
            // CRITICAL: exceeded hard limit
            String message = String.format(
                    "SLA BREACH: %s took %dms (FAIL threshold: %dms, status: %d)",
                    endpoint, elapsedMs, failThresholdMs, statusCode);
            logger.error(message);

            if (failOnSlaBreak) {
                // Fail the test — this is an AssertionError so TestNG/JUnit catches it
                throw new AssertionError(message);
            }

        } else if (elapsedMs > warnThresholdMs) {
            // WARNING: slow but within fail limit
            logger.warn("SLOW RESPONSE: {} took {}ms (warn threshold: {}ms, status: {})",
                    endpoint, elapsedMs, warnThresholdMs, statusCode);

        } else {
            // OK: within SLA
            logger.info("Response time OK: {} = {}ms (status: {})",
                    endpoint, elapsedMs, statusCode);
        }
    }

    /**
     * Update running statistics for this endpoint.
     * Records min, max, total time, request count for average calculation.
     *
     * @param endpoint  Endpoint key
     * @param elapsedMs This request's elapsed time
     */
    private void updateStats(String endpoint, long elapsedMs) {
        // computeIfAbsent = thread-safe "create if not exists"
        EndpointStats endpointStats = stats.computeIfAbsent(endpoint,
                k -> new EndpointStats());
        endpointStats.record(elapsedMs);
    }

    /**
     * Extract path from full URI (strip base URL and query params).
     * Used to group stats by endpoint, not by specific resource IDs.
     * /api/users/101?foo=bar → /api/users/101
     *
     * @param uri Full request URI
     * @return Path portion only
     */
    private String extractPath(String uri) {
        try {
            // Strip query string
            int queryIdx = uri.indexOf('?');
            String withoutQuery = queryIdx > 0 ? uri.substring(0, queryIdx) : uri;

            // Strip scheme + host (keep path only)
            int pathStart = withoutQuery.indexOf("://");
            if (pathStart >= 0) {
                int slashIdx = withoutQuery.indexOf('/', pathStart + 3);
                return slashIdx > 0 ? withoutQuery.substring(slashIdx) : "/";
            }
            return withoutQuery;
        } catch (Exception e) {
            return uri; // fallback: use full URI
        }
    }

    /**
     * Print collected stats summary for all endpoints.
     * Call at end of test suite (e.g., in @AfterSuite) for performance report.
     */
    public static void printStats() {
        if (stats.isEmpty()) {
            logger.info("No response time stats collected.");
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("\n========= RESPONSE TIME STATS =========\n");
        sb.append(String.format("%-40s %8s %8s %8s %8s\n",
                "Endpoint", "Count", "Min(ms)", "Max(ms)", "Avg(ms)"));
        sb.append("-".repeat(80)).append("\n");

        for (java.util.Map.Entry<String, EndpointStats> entry : stats.entrySet()) {
            EndpointStats s = entry.getValue();
            sb.append(String.format("%-40s %8d %8d %8d %8d\n",
                    entry.getKey(),
                    s.getCount(),
                    s.getMinMs(),
                    s.getMaxMs(),
                    s.getAvgMs()));
        }
        sb.append("========================================\n");
        logger.info(sb.toString());
    }

    /**
     * Clear all collected statistics (call between test runs).
     */
    public static void clearStats() {
        stats.clear();
        logger.debug("Response time stats cleared");
    }

    /**
     * Inner class to hold running stats per endpoint.
     * All methods synchronized — accessed from multiple test threads.
     */
    private static class EndpointStats {
        private final AtomicLong count    = new AtomicLong(0);
        private final AtomicLong totalMs  = new AtomicLong(0);
        private volatile long minMs       = Long.MAX_VALUE;
        private volatile long maxMs       = Long.MIN_VALUE;

        /** Record a new measurement — updates min/max/total/count. */
        public synchronized void record(long elapsedMs) {
            count.incrementAndGet();
            totalMs.addAndGet(elapsedMs);
            if (elapsedMs < minMs) minMs = elapsedMs;
            if (elapsedMs > maxMs) maxMs = elapsedMs;
        }

        public long getCount()  { return count.get(); }
        public long getMinMs()  { return minMs == Long.MAX_VALUE ? 0 : minMs; }
        public long getMaxMs()  { return maxMs == Long.MIN_VALUE ? 0 : maxMs; }
        public long getAvgMs()  {
            long c = count.get();
            return c == 0 ? 0 : totalMs.get() / c;
        }
    }
}