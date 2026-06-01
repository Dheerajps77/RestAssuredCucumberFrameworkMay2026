package com.automation.assertions;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * HardAssertion Utility Class
 * 
 * Hard Assertions: When an assertion fails, test execution stops immediately.
 * All assertions must pass, otherwise the entire test is marked as FAILED.
 * Used when you want immediate test failure on any condition mismatch.
 * 
 * Design Pattern: Utility/Helper
 */
public class HardAssertions {
    private static final Logger logger = LogManager.getLogger(HardAssertions.class);

    private HardAssertions() {
        // Private constructor to prevent instantiation
    }

    // ====================================
    // STRING ASSERTIONS
    // ====================================

    /**
     * Assert that actual string equals expected string.
     * Case-sensitive comparison.
     *
     * @param actual Actual string value
     * @param expected Expected string value
     * @param message Failure message
     */
    public static void assertEquals(String actual, String expected, String message) {
        if (!actual.equals(expected)) {
            String errorMsg = String.format("%s | Expected: '%s' but got: '%s'", message, expected, actual);
            logger.error(errorMsg);
            throw new AssertionError(errorMsg);
        }
        logger.info("✓ String Assertion Passed: " + message);
    }

    /**
     * Assert that actual string equals expected string (without message).
     */
    public static void assertEquals(String actual, String expected) {
        assertEquals(actual, expected, "String equality check");
    }

    /**
     * Assert that actual string contains expected substring.
     *
     * @param actual Actual string value
     * @param substring Expected substring
     * @param message Failure message
     */
    public static void assertContains(String actual, String substring, String message) {
        if (!actual.contains(substring)) {
            String errorMsg = String.format("%s | Expected string '%s' to contain: '%s'", message, actual, substring);
            logger.error(errorMsg);
            throw new AssertionError(errorMsg);
        }
        logger.info("✓ String Contains Assertion Passed: " + message);
    }

    /**
     * Assert that actual string not equals expected string.
     *
     * @param actual Actual string value
     * @param expected Expected string value
     * @param message Failure message
     */
    public static void assertNotEquals(String actual, String expected, String message) {
        if (actual.equals(expected)) {
            String errorMsg = String.format("%s | Expected: '%s' NOT to equal: '%s'", message, actual, expected);
            logger.error(errorMsg);
            throw new AssertionError(errorMsg);
        }
        logger.info("✓ String Not Equals Assertion Passed: " + message);
    }

    /**
     * Assert that string is empty.
     *
     * @param actual String to check
     * @param message Failure message
     */
    public static void assertEmpty(String actual, String message) {
        if (actual != null && !actual.isEmpty()) {
            String errorMsg = String.format("%s | Expected empty string but got: '%s'", message, actual);
            logger.error(errorMsg);
            throw new AssertionError(errorMsg);
        }
        logger.info("✓ String Empty Assertion Passed: " + message);
    }

    /**
     * Assert that string is not empty.
     *
     * @param actual String to check
     * @param message Failure message
     */
    public static void assertNotEmpty(String actual, String message) {
        if (actual == null || actual.isEmpty()) {
            String errorMsg = String.format("%s | Expected non-empty string but got: '%s'", message, actual);
            logger.error(errorMsg);
            throw new AssertionError(errorMsg);
        }
        logger.info("✓ String Not Empty Assertion Passed: " + message);
    }

    // ====================================
    // NUMERIC ASSERTIONS
    // ====================================

    /**
     * Assert that actual integer equals expected integer.
     *
     * @param actual Actual integer value
     * @param expected Expected integer value
     * @param message Failure message
     */
    public static void assertEquals(int actual, int expected, String message) {
        if (actual != expected) {
            String errorMsg = String.format("%s | Expected: %d but got: %d", message, expected, actual);
            logger.error(errorMsg);
            throw new AssertionError(errorMsg);
        }
        logger.info("✓ Integer Assertion Passed: " + message);
    }

    /**
     * Assert that actual long equals expected long.
     *
     * @param actual Actual long value
     * @param expected Expected long value
     * @param message Failure message
     */
    public static void assertEquals(long actual, long expected, String message) {
        if (actual != expected) {
            String errorMsg = String.format("%s | Expected: %d but got: %d", message, expected, actual);
            logger.error(errorMsg);
            throw new AssertionError(errorMsg);
        }
        logger.info("✓ Long Assertion Passed: " + message);
    }

    /**
     * Assert that actual double equals expected double (with delta).
     *
     * @param actual Actual double value
     * @param expected Expected double value
     * @param delta Acceptable difference
     * @param message Failure message
     */
    public static void assertEquals(double actual, double expected, double delta, String message) {
        if (Math.abs(actual - expected) > delta) {
            String errorMsg = String.format("%s | Expected: %.2f but got: %.2f (delta: %.2f)", message, expected, actual, delta);
            logger.error(errorMsg);
            throw new AssertionError(errorMsg);
        }
        logger.info("✓ Double Assertion Passed: " + message);
    }

