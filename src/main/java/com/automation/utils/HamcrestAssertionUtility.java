package com.automation.utils;

import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hamcrest.Matcher;
import org.hamcrest.MatcherAssert;
import org.hamcrest.Matchers;

import java.util.Collection;

/**
 * Hamcrest Assertions Utility for API testing.
 * Provides fluent assertion methods using Hamcrest matchers.
 * Supports more advanced matching patterns for complex validations.
 * <p>
 * Design Pattern: Utility/Helper
 */
public class HamcrestAssertionUtility {
    private static final Logger logger = LogManager.getLogger(HamcrestAssertionUtility.class);
    private static final LoggingMessageReader messageReader = LoggingMessageReader.getInstance();

    private HamcrestAssertionUtility() {
        // Private constructor to prevent instantiation
    }

    /**
     * Asserts value matches Hamcrest matcher.
     *
     * @param reason  Description of assertion
     * @param value   Actual value
     * @param matcher Hamcrest matcher
     * @param <T>     Type of value
     */
    public static <T> void assertThat(String reason, T value, Matcher<? super T> matcher) {
        try {
            MatcherAssert.assertThat(reason, value, matcher);
            logger.info("Assertion passed: {}", reason);
        } catch (AssertionError e) {
            logger.error("Assertion failed: {}", reason);
            throw e;
        }
    }

    /**
     * Asserts HTTP status code equals expected value.
     *
     * @param response           REST Assured Response object
     * @param expectedStatusCode Expected status code
     */
    public static void assertStatusCodeEquals(Response response, int expectedStatusCode) {
        assertThat(
                messageReader.getMessage("assertion.status.code.mismatch", expectedStatusCode,
                        response.getStatusCode()),
                response.getStatusCode(),
                Matchers.equalTo(expectedStatusCode)
        );
    }

    /**
     * Asserts HTTP status code is one of multiple values.
     *
     * @param response    REST Assured Response object
     * @param statusCodes Expected status codes
     */
    @SuppressWarnings("unchecked")
    public static void assertStatusCodeIsOneOf(Response response, int... statusCodes) {
        assertThat(
                "Status code should be one of: " + java.util.Arrays.toString(statusCodes),
                response.getStatusCode(),
                Matchers.anyOf(java.util.Arrays.stream(statusCodes).boxed()
                        .map(Matchers::equalTo)
                        .toArray(Matcher[]::new))
        );
    }

    /**
     * Asserts HTTP status code is greater than or equal to minimum.
     *
     * @param response      REST Assured Response object
     * @param minStatusCode Minimum status code
     */
    public static void assertStatusCodeGreaterThanOrEqual(Response response, int minStatusCode) {
        assertThat(
                "Status code should be >= " + minStatusCode,
                response.getStatusCode(),
                Matchers.greaterThanOrEqualTo(minStatusCode)
        );
    }

    /**
     * Asserts HTTP status code is less than or equal to maximum.
     *
     * @param response      REST Assured Response object
     * @param maxStatusCode Maximum status code
     */
    public static void assertStatusCodeLessThanOrEqual(Response response, int maxStatusCode) {
        assertThat(
                "Status code should be <= " + maxStatusCode,
                response.getStatusCode(),
                Matchers.lessThanOrEqualTo(maxStatusCode)
        );
    }

    /**
     * Asserts response content type contains expected value.
     *
     * @param response            REST Assured Response object
     * @param expectedContentType Expected content type
     */
    public static void assertContentTypeContains(Response response, String expectedContentType) {
        assertThat(
                messageReader.getMessage("assertion.content.type.mismatch", expectedContentType,
                        response.getContentType()),
                response.getContentType(),
                Matchers.containsString(expectedContentType)
        );
    }

    /**
     * Asserts response body is not empty.
     *
     * @param response REST Assured Response object
     */
    public static void assertResponseBodyIsNotEmpty(Response response) {
        String body = response.getBody().asString();
        assertThat(
                messageReader.getMessage("assertion.response.not.empty"),
                body,
                Matchers.not(Matchers.emptyString())
        );
    }

