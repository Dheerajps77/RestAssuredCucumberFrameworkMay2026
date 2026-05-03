package com.automation.base;

import com.automation.config.ConfigurationConstants;
import com.automation.utils.JsonUtil;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hamcrest.Matcher;
import org.hamcrest.Matchers;

import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.*;

/**
 * Enterprise-level Base Specification class for API testing.
 * Provides comprehensive, reusable methods for REST API testing with best practices.
 *
 * FEATURES:
 * - Request/Response specification creation
 * - Advanced response validation (status, headers, body, timing)
 * - JSONPath extraction with type conversion
 * - Response analysis and debugging utilities
 * - Error handling and logging
 * - Assertion methods with detailed messages
 * - Response comparison utilities
 *
 * DESIGN PATTERN: Static Utility + Singleton approach
 *
 * USAGE: Used by API classes to provide consistent behavior across all API calls
 */
public class BaseSpec {
    private static final Logger logger = LogManager.getLogger(BaseSpec.class);

    // Prevent instantiation
    private BaseSpec() {
        throw new AssertionError("Cannot instantiate utility class BaseSpec");
    }

    // ======================= REQUEST SPECIFICATION METHODS =======================

    /**
     * Creates a basic RequestSpecification with common settings.
     * Includes JSON content type, logging, and standard configuration.
     *
     * @return Configured RequestSpecification
     */
    public static RequestSpecification getRequestSpecification() {
        logger.info("Creating standard RequestSpecification");
        return given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .log().all()
                .config(RestAssuredConfig.config()
                        .httpClient(HttpClientConfig.httpClientConfig()
                                .setParam("http.connection.timeout", ConfigurationConstants.REQUEST_CONNECTION_TIMEOUT)
                                .setParam("http.socket.timeout", ConfigurationConstants.REQUEST_SOCKET_TIMEOUT)));
    }

    /**
     * Creates RequestSpecification with custom base URI.
     *
     * @param baseUri Base URI for the API
     * @return Configured RequestSpecification
     */
    public static RequestSpecification getRequestSpecification(String baseUri) {
        logger.info("Creating RequestSpecification with baseUri: {}", baseUri);
        return given()
                .baseUri(baseUri)
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .log().all();
    }

    /**
     * Creates RequestSpecification with custom base URI and path.
     *
     * @param baseUri Base URI
     * @param basePath Base path
     * @return Configured RequestSpecification
     */
    public static RequestSpecification getRequestSpecification(String baseUri, String basePath) {
        logger.info("Creating RequestSpecification with baseUri: {}, basePath: {}", baseUri, basePath);
        return given()
                .baseUri(baseUri)
                .basePath(basePath)
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .log().all();
    }

    /**
     * Creates RequestSpecification with authentication header.
     *
     * @param baseUri Base URI
     * @param token Bearer token
     * @return Configured RequestSpecification
     */
    public static RequestSpecification getRequestSpecificationWithAuth(String baseUri, String token) {
        logger.info("Creating RequestSpecification with authentication");
        return given()
                .baseUri(baseUri)
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .log().all();
    }

    /**
     * Creates RequestSpecification with custom headers map.
     *
     * @param baseUri Base URI
     * @param headers Custom headers
     * @return Configured RequestSpecification
     */
    public static RequestSpecification getRequestSpecificationWithHeaders(String baseUri, Map<String, String> headers) {
        logger.info("Creating RequestSpecification with custom headers");
        RequestSpecification spec = given()
                .baseUri(baseUri)
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .log().all();

        if (headers != null && !headers.isEmpty()) {
            headers.forEach((key, value) -> spec.header(key, value));
            logger.debug("Headers added to RequestSpecification: {}", headers.keySet());
        }

        return spec;
    }

    // ======================= RESPONSE SPECIFICATION METHODS =======================

    /**
     * Creates basic ResponseSpecification for successful responses.
     * Validates status code 200 and JSON content type.
     *
     * @return Configured ResponseSpecification
     */
    public static ResponseSpecification getResponseSpecification() {
        logger.info("Creating standard ResponseSpecification");
        return expect()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .log().all();
    }

    /**
     * Creates ResponseSpecification with specific status code.
     *
     * @param statusCode Expected HTTP status code
     * @return Configured ResponseSpecification
     */
    public static ResponseSpecification getResponseSpecification(int statusCode) {
        logger.info("Creating ResponseSpecification for status code: {}", statusCode);
        return expect()
                .statusCode(statusCode)
                .log().all();
    }

