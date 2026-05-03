package com.automation.utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.networknt.schema.JsonSchema;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.SpecVersion;
import com.networknt.schema.ValidationMessage;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Set;

/**
 * JSON Schema Matcher Utility for validating JSON against schemas.
 * Supports JSON Schema Draft 4, 6, 7, and 2019-09.
 * Provides comprehensive schema validation with detailed error reporting.
 *
 * Design Pattern: Validator/Matcher
 */
public class JsonSchemaMatcherUtility {
    private static final Logger logger = LogManager.getLogger(JsonSchemaMatcherUtility.class);
    private static final LoggingMessageReader messageReader = LoggingMessageReader.getInstance();

    private static final String SCHEMA_DIR = "src/test/resources/schemas/";
    private static final ObjectMapper objectMapper = SerializationUtility.getJacksonMapper();

    private JsonSchemaMatcherUtility() {
        // Private constructor to prevent instantiation
    }

    /**
     * Validates JSON response against schema.
     *
     * @param response REST Assured Response object
     * @param schemaFileName Schema file name
     * @return true if valid, false otherwise
     */
    public static boolean validateResponseAgainstSchema(Response response, String schemaFileName) {
        try {
            String jsonResponse = response.getBody().asString();
            return validateJsonAgainstSchema(jsonResponse, schemaFileName);
        } catch (Exception e) {
            logger.error(messageReader.getMessage("msg.schema.error.validation"), e);
            return false;
        }
    }

    /**
     * Validates JSON string against schema.
     *
     * @param jsonString JSON string to validate
     * @param schemaFileName Schema file name
     * @return true if valid, false otherwise
     */
    public static boolean validateJsonAgainstSchema(String jsonString, String schemaFileName) {
        try {
            logger.info(messageReader.getMessage("msg.schema.validation.starting", schemaFileName));

            JsonSchema schema = loadSchema(schemaFileName);
            JsonNode jsonNode = objectMapper.readTree(jsonString);

            Set<ValidationMessage> errors = schema.validate(jsonNode);

            if (errors.isEmpty()) {
                logger.info(messageReader.getMessage("msg.schema.validation.json.passed", schemaFileName));
                return true;
            } else {
                logger.error(messageReader.getMessage("msg.schema.validation.json.failed", schemaFileName));
                logger.error(messageReader.getMessage("msg.schema.validation.errors.retrieved", errors.size()));
                for (ValidationMessage error : errors) {
                    logger.error(messageReader.getMessage("msg.schema.validation.error.detail", 
                            error.getPath() + ": " + error.getMessage()));
                }
                return false;
            }

        } catch (Exception e) {
            logger.error(messageReader.getMessage("msg.schema.error.validation"), e);
            return false;
        }
    }

    /**
     * Validates JSON response against schema and gets detailed error report.
     *
     * @param response REST Assured Response object
     * @param schemaFileName Schema file name
     * @return SchemaValidationResult containing validation status and errors
     */
    public static SchemaValidationResult validateResponseWithDetails(Response response, 
                                                                    String schemaFileName) {
        try {
            String jsonResponse = response.getBody().asString();
            return validateJsonWithDetails(jsonResponse, schemaFileName);
        } catch (Exception e) {
            logger.error(messageReader.getMessage("msg.schema.error.validation"), e);
            return new SchemaValidationResult(false, "Error reading response: " + e.getMessage());
        }
    }

