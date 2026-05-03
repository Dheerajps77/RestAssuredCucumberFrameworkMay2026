package com.automation.utils;

import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.Assert;

/**
 * Centralized Assertions Utility for API testing.
 * Provides methods for common assertions with proper logging and error messages.
 * All assertion messages are externalized to LoggingMessage.properties.
 *
 * Design Pattern: Utility/Helper
 */
public class AssertionsUtility {
    private static final Logger logger = LogManager.getLogger(AssertionsUtility.class);
    private static final LoggingMessageReader messageReader = LoggingMessageReader.getInstance();

    private AssertionsUtility() {
        // Private constructor to prevent instantiation
    }

    /**
     * Asserts HTTP status code matches expected value.
     *
     * @param response REST Assured Response object
     * @param expectedStatusCode Expected HTTP status code
     */
    public static void assertStatusCode(Response response, int expectedStatusCode) {
        int actualStatusCode = response.getStatusCode();
        if (actualStatusCode == expectedStatusCode) {
            String message = messageReader.getMessage("assertion.status.code.success", expectedStatusCode);
            logger.info(message);
            Assert.assertEquals(actualStatusCode, expectedStatusCode);
        } else {
            String message = messageReader.getMessage("assertion.status.code.mismatch", 
                    expectedStatusCode, actualStatusCode);
            logger.error(message);
            Assert.assertEquals(actualStatusCode, expectedStatusCode, message);
        }
    }

    /**
     * Asserts HTTP status code matches one of multiple expected values.
     *
     * @param response REST Assured Response object
     * @param expectedStatusCodes Expected HTTP status codes
     */
    public static void assertStatusCodeIn(Response response, int... expectedStatusCodes) {
        int actualStatusCode = response.getStatusCode();
        boolean isMatch = false;
        
        for (int expectedCode : expectedStatusCodes) {
            if (actualStatusCode == expectedCode) {
                isMatch = true;
                break;
            }
        }
        
        if (!isMatch) {
            String expectedCodes = String.join(", ", 
                    java.util.Arrays.stream(expectedStatusCodes)
                            .mapToObj(String::valueOf)
                            .toArray(String[]::new));
            String message = "Expected status code to be one of [" + expectedCodes + 
                    "] but got " + actualStatusCode;
            logger.error(message);
            Assert.fail(message);
        } else {
            logger.info("Status code {} is within expected values", actualStatusCode);
        }
    }

    /**
     * Asserts HTTP status code is NOT equal to unexpected value.
     *
     * @param response REST Assured Response object
     * @param unexpectedStatusCode Unexpected HTTP status code
     */
    public static void assertStatusCodeNot(Response response, int unexpectedStatusCode) {
        int actualStatusCode = response.getStatusCode();
        if (actualStatusCode != unexpectedStatusCode) {
            logger.info("Status code {} is not equal to unexpected value {}", 
                    actualStatusCode, unexpectedStatusCode);
        } else {
            String message = "Status code should not be " + unexpectedStatusCode;
            logger.error(message);
            Assert.assertNotEquals(actualStatusCode, unexpectedStatusCode, message);
        }
    }

    /**
     * Asserts response content type matches expected value.
     *
     * @param response REST Assured Response object
     * @param expectedContentType Expected content type
     */
    public static void assertContentType(Response response, String expectedContentType) {
        String actualContentType = response.getContentType();
        if (actualContentType != null && actualContentType.contains(expectedContentType)) {
            String message = messageReader.getMessage("assertion.content.type.match", expectedContentType);
            logger.info(message);
        } else {
            String message = messageReader.getMessage("assertion.content.type.mismatch", 
                    expectedContentType, actualContentType);
            logger.error(message);
            Assert.fail(message);
        }
    }

    /**
     * Asserts response body is not empty.
     *
     * @param response REST Assured Response object
     */
    public static void assertResponseNotEmpty(Response response) {
        String body = response.getBody().asString();
        if (body != null && !body.isEmpty()) {
            String message = messageReader.getMessage("assertion.response.is.empty");
            logger.info(message);
        } else {
            String message = messageReader.getMessage("assertion.response.not.empty");
            logger.error(message);
            Assert.fail(message);
        }
    }

