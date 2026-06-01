package com.automation.assertions;

import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;
import java.util.Map;

/**
 * ComplexJsonAssertionUtility Class
 * 
 * Simple utility for asserting values from complex JSON structures:
 * - Multiple JSON objects
 * - JSON arrays
 * - Nested JSON objects
 * - Nested JSON arrays
 * 
 * Features:
 * - No lambda functions (simple, readable code)
 * - JSONPath support for nested structures
 * - Easy extraction and assertion
 * - Clear error messages
 * 
 * Design Pattern: Utility/Helper
 */
public class ComplexJsonAssertionUtility {
    private static final Logger logger = LogManager.getLogger(ComplexJsonAssertionUtility.class);

    private ComplexJsonAssertionUtility() {
        // Private constructor to prevent instantiation
    }

    // ====================================
    // SIMPLE VALUE EXTRACTION & ASSERTION
    // ====================================

    /**
     * Extract string value from JSON using JSONPath and assert equals.
     *
     * @param response REST API response
     * @param jsonPath JSONPath to value (e.g., "user.name", "data[0].email")
     * @param expectedValue Expected string value
     * @param message Assertion message
     */
    public static void assertJsonStringValue(Response response, String jsonPath, String expectedValue, String message) {
        String actualValue = extractStringValue(response, jsonPath);
        if (actualValue == null) {
            String errorMsg = String.format("%s | Path '%s' returned null", message, jsonPath);
            logger.error(errorMsg);
            throw new AssertionError(errorMsg);
        }
        if (!actualValue.equals(expectedValue)) {
            String errorMsg = String.format("%s | JSONPath: '%s' | Expected: '%s' but got: '%s'", 
                message, jsonPath, expectedValue, actualValue);
            logger.error(errorMsg);
            throw new AssertionError(errorMsg);
        }
        logger.info("✓ JSON String Value Assertion Passed: " + message);
    }

    /**
     * Extract integer value from JSON using JSONPath and assert equals.
     *
     * @param response REST API response
     * @param jsonPath JSONPath to value
     * @param expectedValue Expected integer value
     * @param message Assertion message
     */
    public static void assertJsonIntValue(Response response, String jsonPath, int expectedValue, String message) {
        Integer actualValue = extractIntValue(response, jsonPath);
        if (actualValue == null) {
            String errorMsg = String.format("%s | Path '%s' returned null", message, jsonPath);
            logger.error(errorMsg);
            throw new AssertionError(errorMsg);
        }
        if (!actualValue.equals(expectedValue)) {
            String errorMsg = String.format("%s | JSONPath: '%s' | Expected: %d but got: %d", 
                message, jsonPath, expectedValue, actualValue);
            logger.error(errorMsg);
            throw new AssertionError(errorMsg);
        }
        logger.info("✓ JSON Integer Value Assertion Passed: " + message);
    }

    /**
     * Extract double value from JSON using JSONPath and assert equals.
     *
     * @param response REST API response
     * @param jsonPath JSONPath to value
     * @param expectedValue Expected double value
     * @param delta Acceptable difference
     * @param message Assertion message
     */
    public static void assertJsonDoubleValue(Response response, String jsonPath, double expectedValue, double delta, String message) {
        Double actualValue = extractDoubleValue(response, jsonPath);
        if (actualValue == null) {
            String errorMsg = String.format("%s | Path '%s' returned null", message, jsonPath);
            logger.error(errorMsg);
            throw new AssertionError(errorMsg);
        }
        if (Math.abs(actualValue - expectedValue) > delta) {
            String errorMsg = String.format("%s | JSONPath: '%s' | Expected: %.2f but got: %.2f (delta: %.2f)", 
                message, jsonPath, expectedValue, actualValue, delta);
            logger.error(errorMsg);
            throw new AssertionError(errorMsg);
        }
        logger.info("✓ JSON Double Value Assertion Passed: " + message);
    }

    /**
     * Extract boolean value from JSON using JSONPath and assert equals.
     *
     * @param response REST API response
     * @param jsonPath JSONPath to value
     * @param expectedValue Expected boolean value
     * @param message Assertion message
     */
    public static void assertJsonBooleanValue(Response response, String jsonPath, boolean expectedValue, String message) {
        Boolean actualValue = extractBooleanValue(response, jsonPath);
        if (actualValue == null) {
            String errorMsg = String.format("%s | Path '%s' returned null", message, jsonPath);
            logger.error(errorMsg);
            throw new AssertionError(errorMsg);
        }
        if (actualValue != expectedValue) {
            String errorMsg = String.format("%s | JSONPath: '%s' | Expected: %s but got: %s", 
                message, jsonPath, expectedValue, actualValue);
            logger.error(errorMsg);
            throw new AssertionError(errorMsg);
        }
        logger.info("✓ JSON Boolean Value Assertion Passed: " + message);
    }

