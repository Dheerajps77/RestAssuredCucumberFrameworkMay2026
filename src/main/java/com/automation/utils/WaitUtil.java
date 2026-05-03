package com.automation.utils;

import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.concurrent.TimeUnit;
import java.util.function.Predicate;

/**
 * Wait utility class for handling various wait scenarios in API testing.
 * Provides wait mechanisms for:
 * - Response conditions
 * - API polling
 * - Specific status codes
 * - Custom conditions
 *
 * FEATURES:
 * - Configurable timeout and polling intervals
 * - Explicit waits for conditions
 * - Polling with backoff
 * - Fluent API design
 *
 * USAGE:
 * WaitUtil.waitForCondition(() -> response.getStatusCode() == 200, 5000);
 * WaitUtil.pollUntilStatusCode(200, 30000);
 */
public class WaitUtil {
    private static final Logger logger = LogManager.getLogger(WaitUtil.class);

    private static final int DEFAULT_TIMEOUT_MS = 10000;
    private static final int DEFAULT_POLL_INTERVAL_MS = 1000;

    /**
     * Waits for a condition to be true within given timeout.
     *
     * @param condition Predicate to evaluate
     * @param timeoutMs Timeout in milliseconds
     * @return true if condition met before timeout, false otherwise
     */
    public static boolean waitForCondition(Predicate<Void> condition, long timeoutMs) {
        logger.info("Waiting for condition with timeout: {}ms", timeoutMs);
        long startTime = System.currentTimeMillis();
        long pollInterval = 500;

        while ((System.currentTimeMillis() - startTime) < timeoutMs) {
            try {
                if (condition.test(null)) {
                    logger.info("Condition met successfully");
                    return true;
                }
                Thread.sleep(pollInterval);
            } catch (InterruptedException e) {
                logger.error("Wait interrupted", e);
                Thread.currentThread().interrupt();
                return false;
            }
        }

        logger.warn("Condition not met within timeout: {}ms", timeoutMs);
        return false;
    }

    /**
     * Waits for a condition with default timeout (10 seconds).
     *
     * @param condition Predicate to evaluate
     * @return true if condition met, false otherwise
     */
    public static boolean waitForCondition(Predicate<Void> condition) {
        return waitForCondition(condition, DEFAULT_TIMEOUT_MS);
    }

    /**
     * Waits for specific response status code.
     *
     * @param expectedStatus Expected status code
     * @param timeoutMs Timeout in milliseconds
     * @param responseSupplier Function that returns Response
     * @return true if status code matched before timeout
     */
    public static boolean waitForStatusCode(int expectedStatus, long timeoutMs,
                                            com.automation.utils.RetryUtil.RetryAction<Response> responseSupplier) {
        logger.info("Waiting for status code: {} with timeout: {}ms", expectedStatus, timeoutMs);
        long startTime = System.currentTimeMillis();
        long pollInterval = 1000;

        while ((System.currentTimeMillis() - startTime) < timeoutMs) {
            try {
                Response response = responseSupplier.execute();
                if (response.getStatusCode() == expectedStatus) {
                    logger.info("Status code {} received successfully", expectedStatus);
                    return true;
                }
                logger.debug("Current status code: {}, expected: {}", response.getStatusCode(), expectedStatus);
                Thread.sleep(pollInterval);
            } catch (Exception e) {
                logger.error("Error during status code polling", e);
                try {
                    Thread.sleep(pollInterval);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                }
            }
        }

        logger.warn("Status code {} not received within timeout: {}ms", expectedStatus, timeoutMs);
        return false;
    }

