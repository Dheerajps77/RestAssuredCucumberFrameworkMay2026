package com.automation.utils;

import com.jayway.jsonpath.JsonPath;
import com.jayway.jsonpath.PathNotFoundException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.*;

/**
 * Complex JSON Validator Utility for validating complex JSON responses.
 * Supports JSON path validation, value comparison, type checking, and external data validation.
 * Provides enterprise-grade JSON validation capabilities.
 *
 * Design Pattern: Validator/Builder
 */
public class ComplexJsonValidator {
    private static final Logger logger = LogManager.getLogger(ComplexJsonValidator.class);
    private static final LoggingMessageReader messageReader = LoggingMessageReader.getInstance();

    private String jsonResponse;
    private List<String> validationErrors;

    public ComplexJsonValidator(String jsonResponse) {
        this.jsonResponse = jsonResponse;
        this.validationErrors = new ArrayList<>();
        logger.info(messageReader.getMessage("msg.json.validation.starting"));
    }

    /**
     * Validates that a JSON path exists in the response.
     *
     * @param jsonPath JSON path
     * @return this for chaining
     */
    public ComplexJsonValidator pathExists(String jsonPath) {
        try {
            Object value = JsonPath.read(jsonResponse, jsonPath);
            if (value == null) {
                String error = "JSON path '" + jsonPath + "' returned null";
                validationErrors.add(error);
                logger.warn("JSON path returned null: {0}", jsonPath);
            } else {
                logger.info("JSON path exists: {0}", jsonPath);
            }
        } catch (PathNotFoundException e) {
            String error = "JSON path not found: " + jsonPath;
            validationErrors.add(error);
            logger.error("JSON path not found: {0}", jsonPath);
        }
        return this;
    }

    /**
     * Validates that a JSON value equals expected value.
     *
     * @param jsonPath JSON path
     * @param expectedValue Expected value
     * @return this for chaining
     */
    public ComplexJsonValidator valueEquals(String jsonPath, Object expectedValue) {
        try {
            Object actualValue = JsonPath.read(jsonResponse, jsonPath);
            
            if (!actualValue.equals(expectedValue)) {
                String error = "Value mismatch at path: " + jsonPath + 
                        ". Expected: " + expectedValue + ", Got: " + actualValue;
                validationErrors.add(error);
                logger.error(messageReader.getMessage("msg.json.comparison.values.mismatch", 
                        jsonPath, expectedValue, actualValue));
            } else {
                logger.info(messageReader.getMessage("msg.json.comparison.values.match", jsonPath));
            }
        } catch (PathNotFoundException e) {
            String error = "JSON path not found: " + jsonPath;
            validationErrors.add(error);
            logger.error("JSON path not found: {0}", jsonPath);
        }
        return this;
    }

    /**
     * Validates that a JSON value is NOT equal to an unexpected value.
     *
     * @param jsonPath JSON path
     * @param unexpectedValue Unexpected value
     * @return this for chaining
     */
    public ComplexJsonValidator valueNotEquals(String jsonPath, Object unexpectedValue) {
        try {
            Object actualValue = JsonPath.read(jsonResponse, jsonPath);
            
            if (actualValue.equals(unexpectedValue)) {
                String error = "Value should not be: " + unexpectedValue + " at path: " + jsonPath;
                validationErrors.add(error);
                logger.error(error);
            } else {
                logger.info("Value at path {} is not equal to unexpected value", jsonPath);
            }
        } catch (PathNotFoundException e) {
            String error = "JSON path not found: " + jsonPath;
            validationErrors.add(error);
            logger.error("JSON path not found: {0}", jsonPath);
        }
        return this;
    }

    /**
     * Validates that a JSON value is of expected type.
     *
     * @param jsonPath JSON path
     * @param expectedType Expected type class
     * @return this for chaining
     */
    public ComplexJsonValidator valueIsType(String jsonPath, Class<?> expectedType) {
        try {
            Object actualValue = JsonPath.read(jsonResponse, jsonPath);
            
            if (!expectedType.isInstance(actualValue)) {
                String actualTypeName = actualValue.getClass().getSimpleName();
                String expectedTypeName = expectedType.getSimpleName();
                String error = "Type mismatch at path: " + jsonPath + 
                        ". Expected: " + expectedTypeName + ", Got: " + actualTypeName;
                validationErrors.add(error);
                logger.error(error);
            } else {
                logger.info("Value at path {} is of expected type {}", 
                        jsonPath, expectedType.getSimpleName());
            }
        } catch (PathNotFoundException e) {
            String error = "JSON path not found: " + jsonPath;
            validationErrors.add(error);
            logger.error("JSON path not found: {0}", jsonPath);
        }
        return this;
    }