    /**
     * Creates ResponseSpecification with status code and content type.
     *
     * @param statusCode Expected HTTP status code
     * @param contentType Expected content type
     * @return Configured ResponseSpecification
     */
    public static ResponseSpecification getResponseSpecification(int statusCode, ContentType contentType) {
        logger.info("Creating ResponseSpecification for status: {}, contentType: {}", statusCode, contentType);
        return expect()
                .statusCode(statusCode)
                .contentType(contentType)
                .log().all();
    }

    /**
     * Creates ResponseSpecification with status code and response time SLA.
     *
     * @param statusCode Expected HTTP status code
     * @param maxResponseTimeMs Maximum response time in milliseconds
     * @return Configured ResponseSpecification
     */
    public static ResponseSpecification getResponseSpecificationWithSLA(int statusCode, long maxResponseTimeMs) {
        logger.info("Creating ResponseSpecification with SLA - status: {}, maxTime: {}ms", statusCode, maxResponseTimeMs);
        return expect()
                .statusCode(statusCode)
                .time(Matchers.lessThan(maxResponseTimeMs))
                .contentType(ContentType.JSON)
                .log().all();
    }

    // ======================= RESPONSE EXTRACTION METHODS =======================

    /**
     * Extracts value from response using JSONPath expression.
     * Supports nested path extraction.
     *
     * @param response Response object
     * @param jsonPath JSONPath expression (e.g., "$.user.id")
     * @return Extracted value as Object
     * @throws Exception if JSONPath is invalid
     */
    public static Object extractValueFromResponse(Response response, String jsonPath) {
        logger.debug("Extracting value from response using JSONPath: {}", jsonPath);
        try {
            Object value = response.jsonPath().get(jsonPath);
            logger.debug("Extracted value: {} from path: {}", value, jsonPath);
            return value;
        } catch (Exception e) {
            logger.error("Error extracting value from JSONPath: {}", jsonPath, e);
            throw new RuntimeException("Failed to extract value from JSONPath: " + jsonPath, e);
        }
    }

    /**
     * Extracts string value from response.
     *
     * @param response Response object
     * @param jsonPath JSONPath expression
     * @return Extracted string value or null
     */
    public static String extractStringValue(Response response, String jsonPath) {
        logger.debug("Extracting string value from: {}", jsonPath);
        Object value = extractValueFromResponse(response, jsonPath);
        String result = value != null ? value.toString() : null;
        logger.debug("Extracted string: {}", result);
        return result;
    }

    /**
     * Extracts integer value from response.
     *
     * @param response Response object
     * @param jsonPath JSONPath expression
     * @return Extracted integer value
     */
    public static Integer extractIntValue(Response response, String jsonPath) {
        logger.debug("Extracting integer value from: {}", jsonPath);
        Object value = extractValueFromResponse(response, jsonPath);
        if (value == null) return null;
        Integer result = ((Number) value).intValue();
        logger.debug("Extracted integer: {}", result);
        return result;
    }

    /**
     * Extracts double value from response.
     *
     * @param response Response object
     * @param jsonPath JSONPath expression
     * @return Extracted double value
     */
    public static Double extractDoubleValue(Response response, String jsonPath) {
        logger.debug("Extracting double value from: {}", jsonPath);
        Object value = extractValueFromResponse(response, jsonPath);
        if (value == null) return null;
        Double result = ((Number) value).doubleValue();
        logger.debug("Extracted double: {}", result);
        return result;
    }

    /**
     * Extracts boolean value from response.
     *
     * @param response Response object
     * @param jsonPath JSONPath expression
     * @return Extracted boolean value
     */
    public static Boolean extractBooleanValue(Response response, String jsonPath) {
        logger.debug("Extracting boolean value from: {}", jsonPath);
        Object value = extractValueFromResponse(response, jsonPath);
        if (value == null) return null;
        Boolean result = (Boolean) value;
        logger.debug("Extracted boolean: {}", result);
        return result;
    }

    /**
     * Extracts list from response using JSONPath.
     *
     * @param response Response object
     * @param jsonPath JSONPath expression
     * @return Extracted list
     */
    public static <T> List<T> extractListValue(Response response, String jsonPath) {
        logger.debug("Extracting list from: {}", jsonPath);
        try {
            List<T> list = response.jsonPath().getList(jsonPath);
            logger.debug("Extracted list of size: {} from path: {}", list.size(), jsonPath);
            return list;
        } catch (Exception e) {
            logger.error("Error extracting list from JSONPath: {}", jsonPath, e);
            throw new RuntimeException("Failed to extract list from JSONPath: " + jsonPath, e);
        }
    }

