package com.automation.assertions;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hamcrest.Matcher;
import org.hamcrest.MatcherAssert;

import java.util.*;

import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.anEmptyMap;
import static org.hamcrest.Matchers.anyOf;
import static org.hamcrest.Matchers.arrayWithSize;
import static org.hamcrest.Matchers.closeTo;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.emptyArray;
import static org.hamcrest.Matchers.emptyString;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.equalToIgnoringCase;
import static org.hamcrest.Matchers.equalToIgnoringWhiteSpace;
import static org.hamcrest.Matchers.hasEntry;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasItemInArray;
import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.hasValue;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.aMapWithSize;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;
import static org.hamcrest.Matchers.startsWith;
import static org.hamcrest.number.OrderingComparison.greaterThan;
import static org.hamcrest.number.OrderingComparison.greaterThanOrEqualTo;
import static org.hamcrest.number.OrderingComparison.lessThan;
import static org.hamcrest.number.OrderingComparison.lessThanOrEqualTo;

/**
 * HamcrestAssertion utility class for fluent and readable assertions using Hamcrest matchers.
 * Provides expressive and composable assertion methods.
 *
 * Design Pattern: Fluent Interface, Matcher Pattern
 * Use Case: Readable and composable assertions with detailed failure messages
 */
public class HamcrestAssertion {
    private static final Logger logger = LogManager.getLogger(HamcrestAssertion.class);

