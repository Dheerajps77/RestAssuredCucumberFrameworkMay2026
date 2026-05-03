package com.automation.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Retry utility for handling API failures with exponential backoff.
 * Specifically designed for handling rate limits (429) and intermittent failures.
 *
 * Design Pattern: Retry Pattern with Exponential Backoff
 */
public class RetryUtil {
    private static final Logger logger = LogManager.getLogger(RetryUtil.class);

    private static final int DEFAULT_MAX_RETRIES = 3;
    private static final long DEFAULT_INITIAL_WAIT_TIME = 1000; // 1 second
    private static final double BACKOFF_MULTIPLIER = 2.0;
    private static final long MAX_WAIT_TIME = 60000; // 60 seconds

    private RetryUtil() {
        // Private constructor to prevent instantiation
    }

    /**
     * Executes action with retry logic using exponential backoff.
     * Retries on both rate limit (429) and intermittent failures.
     *
     * @param action Action to execute
     * @return Result from action
     */
    public static <T> T executeWithRetry(RetryAction<T> action) throws Exception {
        return executeWithRetry(action, DEFAULT_MAX_RETRIES, DEFAULT_INITIAL_WAIT_TIME);
    }

    /**
     * Executes action with retry logic using exponential backoff.
     *
     * @param action Action to execute
     * @param maxRetries Maximum number of retries
     * @return Result from action
     */
    public static <T> T executeWithRetry(RetryAction<T> action, int maxRetries) throws Exception {
        return executeWithRetry(action, maxRetries, DEFAULT_INITIAL_WAIT_TIME);
    }

    /**
     * Executes action with retry logic using exponential backoff.
     * Retries on specific HTTP status codes:
     * - 429 (Too Many Requests)
     * - 500, 502, 503, 504 (Server errors)
     *
     * @param action Action to execute
     * @param maxRetries Maximum number of retries
     * @param initialWaitTimeMs Initial wait time in milliseconds
     * @return Result from action
     */
    public static <T> T executeWithRetry(RetryAction<T> action, int maxRetries, long initialWaitTimeMs) throws Exception {
        long waitTime = initialWaitTimeMs;
        int attempt = 0;

        while (attempt < maxRetries) {
            try {
                logger.debug("Attempt {} of {}", attempt + 1, maxRetries);
                return action.execute();
            } catch (Exception e) {
                attempt++;

                if (attempt >= maxRetries) {
                    logger.error("Max retries ({}) exceeded. Throwing exception.", maxRetries);
                    throw e;
                }

                // Check if exception is retriable
                if (isRetriable(e)) {
                    logger.warn("Retriable error on attempt {}. Retrying in {} ms. Error: {}",
                            attempt, waitTime, e.getMessage());
                    try {
                        Thread.sleep(waitTime);
                    } catch (InterruptedException ie) {
                        logger.error("Thread interrupted during retry wait", ie);
                        Thread.currentThread().interrupt();
                        throw new RuntimeException("Retry interrupted", ie);
                    }

                    // Calculate next wait time with exponential backoff
                    waitTime = Math.min((long) (waitTime * BACKOFF_MULTIPLIER), MAX_WAIT_TIME);
                } else {
                    logger.error("Non-retriable error occurred. Not retrying.", e);
                    throw e;
                }
            }
        }

        throw new RuntimeException("Retry logic failed unexpectedly");
    }

    /**
     * Determines if an exception is retriable.
     * Considers rate limit (429) and server errors (5xx) as retriable.
     *
     * @param exception Exception to check
     * @return true if retriable, false otherwise
     */
    private static boolean isRetriable(Exception exception) {
        // Check if it's a rate limit or server error
        String message = exception.getMessage();
        if (message != null) {
            // Check for rate limit (429)
            if (message.contains("429") || message.contains("Too Many Requests")) {
                return true;
            }
            // Check for server errors (500, 502, 503, 504)
            if (message.contains("500") || message.contains("502") ||
                    message.contains("503") || message.contains("504")) {
                return true;
            }
            // Check for connection timeouts
            if (message.contains("timeout") || message.contains("Connection refused") ||
                    message.contains("Connection reset")) {
                return true;
            }
        }
        return false;
    }

    /**
     * Functional interface for retry action.
     * Allows passing a function that may throw exceptions and return a result.
     *
     * @param <T> Return type
     */
    @FunctionalInterface
    public interface RetryAction<T> {
        /**
         * Executes the action that may be retried.
         *
         * @return Result of action
         * @throws Exception if action fails
         */
        T execute() throws Exception;
    }
}