    /**
     * Validates that a JSON value is not null.
     *
     * @param jsonPath JSON path
     * @return this for chaining
     */
    public ComplexJsonValidator valueNotNull(String jsonPath) {
        try {
            Object actualValue = JsonPath.read(jsonResponse, jsonPath);
            
            if (actualValue == null) {
                String error = "Value should not be null at path: " + jsonPath;
                validationErrors.add(error);
                logger.error(error);
            } else {
                logger.info("Value at path {} is not null", jsonPath);
            }
        } catch (PathNotFoundException e) {
            String error = "JSON path not found: " + jsonPath;
            validationErrors.add(error);
            logger.error("JSON path not found: {0}", jsonPath);
        }
        return this;
    }

    /**
     * Validates that a JSON value is null.
     *
     * @param jsonPath JSON path
     * @return this for chaining
     */
    public ComplexJsonValidator valueIsNull(String jsonPath) {
        try {
            Object actualValue = JsonPath.read(jsonResponse, jsonPath);
            
            if (actualValue != null) {
                String error = "Value should be null at path: " + jsonPath + ", Got: " + actualValue;
                validationErrors.add(error);
                logger.error(error);
            } else {
                logger.info("Value at path {} is null as expected", jsonPath);
            }
        } catch (PathNotFoundException e) {
            String error = "JSON path not found: " + jsonPath;
            validationErrors.add(error);
            logger.error("JSON path not found: {0}", jsonPath);
        }
        return this;
    }

    /**
     * Validates that a JSON string value contains expected substring.
     *
     * @param jsonPath JSON path
     * @param expectedSubstring Expected substring
     * @return this for chaining
     */
    public ComplexJsonValidator valueContains(String jsonPath, String expectedSubstring) {
        try {
            Object actualValue = JsonPath.read(jsonResponse, jsonPath);
            String stringValue = actualValue.toString();
            boolean contains = stringValue.contains(expectedSubstring);
            
            if (!contains) {
                String error = "Value at path: " + jsonPath + 
                        " does not contain: " + expectedSubstring;
                validationErrors.add(error);
                logger.error(error);
            } else {
                logger.info("Value at path {} contains expected substring", jsonPath);
            }
        } catch (PathNotFoundException e) {
            String error = "JSON path not found: " + jsonPath;
            validationErrors.add(error);
            logger.error("JSON path not found: {0}", jsonPath);
        }
        return this;
    }

    /**
     * Validates that a JSON array has expected size.
     *
     * @param jsonPath JSON path to array
     * @param expectedSize Expected array size
     * @return this for chaining
     */
    public ComplexJsonValidator arraySize(String jsonPath, int expectedSize) {
        try {
            List<Object> array = JsonPath.read(jsonResponse, jsonPath);
            int actualSize = array.size();
            
            if (actualSize != expectedSize) {
                String error = "Array size mismatch at path: " + jsonPath + 
                        ". Expected: " + expectedSize + ", Got: " + actualSize;
                validationErrors.add(error);
                logger.error(error);
            } else {
                logger.info("Array at path {} has expected size: {}", jsonPath, expectedSize);
            }
        } catch (Exception e) {
            String error = "Error validating array size at path: " + jsonPath + ". " + e.getMessage();
            validationErrors.add(error);
            logger.error("Error validating array size: {0}", e.getMessage());
        }
        return this;
    }

    /**
     * Validates that a JSON array is not empty.
     *
     * @param jsonPath JSON path to array
     * @return this for chaining
     */
    public ComplexJsonValidator arrayNotEmpty(String jsonPath) {
        try {
            List<Object> array = JsonPath.read(jsonResponse, jsonPath);
            boolean isEmpty = array.isEmpty();
            
            if (isEmpty) {
                String error = "Array should not be empty at path: " + jsonPath;
                validationErrors.add(error);
                logger.error(error);
            } else {
                logger.info("Array at path {} is not empty", jsonPath);
            }
        } catch (Exception e) {
            String error = "Error validating array at path: " + jsonPath + ". " + e.getMessage();
            validationErrors.add(error);
            logger.error("Error validating array: {0}", e.getMessage());
        }
        return this;
    }

