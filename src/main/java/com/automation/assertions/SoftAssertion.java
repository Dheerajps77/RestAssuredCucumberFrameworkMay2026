package com.automation.assertions;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.asserts.SoftAssert;

import java.util.*;

/**
 * SoftAssertion utility class for collecting assertion failures without stopping execution.
 * All assertion failures are collected and reported at the end.
 * Wraps TestNG's SoftAssert with additional assertion methods and logging.
 *
 * Design Pattern: Wrapper, Builder
 * Use Case: Multiple assertions where you want to collect all failures and continue execution
 */
public class SoftAssertion {
    private static final Logger logger = LogManager.getLogger(SoftAssertion.class);
    private final SoftAssert softAssert;
    private final List<String> failedAssertions;

    /**
     * Constructor initializing the SoftAssert instance.
     */
    public SoftAssertion() {
        this.softAssert = new SoftAssert();
        this.failedAssertions = new ArrayList<>();
    }

    /**
     * Assert that a condition is true.
     * @param condition The condition to check
     * @param message Failure message
     */
    public void assertTrue(boolean condition, String message) {
        softAssert.assertTrue(condition, message);
        if (!condition) {
            failedAssertions.add("✗ assertTrue failed: " + message);
            logger.warn("✗ Soft assertion failed (not stopping): assertTrue - " + message);
        } else {
            logger.info("✓ Soft assertion passed: assertTrue - " + message);
        }
    }

    /**
     * Assert that a condition is true.
     * @param condition The condition to check
     */
    public void assertTrue(boolean condition) {
        softAssert.assertTrue(condition);
        if (!condition) {
            failedAssertions.add("✗ assertTrue failed");
            logger.warn("✗ Soft assertion failed (not stopping): assertTrue");
        } else {
            logger.info("✓ Soft assertion passed: assertTrue");
        }
    }

    /**
     * Assert that a condition is false.
     * @param condition The condition to check
     * @param message Failure message
     */
    public void assertFalse(boolean condition, String message) {
        softAssert.assertFalse(condition, message);
        if (condition) {
            failedAssertions.add("✗ assertFalse failed: " + message);
            logger.warn("✗ Soft assertion failed (not stopping): assertFalse - " + message);
        } else {
            logger.info("✓ Soft assertion passed: assertFalse - " + message);
        }
    }

    /**
     * Assert that a condition is false.
     * @param condition The condition to check
     */
    public void assertFalse(boolean condition) {
        softAssert.assertFalse(condition);
        if (condition) {
            failedAssertions.add("✗ assertFalse failed");
            logger.warn("✗ Soft assertion failed (not stopping): assertFalse");
        } else {
            logger.info("✓ Soft assertion passed: assertFalse");
        }
    }

    /**
     * Assert that two objects are equal.
     * @param actual The actual value
     * @param expected The expected value
     * @param message Failure message
     */
    public void assertEquals(Object actual, Object expected, String message) {
        softAssert.assertEquals(actual, expected, message);
        if (!Objects.equals(actual, expected)) {
            failedAssertions.add("✗ assertEquals failed: " + message + " | Expected: " + expected + ", Actual: " + actual);
            logger.warn("✗ Soft assertion failed (not stopping): assertEquals - " + message);
        } else {
            logger.info("✓ Soft assertion passed: assertEquals - " + message);
        }
    }

    /**
     * Assert that two objects are equal.
     * @param actual The actual value
     * @param expected The expected value
     */
    public void assertEquals(Object actual, Object expected) {
        softAssert.assertEquals(actual, expected);
        if (!Objects.equals(actual, expected)) {
            failedAssertions.add("✗ assertEquals failed | Expected: " + expected + ", Actual: " + actual);
            logger.warn("✗ Soft assertion failed (not stopping): assertEquals");
        } else {
            logger.info("✓ Soft assertion passed: assertEquals");
        }
    }

    /**
     * Assert that two objects are NOT equal.
     * @param actual The actual value
     * @param expected The expected value
     * @param message Failure message
     */
    public void assertNotEquals(Object actual, Object expected, String message) {
        softAssert.assertNotEquals(actual, expected, message);
        if (Objects.equals(actual, expected)) {
            failedAssertions.add("✗ assertNotEquals failed: " + message);
            logger.warn("✗ Soft assertion failed (not stopping): assertNotEquals - " + message);
        } else {
            logger.info("✓ Soft assertion passed: assertNotEquals - " + message);
        }
    }