    /**
     * Extracts map from response using JSONPath.
     *
     * @param response Response object
     * @param jsonPath JSONPath expression
     * @return Extracted map
     */
    public static Map<String, Object> extractMapValue(Response response, String jsonPath) {
        logger.debug("Extracting map from: {}", jsonPath);
        try {
            Map<String, Object> map = response.jsonPath().getMap(jsonPath);
            logger.debug("Extracted map with keys: {} from path: {}", map.keySet(), jsonPath);
            return map;
        } catch (Exception e) {
            logger.error("Error extracting map from JSONPath: {}", jsonPath, e);
            throw new RuntimeException("Failed to extract map from JSONPath: " + jsonPath, e);
        }
    }

    // ======================= RESPONSE VALIDATION METHODS =======================

    /**
     * Validates response status code.
     *
     * @param response Response object
     * @param expectedStatus Expected status code
     * @return true if matches, false otherwise
     */
    public static boolean validateStatusCode(Response response, int expectedStatus) {
        int actualStatus = response.getStatusCode();
        boolean matches = actualStatus == expectedStatus;

        if (matches) {
            logger.info("Status code validation PASSED: {}", expectedStatus);
        } else {
            logger.error("Status code validation FAILED - Expected: {}, Actual: {}", expectedStatus, actualStatus);
        }

        return matches;
    }

    /**
     * Validates response content type.
     *
     * @param response Response object
     * @param expectedContentType Expected content type
     * @return true if matches, false otherwise
     */
    public static boolean validateContentType(Response response, String expectedContentType) {
        String actualContentType = response.getContentType();
        boolean matches = actualContentType != null && actualContentType.contains(expectedContentType);

        if (matches) {
            logger.info("Content type validation PASSED: {}", expectedContentType);
        } else {
            logger.error("Content type validation FAILED - Expected: {}, Actual: {}", expectedContentType, actualContentType);
        }

        return matches;
    }

    /**
     * Validates response time against SLA.
     *
     * @param response Response object
     * @param maxResponseTimeMs Maximum allowed response time
     * @return true if within SLA, false otherwise
     */
    public static boolean validateResponseTimeSLA(Response response, long maxResponseTimeMs) {
        long actualResponseTime = response.getTime();
        boolean withinSLA = actualResponseTime <= maxResponseTimeMs;

        if (withinSLA) {
            logger.info("Response time SLA PASSED: {}ms <= {}ms", actualResponseTime, maxResponseTimeMs);
        } else {
            logger.warn("Response time SLA FAILED: {}ms > {}ms", actualResponseTime, maxResponseTimeMs);
        }

        return withinSLA;
    }

    /**
     * Validates response header exists.
     *
     * @param response Response object
     * @param headerName Header name
     * @return true if header exists, false otherwise
     */
    public static boolean validateHeaderExists(Response response, String headerName) {
        String headerValue = response.getHeader(headerName);
        boolean exists = headerValue != null;

        if (exists) {
            logger.info("Header validation PASSED: {} exists", headerName);
        } else {
            logger.error("Header validation FAILED: {} does not exist", headerName);
        }

        return exists;
    }

    /**
     * Validates response header value.
     *
     * @param response Response object
     * @param headerName Header name
     * @param expectedValue Expected header value
     * @return true if matches, false otherwise
     */
    public static boolean validateHeaderValue(Response response, String headerName, String expectedValue) {
        String actualValue = response.getHeader(headerName);
        boolean matches = expectedValue.equals(actualValue);

        if (matches) {
            logger.info("Header value validation PASSED: {} = {}", headerName, expectedValue);
        } else {
            logger.error("Header value validation FAILED - Header: {}, Expected: {}, Actual: {}",
                    headerName, expectedValue, actualValue);
        }

        return matches;
    }

    /**
     * Validates JSON response body contains expected key.
     *
     * @param response Response object
     * @param jsonPath JSONPath to key
     * @return true if key exists, false otherwise
     */
    public static boolean validateJsonKeyExists(Response response, String jsonPath) {
        try {
            Object value = extractValueFromResponse(response, jsonPath);
            boolean exists = value != null;

            if (exists) {
                logger.info("JSON key validation PASSED: {} exists", jsonPath);
            } else {
                logger.error("JSON key validation FAILED: {} does not exist", jsonPath);
            }

            return exists;
        } catch (Exception e) {
            logger.error("JSON key validation ERROR: {}", jsonPath, e);
            return false;
        }
    }