    /**
     * Asserts response body contains substring.
     *
     * @param response  REST Assured Response object
     * @param substring Substring to find
     */
    public static void assertResponseBodyContainsString(Response response, String substring) {
        assertThat(
                messageReader.getMessage("assertion.body.contains", substring),
                response.getBody().asString(),
                Matchers.containsString(substring)
        );
    }

    /**
     * Asserts response body matches regex pattern.
     *
     * @param response REST Assured Response object
     * @param pattern  Regex pattern
     */
    public static void assertResponseBodyMatchesPattern(Response response, String pattern) {
        assertThat(
                "Response body should match pattern: " + pattern,
                response.getBody().asString(),
                Matchers.matchesPattern(pattern)
        );
    }

    /**
     * Asserts object is not null.
     *
     * @param object    Object to check
     * @param fieldName Field name for error message
     */
    public static void assertNotNull(Object object, String fieldName) {
        assertThat(
                messageReader.getMessage("assertion.field.is.null", fieldName),
                object,
                Matchers.notNullValue()
        );
    }

    /**
     * Asserts object is null.
     *
     * @param object    Object to check
     * @param fieldName Field name for error message
     */
    public static void assertNull(Object object, String fieldName) {
        assertThat(
                "Field " + fieldName + " should be null",
                object,
                Matchers.nullValue()
        );
    }

    /**
     * Asserts two values are equal.
     *
     * @param actual    Actual value
     * @param expected  Expected value
     * @param fieldName Field name for error message
     */
    public static void assertEquals(Object actual, Object expected, String fieldName) {
        assertThat(
                messageReader.getMessage("assertion.field.values.not.match",
                        fieldName, expected, actual),
                actual,
                Matchers.equalTo(expected)
        );
    }

    /**
     * Asserts two values are NOT equal.
     *
     * @param actual      Actual value
     * @param notExpected Value that should not match
     * @param fieldName   Field name for error message
     */
    public static void assertNotEquals(Object actual, Object notExpected, String fieldName) {
        assertThat(
                "Field " + fieldName + " should not equal " + notExpected,
                actual,
                Matchers.not(Matchers.equalTo(notExpected))
        );
    }

    /**
     * Asserts string is equal (case-insensitive).
     *
     * @param actual    Actual string
     * @param expected  Expected string
     * @param fieldName Field name for error message
     */
    public static void assertStringIgnoreCase(String actual, String expected, String fieldName) {
        assertThat(
                messageReader.getMessage("assertion.field.values.not.match",
                        fieldName, expected, actual),
                actual,
                Matchers.equalToIgnoringCase(expected)
        );
    }

    /**
     * Asserts string contains substring (case-insensitive).
     *
     * @param actual    Actual string
     * @param substring Substring to find
     */
    public static void assertStringContainsIgnoreCase(String actual, String substring) {
        assertThat(
                "String should contain (case-insensitive): " + substring,
                actual,
                Matchers.containsStringIgnoringCase(substring)
        );
    }

    /**
     * Asserts number is between two values (inclusive).
     *
     * @param value       Number to check
     * @param lowerBound  Lower bound (inclusive)
     * @param upperBound  Upper bound (inclusive)
     * @param description Field description
     */
    public static void assertNumberBetween(double value, double lowerBound,
                                           double upperBound, String description) {
        assertThat(
                description + " should be between " + lowerBound + " and " + upperBound,
                value,
                Matchers.allOf(
                        Matchers.greaterThanOrEqualTo(lowerBound),
                        Matchers.lessThanOrEqualTo(upperBound)
                )
        );
    }

    /**
     * Asserts collection is empty.
     *
     * @param collection     Collection to check
     * @param collectionName Collection name for error message
     */
    public static void assertCollectionEmpty(Collection<?> collection, String collectionName) {
        assertThat(
                collectionName + " should be empty",
                collection,
                Matchers.empty()
        );
    }