    /**
     * Assert that the actual value matches the given matcher.
     * @param actual The actual value
     * @param matcher The Hamcrest matcher
     * @param reason The reason for the assertion
     * @param <T> Type of the value
     */
    public static <T> void assertThat(T actual, Matcher<T> matcher, String reason) {
        try {
            MatcherAssert.assertThat(reason, actual, matcher);
            logger.info("✓ Hamcrest assertion passed: " + reason);
        } catch (AssertionError e) {
            logger.error("✗ Hamcrest assertion failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Assert that the actual value matches the given matcher.
     * @param actual The actual value
     * @param matcher The Hamcrest matcher
     * @param <T> Type of the value
     */
    public static <T> void assertThat(T actual, Matcher<T> matcher) {
        try {
            MatcherAssert.assertThat(actual, matcher);
            logger.info("✓ Hamcrest assertion passed");
        } catch (AssertionError e) {
            logger.error("✗ Hamcrest assertion failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Assert that actual is equal to expected.
     * @param actual The actual value
     * @param expected The expected value
     * @param reason The reason for the assertion
     * @param <T> Type of the values
     */
    public static <T> void assertIsEqualTo(T actual, T expected, String reason) {
        assertThat(actual, equalTo(expected), reason);
    }

    /**
     * Assert that actual is NOT equal to expected.
     * @param actual The actual value
     * @param expected The unexpected value
     * @param reason The reason for the assertion
     * @param <T> Type of the values
     */
    public static <T> void assertIsNotEqualTo(T actual, T expected, String reason) {
        assertThat(actual, not(equalTo(expected)), reason);
    }

    /**
     * Assert that actual is null.
     * @param actual The actual value
     * @param reason The reason for the assertion
     */
    public static void assertIsNull(Object actual, String reason) {
        assertThat(actual, nullValue(), reason);
    }

    /**
     * Assert that actual is NOT null.
     * @param actual The actual value
     * @param reason The reason for the assertion
     */
    public static void assertIsNotNull(Object actual, String reason) {
        assertThat(actual, notNullValue(), reason);
    }

    /**
     * Assert that the string is empty.
     * @param actual The actual string
     * @param reason The reason for the assertion
     */
    public static void assertStringIsEmpty(String actual, String reason) {
        assertThat(actual, emptyString(), reason);
    }

    /**
     * Assert that the string is NOT empty.
     * @param actual The actual string
     * @param reason The reason for the assertion
     */
    public static void assertStringIsNotEmpty(String actual, String reason) {
        assertThat(actual, not(emptyString()), reason);
    }

    /**
     * Assert that a string contains a substring.
     * @param actual The actual string
     * @param substring The substring to find
     * @param reason The reason for the assertion
     */
    public static void assertStringContains(String actual, String substring, String reason) {
        assertThat(actual, containsString(substring), reason);
    }

    /**
     * Assert that a string does NOT contain a substring.
     * @param actual The actual string
     * @param substring The substring to find
     * @param reason The reason for the assertion
     */
    public static void assertStringDoesNotContain(String actual, String substring, String reason) {
        assertThat(actual, not(containsString(substring)), reason);
    }

    /**
     * Assert that a string starts with a prefix.
     * @param actual The actual string
     * @param prefix The prefix
     * @param reason The reason for the assertion
     */
    public static void assertStringStartsWith(String actual, String prefix, String reason) {
        assertThat(actual, startsWith(prefix), reason);
    }

    /**
     * Assert that a string ends with a suffix.
     * @param actual The actual string
     * @param suffix The suffix
     * @param reason The reason for the assertion
     */
    public static void assertStringEndsWith(String actual, String suffix, String reason) {
        assertThat(actual, endsWith(suffix), reason);
    }

    /**
     * Assert that a string matches a regular expression.
     * @param actual The actual string
     * @param regex The regular expression pattern
     * @param reason The reason for the assertion
     */
    public static void assertStringMatchesRegex(String actual, String regex, String reason) {
        assertThat(actual, matchesPattern(regex), reason);
    }

    /**
     * Assert that a string is equal to another string (case-insensitive).
     * @param actual The actual string
     * @param expected The expected string
     * @param reason The reason for the assertion
     */
    public static void assertStringEqualsIgnoreCase(String actual, String expected, String reason) {
        assertThat(actual, equalToIgnoringCase(expected), reason);
    }

    /**
     * Assert that a string equals another ignoring whitespace.
     * @param actual The actual string
     * @param expected The expected string
     * @param reason The reason for the assertion
     */
    public static void assertStringEqualsIgnoringWhitespace(String actual, String expected, String reason) {
        assertThat(actual, equalToIgnoringWhiteSpace(expected), reason);
    }

    /**
     * Assert that an integer is greater than a value.
     * @param actual The actual integer
     * @param expected The expected lower bound
     * @param reason The reason for the assertion
     */
    public static void assertGreaterThan(int actual, int expected, String reason) {
        assertThat(actual, greaterThan(expected), reason);
    }

    /**
     * Assert that a double is greater than a value.
     * @param actual The actual double
     * @param expected The expected lower bound
     * @param reason The reason for the assertion
     */
    public static void assertGreaterThan(double actual, double expected, String reason) {
        assertThat(actual, greaterThan(expected), reason);
    }

    /**
     * Assert that an integer is greater than or equal to a value.
     * @param actual The actual integer
     * @param expected The expected lower bound
     * @param reason The reason for the assertion
     */
    public static void assertGreaterThanOrEqualTo(int actual, int expected, String reason) {
        assertThat(actual, greaterThanOrEqualTo(expected), reason);
    }

    /**
     * Assert that a double is greater than or equal to a value.
     * @param actual The actual double
     * @param expected The expected lower bound
     * @param reason The reason for the assertion
     */
    public static void assertGreaterThanOrEqualTo(double actual, double expected, String reason) {
        assertThat(actual, greaterThanOrEqualTo(expected), reason);
    }

    /**
     * Assert that an integer is less than a value.
     * @param actual The actual integer
     * @param expected The expected upper bound
     * @param reason The reason for the assertion
     */
    public static void assertLessThan(int actual, int expected, String reason) {
        assertThat(actual, lessThan(expected), reason);
    }

    /**
     * Assert that a double is less than a value.
     * @param actual The actual double
     * @param expected The expected upper bound
     * @param reason The reason for the assertion
     */
    public static void assertLessThan(double actual, double expected, String reason) {
        assertThat(actual, lessThan(expected), reason);
    }

    /**
     * Assert that an integer is less than or equal to a value.
     * @param actual The actual integer
     * @param expected The expected upper bound
     * @param reason The reason for the assertion
     */
    public static void assertLessThanOrEqualTo(int actual, int expected, String reason) {
        assertThat(actual, lessThanOrEqualTo(expected), reason);
    }

    /**
     * Assert that a double is less than or equal to a value.
     * @param actual The actual double
     * @param expected The expected upper bound
     * @param reason The reason for the assertion
     */
    public static void assertLessThanOrEqualTo(double actual, double expected, String reason) {
        assertThat(actual, lessThanOrEqualTo(expected), reason);
    }

    /**
     * Assert that a collection is empty.
     * @param collection The collection
     * @param reason The reason for the assertion
     * @param <E> Type of elements in the collection
     */
    public static <E> void assertCollectionIsEmpty(Collection<E> collection, String reason) {
        assertThat(collection, empty(), reason);
    }

    /**
     * Assert that a collection is NOT empty.
     * @param collection The collection
     * @param reason The reason for the assertion
     * @param <E> Type of elements in the collection
     */
    public static <E> void assertCollectionIsNotEmpty(Collection<E> collection, String reason) {
        assertThat(collection, not(empty()), reason);
    }

    /**
     * Assert that a collection has a specific size.
     * @param collection The collection
     * @param expectedSize The expected size
     * @param reason The reason for the assertion
     * @param <E> Type of elements in the collection
     */
    public static <E> void assertCollectionHasSize(Collection<E> collection, int expectedSize, String reason) {
        assertThat(collection, hasSize(expectedSize), reason);
    }

    /**
     * Assert that a collection contains an element.
     * @param collection The collection
     * @param element The element to find
     * @param reason The reason for the assertion
     * @param <E> Type of elements in the collection
     */
    public static <E> void assertCollectionContains(Collection<E> collection, E element, String reason) {
        assertThat(collection, hasItem(element), reason);
    }

    /**
     * Assert that a collection contains all elements from another collection.
     * @param collection The collection
     * @param elements The elements to find
     * @param reason The reason for the assertion
     * @param <E> Type of elements in the collection
     */
    @SafeVarargs
    public static <E> void assertCollectionContainsAll(Collection<E> collection, String reason, E... elements) {
        assertThat(collection, hasItems(elements), reason);
    }

    /**
     * Assert that a collection does NOT contain an element.
     * @param collection The collection
     * @param element The element to find
     * @param reason The reason for the assertion
     * @param <E> Type of elements in the collection
     */
    public static <E> void assertCollectionDoesNotContain(Collection<E> collection, E element, String reason) {
        assertThat(collection, not(hasItem(element)), reason);
    }

    /**
     * Assert that an array is empty.
     * @param array The array
     * @param reason The reason for the assertion
     * @param <E> Type of elements in the array
     */
    public static <E> void assertArrayIsEmpty(E[] array, String reason) {
        assertThat(array, emptyArray(), reason);
    }

    /**
     * Assert that an array has a specific length.
     * @param array The array
     * @param expectedLength The expected length
     * @param reason The reason for the assertion
     * @param <E> Type of elements in the array
     */
    public static <E> void assertArrayHasLength(E[] array, int expectedLength, String reason) {
        assertThat(array, arrayWithSize(expectedLength), reason);
    }

    /**
     * Assert that an array contains an element.
     * @param array The array
     * @param element The element to find
     * @param reason The reason for the assertion
     * @param <E> Type of elements in the array
     */
    public static <E> void assertArrayContains(E[] array, E element, String reason) {
        assertThat(array, hasItemInArray(element), reason);
    }

    /**
     * Assert that a map is empty.
     * @param map The map
     * @param reason The reason for the assertion
     * @param <K> Key type
     * @param <V> Value type
     */
    public static <K, V> void assertMapIsEmpty(Map<K, V> map, String reason) {
        assertThat(map, anEmptyMap(), reason);
    }

    /**
     * Assert that a map is NOT empty.
     * @param map The map
     * @param reason The reason for the assertion
     * @param <K> Key type
     * @param <V> Value type
     */
    public static <K, V> void assertMapIsNotEmpty(Map<K, V> map, String reason) {
        assertThat(map, not(anEmptyMap()), reason);
    }

    /**
     * Assert that a map has a specific size.
     * @param map The map
     * @param expectedSize The expected size
     * @param reason The reason for the assertion
     * @param <K> Key type
     * @param <V> Value type
     */
    public static <K, V> void assertMapHasSize(Map<K, V> map, int expectedSize, String reason) {
        assertThat(map, aMapWithSize(expectedSize), reason);
    }

    /**
     * Assert that a map contains a key.
     * @param map The map
     * @param key The key
     * @param reason The reason for the assertion
     * @param <K> Key type
     * @param <V> Value type
     */
    public static <K, V> void assertMapContainsKey(Map<K, V> map, K key, String reason) {
        assertThat(map, hasKey(key), reason);
    }

    /**
     * Assert that a map contains a value.
     * @param map The map
     * @param value The value
     * @param reason The reason for the assertion
     * @param <K> Key type
     * @param <V> Value type
     */
    public static <K, V> void assertMapContainsValue(Map<K, V> map, V value, String reason) {
        assertThat(map, hasValue(value), reason);
    }

    /**
     * Assert that a map contains an entry (key-value pair).
     * @param map The map
     * @param key The key
     * @param value The value
     * @param reason The reason for the assertion
     * @param <K> Key type
     * @param <V> Value type
     */
    public static <K, V> void assertMapContainsEntry(Map<K, V> map, K key, V value, String reason) {
        assertThat(map, hasEntry(key, value), reason);
    }

    /**
     * Assert that a value is an instance of a specific class.
     * @param value The value
     * @param clazz The expected class
     * @param reason The reason for the assertion
     */
    public static void assertIsInstanceOf(Object value, Class<?> clazz, String reason) {
        assertThat(value, instanceOf(clazz), reason);
    }

    /**
     * Assert that two booleans are equal.
     * @param actual The actual boolean
     * @param expected The expected boolean
     * @param reason The reason for the assertion
     */
    public static void assertBooleanIsEqualTo(boolean actual, boolean expected, String reason) {
        assertThat(actual, equalTo(expected), reason);
    }

    /**
     * Assert that a boolean is true.
     * @param actual The actual boolean
     * @param reason The reason for the assertion
     */
    public static void assertBooleanIsTrue(boolean actual, String reason) {
        assertThat(actual, is(true), reason);
    }

    /**
     * Assert that a boolean is false.
     * @param actual The actual boolean
     * @param reason The reason for the assertion
     */
    public static void assertBooleanIsFalse(boolean actual, String reason) {
        assertThat(actual, is(false), reason);
    }

    /**
     * Assert that any of the matchers match.
     * @param actual The actual value
     * @param matchers Variable number of matchers
     * @param reason The reason for the assertion
     * @param <T> Type of the value
     */
    @SafeVarargs
    public static <T> void assertAnyOf(T actual, String reason, Matcher<T>... matchers) {
        assertThat(actual, anyOf(matchers), reason);
    }

    /**
     * Assert that all of the matchers match.
     * @param actual The actual value
     * @param matchers Variable number of matchers
     * @param reason The reason for the assertion
     * @param <T> Type of the value
     */
    @SafeVarargs
    public static <T> void assertAllOf(T actual, String reason, Matcher<T>... matchers) {
        assertThat(actual, allOf(matchers), reason);
    }

    /**
     * Assert that a number is close to an expected value within a delta.
     * @param actual The actual double
     * @param expected The expected double
     * @param delta The allowable difference
     * @param reason The reason for the assertion
     */
    public static void assertNumberIsCloseTo(double actual, double expected, double delta, String reason) {
        assertThat(actual, closeTo(expected, delta), reason);
    }

    /**
     * Assert that a collection contains in the given order (but possibly with other items in between).
     * @param collection The collection
     * @param reason The reason for the assertion
     * @param items The items expected in order
     * @param <E> Type of elements in the collection
     */
    @SafeVarargs
    public static <E> void assertCollectionContainsInOrder(Collection<E> collection, String reason, E... items) {
        @SuppressWarnings("unchecked")
        Matcher<Iterable<E>> matcher = (Matcher<Iterable<E>>) (Matcher<?>) contains(items);
        assertThat(collection, matcher, reason);
    }
}