    /**
     * Assert that actual number is greater than expected.
     *
     * @param actual Actual value
     * @param expected Expected minimum value
     * @param message Failure message
     */
    public static void assertGreaterThan(int actual, int expected, String message) {
        if (actual <= expected) {
            String errorMsg = String.format("%s | Expected %d to be greater than: %d", message, actual, expected);
            logger.error(errorMsg);
            throw new AssertionError(errorMsg);
        }
        logger.info("✓ Greater Than Assertion Passed: " + message);
    }

    /**
     * Assert that actual number is less than expected.
     *
     * @param actual Actual value
     * @param expected Expected maximum value
     * @param message Failure message
     */
    public static void assertLessThan(int actual, int expected, String message) {
        if (actual >= expected) {
            String errorMsg = String.format("%s | Expected %d to be less than: %d", message, actual, expected);
            logger.error(errorMsg);
            throw new AssertionError(errorMsg);
        }
        logger.info("✓ Less Than Assertion Passed: " + message);
    }

    /**
     * Assert that actual number is greater than or equal to expected.
     *
     * @param actual Actual value
     * @param expected Expected minimum value
     * @param message Failure message
     */
    public static void assertGreaterThanOrEqual(int actual, int expected, String message) {
        if (actual < expected) {
            String errorMsg = String.format("%s | Expected %d to be >= %d", message, actual, expected);
            logger.error(errorMsg);
            throw new AssertionError(errorMsg);
        }
        logger.info("✓ Greater Than Or Equal Assertion Passed: " + message);
    }

    /**
     * Assert that actual number is less than or equal to expected.
     *
     * @param actual Actual value
     * @param expected Expected maximum value
     * @param message Failure message
     */
    public static void assertLessThanOrEqual(int actual, int expected, String message) {
        if (actual > expected) {
            String errorMsg = String.format("%s | Expected %d to be <= %d", message, actual, expected);
            logger.error(errorMsg);
            throw new AssertionError(errorMsg);
        }
        logger.info("✓ Less Than Or Equal Assertion Passed: " + message);
    }

    // ====================================
    // BOOLEAN ASSERTIONS
    // ====================================

    /**
     * Assert that condition is true.
     *
     * @param condition Condition to check
     * @param message Failure message
     */
    public static void assertTrue(boolean condition, String message) {
        if (!condition) {
            String errorMsg = String.format("%s | Expected condition to be TRUE but was FALSE", message);
            logger.error(errorMsg);
            throw new AssertionError(errorMsg);
        }
        logger.info("✓ Assert True Passed: " + message);
    }

    /**
     * Assert that condition is false.
     *
     * @param condition Condition to check
     * @param message Failure message
     */
    public static void assertFalse(boolean condition, String message) {
        if (condition) {
            String errorMsg = String.format("%s | Expected condition to be FALSE but was TRUE", message);
            logger.error(errorMsg);
            throw new AssertionError(errorMsg);
        }
        logger.info("✓ Assert False Passed: " + message);
    }

    // ====================================
    // OBJECT ASSERTIONS
    // ====================================

    /**
     * Assert that object is not null.
     *
     * @param object Object to check
     * @param message Failure message
     */
    public static void assertNotNull(Object object, String message) {
        if (object == null) {
            String errorMsg = String.format("%s | Expected object to not be null", message);
            logger.error(errorMsg);
            throw new AssertionError(errorMsg);
        }
        logger.info("✓ Not Null Assertion Passed: " + message);
    }

    /**
     * Assert that object is null.
     *
     * @param object Object to check
     * @param message Failure message
     */
    public static void assertNull(Object object, String message) {
        if (object != null) {
            String errorMsg = String.format("%s | Expected object to be null but was: %s", message, object);
            logger.error(errorMsg);
            throw new AssertionError(errorMsg);
        }
        logger.info("✓ Null Assertion Passed: " + message);
    }

    /**
     * Assert that two objects are equal.
     *
     * @param actual Actual object
     * @param expected Expected object
     * @param message Failure message
     */
    public static void assertEquals(Object actual, Object expected, String message) {
        if (!actual.equals(expected)) {
            String errorMsg = String.format("%s | Expected: %s but got: %s", message, expected, actual);
            logger.error(errorMsg);
            throw new AssertionError(errorMsg);
        }
        logger.info("✓ Object Equality Assertion Passed: " + message);
    }

