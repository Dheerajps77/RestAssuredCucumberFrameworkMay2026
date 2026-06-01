package com.automation.assertions;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.util.ArrayList;
import java.util.List;

/**
 * SoftAssertion Utility Class
 * 
 * Soft Assertions: When an assertion fails, test execution continues.
 * Multiple assertions can fail, and all failures are reported at the end.
 * Used when you want to collect all failures and report them together.
 * 
 * Design Pattern: Utility/Helper with Error Collection
 */
public class SoftAssertions {
    private static final Logger logger = LogManager.getLogger(SoftAssertions.class);
    
    private List<String> failureMessages;
    private int assertionCount;

    public SoftAssertions() {
        this.failureMessages = new ArrayList<>();
        this.assertionCount = 0;
    }

    // ====================================
    // STRING ASSERTIONS
    // ====================================

    /**
     * Soft assert that actual string equals expected string.
     * Continues execution even if assertion fails.
     *
     * @param actual Actual string value
     * @param expected Expected string value
     * @param message Failure message
     */
    public void assertEquals(String actual, String expected, String message) {
        assertionCount++;
        if (!actual.equals(expected)) {
            String errorMsg = String.format("[#%d] %s | Expected: '%s' but got: '%s'", 
                assertionCount, message, expected, actual);
            failureMessages.add(errorMsg);
            logger.warn("⚠ Soft Assertion Failed: " + errorMsg);
        } else {
            logger.info("✓ Soft String Assertion Passed: " + message);
        }
    }

    /**
     * Soft assert without custom message.
     */
    public void assertEquals(String actual, String expected) {
        assertEquals(actual, expected, "String equality check");
    }

    /**
     * Soft assert that actual string contains expected substring.
     *
     * @param actual Actual string value
     * @param substring Expected substring
     * @param message Failure message
     */
    public void assertContains(String actual, String substring, String message) {
        assertionCount++;
        if (!actual.contains(substring)) {
            String errorMsg = String.format("[#%d] %s | Expected string '%s' to contain: '%s'", 
                assertionCount, message, actual, substring);
            failureMessages.add(errorMsg);
            logger.warn("⚠ Soft Assertion Failed: " + errorMsg);
        } else {
            logger.info("✓ Soft Contains Assertion Passed: " + message);
        }
    }

    /**
     * Soft assert that actual string not equals expected string.
     *
     * @param actual Actual string value
     * @param expected Expected string value
     * @param message Failure message
     */
    public void assertNotEquals(String actual, String expected, String message) {
        assertionCount++;
        if (actual.equals(expected)) {
            String errorMsg = String.format("[#%d] %s | Expected: '%s' NOT to equal: '%s'", 
                assertionCount, message, actual, expected);
            failureMessages.add(errorMsg);
            logger.warn("⚠ Soft Assertion Failed: " + errorMsg);
        } else {
            logger.info("✓ Soft Not Equals Assertion Passed: " + message);
        }
    }

    /**
     * Soft assert that string is empty.
     *
     * @param actual String to check
     * @param message Failure message
     */
    public void assertEmpty(String actual, String message) {
        assertionCount++;
        if (actual != null && !actual.isEmpty()) {
            String errorMsg = String.format("[#%d] %s | Expected empty string but got: '%s'", 
                assertionCount, message, actual);
            failureMessages.add(errorMsg);
            logger.warn("⚠ Soft Assertion Failed: " + errorMsg);
        } else {
            logger.info("✓ Soft Empty Assertion Passed: " + message);
        }
    }

    /**
     * Soft assert that string is not empty.
     *
     * @param actual String to check
     * @param message Failure message
     */
    public void assertNotEmpty(String actual, String message) {
        assertionCount++;
        if (actual == null || actual.isEmpty()) {
            String errorMsg = String.format("[#%d] %s | Expected non-empty string but got: '%s'", 
                assertionCount, message, actual);
            failureMessages.add(errorMsg);
            logger.warn("⚠ Soft Assertion Failed: " + errorMsg);
        } else {
            logger.info("✓ Soft Not Empty Assertion Passed: " + message);
        }
    }

    // ====================================
    // NUMERIC ASSERTIONS
    // ====================================