    // ====================================
    // ARRAY/LIST ASSERTIONS
    // ====================================

    /**
     * Assert that JSON array has expected size.
     *
     * @param response REST API response
     * @param jsonPath JSONPath to array (e.g., "users", "data.items")
     * @param expectedSize Expected array size
     * @param message Assertion message
     */
    public static void assertJsonArraySize(Response response, String jsonPath, int expectedSize, String message) {
        List<?> actualList = extractArrayValues(response, jsonPath);
        if (actualList == null) {
            String errorMsg = String.format("%s | Path '%s' returned null", message, jsonPath);
            logger.error(errorMsg);
            throw new AssertionError(errorMsg);
        }
        if (actualList.size() != expectedSize) {
            String errorMsg = String.format("%s | JSONPath: '%s' | Expected size: %d but got: %d", 
                message, jsonPath, expectedSize, actualList.size());
            logger.error(errorMsg);
            throw new AssertionError(errorMsg);
        }
        logger.info("✓ JSON Array Size Assertion Passed: Array has " + actualList.size() + " elements");
    }

    /**
     * Assert that JSON array contains expected string value.
     *
     * @param response REST API response
     * @param jsonPath JSONPath to array
     * @param expectedValue Expected value in array
     * @param message Assertion message
     */
    public static void assertJsonArrayContains(Response response, String jsonPath, String expectedValue, String message) {
        List<?> actualList = extractArrayValues(response, jsonPath);
        if (actualList == null) {
            String errorMsg = String.format("%s | Path '%s' returned null", message, jsonPath);
            logger.error(errorMsg);
            throw new AssertionError(errorMsg);
        }
        
        boolean found = false;
        for (Object item : actualList) {
            if (item != null && item.equals(expectedValue)) {
                found = true;
                break;
            }
        }
        
        if (!found) {
            String errorMsg = String.format("%s | JSONPath: '%s' | Array does not contain: '%s'", 
                message, jsonPath, expectedValue);
            logger.error(errorMsg);
            throw new AssertionError(errorMsg);
        }
        logger.info("✓ JSON Array Contains Assertion Passed: " + message);
    }

    /**
     * Assert that JSON array is empty.
     *
     * @param response REST API response
     * @param jsonPath JSONPath to array
     * @param message Assertion message
     */
    public static void assertJsonArrayEmpty(Response response, String jsonPath, String message) {
        List<?> actualList = extractArrayValues(response, jsonPath);
        if (actualList == null) {
            String errorMsg = String.format("%s | Path '%s' returned null", message, jsonPath);
            logger.error(errorMsg);
            throw new AssertionError(errorMsg);
        }
        if (!actualList.isEmpty()) {
            String errorMsg = String.format("%s | JSONPath: '%s' | Expected array to be empty but size: %d", 
                message, jsonPath, actualList.size());
            logger.error(errorMsg);
            throw new AssertionError(errorMsg);
        }
        logger.info("✓ JSON Array Empty Assertion Passed: " + message);
    }

    /**
     * Assert that JSON array is not empty.
     *
     * @param response REST API response
     * @param jsonPath JSONPath to array
     * @param message Assertion message
     */
    public static void assertJsonArrayNotEmpty(Response response, String jsonPath, String message) {
        List<?> actualList = extractArrayValues(response, jsonPath);
        if (actualList == null) {
            String errorMsg = String.format("%s | Path '%s' returned null", message, jsonPath);
            logger.error(errorMsg);
            throw new AssertionError(errorMsg);
        }
        if (actualList.isEmpty()) {
            String errorMsg = String.format("%s | JSONPath: '%s' | Expected array to not be empty", 
                message, jsonPath);
            logger.error(errorMsg);
            throw new AssertionError(errorMsg);
        }
        logger.info("✓ JSON Array Not Empty Assertion Passed: Array has " + actualList.size() + " elements");
    }

    // ====================================
    // NESTED OBJECT ASSERTIONS
    // ====================================