    /**
     * Waits for response condition to be true.
     *
     * @param responseCondition Predicate that takes Response
     * @param timeoutMs Timeout in milliseconds
     * @param responseSupplier Function that returns Response
     * @return true if condition met before timeout
     */
    public static <T extends Response> boolean waitForResponseCondition(
            Predicate<T> responseCondition,
            long timeoutMs,
            com.automation.utils.RetryUtil.RetryAction<T> responseSupplier) {
        logger.info("Waiting for response condition with timeout: {}ms", timeoutMs);
        long startTime = System.currentTimeMillis();
        long pollInterval = 1000;

        while ((System.currentTimeMillis() - startTime) < timeoutMs) {
            try {
                T response = responseSupplier.execute();
                if (responseCondition.test(response)) {
                    logger.info("Response condition met successfully");
                    return true;
                }
                Thread.sleep(pollInterval);
            } catch (Exception e) {
                logger.error("Error during response condition polling", e);
                try {
                    Thread.sleep(pollInterval);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                }
            }
        }

        logger.warn("Response condition not met within timeout: {}ms", timeoutMs);
        return false;
    }

    /**
     * Explicit wait with custom timeout and poll interval.
     *
     * @param timeout Timeout value
     * @param unit TimeUnit (SECONDS, MILLISECONDS, etc.)
     * @param pollInterval Poll interval value
     * @param pollUnit Poll interval unit
     * @param condition Condition to wait for
     * @return true if condition met
     */
    public static boolean explicitWait(long timeout, TimeUnit unit,
                                       long pollInterval, TimeUnit pollUnit,
                                       Predicate<Void> condition) {
        long timeoutMs = unit.toMillis(timeout);
        long pollIntervalMs = pollUnit.toMillis(pollInterval);

        logger.info("Explicit wait - Timeout: {}ms, Poll Interval: {}ms", timeoutMs, pollIntervalMs);

        long startTime = System.currentTimeMillis();

        while ((System.currentTimeMillis() - startTime) < timeoutMs) {
            try {
                if (condition.test(null)) {
                    logger.info("Condition met successfully");
                    return true;
                }
                Thread.sleep(pollIntervalMs);
            } catch (InterruptedException e) {
                logger.error("Explicit wait interrupted", e);
                Thread.currentThread().interrupt();
                return false;
            }
        }

        logger.warn("Condition not met within timeout");
        return false;
    }

    /**
     * Fluent API for waiting.
     *
     * @return WaitBuilder instance
     */
    public static WaitBuilder waitFor() {
        return new WaitBuilder();
    }

    /**
     * Fluent builder for wait operations.
     */
    public static class WaitBuilder {
        private long timeoutMs = DEFAULT_TIMEOUT_MS;
        private long pollIntervalMs = DEFAULT_POLL_INTERVAL_MS;

        public WaitBuilder timeout(long ms) {
            this.timeoutMs = ms;
            return this;
        }

        public WaitBuilder pollInterval(long ms) {
            this.pollIntervalMs = ms;
            return this;
        }

        public boolean until(Predicate<Void> condition) {
            logger.info("Fluent wait - Timeout: {}ms, Poll: {}ms", timeoutMs, pollIntervalMs);
            long startTime = System.currentTimeMillis();

            while ((System.currentTimeMillis() - startTime) < timeoutMs) {
                try {
                    if (condition.test(null)) {
                        return true;
                    }
                    Thread.sleep(pollIntervalMs);
                } catch (InterruptedException e) {
                    logger.error("Fluent wait interrupted", e);
                    Thread.currentThread().interrupt();
                    return false;
                }
            }
            return false;
        }
    }

    /**
     * Simple sleep utility (in seconds).
     *
     * @param seconds Seconds to sleep
     */
    public static void sleep(int seconds) {
        logger.debug("Sleeping for {} seconds", seconds);
        try {
            Thread.sleep(seconds * 1000L);
        } catch (InterruptedException e) {
            logger.error("Sleep interrupted", e);
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Simple sleep utility (in milliseconds).
     *
     * @param milliseconds Milliseconds to sleep
     */
    public static void sleepMs(long milliseconds) {
        logger.debug("Sleeping for {} milliseconds", milliseconds);
        try {
            Thread.sleep(milliseconds);
        } catch (InterruptedException e) {
            logger.error("Sleep interrupted", e);
            Thread.currentThread().interrupt();
        }
    }
}