    /**
     * Soft assert that actual integer equals expected integer.
     *
     * @param actual Actual integer value
     * @param expected Expected integer value
     * @param message Failure message
     */
    public void assertEquals(int actual, int expected, String message) {
        assertionCount++;
        if (actual != expected) {
            String errorMsg = String.format("[#%d] %s | Expected: %d but got: %d", 
                assertionCount, message, expected, actual);
            failureMessages.add(errorMsg);
            logger.warn("⚠ Soft Assertion Failed: " + errorMsg);
        } else {
            logger.info("✓ Soft Integer Assertion Passed: " + message);
        }
    }

    /**
     * Soft assert that actual long equals expected long.
     *
     * @param actual Actual long value
     * @param expected Expected long value
     * @param message Failure message
     */
    public void assertEquals(long actual, long expected, String message) {
        assertionCount++;
        if (actual != expected) {
            String errorMsg = String.format("[#%d] %s | Expected: %d but got: %d", 
                assertionCount, message, expected, actual);
            failureMessages.add(errorMsg);
            logger.warn("⚠ Soft Assertion Failed: " + errorMsg);
        } else {
            logger.info("✓ Soft Long Assertion Passed: " + message);
        }
    }

    /**
     * Soft assert that actual double equals expected double (with delta).
     *
     * @param actual Actual double value
     * @param expected Expected double value
     * @param delta Acceptable difference
     * @param message Failure message
     */
    public void assertEquals(double actual, double expected, double delta, String message) {
        assertionCount++;
        if (Math.abs(actual - expected) > delta) {
            String errorMsg = String.format("[#%d] %s | Expected: %.2f but got: %.2f (delta: %.2f)", 
                assertionCount, message, expected, actual, delta);
            failureMessages.add(errorMsg);
            logger.warn("⚠ Soft Assertion Failed: " + errorMsg);
        } else {
            logger.info("✓ Soft Double Assertion Passed: " + message);
        }
    }

    /**
     * Soft assert that actual number is greater than expected.
     *
     * @param actual Actual value
     * @param expected Expected minimum value
     * @param message Failure message
     */
    public void assertGreaterThan(int actual, int expected, String message) {
        assertionCount++;
        if (actual <= expected) {
            String errorMsg = String.format("[#%d] %s | Expected %d to be greater than: %d", 
                assertionCount, message, actual, expected);
            failureMessages.add(errorMsg);
            logger.warn("⚠ Soft Assertion Failed: " + errorMsg);
        } else {
            logger.info("✓ Soft Greater Than Assertion Passed: " + message);
        }
    }

    /**
     * Soft assert that actual number is less than expected.
     *
     * @param actual Actual value
     * @param expected Expected maximum value
     * @param message Failure message
     */
    public void assertLessThan(int actual, int expected, String message) {
        assertionCount++;
        if (actual >= expected) {
            String errorMsg = String.format("[#%d] %s | Expected %d to be less than: %d", 
                assertionCount, message, actual, expected);
            failureMessages.add(errorMsg);
            logger.warn("⚠ Soft Assertion Failed: " + errorMsg);
        } else {
            logger.info("✓ Soft Less Than Assertion Passed: " + message);
        }
    }

    /**
     * Soft assert that actual number is greater than or equal to expected.
     *
     * @param actual Actual value
     * @param expected Expected minimum value
     * @param message Failure message
     */
    public void assertGreaterThanOrEqual(int actual, int expected, String message) {
        assertionCount++;
        if (actual < expected) {
            String errorMsg = String.format("[#%d] %s | Expected %d to be >= %d", 
                assertionCount, message, actual, expected);
            failureMessages.add(errorMsg);
            logger.warn("⚠ Soft Assertion Failed: " + errorMsg);
        } else {
            logger.info("✓ Soft Greater Than Or Equal Assertion Passed: " + message);
        }
    }

    /**
     * Soft assert that actual number is less than or equal to expected.
     *
     * @param actual Actual value
     * @param expected Expected maximum value
     * @param message Failure message
     */
    public void assertLessThanOrEqual(int actual, int expected, String message) {
        assertionCount++;
        if (actual > expected) {
            String errorMsg = String.format("[#%d] %s | Expected %d to be <= %d", 
                assertionCount, message, actual, expected);
            failureMessages.add(errorMsg);
            logger.warn("⚠ Soft Assertion Failed: " + errorMsg);
        } else {
            logger.info("✓ Soft Less Than Or Equal Assertion Passed: " + message);
        }
    }