    /**
     * Validates JSON string against schema and gets detailed error report.
     *
     * @param jsonString JSON string to validate
     * @param schemaFileName Schema file name
     * @return SchemaValidationResult containing validation status and errors
     */
    public static SchemaValidationResult validateJsonWithDetails(String jsonString, 
                                                                String schemaFileName) {
        try {
            logger.info(messageReader.getMessage("msg.schema.validation.starting", schemaFileName));

            JsonSchema schema = loadSchema(schemaFileName);
            JsonNode jsonNode = objectMapper.readTree(jsonString);
            Set<ValidationMessage> errors = schema.validate(jsonNode);

            SchemaValidationResult result = new SchemaValidationResult(errors.isEmpty());

            if (errors.isEmpty()) {
                logger.info(messageReader.getMessage("msg.schema.validation.json.passed", schemaFileName));
                result.setMessage("Schema validation passed");
            } else {
                logger.error(messageReader.getMessage("msg.schema.validation.json.failed", schemaFileName));
                logger.error(messageReader.getMessage("msg.schema.validation.errors.retrieved", errors.size()));

                for (ValidationMessage error : errors) {
                    String errorDetail = error.getPath() + ": " + error.getMessage();
                    result.addError(errorDetail);
                    logger.error(messageReader.getMessage("msg.schema.validation.error.detail", errorDetail));
                }

                int errorCount = errors.size();
                String message = errorCount + " validation error(s) found";
                result.setMessage(message);
            }

            return result;

        } catch (Exception e) {
            logger.error(messageReader.getMessage("msg.schema.error.validation"), e);
            SchemaValidationResult result = new SchemaValidationResult(false, 
                    "Exception during validation: " + e.getMessage());
            return result;
        }
    }

    /**
     * Loads JSON schema from file.
     *
     * @param schemaFileName Schema file name
     * @return Loaded JsonSchema
     * @throws IOException if schema file not found
     */
    private static JsonSchema loadSchema(String schemaFileName) throws IOException {
        try {
            String schemaPath = SCHEMA_DIR + schemaFileName;
            logger.debug("Loading schema from path: {0}", schemaPath);

            if (!Files.exists(Paths.get(schemaPath))) {
                String errorMsg = messageReader.getMessage("msg.schema.error.reading", schemaPath);
                logger.error(errorMsg);
                throw new IOException(errorMsg);
            }

            String schemaContent = new String(Files.readAllBytes(Paths.get(schemaPath)));
            JsonNode schemaNode = objectMapper.readTree(schemaContent);

            JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V7);
            return factory.getSchema(schemaNode);

        } catch (IOException e) {
            logger.error(messageReader.getMessage("msg.schema.error.reading", schemaFileName), e);
            throw e;
        }
    }

    /**
     * Gets the schema directory path.
     *
     * @return Schema directory path
     */
    public static String getSchemaDirectory() {
        return SCHEMA_DIR;
    }

    /**
     * Checks if schema file exists.
     *
     * @param schemaFileName Schema file name
     * @return true if schema exists, false otherwise
     */
    public static boolean schemaFileExists(String schemaFileName) {
        File schemaFile = new File(SCHEMA_DIR + schemaFileName);
        return schemaFile.exists();
    }

    /**
     * Schema Validation Result class for detailed validation reporting.
     */
    public static class SchemaValidationResult {
        private final boolean valid;
        private String message;
        private final Set<String> errors;

        public SchemaValidationResult(boolean valid) {
            this.valid = valid;
            this.errors = new java.util.HashSet<>();
        }

        public SchemaValidationResult(boolean valid, String message) {
            this.valid = valid;
            this.message = message;
            this.errors = new java.util.HashSet<>();
        }

        public boolean isValid() {
            return valid;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }

        public void addError(String error) {
            errors.add(error);
        }

        public Set<String> getErrors() {
            return errors;
        }

        public int getErrorCount() {
            return errors.size();
        }

        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder();
            sb.append("SchemaValidationResult{\n");
            sb.append("  valid=").append(valid).append(",\n");
            sb.append("  message='").append(message).append("',\n");
            sb.append("  errorCount=").append(errors.size()).append(",\n");
            if (!errors.isEmpty()) {
                sb.append("  errors=[\n");
                for (String error : errors) {
                    sb.append("    ").append(error).append("\n");
                }
                sb.append("  ]\n");
            }
            sb.append("}");
            return sb.toString();
        }
    }
}