    /**
     * Assert that two objects are not equal.
     *
     * @param actual Actual object
     * @param expected Expected object
     * @param message Failure message
     */
    public static void assertNotEquals(Object actual, Object expected, String message) {
        if (actual.equals(expected)) {
            String errorMsg = String.format("%s | Expected: %s NOT to equal: %s", message, actual, expected);
            logger.error(errorMsg);
            throw new AssertionError(errorMsg);
        }
        logger.info("✓ Object Not Equals Assertion Passed: " + message);
    }

    // ====================================
    // ARRAY ASSERTIONS
    // ====================================

    /**
     * Assert that array contains element.
     *
     * @param array Array to search
     * @param element Element to find
     * @param message Failure message
     */
    public static void assertArrayContains(Object[] array, Object element, String message) {
        boolean found = false;
        for (Object item : array) {
            if (item.equals(element)) {
                found = true;
                break;
            }
        }
        if (!found) {
            String errorMsg = String.format("%s | Expected array to contain: %s", message, element);
            logger.error(errorMsg);
            throw new AssertionError(errorMsg);
        }
        logger.info("✓ Array Contains Assertion Passed: " + message);
    }

    /**
     * Assert that array length equals expected length.
     *
     * @param array Array to check
     * @param expectedLength Expected length
     * @param message Failure message
     */
    public static void assertArrayLength(Object[] array, int expectedLength, String message) {
        if (array.length != expectedLength) {
            String errorMsg = String.format("%s | Expected array length: %d but got: %d", message, expectedLength, array.length);
            logger.error(errorMsg);
            throw new AssertionError(errorMsg);
        }
        logger.info("✓ Array Length Assertion Passed: " + message);
    }

    // ====================================
    // HTTP RESPONSE ASSERTIONS
    // ====================================

    /**
     * Assert that HTTP status code equals expected.
     *
     * @param actualStatusCode Actual status code
     * @param expectedStatusCode Expected status code
     * @param message Failure message
     */
    public static void assertStatusCode(int actualStatusCode, int expectedStatusCode, String message) {
        assertEquals(actualStatusCode, expectedStatusCode, "HTTP Status Code: " + message);
    }

    /**
     * Assert that HTTP status code is 200 OK.
     *
     * @param actualStatusCode Actual status code
     * @param message Failure message
     */
    public static void assertStatusOk(int actualStatusCode, String message) {
        assertEquals(actualStatusCode, 200, "Status should be 200 OK: " + message);
    }

    /**
     * Assert that HTTP status code is 201 Created.
     *
     * @param actualStatusCode Actual status code
     * @param message Failure message
     */
    public static void assertStatusCreated(int actualStatusCode, String message) {
        assertEquals(actualStatusCode, 201, "Status should be 201 Created: " + message);
    }

    /**
     * Assert that HTTP status code is 400 Bad Request.
     *
     * @param actualStatusCode Actual status code
     * @param message Failure message
     */
    public static void assertStatusBadRequest(int actualStatusCode, String message) {
        assertEquals(actualStatusCode, 400, "Status should be 400 Bad Request: " + message);
    }

    /**
     * Assert that HTTP status code is 401 Unauthorized.
     *
     * @param actualStatusCode Actual status code
     * @param message Failure message
     */
    public static void assertStatusUnauthorized(int actualStatusCode, String message) {
        assertEquals(actualStatusCode, 401, "Status should be 401 Unauthorized: " + message);
    }

    /**
     * Assert that HTTP status code is 403 Forbidden.
     *
     * @param actualStatusCode Actual status code
     * @param message Failure message
     */
    public static void assertStatusForbidden(int actualStatusCode, String message) {
        assertEquals(actualStatusCode, 403, "Status should be 403 Forbidden: " + message);
    }

    /**
     * Assert that HTTP status code is 404 Not Found.
     *
     * @param actualStatusCode Actual status code
     * @param message Failure message
     */
    public static void assertStatusNotFound(int actualStatusCode, String message) {
        assertEquals(actualStatusCode, 404, "Status should be 404 Not Found: " + message);
    }

    /**
     * Assert that HTTP status code is 500 Internal Server Error.
     *
     * @param actualStatusCode Actual status code
     * @param message Failure message
     */
    public static void assertStatusServerError(int actualStatusCode, String message) {
        assertEquals(actualStatusCode, 500, "Status should be 500 Internal Server Error: " + message);
    }

    /**
     * Assert that HTTP status code is success (200-299).
     *
     * @param actualStatusCode Actual status code
     * @param message Failure message
     */
    public static void assertStatusSuccess(int actualStatusCode, String message) {
        assertTrue(actualStatusCode >= 200 && actualStatusCode < 300, "Status should be success (200-299): " + message);
    }
}


