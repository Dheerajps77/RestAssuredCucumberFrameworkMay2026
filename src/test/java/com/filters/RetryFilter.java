package com.filters;
import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * RetryFilter — automatically retries failed requests with exponential backoff.
 *
 * WHAT IT DOES:
 *   Retries a request when the server returns a transient error code (429, 503, 504).
 *   Waits between retries using exponential backoff: 1s → 2s → 4s → 8s...
 *   Stops retrying after maxRetries attempts and returns the last response.
 *
 * WHAT IS TRANSIENT ERROR?
 *   Errors that might go away if you wait and try again:
 *   - 429 Too Many Requests  → server is rate-limiting — wait before retry
 *   - 503 Service Unavailable → server temporarily overloaded
 *   - 504 Gateway Timeout    → upstream backend timed out
 *
 *   These are NOT retried (permanent errors):
 *   - 400 Bad Request  → request is wrong, retrying won't fix it
 *   - 401 Unauthorized → need to refresh token first
 *   - 404 Not Found    → resource doesn't exist, retrying won't create it
 *
 * EXPONENTIAL BACKOFF:
 *   Attempt 1: wait 1000ms
 *   Attempt 2: wait 2000ms
 *   Attempt 3: wait 4000ms
 *   Total max wait (3 retries): 7 seconds
 *   Prevents "retry storm" — all tests hammering a struggling server at once.
 *
 * DESIGN PATTERN: Filter Chain + Template Method
 * THREAD SAFETY: Yes — no shared mutable state (retry counters are local to each call)
 *
 * USAGE:
 *   builder.addFilter(new RetryFilter(3));        // retry up to 3 times
 *   builder.addFilter(new RetryFilter(2, 500));   // 2 retries, start with 500ms wait
 */
public class RetryFilter implements Filter {

    private static final Logger logger = LogManager.getLogger(RetryFilter.class);

    // Status codes worth retrying — transient server-side issues
    private static final Set<Integer> DEFAULT_RETRYABLE_CODES = new HashSet<Integer>(
            Arrays.asList(429, 503, 504)
    );

    // Configuration
    private final int         maxRetries;
    private final long        baseWaitMs;       // initial wait before first retry
    private final Set<Integer> retryableCodes;  // which codes trigger retry

    /**
     * Create RetryFilter with default settings.
     * Retries on 429/503/504, starting with 1 second wait, doubling each retry.
     *
     * @param maxRetries Maximum number of retries (1–5 recommended)
     */
    public RetryFilter(int maxRetries) {
        this(maxRetries, 1000L, DEFAULT_RETRYABLE_CODES);
    }

    /**
     * Create RetryFilter with custom base wait time.
     *
     * @param maxRetries  Max retry attempts
     * @param baseWaitMs  Initial wait in ms (doubled each retry: 500 → 1000 → 2000)
     */
    public RetryFilter(int maxRetries, long baseWaitMs) {
        this(maxRetries, baseWaitMs, DEFAULT_RETRYABLE_CODES);
    }

    /**
     * Full constructor — full control over retry behaviour.
     *
     * @param maxRetries    Max retry attempts
     * @param baseWaitMs    Base wait time in ms
     * @param retryableCodes Set of status codes that trigger a retry
     */
    public RetryFilter(int maxRetries, long baseWaitMs, Set<Integer> retryableCodes) {
        this.maxRetries    = maxRetries;
        this.baseWaitMs    = baseWaitMs;
        this.retryableCodes = retryableCodes;
        logger.debug("RetryFilter created — maxRetries: {}, baseWait: {}ms, codes: {}",
                maxRetries, baseWaitMs, retryableCodes);
    }

    /**
     * Core filter method — retry logic lives here.
     *
     * HOW IT WORKS:
     *   1. Send request via ctx.next() — get first response
     *   2. Check if status code is in retryable list
     *   3. If yes and retries remain: wait, then call ctx.next() again (retry)
     *   4. Keep going until: success OR retries exhausted
     *   5. Return whatever the last response was
     *
     * @param requestSpec  Outgoing request (same spec resent on each retry)
     * @param responseSpec Response expectations
     * @param ctx          Filter chain
     * @return Last response received (success or final failure)
     */
    @Override
    public Response filter(FilterableRequestSpecification requestSpec,
                           FilterableResponseSpecification responseSpec,
                           FilterContext ctx) {

        Response response = null;

        for (int attempt = 1; attempt <= maxRetries + 1; attempt++) {
            // Send request (or retry)
            response = ctx.next(requestSpec, responseSpec);
            int statusCode = response.getStatusCode();

            // Check if retry needed
            if (!retryableCodes.contains(statusCode)) {
                // Success or non-retryable error — return immediately
                if (attempt > 1) {
                    logger.info("Request succeeded on attempt {}/{}", attempt, maxRetries + 1);
                }
                return response;
            }

            // Retry needed — check if we have attempts left
            if (attempt > maxRetries) {
                logger.error("All {} retries exhausted. Last status: {}. Returning final response.",
                        maxRetries, statusCode);
                break;
            }

            // Calculate wait time with exponential backoff
            // Attempt 1: baseWait * 2^0 = baseWait
            // Attempt 2: baseWait * 2^1 = 2x baseWait
            // Attempt 3: baseWait * 2^2 = 4x baseWait
            long waitMs = baseWaitMs * (long) Math.pow(2, attempt - 1);

            // If server gave us Retry-After header, respect it (parse seconds to ms)
            String retryAfterHeader = response.getHeader("Retry-After");
            if (retryAfterHeader != null) {
                try {
                    long retryAfterMs = Long.parseLong(retryAfterHeader.trim()) * 1000L;
                    waitMs = Math.max(waitMs, retryAfterMs); // use whichever is longer
                    logger.info("Server Retry-After header: {} seconds", retryAfterHeader);
                } catch (NumberFormatException e) {
                    logger.debug("Could not parse Retry-After header: {}", retryAfterHeader);
                }
            }

            logger.warn("Status {} received. Retrying in {}ms... (attempt {}/{})",
                    statusCode, waitMs, attempt, maxRetries);

            // Wait before retry
            try {
                Thread.sleep(waitMs);
            } catch (InterruptedException e) {
                // Restore interrupted flag — don't swallow it
                Thread.currentThread().interrupt();
                logger.warn("Retry sleep interrupted — stopping retries");
                break;
            }
        }

        return response;
    }

    /**
     * Add a status code to the retryable list at runtime.
     * Example: add 500 to also retry on server errors.
     *
     * @param statusCode Status code to treat as retryable
     */
    public void addRetryableCode(int statusCode) {
        retryableCodes.add(statusCode);
        logger.info("Added retryable status code: {}", statusCode);
    }

    /**
     * Remove a status code from the retryable list.
     * Example: remove 429 if you want rate-limiting to fail tests immediately.
     *
     * @param statusCode Status code to remove from retryable list
     */
    public void removeRetryableCode(int statusCode) {
        retryableCodes.remove(statusCode);
        logger.info("Removed retryable status code: {}", statusCode);
    }

    /**
     * Get max configured retries.
     *
     * @return Max retry count
     */
    public int getMaxRetries() {
        return maxRetries;
    }
}