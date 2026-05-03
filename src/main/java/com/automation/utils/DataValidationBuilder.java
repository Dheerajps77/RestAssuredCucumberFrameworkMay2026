package com.automation.utils;

import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Map;

/**
 * Data Validation Builder for fluent, enterprise-grade API response validation.
 * Combines serialization, deserialization, complex JSON validation, and schema validation.
 * Provides a builder pattern interface for clean, readable test code.
 *
 * Design Pattern: Builder, Fluent Interface
 *
 * Usage Example:
 * new DataValidationBuilder(response)
 *     .validateStatusCode(200)
 *     .validateAgainstSchema("user-schema.json")
 *     .validateJsonPath("$.user.id", 123)
 *     .validateJsonPath("$.user.email", "user@example.com")
 *     .validateAgainstExternalData("$.user.username", "users.json", "expectedUsername")
 *     .assertIsValid();
 */
public class DataValidationBuilder {
    private static final Logger logger = LogManager.getLogger(DataValidationBuilder.class);
    private static final LoggingMessageReader messageReader = LoggingMessageReader.getInstance();

    private Response response;
    private String jsonBody;
    private ComplexJsonValidator jsonValidator;
    private int expectedStatusCode = -1;
    private String schemaFileName;
    private boolean schemaValidationPassed = true;

    /**
     * Creates a new DataValidationBuilder for the given response.
     *
     * @param response REST Assured Response object
     */
    public DataValidationBuilder(Response response) {
        this.response = response;
        this.jsonBody = response.getBody().asString();
        this.jsonValidator = new ComplexJsonValidator(jsonBody);
        logger.debug("DataValidationBuilder initialized");
    }

    /**
     * Creates a new DataValidationBuilder for the given JSON string.
     *
     * @param jsonBody JSON string to validate
     */
    public DataValidationBuilder(String jsonBody) {
        this.jsonBody = jsonBody;
        this.jsonValidator = new ComplexJsonValidator(jsonBody);
        logger.debug("DataValidationBuilder initialized with JSON string");
    }

    /**
     * Validates HTTP status code.
     *
     * @param expectedCode Expected status code
     * @return this for chaining
     */
    public DataValidationBuilder validateStatusCode(int expectedCode) {
        this.expectedStatusCode = expectedCode;
        if (response != null && response.getStatusCode() != expectedCode) {
            String errorMsg = "Expected status code " + expectedCode + 
                    " but got " + response.getStatusCode();
            logger.error(errorMsg);
            throw new AssertionError(errorMsg);
        }
        return this;
    }

    /**
     * Validates JSON against schema.
     *
     * @param schemaFileName Schema file name
     * @return this for chaining
     */
    public DataValidationBuilder validateAgainstSchema(String schemaFileName) {
        this.schemaFileName = schemaFileName;
        
        if (response != null) {
            schemaValidationPassed = JsonSchemaMatcherUtility.validateResponseAgainstSchema(
                    response, schemaFileName);
        } else {
            schemaValidationPassed = JsonSchemaMatcherUtility.validateJsonAgainstSchema(
                    jsonBody, schemaFileName);
        }

        if (!schemaValidationPassed) {
            logger.error("Schema validation failed for: {0}", schemaFileName);
        }
        return this;
    }

    /**
     * Validates JSON schema and provides detailed error information.
     *
     * @param schemaFileName Schema file name
     * @return this for chaining
     * @throws AssertionError if schema validation fails
     */
    public DataValidationBuilder validateAgainstSchemaStrict(String schemaFileName) {
        JsonSchemaMatcherUtility.SchemaValidationResult result;

        if (response != null) {
            result = JsonSchemaMatcherUtility.validateResponseWithDetails(response, schemaFileName);
        } else {
            result = JsonSchemaMatcherUtility.validateJsonWithDetails(jsonBody, schemaFileName);
        }

        if (!result.isValid()) {
            logger.error(result.toString());
            throw new AssertionError(result.toString());
        }
        return this;
    }

    /**
     * Validates JSON path exists.
     *
     * @param jsonPath JSON path
     * @return this for chaining
     */
    public DataValidationBuilder pathExists(String jsonPath) {
        jsonValidator.pathExists(jsonPath);
        return this;
    }

    /**
     * Validates JSON path value equals expected.
     *
     * @param jsonPath JSON path
     * @param expectedValue Expected value
     * @return this for chaining
     */
    public DataValidationBuilder validateJsonPath(String jsonPath, Object expectedValue) {
        jsonValidator.valueEquals(jsonPath, expectedValue);
        return this;
    }

    /**
     * Validates JSON path value does not equal unexpected.
     *
     * @param jsonPath JSON path
     * @param unexpectedValue Unexpected value
     * @return this for chaining
     */
    public DataValidationBuilder validateJsonPathNotEquals(String jsonPath, Object unexpectedValue) {
        jsonValidator.valueNotEquals(jsonPath, unexpectedValue);
        return this;
    }

    /**
     * Validates JSON path value is of expected type.
     *
     * @param jsonPath JSON path
     * @param expectedType Expected type
     * @return this for chaining
     */
    public DataValidationBuilder validateJsonPathType(String jsonPath, Class<?> expectedType) {
        jsonValidator.valueIsType(jsonPath, expectedType);
        return this;
    }