    /**
     * Assert that two objects are NOT equal.
     * @param actual The actual value
     * @param expected The expected value
     */
    public void assertNotEquals(Object actual, Object expected) {
        softAssert.assertNotEquals(actual, expected);
        if (Objects.equals(actual, expected)) {
            failedAssertions.add("✗ assertNotEquals failed");
            logger.warn("✗ Soft assertion failed (not stopping): assertNotEquals");
        } else {
            logger.info("✓ Soft assertion passed: assertNotEquals");
        }
    }

    /**
     * Assert that an object is null.
     * @param object The object to check
     * @param message Failure message
     */
    public void assertNull(Object object, String message) {
        softAssert.assertNull(object, message);
        if (object != null) {
            failedAssertions.add("✗ assertNull failed: " + message);
            logger.warn("✗ Soft assertion failed (not stopping): assertNull - " + message);
        } else {
            logger.info("✓ Soft assertion passed: assertNull - " + message);
        }
    }

    /**
     * Assert that an object is null.
     * @param object The object to check
     */
    public void assertNull(Object object) {
        softAssert.assertNull(object);
        if (object != null) {
            failedAssertions.add("✗ assertNull failed");
            logger.warn("✗ Soft assertion failed (not stopping): assertNull");
        } else {
            logger.info("✓ Soft assertion passed: assertNull");
        }
    }

    /**
     * Assert that an object is NOT null.
     * @param object The object to check
     * @param message Failure message
     */
    public void assertNotNull(Object object, String message) {
        softAssert.assertNotNull(object, message);
        if (object == null) {
            failedAssertions.add("✗ assertNotNull failed: " + message);
            logger.warn("✗ Soft assertion failed (not stopping): assertNotNull - " + message);
        } else {
            logger.info("✓ Soft assertion passed: assertNotNull - " + message);
        }
    }

    /**
     * Assert that an object is NOT null.
     * @param object The object to check
     */
    public void assertNotNull(Object object) {
        softAssert.assertNotNull(object);
        if (object == null) {
            failedAssertions.add("✗ assertNotNull failed");
            logger.warn("✗ Soft assertion failed (not stopping): assertNotNull");
        } else {
            logger.info("✓ Soft assertion passed: assertNotNull");
        }
    }

    /**
     * Assert that two strings are equal (case-sensitive).
     * @param actual The actual string
     * @param expected The expected string
     * @param message Failure message
     */
    public void assertStringEquals(String actual, String expected, String message) {
        softAssert.assertEquals(actual, expected, message);
        if (!Objects.equals(actual, expected)) {
            failedAssertions.add("✗ assertStringEquals failed: " + message);
            logger.warn("✗ Soft assertion failed (not stopping): assertStringEquals - " + message);
        } else {
            logger.info("✓ Soft assertion passed: assertStringEquals - " + message);
        }
    }

    /**
     * Assert that two strings are equal (ignoring case).
     * @param actual The actual string
     * @param expected The expected string
     * @param message Failure message
     */
    public void assertStringEqualsIgnoreCase(String actual, String expected, String message) {
        if (actual != null && expected != null && actual.equalsIgnoreCase(expected)) {
            logger.info("✓ Soft assertion passed: assertStringEqualsIgnoreCase - " + message);
        } else {
            failedAssertions.add("✗ assertStringEqualsIgnoreCase failed: " + message);
            logger.warn("✗ Soft assertion failed (not stopping): assertStringEqualsIgnoreCase - " + message);
            softAssert.fail(message);
        }
    }

    /**
     * Assert that a string contains a substring.
     * @param text The text to search in
     * @param substring The substring to find
     * @param message Failure message
     */
    public void assertStringContains(String text, String substring, String message) {
        if (text != null && text.contains(substring)) {
            logger.info("✓ Soft assertion passed: assertStringContains - " + message);
        } else {
            failedAssertions.add("✗ assertStringContains failed: " + message);
            logger.warn("✗ Soft assertion failed (not stopping): assertStringContains - " + message);
            softAssert.fail(message);
        }
    }