    /**
     * Assert nested object property value.
     * Example: assertNestedObjectProperty(response, "user.address.city", "Delhi", "City should be Delhi")
     *
     * @param response REST API response
     * @param jsonPath JSONPath to nested property (e.g., "user.address.city")
     * @param expectedValue Expected value
     * @param message Assertion message
     */
    public static void assertNestedObjectProperty(Response response, String jsonPath, String expectedValue, String message) {
        assertJsonStringValue(response, jsonPath, expectedValue, message);
    }

    /**
     * Assert that nested object exists (not null).
     * Example: assertNestedObjectExists(response, "user.address", "Address should exist")
     *
     * @param response REST API response
     * @param jsonPath JSONPath to nested object
     * @param message Assertion message
     */
    public static void assertNestedObjectExists(Response response, String jsonPath, String message) {
        Object value = extractValue(response, jsonPath);
        if (value == null) {
            String errorMsg = String.format("%s | JSONPath: '%s' | Expected object to exist but got null", 
                message, jsonPath);
            logger.error(errorMsg);
            throw new AssertionError(errorMsg);
        }
        logger.info("✓ Nested Object Exists Assertion Passed: " + message);
    }

    // ====================================
    // NESTED ARRAY ASSERTIONS
    // ====================================

    /**
     * Assert value within nested array.
     * Example: assertNestedArrayValue(response, "users[0].skills[0]", "Java", "First skill should be Java")
     *
     * @param response REST API response
     * @param jsonPath JSONPath to nested array element (e.g., "users[0].skills[0]")
     * @param expectedValue Expected value
     * @param message Assertion message
     */
    public static void assertNestedArrayValue(Response response, String jsonPath, String expectedValue, String message) {
        String actualValue = extractStringValue(response, jsonPath);
        if (actualValue == null) {
            String errorMsg = String.format("%s | Path '%s' returned null", message, jsonPath);
            logger.error(errorMsg);
            throw new AssertionError(errorMsg);
        }
        if (!actualValue.equals(expectedValue)) {
            String errorMsg = String.format("%s | JSONPath: '%s' | Expected: '%s' but got: '%s'", 
                message, jsonPath, expectedValue, actualValue);
            logger.error(errorMsg);
            throw new AssertionError(errorMsg);
        }
        logger.info("✓ Nested Array Value Assertion Passed: " + message);
    }

    /**
     * Assert size of nested array.
     * Example: assertNestedArraySize(response, "users[0].skills", 5, "Should have 5 skills")
     *
     * @param response REST API response
     * @param jsonPath JSONPath to nested array
     * @param expectedSize Expected size
     * @param message Assertion message
     */
    public static void assertNestedArraySize(Response response, String jsonPath, int expectedSize, String message) {
        assertJsonArraySize(response, jsonPath, expectedSize, message);
    }

    // ====================================
    // HELPER EXTRACTION METHODS
    // ====================================

    /**
     * Extract any object value from JSON using JSONPath.
     *
     * @param response REST API response
     * @param jsonPath JSONPath expression
     * @return Extracted object or null
     */
    public static Object extractValue(Response response, String jsonPath) {
        try {
            Object value = response.jsonPath().get(jsonPath);
            logger.debug("Extracted value from path '{}': {}", jsonPath, value);
            return value;
        } catch (Exception e) {
            logger.warn("Could not extract value from path '{}': {}", jsonPath, e.getMessage());
            return null;
        }
    }

    /**
     * Extract string value from JSON using JSONPath.
     *
     * @param response REST API response
     * @param jsonPath JSONPath expression
     * @return Extracted string value or null
     */
    public static String extractStringValue(Response response, String jsonPath) {
        Object value = extractValue(response, jsonPath);
        if (value == null) {
            return null;
        }
        return value.toString();
    }

    /**
     * Extract integer value from JSON using JSONPath.
     *
     * @param response REST API response
     * @param jsonPath JSONPath expression
     * @return Extracted integer value or null
     */
    public static Integer extractIntValue(Response response, String jsonPath) {
        Object value = extractValue(response, jsonPath);
        if (value == null) {
            return null;
        }
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        return Integer.parseInt(value.toString());
    }

    /**
     * Extract double value from JSON using JSONPath.
     *
     * @param response REST API response
     * @param jsonPath JSONPath expression
     * @return Extracted double value or null
     */
    public static Double extractDoubleValue(Response response, String jsonPath) {
        Object value = extractValue(response, jsonPath);
        if (value == null) {
            return null;
        }
        if (value instanceof Number) {
            return ((Number) value).doubleValue();
        }
        return Double.parseDouble(value.toString());
    }