    // ====================================
    // BOOLEAN ASSERTIONS
    // ====================================

    /**
     * Soft assert that condition is true.
     *
     * @param condition Condition to check
     * @param message Failure message
     */
    public void assertTrue(boolean condition, String message) {
        assertionCount++;
        if (!condition) {
            String errorMsg = String.format("[#%d] %s | Expected condition to be TRUE but was FALSE", 
                assertionCount, message);
            failureMessages.add(errorMsg);
            logger.warn("⚠ Soft Assertion Failed: " + errorMsg);
        } else {
            logger.info("✓ Soft Assert True Passed: " + message);
        }
    }

    /**
     * Soft assert that condition is false.
     *
     * @param condition Condition to check
     * @param message Failure message
     */
    public void assertFalse(boolean condition, String message) {
        assertionCount++;
        if (condition) {
            String errorMsg = String.format("[#%d] %s | Expected condition to be FALSE but was TRUE", 
                assertionCount, message);
            failureMessages.add(errorMsg);
            logger.warn("⚠ Soft Assertion Failed: " + errorMsg);
        } else {
            logger.info("✓ Soft Assert False Passed: " + message);
        }
    }

    // ====================================
    // OBJECT ASSERTIONS
    // ====================================

    /**
     * Soft assert that object is not null.
     *
     * @param object Object to check
     * @param message Failure message
     */
    public void assertNotNull(Object object, String message) {
        assertionCount++;
        if (object == null) {
            String errorMsg = String.format("[#%d] %s | Expected object to not be null", 
                assertionCount, message);
            failureMessages.add(errorMsg);
            logger.warn("⚠ Soft Assertion Failed: " + errorMsg);
        } else {
            logger.info("✓ Soft Not Null Assertion Passed: " + message);
        }
    }

    /**
     * Soft assert that object is null.
     *
     * @param object Object to check
     * @param message Failure message
     */
    public void assertNull(Object object, String message) {
        assertionCount++;
        if (object != null) {
            String errorMsg = String.format("[#%d] %s | Expected object to be null but was: %s", 
                assertionCount, message, object);
            failureMessages.add(errorMsg);
            logger.warn("⚠ Soft Assertion Failed: " + errorMsg);
        } else {
            logger.info("✓ Soft Null Assertion Passed: " + message);
        }
    }

    /**
     * Soft assert that two objects are equal.
     *
     * @param actual Actual object
     * @param expected Expected object
     * @param message Failure message
     */
    public void assertEquals(Object actual, Object expected, String message) {
        assertionCount++;
        if (!actual.equals(expected)) {
            String errorMsg = String.format("[#%d] %s | Expected: %s but got: %s", 
                assertionCount, message, expected, actual);
            failureMessages.add(errorMsg);
            logger.warn("⚠ Soft Assertion Failed: " + errorMsg);
        } else {
            logger.info("✓ Soft Object Equality Assertion Passed: " + message);
        }
    }

    /**
     * Soft assert that two objects are not equal.
     *
     * @param actual Actual object
     * @param expected Expected object
     * @param message Failure message
     */
    public void assertNotEquals(Object actual, Object expected, String message) {
        assertionCount++;
        if (actual.equals(expected)) {
            String errorMsg = String.format("[#%d] %s | Expected: %s NOT to equal: %s", 
                assertionCount, message, actual, expected);
            failureMessages.add(errorMsg);
            logger.warn("⚠ Soft Assertion Failed: " + errorMsg);
        } else {
            logger.info("✓ Soft Object Not Equals Assertion Passed: " + message);
        }
    }

    // ====================================
    // ARRAY ASSERTIONS
    // ====================================

    /**
     * Soft assert that array contains element.
     *
     * @param array Array to search
     * @param element Element to find
     * @param message Failure message
     */
    public void assertArrayContains(Object[] array, Object element, String message) {
        assertionCount++;
        boolean found = false;
        for (Object item : array) {
            if (item.equals(element)) {
                found = true;
                break;
            }
        }
        if (!found) {
            String errorMsg = String.format("[#%d] %s | Expected array to contain: %s", 
                assertionCount, message, element);
            failureMessages.add(errorMsg);
            logger.warn("⚠ Soft Assertion Failed: " + errorMsg);
        } else {
            logger.info("✓ Soft Array Contains Assertion Passed: " + message);
        }
    }