    /**
     * Assert that a string starts with a prefix.
     * @param text The text to check
     * @param prefix The prefix
     * @param message Failure message
     */
    public void assertStringStartsWith(String text, String prefix, String message) {
        if (text != null && text.startsWith(prefix)) {
            logger.info("✓ Soft assertion passed: assertStringStartsWith - " + message);
        } else {
            failedAssertions.add("✗ assertStringStartsWith failed: " + message);
            logger.warn("✗ Soft assertion failed (not stopping): assertStringStartsWith - " + message);
            softAssert.fail(message);
        }
    }

    /**
     * Assert that a string ends with a suffix.
     * @param text The text to check
     * @param suffix The suffix
     * @param message Failure message
     */
    public void assertStringEndsWith(String text, String suffix, String message) {
        if (text != null && text.endsWith(suffix)) {
            logger.info("✓ Soft assertion passed: assertStringEndsWith - " + message);
        } else {
            failedAssertions.add("✗ assertStringEndsWith failed: " + message);
            logger.warn("✗ Soft assertion failed (not stopping): assertStringEndsWith - " + message);
            softAssert.fail(message);
        }
    }

    /**
     * Assert that a string is empty.
     * @param text The text to check
     * @param message Failure message
     */
    public void assertStringEmpty(String text, String message) {
        if (text == null || text.isEmpty()) {
            logger.info("✓ Soft assertion passed: assertStringEmpty - " + message);
        } else {
            failedAssertions.add("✗ assertStringEmpty failed: " + message);
            logger.warn("✗ Soft assertion failed (not stopping): assertStringEmpty - " + message);
            softAssert.fail(message);
        }
    }

    /**
     * Assert that a string is NOT empty.
     * @param text The text to check
     * @param message Failure message
     */
    public void assertStringNotEmpty(String text, String message) {
        if (text != null && !text.isEmpty()) {
            logger.info("✓ Soft assertion passed: assertStringNotEmpty - " + message);
        } else {
            failedAssertions.add("✗ assertStringNotEmpty failed: " + message);
            logger.warn("✗ Soft assertion failed (not stopping): assertStringNotEmpty - " + message);
            softAssert.fail(message);
        }
    }

    /**
     * Assert that an integer is greater than a value.
     * @param actual The actual integer
     * @param expected The expected lower bound
     * @param message Failure message
     */
    public void assertGreaterThan(int actual, int expected, String message) {
        if (actual > expected) {
            logger.info("✓ Soft assertion passed: assertGreaterThan - " + message);
        } else {
            failedAssertions.add("✗ assertGreaterThan failed: " + message);
            logger.warn("✗ Soft assertion failed (not stopping): assertGreaterThan - " + message);
            softAssert.fail(message);
        }
    }

    /**
     * Assert that an integer is less than a value.
     * @param actual The actual integer
     * @param expected The expected upper bound
     * @param message Failure message
     */
    public void assertLessThan(int actual, int expected, String message) {
        if (actual < expected) {
            logger.info("✓ Soft assertion passed: assertLessThan - " + message);
        } else {
            failedAssertions.add("✗ assertLessThan failed: " + message);
            logger.warn("✗ Soft assertion failed (not stopping): assertLessThan - " + message);
            softAssert.fail(message);
        }
    }

    /**
     * Assert that a double is greater than a value.
     * @param actual The actual double
     * @param expected The expected lower bound
     * @param message Failure message
     */
    public void assertGreaterThan(double actual, double expected, String message) {
        if (actual > expected) {
            logger.info("✓ Soft assertion passed: assertGreaterThan (double) - " + message);
        } else {
            failedAssertions.add("✗ assertGreaterThan (double) failed: " + message);
            logger.warn("✗ Soft assertion failed (not stopping): assertGreaterThan (double) - " + message);
            softAssert.fail(message);
        }
    }

    /**
     * Assert that a double is less than a value.
     * @param actual The actual double
     * @param expected The expected upper bound
     * @param message Failure message
     */
    public void assertLessThan(double actual, double expected, String message) {
        if (actual < expected) {
            logger.info("✓ Soft assertion passed: assertLessThan (double) - " + message);
        } else {
            failedAssertions.add("✗ assertLessThan (double) failed: " + message);
            logger.warn("✗ Soft assertion failed (not stopping): assertLessThan (double) - " + message);
            softAssert.fail(message);
        }
    }