    /**
     * Validates JSON value matches expected value.
     *
     * @param response Response object
     * @param jsonPath JSONPath expression
     * @param expectedValue Expected value
     * @return true if matches, false otherwise
     */
    public static boolean validateJsonValue(Response response, String jsonPath, Object expectedValue) {
        try {
            Object actualValue = extractValueFromResponse(response, jsonPath);
            boolean matches = expectedValue.equals(actualValue);

            if (matches) {
                logger.info("JSON value validation PASSED: {} = {}", jsonPath, expectedValue);
            } else {
                logger.error("JSON value validation FAILED - Path: {}, Expected: {}, Actual: {}",
                        jsonPath, expectedValue, actualValue);
            }

            return matches;
        } catch (Exception e) {
            logger.error("JSON value validation ERROR: {}", jsonPath, e);
            return false;
        }
    }

    // ======================= RESPONSE DEBUGGING METHODS =======================

    /**
     * Pretty prints entire response body to logs.
     *
     * @param response Response object
     */
    public static void printResponseBody(Response response) {
        logger.info("\n========== FULL RESPONSE BODY ==========\n{}\n========== END RESPONSE ==========",
                response.prettyPrint());
    }

    /**
     * Prints response status and headers.
     *
     * @param response Response object
     */
    public static void printResponseMetadata(Response response) {
        logger.info("\n========== RESPONSE METADATA ==========");
        logger.info("Status Code: {}", response.getStatusCode());
        logger.info("Content Type: {}", response.getContentType());
        logger.info("Response Time: {}ms", response.getTime());
        response.getHeaders().forEach(header ->
                logger.info("Header - {}: {}", header.getName(), header.getValue())
        );
        logger.info("========== END METADATA ==========");
    }

    /**
     * Prints response body as formatted JSON.
     *
     * @param response Response object
     */
    public static void printResponseAsJson(Response response) {
        try {
            String prettyJson = JsonUtil.objectToJson(response.getBody().asString());
            logger.info("\n========== RESPONSE JSON ==========\n{}\n========== END JSON ==========", prettyJson);
        } catch (Exception e) {
            logger.error("Error formatting response as JSON", e);
            printResponseBody(response);
        }
    }

    /**
     * Logs response details for debugging.
     *
     * @param response Response object
     * @param message Custom message
     */
    public static void logResponseDetails(Response response, String message) {
        logger.info("\n========== {} ==========", message);
        logger.info("Status: {}", response.getStatusCode());
        logger.info("Time: {}ms", response.getTime());
        logger.info("Content-Type: {}", response.getContentType());
        logger.info("Body: {}", response.asString());
        logger.info("========== END ==========");
    }

    // ======================= ASSERTION METHODS =======================

    /**
     * Assert response status code equals expected value.
     *
     * @param response Response object
     * @param expectedStatus Expected status code
     * @throws AssertionError if assertion fails
     */
    public static void assertStatusCode(Response response, int expectedStatus) {
        int actualStatus = response.getStatusCode();
        if (actualStatus != expectedStatus) {
            logger.error("Assertion FAILED - Expected status: {}, Actual: {}", expectedStatus, actualStatus);
            throw new AssertionError("Status code mismatch - Expected: " + expectedStatus + ", Actual: " + actualStatus);
        }
        logger.info("Assertion PASSED - Status code: {}", expectedStatus);
    }

    /**
     * Assert response time is within SLA.
     *
     * @param response Response object
     * @param maxTimeMs Maximum allowed time
     * @throws AssertionError if assertion fails
     */
    public static void assertResponseTimeSLA(Response response, long maxTimeMs) {
        long actualTime = response.getTime();
        if (actualTime > maxTimeMs) {
            logger.error("Assertion FAILED - Response time: {}ms exceeds SLA: {}ms", actualTime, maxTimeMs);
            throw new AssertionError("Response time SLA exceeded - Actual: " + actualTime + "ms, Max: " + maxTimeMs + "ms");
        }
        logger.info("Assertion PASSED - Response time: {}ms within SLA: {}ms", actualTime, maxTimeMs);
    }

    /**
     * Assert JSON value matches expected value.
     *
     * @param response Response object
     * @param jsonPath JSONPath expression
     * @param expectedValue Expected value
     * @throws AssertionError if assertion fails
     */
    public static void assertJsonValue(Response response, String jsonPath, Object expectedValue) {
        Object actualValue = extractValueFromResponse(response, jsonPath);
        if (!expectedValue.equals(actualValue)) {
            logger.error("Assertion FAILED - Path: {}, Expected: {}, Actual: {}", jsonPath, expectedValue, actualValue);
            throw new AssertionError("JSON value mismatch at " + jsonPath + " - Expected: " + expectedValue + ", Actual: " + actualValue);
        }
        logger.info("Assertion PASSED - JSON value at {}: {}", jsonPath, expectedValue);
    }

}