    /**
     * Soft assert that array length equals expected length.
     *
     * @param array Array to check
     * @param expectedLength Expected length
     * @param message Failure message
     */
    public void assertArrayLength(Object[] array, int expectedLength, String message) {
        assertionCount++;
        if (array.length != expectedLength) {
            String errorMsg = String.format("[#%d] %s | Expected array length: %d but got: %d", 
                assertionCount, message, expectedLength, array.length);
            failureMessages.add(errorMsg);
            logger.warn("⚠ Soft Assertion Failed: " + errorMsg);
        } else {
            logger.info("✓ Soft Array Length Assertion Passed: " + message);
        }
    }

    // ====================================
    // HTTP RESPONSE ASSERTIONS
    // ====================================

    /**
     * Soft assert that HTTP status code equals expected.
     *
     * @param actualStatusCode Actual status code
     * @param expectedStatusCode Expected status code
     * @param message Failure message
     */
    public void assertStatusCode(int actualStatusCode, int expectedStatusCode, String message) {
        assertEquals(actualStatusCode, expectedStatusCode, "HTTP Status Code: " + message);
    }

    /**
     * Soft assert that HTTP status code is success (200-299).
     *
     * @param actualStatusCode Actual status code
     * @param message Failure message
     */
    public void assertStatusSuccess(int actualStatusCode, String message) {
        assertTrue(actualStatusCode >= 200 && actualStatusCode < 300, "Status should be success (200-299): " + message);
    }

    // ====================================
    // ASSERTION VERIFICATION & REPORTING
    // ====================================

    /**
     * Get all collected failure messages.
     *
     * @return List of failure messages
     */
    public List<String> getFailureMessages() {
        return new ArrayList<>(failureMessages);
    }

    /**
     * Check if any assertions have failed.
     *
     * @return true if failures exist, false otherwise
     */
    public boolean hasFailures() {
        return !failureMessages.isEmpty();
    }

    /**
     * Get total number of assertions executed.
     *
     * @return Number of assertions
     */
    public int getTotalAssertions() {
        return assertionCount;
    }

    /**
     * Get number of failed assertions.
     *
     * @return Number of failures
     */
    public int getFailureCount() {
        return failureMessages.size();
    }

    /**
     * Get number of passed assertions.
     *
     * @return Number of passed assertions
     */
    public int getPassedCount() {
        return assertionCount - failureMessages.size();
    }

    /**
     * Print all failure messages to log.
     */
    public void printFailures() {
        if (failureMessages.isEmpty()) {
            logger.info("═══════════════════════════════════════════════════════");
            logger.info("✓ All Soft Assertions Passed! (Total: " + assertionCount + ")");
            logger.info("═══════════════════════════════════════════════════════");
        } else {
            logger.error("═══════════════════════════════════════════════════════");
            logger.error("✗ Soft Assertions Failed!");
            logger.error("Total Assertions: " + assertionCount);
            logger.error("Passed: " + getPassedCount());
            logger.error("Failed: " + getFailureCount());
            logger.error("───────────────────────────────────────────────────────");
            for (String message : failureMessages) {
                logger.error(message);
            }
            logger.error("═══════════════════════════════════════════════════════");
        }
    }

    /**
     * Verify all assertions and throw AssertionError if any failed.
     * Call this at the end of your test.
     *
     * @throws AssertionError if any assertions failed
     */
    public void assertAll() {
        printFailures();
        if (hasFailures()) {
            StringBuilder sb = new StringBuilder();
            sb.append("\n═══════════════════════════════════════════════════════\n");
            sb.append("Soft Assertion Failures Summary:\n");
            sb.append("Total: ").append(assertionCount).append(" | ");
            sb.append("Passed: ").append(getPassedCount()).append(" | ");
            sb.append("Failed: ").append(getFailureCount()).append("\n");
            sb.append("───────────────────────────────────────────────────────\n");
            for (String message : failureMessages) {
                sb.append(message).append("\n");
            }
            sb.append("═══════════════════════════════════════════════════════");
            throw new AssertionError(sb.toString());
        }
    }

    /**
     * Reset all collected failures and assertion count.
     * Use this when reusing SoftAssertions instance in same test.
     */
    public void reset() {
        failureMessages.clear();
        assertionCount = 0;
        logger.info("✓ SoftAssertions reset");
    }
}