    /**
     * Assert that a collection contains an element.
     * @param collection The collection
     * @param element The element to find
     * @param message Failure message
     */
    public void assertContains(Collection<?> collection, Object element, String message) {
        if (collection.contains(element)) {
            logger.info("✓ Soft assertion passed: assertContains - " + message);
        } else {
            failedAssertions.add("✗ assertContains failed: " + message);
            logger.warn("✗ Soft assertion failed (not stopping): assertContains - " + message);
            softAssert.fail(message);
        }
    }

    /**
     * Assert that a collection does NOT contain an element.
     * @param collection The collection
     * @param element The element to find
     * @param message Failure message
     */
    public void assertNotContains(Collection<?> collection, Object element, String message) {
        if (!collection.contains(element)) {
            logger.info("✓ Soft assertion passed: assertNotContains - " + message);
        } else {
            failedAssertions.add("✗ assertNotContains failed: " + message);
            logger.warn("✗ Soft assertion failed (not stopping): assertNotContains - " + message);
            softAssert.fail(message);
        }
    }

    /**
     * Assert that a collection is empty.
     * @param collection The collection
     * @param message Failure message
     */
    public void assertCollectionEmpty(Collection<?> collection, String message) {
        if (collection.isEmpty()) {
            logger.info("✓ Soft assertion passed: assertCollectionEmpty - " + message);
        } else {
            failedAssertions.add("✗ assertCollectionEmpty failed: " + message);
            logger.warn("✗ Soft assertion failed (not stopping): assertCollectionEmpty - " + message);
            softAssert.fail(message);
        }
    }

    /**
     * Assert that a collection is NOT empty.
     * @param collection The collection
     * @param message Failure message
     */
    public void assertCollectionNotEmpty(Collection<?> collection, String message) {
        if (!collection.isEmpty()) {
            logger.info("✓ Soft assertion passed: assertCollectionNotEmpty - " + message);
        } else {
            failedAssertions.add("✗ assertCollectionNotEmpty failed: " + message);
            logger.warn("✗ Soft assertion failed (not stopping): assertCollectionNotEmpty - " + message);
            softAssert.fail(message);
        }
    }

    /**
     * Assert that a collection has a specific size.
     * @param collection The collection
     * @param expectedSize The expected size
     * @param message Failure message
     */
    public void assertCollectionSize(Collection<?> collection, int expectedSize, String message) {
        softAssert.assertEquals(collection.size(), expectedSize, message);
        if (collection.size() != expectedSize) {
            failedAssertions.add("✗ assertCollectionSize failed: " + message);
            logger.warn("✗ Soft assertion failed (not stopping): assertCollectionSize - " + message);
        } else {
            logger.info("✓ Soft assertion passed: assertCollectionSize - " + message);
        }
    }

    /**
     * Assert that an array is empty.
     * @param array The array
     * @param message Failure message
     */
    public void assertArrayEmpty(Object[] array, String message) {
        if (array.length == 0) {
            logger.info("✓ Soft assertion passed: assertArrayEmpty - " + message);
        } else {
            failedAssertions.add("✗ assertArrayEmpty failed: " + message);
            logger.warn("✗ Soft assertion failed (not stopping): assertArrayEmpty - " + message);
            softAssert.fail(message);
        }
    }

    /**
     * Assert that an array has a specific length.
     * @param array The array
     * @param expectedLength The expected length
     * @param message Failure message
     */
    public void assertArrayLength(Object[] array, int expectedLength, String message) {
        softAssert.assertEquals(array.length, expectedLength, message);
        if (array.length != expectedLength) {
            failedAssertions.add("✗ assertArrayLength failed: " + message);
            logger.warn("✗ Soft assertion failed (not stopping): assertArrayLength - " + message);
        } else {
            logger.info("✓ Soft assertion passed: assertArrayLength - " + message);
        }
    }