    /**
     * Asserts response body contains expected text.
     *
     * @param response REST Assured Response object
     * @param expectedText Expected text to find in response
     */
    public static void assertResponseBodyContains(Response response, String expectedText) {
        String body = response.getBody().asString();
        if (body.contains(expectedText)) {
            String message = messageReader.getMessage("assertion.body.contains", expectedText);
            logger.info(message);
        } else {
            String message = messageReader.getMessage("assertion.body.not.contains", expectedText);
            logger.error(message);
            Assert.fail(message);
        }
    }

    /**
     * Asserts response body does NOT contain unexpected text.
     *
     * @param response REST Assured Response object
     * @param unexpectedText Text that should not be in response
     */
    public static void assertResponseBodyNotContains(Response response, String unexpectedText) {
        String body = response.getBody().asString();
        if (!body.contains(unexpectedText)) {
            logger.info("Response body does not contain: {}", unexpectedText);
        } else {
            String message = "Response body should not contain: " + unexpectedText;
            logger.error(message);
            Assert.fail(message);
        }
    }

    /**
     * Asserts object is not null.
     *
     * @param object Object to check
     * @param fieldName Field name for error message
     */
    public static void assertNotNull(Object object, String fieldName) {
        if (object != null) {
            String message = messageReader.getMessage("assertion.field.not.null", fieldName);
            logger.info(message);
        } else {
            String message = messageReader.getMessage("assertion.field.is.null", fieldName);
            logger.error(message);
            Assert.assertNotNull(object, message);
        }
    }

    /**
     * Asserts object is null.
     *
     * @param object Object to check
     * @param fieldName Field name for error message
     */
    public static void assertNull(Object object, String fieldName) {
        if (object == null) {
            logger.info("Field {} is null as expected", fieldName);
        } else {
            String message = "Field " + fieldName + " should be null";
            logger.error(message);
            Assert.assertNull(object, message);
        }
    }

    /**
     * Asserts two values are equal.
     *
     * @param actual Actual value
     * @param expected Expected value
     * @param fieldName Field name for error message
     */
    public static void assertEquals(Object actual, Object expected, String fieldName) {
        if (actual != null && actual.equals(expected)) {
            String message = messageReader.getMessage("assertion.field.values.match", 
                    fieldName, expected);
            logger.info(message);
        } else {
            String message = messageReader.getMessage("assertion.field.values.not.match", 
                    fieldName, expected, actual);
            logger.error(message);
            Assert.assertEquals(actual, expected, message);
        }
    }

    /**
     * Asserts two values are NOT equal.
     *
     * @param actual Actual value
     * @param notExpected Value that should not match
     * @param fieldName Field name for error message
     */
    public static void assertNotEquals(Object actual, Object notExpected, String fieldName) {
        if (actual == null || !actual.equals(notExpected)) {
            logger.info("Field {} does not equal {}", fieldName, notExpected);
        } else {
            String message = "Field " + fieldName + " should not equal " + notExpected;
            logger.error(message);
            Assert.assertNotEquals(actual, notExpected, message);
        }
    }

    /**
     * Asserts condition is true.
     *
     * @param condition Condition to check
     * @param conditionDescription Description of condition
     */
    public static void assertTrue(boolean condition, String conditionDescription) {
        if (condition) {
            String message = messageReader.getMessage("assertion.condition.passed", 
                    conditionDescription);
            logger.info(message);
        } else {
            String message = messageReader.getMessage("assertion.condition.failed", 
                    conditionDescription);
            logger.error(message);
            Assert.fail(message);
        }
    }

    /**
     * Asserts condition is false.
     *
     * @param condition Condition to check
     * @param conditionDescription Description of condition
     */
    public static void assertFalse(boolean condition, String conditionDescription) {
        if (!condition) {
            logger.info("Condition is false as expected: {}", conditionDescription);
        } else {
            String message = "Condition should be false: " + conditionDescription;
            logger.error(message);
            Assert.fail(message);
        }
    }

