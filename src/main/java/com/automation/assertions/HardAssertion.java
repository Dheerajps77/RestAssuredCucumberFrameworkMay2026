package com.automation.assertions;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.Assert;

import java.util.*;

/**
 * HardAssertion utility class for immediate assertion failures.
 * Extends TestNG's Assert class with additional assertion methods.
 * When an assertion fails, execution stops immediately.
 *
 * Design Pattern: Utility Class
 * Use Case: Critical assertions where test execution should stop on first failure
 */
public class HardAssertion {
    private static final Logger logger = LogManager.getLogger(HardAssertion.class);

    /**
     * Assert that a condition is true.
     * @param condition The condition to check
     * @param message Failure message
     */
    public static void assertTrue(boolean condition, String message) {
        try {
            Assert.assertTrue(condition, message);
            logger.info("✓ Assertion passed: assertTrue - " + message);
        } catch (AssertionError e) {
            logger.error("✗ Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Assert that a condition is true.
     * @param condition The condition to check
     */
    public static void assertTrue(boolean condition) {
        Assert.assertTrue(condition);
        logger.info("✓ Assertion passed: assertTrue");
    }

    /**
     * Assert that a condition is false.
     * @param condition The condition to check
     * @param message Failure message
     */
    public static void assertFalse(boolean condition, String message) {
        try {
            Assert.assertFalse(condition, message);
            logger.info("✓ Assertion passed: assertFalse - " + message);
        } catch (AssertionError e) {
            logger.error("✗ Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Assert that a condition is false.
     * @param condition The condition to check
     */
    public static void assertFalse(boolean condition) {
        Assert.assertFalse(condition);
        logger.info("✓ Assertion passed: assertFalse");
    }

    /**
     * Assert that two objects are equal.
     * @param actual The actual value
     * @param expected The expected value
     * @param message Failure message
     */
    public static void assertEquals(Object actual, Object expected, String message) {
        try {
            Assert.assertEquals(actual, expected, message);
            logger.info("✓ Assertion passed: assertEquals - " + message);
        } catch (AssertionError e) {
            logger.error("✗ Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Assert that two objects are equal.
     * @param actual The actual value
     * @param expected The expected value
     */
    public static void assertEquals(Object actual, Object expected) {
        Assert.assertEquals(actual, expected);
        logger.info("✓ Assertion passed: assertEquals");
    }

    /**
     * Assert that two objects are NOT equal.
     * @param actual The actual value
     * @param expected The expected value
     * @param message Failure message
     */
    public static void assertNotEquals(Object actual, Object expected, String message) {
        try {
            Assert.assertNotEquals(actual, expected, message);
            logger.info("✓ Assertion passed: assertNotEquals - " + message);
        } catch (AssertionError e) {
            logger.error("✗ Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Assert that two objects are NOT equal.
     * @param actual The actual value
     * @param expected The expected value
     */
    public static void assertNotEquals(Object actual, Object expected) {
        Assert.assertNotEquals(actual, expected);
        logger.info("✓ Assertion passed: assertNotEquals");
    }

    /**
     * Assert that an object is null.
     * @param object The object to check
     * @param message Failure message
     */
    public static void assertNull(Object object, String message) {
        try {
            Assert.assertNull(object, message);
            logger.info("✓ Assertion passed: assertNull - " + message);
        } catch (AssertionError e) {
            logger.error("✗ Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Assert that an object is null.
     * @param object The object to check
     */
    public static void assertNull(Object object) {
        Assert.assertNull(object);
        logger.info("✓ Assertion passed: assertNull");
    }

    /**
     * Assert that an object is NOT null.
     * @param object The object to check
     * @param message Failure message
     */
    public static void assertNotNull(Object object, String message) {
        try {
            Assert.assertNotNull(object, message);
            logger.info("✓ Assertion passed: assertNotNull - " + message);
        } catch (AssertionError e) {
            logger.error("✗ Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Assert that an object is NOT null.
     * @param object The object to check
     */
    public static void assertNotNull(Object object) {
        Assert.assertNotNull(object);
        logger.info("✓ Assertion passed: assertNotNull");
    }

    /**
     * Assert that two strings are equal (case-sensitive).
     * @param actual The actual string
     * @param expected The expected string
     * @param message Failure message
     */
    public static void assertStringEquals(String actual, String expected, String message) {
        try {
            Assert.assertEquals(actual, expected, message);
            logger.info("✓ Assertion passed: assertStringEquals - " + message);
        } catch (AssertionError e) {
            logger.error("✗ Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Assert that two strings are equal (ignoring case).
     * @param actual The actual string
     * @param expected The expected string
     * @param message Failure message
     */
    public static void assertStringEqualsIgnoreCase(String actual, String expected, String message) {
        try {
            Assert.assertTrue(actual.equalsIgnoreCase(expected), message);
            logger.info("✓ Assertion passed: assertStringEqualsIgnoreCase - " + message);
        } catch (AssertionError e) {
            logger.error("✗ Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Assert that a string contains a substring.
     * @param text The text to search in
     * @param substring The substring to find
     * @param message Failure message
     */
    public static void assertStringContains(String text, String substring, String message) {
        try {
            Assert.assertTrue(text.contains(substring), message);
            logger.info("✓ Assertion passed: assertStringContains - " + message);
        } catch (AssertionError e) {
            logger.error("✗ Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Assert that a string starts with a prefix.
     * @param text The text to check
     * @param prefix The prefix
     * @param message Failure message
     */
    public static void assertStringStartsWith(String text, String prefix, String message) {
        try {
            Assert.assertTrue(text.startsWith(prefix), message);
            logger.info("✓ Assertion passed: assertStringStartsWith - " + message);
        } catch (AssertionError e) {
            logger.error("✗ Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Assert that a string ends with a suffix.
     * @param text The text to check
     * @param suffix The suffix
     * @param message Failure message
     */
    public static void assertStringEndsWith(String text, String suffix, String message) {
        try {
            Assert.assertTrue(text.endsWith(suffix), message);
            logger.info("✓ Assertion passed: assertStringEndsWith - " + message);
        } catch (AssertionError e) {
            logger.error("✗ Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Assert that a string is empty.
     * @param text The text to check
     * @param message Failure message
     */
    public static void assertStringEmpty(String text, String message) {
        try {
            Assert.assertTrue(text == null || text.isEmpty(), message);
            logger.info("✓ Assertion passed: assertStringEmpty - " + message);
        } catch (AssertionError e) {
            logger.error("✗ Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Assert that a string is NOT empty.
     * @param text The text to check
     * @param message Failure message
     */
    public static void assertStringNotEmpty(String text, String message) {
        try {
            Assert.assertTrue(text != null && !text.isEmpty(), message);
            logger.info("✓ Assertion passed: assertStringNotEmpty - " + message);
        } catch (AssertionError e) {
            logger.error("✗ Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Assert that an integer is greater than a value.
     * @param actual The actual integer
     * @param expected The expected lower bound
     * @param message Failure message
     */
    public static void assertGreaterThan(int actual, int expected, String message) {
        try {
            Assert.assertTrue(actual > expected, message);
            logger.info("✓ Assertion passed: assertGreaterThan - " + message);
        } catch (AssertionError e) {
            logger.error("✗ Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Assert that an integer is less than a value.
     * @param actual The actual integer
     * @param expected The expected upper bound
     * @param message Failure message
     */
    public static void assertLessThan(int actual, int expected, String message) {
        try {
            Assert.assertTrue(actual < expected, message);
            logger.info("✓ Assertion passed: assertLessThan - " + message);
        } catch (AssertionError e) {
            logger.error("✗ Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Assert that a double is greater than a value.
     * @param actual The actual double
     * @param expected The expected lower bound
     * @param message Failure message
     */
    public static void assertGreaterThan(double actual, double expected, String message) {
        try {
            Assert.assertTrue(actual > expected, message);
            logger.info("✓ Assertion passed: assertGreaterThan (double) - " + message);
        } catch (AssertionError e) {
            logger.error("✗ Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Assert that a double is less than a value.
     * @param actual The actual double
     * @param expected The expected upper bound
     * @param message Failure message
     */
    public static void assertLessThan(double actual, double expected, String message) {
        try {
            Assert.assertTrue(actual < expected, message);
            logger.info("✓ Assertion passed: assertLessThan (double) - " + message);
        } catch (AssertionError e) {
            logger.error("✗ Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Assert that a collection contains an element.
     * @param collection The collection
     * @param element The element to find
     * @param message Failure message
     */
    public static void assertContains(Collection<?> collection, Object element, String message) {
        try {
            Assert.assertTrue(collection.contains(element), message);
            logger.info("✓ Assertion passed: assertContains - " + message);
        } catch (AssertionError e) {
            logger.error("✗ Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Assert that a collection does NOT contain an element.
     * @param collection The collection
     * @param element The element to find
     * @param message Failure message
     */
    public static void assertNotContains(Collection<?> collection, Object element, String message) {
        try {
            Assert.assertFalse(collection.contains(element), message);
            logger.info("✓ Assertion passed: assertNotContains - " + message);
        } catch (AssertionError e) {
            logger.error("✗ Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Assert that a collection is empty.
     * @param collection The collection
     * @param message Failure message
     */
    public static void assertCollectionEmpty(Collection<?> collection, String message) {
        try {
            Assert.assertTrue(collection.isEmpty(), message);
            logger.info("✓ Assertion passed: assertCollectionEmpty - " + message);
        } catch (AssertionError e) {
            logger.error("✗ Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Assert that a collection is NOT empty.
     * @param collection The collection
     * @param message Failure message
     */
    public static void assertCollectionNotEmpty(Collection<?> collection, String message) {
        try {
            Assert.assertTrue(!collection.isEmpty(), message);
            logger.info("✓ Assertion passed: assertCollectionNotEmpty - " + message);
        } catch (AssertionError e) {
            logger.error("✗ Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Assert that a collection has a specific size.
     * @param collection The collection
     * @param expectedSize The expected size
     * @param message Failure message
     */
    public static void assertCollectionSize(Collection<?> collection, int expectedSize, String message) {
        try {
            Assert.assertEquals(collection.size(), expectedSize, message);
            logger.info("✓ Assertion passed: assertCollectionSize - " + message);
        } catch (AssertionError e) {
            logger.error("✗ Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Assert that an array is empty.
     * @param array The array
     * @param message Failure message
     */
    public static void assertArrayEmpty(Object[] array, String message) {
        try {
            Assert.assertEquals(array.length, 0, message);
            logger.info("✓ Assertion passed: assertArrayEmpty - " + message);
        } catch (AssertionError e) {
            logger.error("✗ Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Assert that an array has a specific length.
     * @param array The array
     * @param expectedLength The expected length
     * @param message Failure message
     */
    public static void assertArrayLength(Object[] array, int expectedLength, String message) {
        try {
            Assert.assertEquals(array.length, expectedLength, message);
            logger.info("✓ Assertion passed: assertArrayLength - " + message);
        } catch (AssertionError e) {
            logger.error("✗ Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Assert that a map is empty.
     * @param map The map
     * @param message Failure message
     */
    public static void assertMapEmpty(Map<?, ?> map, String message) {
        try {
            Assert.assertTrue(map.isEmpty(), message);
            logger.info("✓ Assertion passed: assertMapEmpty - " + message);
        } catch (AssertionError e) {
            logger.error("✗ Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Assert that a map is NOT empty.
     * @param map The map
     * @param message Failure message
     */
    public static void assertMapNotEmpty(Map<?, ?> map, String message) {
        try {
            Assert.assertTrue(!map.isEmpty(), message);
            logger.info("✓ Assertion passed: assertMapNotEmpty - " + message);
        } catch (AssertionError e) {
            logger.error("✗ Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Assert that a map contains a key.
     * @param map The map
     * @param key The key
     * @param message Failure message
     */
    public static void assertMapContainsKey(Map<?, ?> map, Object key, String message) {
        try {
            Assert.assertTrue(map.containsKey(key), message);
            logger.info("✓ Assertion passed: assertMapContainsKey - " + message);
        } catch (AssertionError e) {
            logger.error("✗ Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Assert that a map contains a value.
     * @param map The map
     * @param value The value
     * @param message Failure message
     */
    public static void assertMapContainsValue(Map<?, ?> map, Object value, String message) {
        try {
            Assert.assertTrue(map.containsValue(value), message);
            logger.info("✓ Assertion passed: assertMapContainsValue - " + message);
        } catch (AssertionError e) {
            logger.error("✗ Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Assert that two objects are the same (using ==).
     * @param actual The actual object
     * @param expected The expected object
     * @param message Failure message
     */
    public static void assertSame(Object actual, Object expected, String message) {
        try {
            Assert.assertSame(actual, expected, message);
            logger.info("✓ Assertion passed: assertSame - " + message);
        } catch (AssertionError e) {
            logger.error("✗ Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Assert that two objects are NOT the same (using ==).
     * @param actual The actual object
     * @param expected The expected object
     * @param message Failure message
     */
    public static void assertNotSame(Object actual, Object expected, String message) {
        try {
            Assert.assertNotSame(actual, expected, message);
            logger.info("✓ Assertion passed: assertNotSame - " + message);
        } catch (AssertionError e) {
            logger.error("✗ Assertion failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Fail the test with a message.
     * @param message The failure message
     */
    public static void fail(String message) {
        logger.error("✗ Test failed: " + message);
        Assert.fail(message);
    }

    /**
     * Fail the test.
     */
    public static void fail() {
        logger.error("✗ Test failed");
        Assert.fail();
    }
}