    /**
     * Asserts collection is not empty.
     *
     * @param collection     Collection to check
     * @param collectionName Collection name for error message
     */
    public static void assertCollectionNotEmpty(Collection<?> collection, String collectionName) {
        assertThat(
                collectionName + " should not be empty",
                collection,
                Matchers.not(Matchers.empty())
        );
    }

    /**
     * Asserts collection has expected size.
     *
     * @param collection     Collection to check
     * @param expectedSize   Expected size
     * @param collectionName Collection name for error message
     */
    public static void assertCollectionSize(Collection<?> collection, int expectedSize,
                                            String collectionName) {
        assertThat(
                collectionName + " should have size " + expectedSize,
                collection,
                Matchers.hasSize(expectedSize)
        );
    }

    /**
     * Asserts collection contains item.
     *
     * @param collection     Collection to check
     * @param item           Item to find
     * @param collectionName Collection name for error message
     */
    public static void assertCollectionContains(Collection<?> collection, Object item,
                                                String collectionName) {
        assertThat(
                collectionName + " should contain: " + item,
                collection.contains(item),
                Matchers.is(true)
        );
    }

    /**
     * Asserts response time is within SLA.
     *
     * @param response  REST Assured Response object
     * @param slaTimeMs SLA time in milliseconds
     */
    public static void assertResponseTimeWithinSLA(Response response, long slaTimeMs) {
        long responseTime = response.getTime();
        assertThat(
                messageReader.getMessage("assertion.response.time.exceeds.sla",
                        responseTime, slaTimeMs),
                responseTime,
                Matchers.lessThanOrEqualTo(slaTimeMs)
        );
    }

    /**
     * Asserts header exists in response.
     *
     * @param response   REST Assured Response object
     * @param headerName Header name
     */
    public static void assertHeaderExists(Response response, String headerName) {
        String headerValue = response.getHeader(headerName);
        assertThat(
                messageReader.getMessage("assertion.header.not.found", headerName),
                headerValue,
                Matchers.notNullValue()
        );
    }

    /**
     * Asserts header value equals expected.
     *
     * @param response      REST Assured Response object
     * @param headerName    Header name
     * @param expectedValue Expected header value
     */
    public static void assertHeaderValue(Response response, String headerName, String expectedValue) {
        assertThat(
                messageReader.getMessage("assertion.header.value.not.match",
                        headerName, expectedValue, response.getHeader(headerName)),
                response.getHeader(headerName),
                Matchers.equalTo(expectedValue)
        );
    }

    /**
     * Asserts header value contains substring.
     *
     * @param response   REST Assured Response object
     * @param headerName Header name
     * @param substring  Substring to find in header
     */
    public static void assertHeaderValueContains(Response response, String headerName,
                                                 String substring) {
        assertThat(
                "Header " + headerName + " should contain: " + substring,
                response.getHeader(headerName),
                Matchers.containsString(substring)
        );
    }

    /**
     * Asserts JSON path value equals expected.
     *
     * @param response      REST Assured Response object
     * @param jsonPath      JSON path
     * @param expectedValue Expected value
     */
    public static void assertJsonValue(Response response, String jsonPath, Object expectedValue) {
        Object actualValue = response.jsonPath().get(jsonPath);
        assertThat(
                messageReader.getMessage("assertion.json.value.not.found",
                        expectedValue, jsonPath, actualValue),
                actualValue,
                Matchers.equalTo(expectedValue)
        );
    }

    /**
     * Asserts custom condition with custom matcher.
     *
     * @param actual  Actual value
     * @param matcher Custom matcher
     * @param reason  Reason for assertion
     * @param <T>     Type of value
     */
    public static <T> void assertCustom(T actual, Matcher<? super T> matcher, String reason) {
        assertThat(reason, actual, matcher);
    }
}

