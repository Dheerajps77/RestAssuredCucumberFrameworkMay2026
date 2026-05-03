package com.automation.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;
import java.util.Map;

/**
 * Utility class for JSON operations.
 * Handles serialization, deserialization, and JSONPath extraction.
 *
 * Design Pattern: Utility/Helper
 */
public class JsonUtil {
    private static final Logger logger = LogManager.getLogger(JsonUtil.class);
    private static final ObjectMapper objectMapper = new ObjectMapper();

    private JsonUtil() {
        // Private constructor to prevent instantiation
    }

    /**
     * Converts object to JSON string.
     *
     * @param object Object to convert
     * @return JSON string representation
     */
    public static String objectToJson(Object object) {
        try {
            String json = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(object);
            logger.debug("Object converted to JSON: {}", json);
            return json;
        } catch (Exception e) {
            logger.error("Error converting object to JSON", e);
            throw new RuntimeException("Error converting object to JSON", e);
        }
    }

    /**
     * Converts JSON string to object of specified class.
     *
     * @param json JSON string
     * @param valueType Target class type
     * @return Object of specified type
     */
    public static <T> T jsonToObject(String json, Class<T> valueType) {
        try {
            T object = objectMapper.readValue(json, valueType);
            logger.debug("JSON converted to object of type: {}", valueType.getSimpleName());
            return object;
        } catch (Exception e) {
            logger.error("Error converting JSON to object", e);
            throw new RuntimeException("Error converting JSON to object", e);
        }
    }

    /**
     * Converts Response body to object of specified class.
     *
     * @param response Response object
     * @param valueType Target class type
     * @return Object of specified type
     */
    public static <T> T responseToObject(Response response, Class<T> valueType) {
        try {
            T object = response.as(valueType);
            logger.debug("Response converted to object of type: {}", valueType.getSimpleName());
            return object;
        } catch (Exception e) {
            logger.error("Error converting response to object", e);
            throw new RuntimeException("Error converting response to object", e);
        }
    }

    /**
     * Extracts value from response using JSONPath.
     *
     * @param response Response object
     * @param jsonPath JSONPath expression
     * @return Extracted value
     */
    public static Object extractValue(Response response, String jsonPath) {
        try {
            Object value = response.jsonPath().get(jsonPath);
            logger.debug("Extracted value from path '{}': {}", jsonPath, value);
            return value;
        } catch (Exception e) {
            logger.error("Error extracting value from JSONPath", e);
            throw new RuntimeException("Error extracting value from JSONPath", e);
        }
    }

    /**
     * Extracts string value from response using JSONPath.
     *
     * @param response Response object
     * @param jsonPath JSONPath expression
     * @return Extracted string value
     */
    public static String extractStringValue(Response response, String jsonPath) {
        Object value = extractValue(response, jsonPath);
        return value != null ? value.toString() : null;
    }

    /**
     * Extracts integer value from response using JSONPath.
     *
     * @param response Response object
     * @param jsonPath JSONPath expression
     * @return Extracted integer value
     */
    public static Integer extractIntValue(Response response, String jsonPath) {
        Object value = extractValue(response, jsonPath);
        return value != null ? ((Number) value).intValue() : null;
    }

    /**
     * Extracts list from response using JSONPath.
     *
     * @param response Response object
     * @param jsonPath JSONPath expression
     * @return Extracted list
     */
    public static List<?> extractList(Response response, String jsonPath) {
        try {
            List<?> list = response.jsonPath().getList(jsonPath);
            logger.debug("Extracted list from path '{}' with size: {}", jsonPath, list.size());
            return list;
        } catch (Exception e) {
            logger.error("Error extracting list from JSONPath", e);
            throw new RuntimeException("Error extracting list from JSONPath", e);
        }
    }

    /**
     * Converts JSON string to Map.
     *
     * @param json JSON string
     * @return Map representation of JSON
     */
    public static Map<String, Object> jsonToMap(String json) {
        try {
            Map<String, Object> map = objectMapper.readValue(json, Map.class);
            logger.debug("JSON converted to Map with keys: {}", map.keySet());
            return map;
        } catch (Exception e) {
            logger.error("Error converting JSON to Map", e);
            throw new RuntimeException("Error converting JSON to Map", e);
        }
    }

    /**
     * Converts Map to JSON string.
     *
     * @param map Map to convert
     * @return JSON string representation
     */
    public static String mapToJson(Map<String, Object> map) {
        return objectToJson(map);
    }
}