    /**
     * Validates that a JSON array contains expected item.
     *
     * @param jsonPath JSON path to array
     * @param expectedItem Expected item
     * @return this for chaining
     */
    public ComplexJsonValidator arrayContains(String jsonPath, Object expectedItem) {
        try {
            List<Object> array = JsonPath.read(jsonResponse, jsonPath);
            boolean contains = array.contains(expectedItem);
            
            if (!contains) {
                String error = "Array at path: " + jsonPath + 
                        " does not contain item: " + expectedItem;
                validationErrors.add(error);
                logger.error(error);
            } else {
                logger.info("Array at path {} contains expected item", jsonPath);
            }
        } catch (Exception e) {
            String error = "Error validating array contains at path: " + jsonPath;
            validationErrors.add(error);
            logger.error("Error validating array contains: {0}", e.getMessage());
        }
        return this;
    }

    /**
     * Validates JSON value against external test data from file.
     * Loads expected value from property file, JSON file, or CSV.
     *
     * @param jsonPath JSON path
     * @param dataFile Data file name
     * @param dataKey Key/path in data file
     * @return this for chaining
     */
    public ComplexJsonValidator validateAgainstExternalData(String jsonPath, 
                                                           String dataFile, 
                                                           String dataKey) {
        try {
            Object actualValue = JsonPath.read(jsonResponse, jsonPath);
            Object expectedValue = loadExpectedValue(dataFile, dataKey);

            if (expectedValue == null) {
                logger.warn(messageReader.getMessage("msg.data.provider.null.data", dataKey));
                return this;
            }

            if (!actualValue.equals(expectedValue)) {
                String error = "Value mismatch for external data at path: " + jsonPath + 
                        ". Expected: " + expectedValue + ", Got: " + actualValue;
                validationErrors.add(error);
                logger.error(error);
            } else {
                logger.info("Value matches external data at path: {}", jsonPath);
            }

        } catch (Exception e) {
            String error = "Error validating against external data: " + e.getMessage();
            validationErrors.add(error);
            logger.error("Error validating external data: {0}", e.getMessage());
        }
        return this;
    }

    /**
     * Helper method to load expected value from external data file.
     */
    private Object loadExpectedValue(String dataFile, String dataKey) throws Exception {
        if (dataFile.endsWith(".properties")) {
            return ExternalDataProvider.getPropertyValue(dataFile, dataKey);
        }
        
        if (dataFile.endsWith(".json")) {
            return ExternalDataProvider.getJsonValue(dataFile, 0, dataKey);
        }
        
        if (dataFile.endsWith(".csv")) {
            return ExternalDataProvider.getCsvValue(dataFile, 0, dataKey);
        }
        
        return null;
    }

    /**
     * Validates multiple JSON paths against a map of expected values.
     *
     * @param validationMap Map of JSON paths to expected values
     * @return this for chaining
     */
    public ComplexJsonValidator validateMultiple(Map<String, Object> validationMap) {
        for (Map.Entry<String, Object> entry : validationMap.entrySet()) {
            valueEquals(entry.getKey(), entry.getValue());
        }
        return this;
    }

    /**
     * Checks if validation passed (no errors).
     *
     * @return true if no validation errors, false otherwise
     */
    public boolean isValid() {
        boolean isValid = validationErrors.isEmpty();
        if (isValid) {
            logger.info(messageReader.getMessage("msg.json.validation.passed"));
        } else {
            logger.error(messageReader.getMessage("msg.json.validation.failed", 
                    validationErrors.size() + " error(s)"));
        }
        return isValid;
    }

    /**
     * Gets all validation errors.
     *
     * @return List of validation errors
     */
    public List<String> getErrors() {
        return validationErrors;
    }

    /**
     * Gets error count.
     *
     * @return Number of validation errors
     */
    public int getErrorCount() {
        return validationErrors.size();
    }

    /**
     * Gets all errors as a formatted string.
     *
     * @return Formatted error message
     */
    public String getErrorsAsString() {
        if (validationErrors.isEmpty()) {
            return "No validation errors";
        }
        StringBuilder sb = new StringBuilder("Validation Errors:\n");
        for (int i = 0; i < validationErrors.size(); i++) {
            sb.append(i + 1).append(". ").append(validationErrors.get(i)).append("\n");
        }
        return sb.toString();
    }

    /**
     * Clears all validation errors.
     */
    public void clearErrors() {
        validationErrors.clear();
    }

    /**
     * Asserts validation passed, throws exception if failed.
     * Useful for test assertions.
     *
     * @throws AssertionError if validation failed
     */
    public void assertValid() throws AssertionError {
        if (!isValid()) {
            throw new AssertionError(getErrorsAsString());
        }
    }
}

