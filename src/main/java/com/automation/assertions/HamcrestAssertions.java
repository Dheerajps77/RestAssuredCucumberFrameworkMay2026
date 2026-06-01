package com.automation.assertions;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hamcrest.Matcher;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

/**
 * HamcrestAssertions Utility Class
 * 
 * Hamcrest Assertions: Provides fluent and readable assertion syntax.
 * Uses Hamcrest matchers for more expressive test assertions.
 * Better error messages and more readable test code.
 * 
 * Design Pattern: Utility/Helper with Matcher Integration
 * Requires: hamcrest library
 */
public class HamcrestAssertions {
    private static final Logger logger = LogManager.getLogger(HamcrestAssertions.class);

    private HamcrestAssertions() {
        // Private constructor to prevent instantiation
    }

    // ====================================
    // STRING ASSERTIONS
    // ====================================

    /**
     * Assert that actual string equals expected string using Hamcrest.
     *
     * @param message Assertion message
     * @param actual Actual string value
     * @param expected Expected string value
     */
    public static void assertStringEquals(String message, String actual, String expected) {
        try {
            assertThat(message, actual, equalTo(expected));
            logger.info("✓ Hamcrest String Equals Passed: " + message);
        } catch (AssertionError e) {
            logger.error("✗ Hamcrest String Equals Failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Assert that actual string contains expected substring.
     *
     * @param message Assertion message
     * @param actual Actual string value
     * @param substring Expected substring
     */
    public static void assertStringContains(String message, String actual, String substring) {
        try {
            assertThat(message, actual, containsString(substring));
            logger.info("✓ Hamcrest String Contains Passed: " + message);
        } catch (AssertionError e) {
            logger.error("✗ Hamcrest String Contains Failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Assert that actual string starts with expected prefix.
     *
     * @param message Assertion message
     * @param actual Actual string value
     * @param prefix Expected prefix
     */
    public static void assertStringStartsWith(String message, String actual, String prefix) {
        try {
            assertThat(message, actual, startsWith(prefix));
            logger.info("✓ Hamcrest String Starts With Passed: " + message);
        } catch (AssertionError e) {
            logger.error("✗ Hamcrest String Starts With Failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Assert that actual string ends with expected suffix.
     *
     * @param message Assertion message
     * @param actual Actual string value
     * @param suffix Expected suffix
     */
    public static void assertStringEndsWith(String message, String actual, String suffix) {
        try {
            assertThat(message, actual, endsWith(suffix));
            logger.info("✓ Hamcrest String Ends With Passed: " + message);
        } catch (AssertionError e) {
            logger.error("✗ Hamcrest String Ends With Failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Assert that actual string is empty.
     *
     * @param message Assertion message
     * @param actual String to check
     */
    public static void assertStringEmpty(String message, String actual) {
        try {
            assertThat(message, actual, emptyString());
            logger.info("✓ Hamcrest String Empty Passed: " + message);
        } catch (AssertionError e) {
            logger.error("✗ Hamcrest String Empty Failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Assert that actual string is not empty.
     *
     * @param message Assertion message
     * @param actual String to check
     */
    public static void assertStringNotEmpty(String message, String actual) {
        try {
            assertThat(message, actual, not(emptyString()));
            logger.info("✓ Hamcrest String Not Empty Passed: " + message);
        } catch (AssertionError e) {
            logger.error("✗ Hamcrest String Not Empty Failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Assert that actual string matches regex pattern.
     *
     * @param message Assertion message
     * @param actual Actual string value
     * @param pattern Regex pattern
     */
    public static void assertStringMatches(String message, String actual, String pattern) {
        try {
            assertThat(message, actual, matchesPattern(pattern));
            logger.info("✓ Hamcrest String Matches Pattern Passed: " + message);
        } catch (AssertionError e) {
            logger.error("✗ Hamcrest String Matches Pattern Failed: " + e.getMessage());
            throw e;
        }
    }

    // ====================================
    // NUMERIC ASSERTIONS
    // ====================================

    /**
     * Assert that actual number equals expected number.
     *
     * @param message Assertion message
     * @param actual Actual number
     * @param expected Expected number
     */
    public static void assertNumberEquals(String message, int actual, int expected) {
        try {
            assertThat(message, actual, equalTo(expected));
            logger.info("✓ Hamcrest Number Equals Passed: " + message);
        } catch (AssertionError e) {
            logger.error("✗ Hamcrest Number Equals Failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Assert that actual number equals expected double.
     *
     * @param message Assertion message
     * @param actual Actual number
     * @param expected Expected number
     * @param delta Acceptable difference
     */
    public static void assertNumberEquals(String message, double actual, double expected, double delta) {
        try {
            assertThat(message, actual, closeTo(expected, delta));
            logger.info("✓ Hamcrest Number Close To Passed: " + message);
        } catch (AssertionError e) {
            logger.error("✗ Hamcrest Number Close To Failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Assert that actual number is greater than expected.
     *
     * @param message Assertion message
     * @param actual Actual number
     * @param expected Expected number
     */
    public static void assertGreaterThan(String message, int actual, int expected) {
        try {
            assertThat(message, actual, greaterThan(expected));
            logger.info("✓ Hamcrest Greater Than Passed: " + message);
        } catch (AssertionError e) {
            logger.error("✗ Hamcrest Greater Than Failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Assert that actual number is greater than or equal to expected.
     *
     * @param message Assertion message
     * @param actual Actual number
     * @param expected Expected number
     */
    public static void assertGreaterThanOrEqual(String message, int actual, int expected) {
        try {
            assertThat(message, actual, greaterThanOrEqualTo(expected));
            logger.info("✓ Hamcrest Greater Than Or Equal Passed: " + message);
        } catch (AssertionError e) {
            logger.error("✗ Hamcrest Greater Than Or Equal Failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Assert that actual number is less than expected.
     *
     * @param message Assertion message
     * @param actual Actual number
     * @param expected Expected number
     */
    public static void assertLessThan(String message, int actual, int expected) {
        try {
            assertThat(message, actual, lessThan(expected));
            logger.info("✓ Hamcrest Less Than Passed: " + message);
        } catch (AssertionError e) {
            logger.error("✗ Hamcrest Less Than Failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Assert that actual number is less than or equal to expected.
     *
     * @param message Assertion message
     * @param actual Actual number
     * @param expected Expected number
     */
    public static void assertLessThanOrEqual(String message, int actual, int expected) {
        try {
            assertThat(message, actual, lessThanOrEqualTo(expected));
            logger.info("✓ Hamcrest Less Than Or Equal Passed: " + message);
        } catch (AssertionError e) {
            logger.error("✗ Hamcrest Less Than Or Equal Failed: " + e.getMessage());
            throw e;
        }
    }

    // ====================================
    // BOOLEAN ASSERTIONS
    // ====================================

    /**
     * Assert that condition is true.
     *
     * @param message Assertion message
     * @param condition Condition to check
     */
    public static void assertTrue(String message, boolean condition) {
        try {
            assertThat(message, condition, is(true));
            logger.info("✓ Hamcrest Assert True Passed: " + message);
        } catch (AssertionError e) {
            logger.error("✗ Hamcrest Assert True Failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Assert that condition is false.
     *
     * @param message Assertion message
     * @param condition Condition to check
     */
    public static void assertFalse(String message, boolean condition) {
        try {
            assertThat(message, condition, is(false));
            logger.info("✓ Hamcrest Assert False Passed: " + message);
        } catch (AssertionError e) {
            logger.error("✗ Hamcrest Assert False Failed: " + e.getMessage());
            throw e;
        }
    }

    // ====================================
    // OBJECT ASSERTIONS
    // ====================================

    /**
     * Assert that object is not null.
     *
     * @param message Assertion message
     * @param object Object to check
     */
    public static void assertNotNull(String message, Object object) {
        try {
            assertThat(message, object, notNullValue());
            logger.info("✓ Hamcrest Not Null Passed: " + message);
        } catch (AssertionError e) {
            logger.error("✗ Hamcrest Not Null Failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Assert that object is null.
     *
     * @param message Assertion message
     * @param object Object to check
     */
    public static void assertNull(String message, Object object) {
        try {
            assertThat(message, object, nullValue());
            logger.info("✓ Hamcrest Null Passed: " + message);
        } catch (AssertionError e) {
            logger.error("✗ Hamcrest Null Failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Assert that two objects are equal.
     *
     * @param message Assertion message
     * @param actual Actual object
     * @param expected Expected object
     */
    public static void assertEquals(String message, Object actual, Object expected) {
        try {
            assertThat(message, actual, equalTo(expected));
            logger.info("✓ Hamcrest Object Equals Passed: " + message);
        } catch (AssertionError e) {
            logger.error("✗ Hamcrest Object Equals Failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Assert that two objects are not equal.
     *
     * @param message Assertion message
     * @param actual Actual object
     * @param expected Expected object
     */
    public static void assertNotEquals(String message, Object actual, Object expected) {
        try {
            assertThat(message, actual, not(equalTo(expected)));
            logger.info("✓ Hamcrest Object Not Equals Passed: " + message);
        } catch (AssertionError e) {
            logger.error("✗ Hamcrest Object Not Equals Failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Assert that object is instance of expected class.
     *
     * @param message Assertion message
     * @param object Object to check
     * @param expectedClass Expected class type
     */
    public static void assertInstanceOf(String message, Object object, Class<?> expectedClass) {
        try {
            assertThat(message, object, instanceOf(expectedClass));
            logger.info("✓ Hamcrest Instance Of Passed: " + message);
        } catch (AssertionError e) {
            logger.error("✗ Hamcrest Instance Of Failed: " + e.getMessage());
            throw e;
        }
    }

    // ====================================
    // COLLECTION ASSERTIONS
    // ====================================

    /**
     * Assert that collection contains expected element.
     *
     * @param message Assertion message
     * @param collection Collection to search
     * @param element Element to find
     */
    public static void assertCollectionContains(String message, Iterable<?> collection, Object element) {
        try {
            assertThat(message, collection, hasItem(element));
            logger.info("✓ Hamcrest Collection Contains Passed: " + message);
        } catch (AssertionError e) {
            logger.error("✗ Hamcrest Collection Contains Failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Assert that collection has certain size.
     *
     * @param message Assertion message
     * @param collection Collection to check
     * @param size Expected size
     */
    public static void assertCollectionSize(String message, Iterable<?> collection, int size) {
        try {
            assertThat(message, collection, hasSize(size));
            logger.info("✓ Hamcrest Collection Size Passed: " + message);
        } catch (AssertionError e) {
            logger.error("✗ Hamcrest Collection Size Failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Assert that collection is empty.
     *
     * @param message Assertion message
     * @param collection Collection to check
     */
    public static void assertCollectionEmpty(String message, Iterable<?> collection) {
        try {
            assertThat(message, collection, empty());
            logger.info("✓ Hamcrest Collection Empty Passed: " + message);
        } catch (AssertionError e) {
            logger.error("✗ Hamcrest Collection Empty Failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Assert that collection contains all expected elements.
     *
     * @param message Assertion message
     * @param collection Collection to search
     * @param elements Elements to find
     */
    public static void assertCollectionContainsAll(String message, Iterable<?> collection, Object... elements) {
        try {
            assertThat(message, collection, hasItems(elements));
            logger.info("✓ Hamcrest Collection Contains All Passed: " + message);
        } catch (AssertionError e) {
            logger.error("✗ Hamcrest Collection Contains All Failed: " + e.getMessage());
            throw e;
        }
    }

    // ====================================
    // ARRAY ASSERTIONS
    // ====================================

    /**
     * Assert that array contains expected element.
     *
     * @param message Assertion message
     * @param array Array to search
     * @param element Element to find
     */
    public static void assertArrayContains(String message, Object[] array, Object element) {
        try {
            assertThat(message, array, hasItemInArray(element));
            logger.info("✓ Hamcrest Array Contains Passed: " + message);
        } catch (AssertionError e) {
            logger.error("✗ Hamcrest Array Contains Failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Assert that array has certain length.
     *
     * @param message Assertion message
     * @param array Array to check
     * @param length Expected length
     */
    public static void assertArrayLength(String message, Object[] array, int length) {
        try {
            assertThat(message, array, arrayWithSize(length));
            logger.info("✓ Hamcrest Array Length Passed: " + message);
        } catch (AssertionError e) {
            logger.error("✗ Hamcrest Array Length Failed: " + e.getMessage());
            throw e;
        }
    }

    // ====================================
    // HTTP RESPONSE ASSERTIONS
    // ====================================

    /**
     * Assert that HTTP status code equals expected.
     *
     * @param message Assertion message
     * @param actualStatusCode Actual status code
     * @param expectedStatusCode Expected status code
     */
    public static void assertStatusCode(String message, int actualStatusCode, int expectedStatusCode) {
        try {
            assertThat(message, actualStatusCode, equalTo(expectedStatusCode));
            logger.info("✓ Hamcrest Status Code Passed: " + message);
        } catch (AssertionError e) {
            logger.error("✗ Hamcrest Status Code Failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Assert that HTTP status code is success (200-299).
     *
     * @param message Assertion message
     * @param actualStatusCode Actual status code
     */
    public static void assertStatusSuccess(String message, int actualStatusCode) {
        try {
            assertThat(message, actualStatusCode, allOf(greaterThanOrEqualTo(200), lessThan(300)));
            logger.info("✓ Hamcrest Status Success Passed: " + message);
        } catch (AssertionError e) {
            logger.error("✗ Hamcrest Status Success Failed: " + e.getMessage());
            throw e;
        }
    }

    // ====================================
    // CUSTOM MATCHER SUPPORT
    // ====================================

    /**
     * Assert using custom Hamcrest matcher.
     *
     * @param message Assertion message
     * @param value Value to match
     * @param matcher Custom Hamcrest matcher
     */
    public static <T> void assertWithMatcher(String message, T value, Matcher<? super T> matcher) {
        try {
            assertThat(message, value, matcher);
            logger.info("✓ Hamcrest Custom Matcher Passed: " + message);
        } catch (AssertionError e) {
            logger.error("✗ Hamcrest Custom Matcher Failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Assert using multiple matchers (all must match).
     *
     * @param message Assertion message
     * @param value Value to match
     * @param matchers Multiple Hamcrest matchers
     */
    public static <T> void assertWithAllMatchers(String message, T value, Matcher<? super T>... matchers) {
        try {
            assertThat(message, value, allOf(matchers));
            logger.info("✓ Hamcrest All Matchers Passed: " + message);
        } catch (AssertionError e) {
            logger.error("✗ Hamcrest All Matchers Failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Assert using multiple matchers (any must match).
     *
     * @param message Assertion message
     * @param value Value to match
     * @param matchers Multiple Hamcrest matchers
     */
    public static <T> void assertWithAnyMatcher(String message, T value, Matcher<? super T>... matchers) {
        try {
            assertThat(message, value, anyOf(matchers));
            logger.info("✓ Hamcrest Any Matcher Passed: " + message);
        } catch (AssertionError e) {
            logger.error("✗ Hamcrest Any Matcher Failed: " + e.getMessage());
            throw e;
        }
    }
}