    /**
     * Extract boolean value from JSON using JSONPath.
     *
     * @param response REST API response
     * @param jsonPath JSONPath expression
     * @return Extracted boolean value or null
     */
    public static Boolean extractBooleanValue(Response response, String jsonPath) {
        Object value = extractValue(response, jsonPath);
        if (value == null) {
            return null;
        }
        if (value instanceof Boolean) {
            return (Boolean) value;
        }
        return Boolean.parseBoolean(value.toString());
    }

    /**
     * Extract array/list from JSON using JSONPath.
     *
     * @param response REST API response
     * @param jsonPath JSONPath expression
     * @return Extracted list or null
     */
    public static List<?> extractArrayValues(Response response, String jsonPath) {
        try {
            List<?> list = response.jsonPath().getList(jsonPath);
            logger.debug("Extracted array from path '{}' with size: {}", jsonPath, list != null ? list.size() : 0);
            return list;
        } catch (Exception e) {
            logger.warn("Could not extract array from path '{}': {}", jsonPath, e.getMessage());
            return null;
        }
    }

    /**
     * Extract object as Map from JSON using JSONPath.
     *
     * @param response REST API response
     * @param jsonPath JSONPath expression
     * @return Extracted map or null
     */
    public static Map<String, Object> extractObjectAsMap(Response response, String jsonPath) {
        try {
            Map<String, Object> map = response.jsonPath().getMap(jsonPath);
            logger.debug("Extracted object from path '{}' with keys: {}", jsonPath, map != null ? map.keySet() : "null");
            return map;
        } catch (Exception e) {
            logger.warn("Could not extract object from path '{}': {}", jsonPath, e.getMessage());
            return null;
        }
    }

    /**
     * Get the entire response as Map.
     *
     * @param response REST API response
     * @return Entire response as map
     */
    public static Map<String, Object> getResponseAsMap(Response response) {
        try {
            Map<String, Object> map = response.jsonPath().getMap("");
            logger.debug("Extracted full response as map with {} keys", map != null ? map.size() : 0);
            return map;
        } catch (Exception e) {
            logger.warn("Could not extract full response as map: {}", e.getMessage());
            return null;
        }
    }

    /**
     * Get the entire response as List.
     * Useful when response is JSON array at root level.
     *
     * @param response REST API response
     * @return Entire response as list
     */
    public static List<?> getResponseAsList(Response response) {
        try {
            List<?> list = response.jsonPath().getList("");
            logger.debug("Extracted full response as list with {} items", list != null ? list.size() : 0);
            return list;
        } catch (Exception e) {
            logger.warn("Could not extract full response as list: {}", e.getMessage());
            return null;
        }
    }

    // ====================================
    // HELPFUL LOGGING METHODS
    // ====================================

    /**
     * Print the value at given JSONPath for debugging.
     *
     * @param response REST API response
     * @param jsonPath JSONPath expression
     */
    public static void printJsonValue(Response response, String jsonPath) {
        Object value = extractValue(response, jsonPath);
        logger.info("═════════════════════════════════════════════════════════");
        logger.info("JSONPath: {}", jsonPath);
        logger.info("Value: {}", value);
        logger.info("Type: {}", value != null ? value.getClass().getSimpleName() : "null");
        logger.info("═════════════════════════════════════════════════════════");
    }

    /**
     * Print entire response JSON for debugging.
     *
     * @param response REST API response
     */
    public static void printFullResponse(Response response) {
        logger.info("═════════════════════════════════════════════════════════");
        logger.info("Full Response Body:");
        logger.info("═════════════════════════════════════════════════════════");
        logger.info(response.getBody().prettyPrint());
        logger.info("═════════════════════════════════════════════════════════");
    }

    /**
     * Print all keys/properties at given JSONPath level.
     * Useful for exploring JSON structure.
     *
     * @param response REST API response
     * @param jsonPath JSONPath to object
     */
    public static void printObjectProperties(Response response, String jsonPath) {
        Map<String, Object> map = extractObjectAsMap(response, jsonPath);
        if (map != null) {
            logger.info("═════════════════════════════════════════════════════════");
            logger.info("Properties at JSONPath '{}' :", jsonPath);
            for (String key : map.keySet()) {
                Object value = map.get(key);
                logger.info("  - {} : {}", key, value != null ? value.getClass().getSimpleName() : "null");
            }
            logger.info("═════════════════════════════════════════════════════════");
        }
    }
}


