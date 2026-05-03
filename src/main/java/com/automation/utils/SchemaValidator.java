package com.automation.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.networknt.schema.JsonSchema;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.SpecVersion;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Set;
import java.util.Collections;

/**
 * Schema validator utility for validating API responses against JSON schemas.
 * Supports JSON Schema validation for request/response contracts.
 * Uses externalized logging messages from LoggingMessage.properties.
 *
 * Design Pattern: Utility/Helper
 */
public class SchemaValidator {
    private static final Logger logger = LogManager.getLogger(SchemaValidator.class);
    private static final LoggingMessageReader messageReader = LoggingMessageReader.getInstance();

    private SchemaValidator() {
        // Private constructor to prevent instantiation
    }

    /**
     * Validates response body against JSON schema file.
     *
     * @param response REST Assured Response object
     * @param schemaFilePath Path to JSON schema file
     * @return true if validation passes, false otherwise
     */
    public static boolean validateResponseAgainstSchema(Response response, String schemaFilePath) {
        try {
            String schemaContent = readSchemaFile(schemaFilePath);
            JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V7);
            JsonSchema schema = factory.getSchema(schemaContent);

            String responseBody = response.getBody().asString();
            ObjectMapper mapper = new ObjectMapper();
            JsonNode jsonNode = mapper.readTree(responseBody);

            Set<? extends com.networknt.schema.ValidationMessage> validationMessages = schema.validate(jsonNode);

            if (validationMessages.isEmpty()) {
                String message = messageReader.getMessage("msg.schema.validation.response.passed", schemaFilePath);
                logger.info(message);
                return true;
            } else {
                String message = messageReader.getMessage("msg.schema.validation.response.failed", schemaFilePath);
                logger.error(message);
                validationMessages.forEach(msg -> {
                    String errorMsg = messageReader.getMessage("msg.schema.validation.error.detail", msg);
                    logger.error(errorMsg);
                });
                return false;
            }
        } catch (Exception e) {
            String message = messageReader.getMessage("msg.schema.error.validation");
            logger.error(message, e);
            throw new RuntimeException(message, e);
        }
    }

    /**
     * Validates JSON string against JSON schema file.
     *
     * @param jsonString JSON string to validate
     * @param schemaFilePath Path to JSON schema file
     * @return true if validation passes, false otherwise
     */
    public static boolean validateJsonAgainstSchema(String jsonString, String schemaFilePath) {
        try {
            String schemaContent = readSchemaFile(schemaFilePath);
            JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V7);
            JsonSchema schema = factory.getSchema(schemaContent);

            ObjectMapper mapper = new ObjectMapper();
            JsonNode jsonNode = mapper.readTree(jsonString);

            Set<? extends com.networknt.schema.ValidationMessage> validationMessages = schema.validate(jsonNode);

            if (validationMessages.isEmpty()) {
                String message = messageReader.getMessage("msg.schema.validation.json.passed", schemaFilePath);
                logger.info(message);
                return true;
            } else {
                String message = messageReader.getMessage("msg.schema.validation.json.failed", schemaFilePath);
                logger.error(message);
                validationMessages.forEach(msg -> {
                    String errorMsg = messageReader.getMessage("msg.schema.validation.error.detail", msg);
                    logger.error(errorMsg);
                });
                return false;
            }
        } catch (Exception e) {
            String message = messageReader.getMessage("msg.schema.error.validation");
            logger.error(message, e);
            throw new RuntimeException(message, e);
        }
    }

    /**
     * Gets validation error messages when validation fails.
     *
     * @param response REST Assured Response object
     * @param schemaFilePath Path to JSON schema file
     * @return Set of validation error messages
     */
    public static Set<? extends com.networknt.schema.ValidationMessage> getValidationErrors(Response response, String schemaFilePath) {
        try {
            String schemaContent = readSchemaFile(schemaFilePath);
            JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V7);
            JsonSchema schema = factory.getSchema(schemaContent);

            String responseBody = response.getBody().asString();
            ObjectMapper mapper = new ObjectMapper();
            JsonNode jsonNode = mapper.readTree(responseBody);

            Set<? extends com.networknt.schema.ValidationMessage> errors = schema.validate(jsonNode);
            String message = messageReader.getMessage("msg.schema.validation.errors.retrieved", errors.size());
            logger.debug(message);
            return errors;
        } catch (Exception e) {
            String errorMsg = messageReader.getMessage("msg.schema.error.validation");
            logger.error(errorMsg, e);
            throw new RuntimeException(errorMsg, e);
        }
    }

    /**
     * Reads JSON schema file content.
     *
     * @param schemaFilePath Path to JSON schema file
     * @return Schema content as string
     */
    private static String readSchemaFile(String schemaFilePath) {
        try {
            String message = messageReader.getMessage("msg.schema.validation.starting", schemaFilePath);
            logger.debug(message);
            return new String(Files.readAllBytes(Paths.get(schemaFilePath)));
        } catch (IOException e) {
            String errorMsg = messageReader.getMessage("msg.schema.error.reading", schemaFilePath);
            logger.error(errorMsg, e);
            throw new RuntimeException(errorMsg, e);
        }
    }
}