    /**
     * Validates JSON path value is not null.
     *
     * @param jsonPath JSON path
     * @return this for chaining
     */
    public DataValidationBuilder validateJsonPathNotNull(String jsonPath) {
        jsonValidator.valueNotNull(jsonPath);
        return this;
    }

    /**
     * Validates JSON path value is null.
     *
     * @param jsonPath JSON path
     * @return this for chaining
     */
    public DataValidationBuilder validateJsonPathNull(String jsonPath) {
        jsonValidator.valueIsNull(jsonPath);
        return this;
    }

    /**
     * Validates JSON string value contains substring.
     *
     * @param jsonPath JSON path
     * @param substring Expected substring
     * @return this for chaining
     */
    public DataValidationBuilder validateJsonPathContains(String jsonPath, String substring) {
        jsonValidator.valueContains(jsonPath, substring);
        return this;
    }

    /**
     * Validates JSON array size.
     *
     * @param jsonPath JSON path to array
     * @param expectedSize Expected size
     * @return this for chaining
     */
    public DataValidationBuilder validateArraySize(String jsonPath, int expectedSize) {
        jsonValidator.arraySize(jsonPath, expectedSize);
        return this;
    }

    /**
     * Validates JSON array is not empty.
     *
     * @param jsonPath JSON path to array
     * @return this for chaining
     */
    public DataValidationBuilder validateArrayNotEmpty(String jsonPath) {
        jsonValidator.arrayNotEmpty(jsonPath);
        return this;
    }

    /**
     * Validates JSON array contains item.
     *
     * @param jsonPath JSON path to array
     * @param expectedItem Expected item
     * @return this for chaining
     */
    public DataValidationBuilder validateArrayContains(String jsonPath, Object expectedItem) {
        jsonValidator.arrayContains(jsonPath, expectedItem);
        return this;
    }

    /**
     * Validates JSON against external test data.
     *
     * @param jsonPath JSON path
     * @param dataFile Data file name
     * @param dataKey Key in data file
     * @return this for chaining
     */
    public DataValidationBuilder validateAgainstExternalData(String jsonPath, 
                                                            String dataFile, 
                                                            String dataKey) {
        jsonValidator.validateAgainstExternalData(jsonPath, dataFile, dataKey);
        return this;
    }

    /**
     * Validates multiple JSON paths at once.
     *
     * @param validationMap Map of JSON paths to expected values
     * @return this for chaining
     */
    public DataValidationBuilder validateMultiple(Map<String, Object> validationMap) {
        jsonValidator.validateMultiple(validationMap);
        return this;
    }

    /**
     * Deserializes response to specific class.
     *
     * @param targetClass Target class
     * @param <T> Type parameter
     * @return Deserialized object
     * @throws Exception if deserialization fails
     */
    public <T> T deserializeTo(Class<T> targetClass) throws Exception {
        return DeserializationUtility.fromJson(jsonBody, targetClass);
    }

    /**
     * Gets the current JSON validator for direct access.
     *
     * @return ComplexJsonValidator instance
     */
    public ComplexJsonValidator getValidator() {
        return jsonValidator;
    }

    /**
     * Gets the response object.
     *
     * @return Response or null if built from JSON string
     */
    public Response getResponse() {
        return response;
    }

    /**
     * Gets the JSON body being validated.
     *
     * @return JSON body string
     */
    public String getJsonBody() {
        return jsonBody;
    }

    /**
     * Checks if all validations passed.
     *
     * @return true if all valid, false otherwise
     */
    public boolean isValid() {
        boolean jsonValid = jsonValidator.isValid();
        boolean schemaValid = schemaValidationPassed;
        
        if (jsonValid && schemaValid) {
            return true;
        }
        
        return false;
    }

    /**
     * Gets all validation errors.
     *
     * @return List of error messages
     */
    public java.util.List<String> getErrors() {
        return jsonValidator.getErrors();
    }

    /**
     * Gets all errors as formatted string.
     *
     * @return Formatted error message
     */
    public String getErrorsAsString() {
        return jsonValidator.getErrorsAsString();
    }

    /**
     * Asserts all validations passed.
     * Throws AssertionError if any validation failed.
     *
     * @throws AssertionError if validation failed
     */
    public void assertIsValid() throws AssertionError {
        if (!isValid()) {
            throw new AssertionError(getErrorsAsString());
        }
        logger.info("All validations passed successfully");
    }

    /**
     * Clears all validation errors.
     */
    public void clearErrors() {
        jsonValidator.clearErrors();
    }

    /**
     * Prints validation report to console and logger.
     */
    public void printValidationReport() {
        StringBuilder report = new StringBuilder();
        report.append("\n========== VALIDATION REPORT ==========\n");
        report.append("Valid: ").append(isValid()).append("\n");
        
        if (expectedStatusCode > 0) {
            report.append("Expected Status Code: ").append(expectedStatusCode).append("\n");
            if (response != null) {
                report.append("Actual Status Code: ").append(response.getStatusCode()).append("\n");
            }
        }
        
        if (schemaFileName != null) {
            report.append("Schema Validation: ").append(schemaValidationPassed ? "PASSED" : "FAILED").append("\n");
        }
        
        report.append("JSON Validation Errors: ").append(jsonValidator.getErrorCount()).append("\n");
        
        if (!isValid()) {
            report.append("\nErrors:\n").append(getErrorsAsString());
        }
        
        report.append("=========================================\n");
        
        System.out.println(report.toString());
        logger.info(report.toString());
    }
}