    /**
     * Assert that a map is empty.
     * @param map The map
     * @param message Failure message
     */
    public void assertMapEmpty(Map<?, ?> map, String message) {
        if (map.isEmpty()) {
            logger.info("✓ Soft assertion passed: assertMapEmpty - " + message);
        } else {
            failedAssertions.add("✗ assertMapEmpty failed: " + message);
            logger.warn("✗ Soft assertion failed (not stopping): assertMapEmpty - " + message);
            softAssert.fail(message);
        }
    }

    /**
     * Assert that a map is NOT empty.
     * @param map The map
     * @param message Failure message
     */
    public void assertMapNotEmpty(Map<?, ?> map, String message) {
        if (!map.isEmpty()) {
            logger.info("✓ Soft assertion passed: assertMapNotEmpty - " + message);
        } else {
            failedAssertions.add("✗ assertMapNotEmpty failed: " + message);
            logger.warn("✗ Soft assertion failed (not stopping): assertMapNotEmpty - " + message);
            softAssert.fail(message);
        }
    }

    /**
     * Assert that a map contains a key.
     * @param map The map
     * @param key The key
     * @param message Failure message
     */
    public void assertMapContainsKey(Map<?, ?> map, Object key, String message) {
        if (map.containsKey(key)) {
            logger.info("✓ Soft assertion passed: assertMapContainsKey - " + message);
        } else {
            failedAssertions.add("✗ assertMapContainsKey failed: " + message);
            logger.warn("✗ Soft assertion failed (not stopping): assertMapContainsKey - " + message);
            softAssert.fail(message);
        }
    }

    /**
     * Assert that a map contains a value.
     * @param map The map
     * @param value The value
     * @param message Failure message
     */
    public void assertMapContainsValue(Map<?, ?> map, Object value, String message) {
        if (map.containsValue(value)) {
            logger.info("✓ Soft assertion passed: assertMapContainsValue - " + message);
        } else {
            failedAssertions.add("✗ assertMapContainsValue failed: " + message);
            logger.warn("✗ Soft assertion failed (not stopping): assertMapContainsValue - " + message);
            softAssert.fail(message);
        }
    }

    /**
     * Assert that two objects are the same (using ==).
     * @param actual The actual object
     * @param expected The expected object
     * @param message Failure message
     */
    public void assertSame(Object actual, Object expected, String message) {
        softAssert.assertSame(actual, expected, message);
        if (actual != expected) {
            failedAssertions.add("✗ assertSame failed: " + message);
            logger.warn("✗ Soft assertion failed (not stopping): assertSame - " + message);
        } else {
            logger.info("✓ Soft assertion passed: assertSame - " + message);
        }
    }

    /**
     * Assert that two objects are NOT the same (using ==).
     * @param actual The actual object
     * @param expected The expected object
     * @param message Failure message
     */
    public void assertNotSame(Object actual, Object expected, String message) {
        softAssert.assertNotSame(actual, expected, message);
        if (actual == expected) {
            failedAssertions.add("✗ assertNotSame failed: " + message);
            logger.warn("✗ Soft assertion failed (not stopping): assertNotSame - " + message);
        } else {
            logger.info("✓ Soft assertion passed: assertNotSame - " + message);
        }
    }

    /**
     * Reports all collected assertion failures.
     * Call this method at the end of a test to throw AssertionError if any assertions failed.
     */
    public void assertAll() {
        softAssert.assertAll();
    }

    /**
     * Get the list of failed assertions.
     * @return List of failed assertion messages
     */
    public List<String> getFailedAssertions() {
        return new ArrayList<>(failedAssertions);
    }

    /**
     * Get the count of failed assertions.
     * @return Number of failed assertions
     */
    public int getFailedAssertionCount() {
        return failedAssertions.size();
    }

    /**
     * Check if any assertions have failed.
     * @return true if any assertions failed, false otherwise
     */
    public boolean hasFailed() {
        return !failedAssertions.isEmpty();
    }

    /**
     * Print all failed assertions to logger.
     */
    public void printFailedAssertions() {
        if (failedAssertions.isEmpty()) {
            logger.info("✓ No assertion failures detected");
        } else {
            logger.error("✗ Total failed assertions: " + failedAssertions.size());
            failedAssertions.forEach(logger::error);
        }
    }

    /**
     * Clear all collected assertion data.
     */
    public void clear() {
        failedAssertions.clear();
    }
}