    /**
     * Asserts response time is within SLA.
     *
     * @param response REST Assured Response object
     * @param slaTimeMs SLA time in milliseconds
     */
    public static void assertResponseTimeWithinSLA(Response response, long slaTimeMs) {
        long responseTime = response.getTime();
        if (responseTime <= slaTimeMs) {
            String message = messageReader.getMessage("assertion.response.time.within.sla", 
                    responseTime, slaTimeMs);
            logger.info(message);
        } else {
            String message = messageReader.getMessage("assertion.response.time.exceeds.sla", 
                    responseTime, slaTimeMs);
            logger.error(message);
            Assert.fail(message);
        }
    }

    /**
     * Asserts response header exists.
     *
     * @param response REST Assured Response object
     * @param headerName Header name to check
     */
    public static void assertHeaderExists(Response response, String headerName) {
        String headerValue = response.getHeader(headerName);
        if (headerValue != null) {
            logger.info("Header {} found with value: {}", headerName, headerValue);
        } else {
            String message = messageReader.getMessage("assertion.header.not.found", headerName);
            logger.error(message);
            Assert.fail(message);
        }
    }

    /**
     * Asserts response header value matches expected.
     *
     * @param response REST Assured Response object
     * @param headerName Header name
     * @param expectedValue Expected header value
     */
    public static void assertHeaderValue(Response response, String headerName, 
                                        String expectedValue) {
        String actualValue = response.getHeader(headerName);
        if (actualValue != null && actualValue.equals(expectedValue)) {
            logger.info("Header {} has expected value: {}", headerName, expectedValue);
        } else {
            String message = messageReader.getMessage("assertion.header.value.not.match", 
                    headerName, expectedValue, actualValue);
            logger.error(message);
            Assert.fail(message);
        }
    }

    /**
     * Asserts JSON path exists in response.
     *
     * @param response REST Assured Response object
     * @param jsonPath JSON path to find
     * @return Value at JSON path
     */
    public static Object assertJsonPathExists(Response response, String jsonPath) {
        try {
            Object value = response.jsonPath().get(jsonPath);
            if (value != null) {
                logger.info("JSON path {} found with value: {}", jsonPath, value);
                return value;
            } else {
                String message = messageReader.getMessage("assertion.json.path.not.found", jsonPath);
                logger.error(message);
                Assert.fail(message);
            }
        } catch (Exception e) {
            String message = messageReader.getMessage("assertion.json.path.not.found", jsonPath);
            logger.error(message, e);
            Assert.fail(message, e);
        }
        return null;
    }

    /**
     * Asserts JSON value at path matches expected.
     *
     * @param response REST Assured Response object
     * @param jsonPath JSON path
     * @param expectedValue Expected value
     */
    public static void assertJsonValue(Response response, String jsonPath, 
                                      Object expectedValue) {
        Object actualValue = response.jsonPath().get(jsonPath);
        if (actualValue != null && actualValue.equals(expectedValue)) {
            logger.info("JSON path {} has expected value: {}", jsonPath, expectedValue);
        } else {
            String message = messageReader.getMessage("assertion.json.value.not.found", 
                    expectedValue, jsonPath, actualValue);
            logger.error(message);
            Assert.fail(message);
        }
    }

    /**
     * Delegates to HTTP status code assertion with error message.
     *
     * @param response REST Assured Response object
     * @param expectedStatusCode Expected status code
     * @param errorMessage Custom error message
     */
    public static void assertStatusCodeWithMessage(Response response, int expectedStatusCode, 
                                                  String errorMessage) {
        int actualStatusCode = response.getStatusCode();
        if (actualStatusCode != expectedStatusCode) {
            logger.error(errorMessage);
            Assert.assertEquals(actualStatusCode, expectedStatusCode, errorMessage);
        }
    }

    /**
     * Fails test with HTTP error message.
     *
     * @param statusCode HTTP status code
     * @param responseBody Response body
     */
    public static void failWithHttpError(int statusCode, String responseBody) {
        String httpErrorMsg = messageReader.getHttpErrorMessage(statusCode);
        String message = "HTTP " + statusCode + ": " + httpErrorMsg + "\nResponse: " + responseBody;
        logger.error(message);
        Assert.fail(message);
    }
}

