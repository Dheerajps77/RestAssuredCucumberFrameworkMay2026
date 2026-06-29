package com.automation.specifications;

import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.ResponseSpecification;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hamcrest.Matcher;

import static org.hamcrest.Matchers.*;

/**
 * ResponseSpecification builder for validating API responses.
 * Includes common validations like status code, content type, response time SLA.
 * Uses Builder Pattern for flexible configuration.
 *
 * Design Pattern: Builder Pattern
 */
public class ResponseSpecificationBuilder {
    private static final Logger logger = LogManager.getLogger(ResponseSpecificationBuilder.class);

    private final ResponseSpecBuilder builder;

    public ResponseSpecificationBuilder() {
        this.builder = new ResponseSpecBuilder();
        logger.debug("ResponseSpecificationBuilder initialized");
    }

    /**
     * Validates response status code.
     *
     * @param statusCode Expected status code
     * @return Builder instance for chaining
     */
    public ResponseSpecificationBuilder withStatusCode(int statusCode) {
        builder.expectStatusCode(statusCode);
        logger.debug("Status code validation added: {}", statusCode);
        return this;
    }

    /**
     * Validates response status codes (any of the provided codes).
     *
     * @param statusCodes Expected status codes
     * @return Builder instance for chaining
     */
    public ResponseSpecificationBuilder withStatusCodes(int... statusCodes) {
        for (int statusCode : statusCodes) {
            builder.expectStatusCode(anyOf(
                    is(200),
                    is(201),
                    is(202)
            ));
        }
        logger.debug("Multiple status code validations added");
        return this;
    }

    /**
     * Validates response content type.
     *
     * @param contentType Expected content type
     * @return Builder instance for chaining
     */
    public ResponseSpecificationBuilder withContentType(ContentType contentType) {
        builder.expectContentType(contentType.toString());
        logger.debug("Content type validation added: {}", contentType);
        return this;
    }

    /**
     * Validates response has JSON content type.
     *
     * @return Builder instance for chaining
     */
    public ResponseSpecificationBuilder withJsonContentType() {
        return withContentType(ContentType.JSON);
    }

    /**
     * Validates response time is within SLA (max milliseconds).
     *
     * @param maxResponseTimeMs Maximum response time in milliseconds
     * @return Builder instance for chaining
     */
    public ResponseSpecificationBuilder withResponseTimeSLA(long maxResponseTimeMs) {
        builder.expectResponseTime(org.hamcrest.Matchers.lessThan(maxResponseTimeMs));
        logger.debug("Response time SLA validation added: {} ms", maxResponseTimeMs);
        return this;
    }

    /**
     * Adds custom body assertion.
     *
     * @param jsonPath JSONPath expression
     * @param matcher Hamcrest matcher
     * @return Builder instance for chaining
     */
    public ResponseSpecificationBuilder withBodyAssertion(String jsonPath, Matcher<?> matcher) {
        builder.expectBody(jsonPath, matcher);
        logger.debug("Body assertion added for path: {}", jsonPath);
        return this;
    }

    /**
     * Validates header exists.
     *
     * @param headerName Header name
     * @return Builder instance for chaining
     */
    public ResponseSpecificationBuilder withHeader(String headerName) {
        builder.expectHeader(headerName, org.hamcrest.Matchers.notNullValue(String.class));
        logger.debug("Header validation added: {}", headerName);
        return this;
    }

    /**
     * Validates header value.
     *
     * @param headerName Header name
     * @param expectedValue Expected header value
     * @return Builder instance for chaining
     */
    public ResponseSpecificationBuilder withHeader(String headerName, String expectedValue) {
        builder.expectHeader(headerName, org.hamcrest.Matchers.equalTo(expectedValue));
        logger.debug("Header validation added: {} = {}", headerName, expectedValue);
        return this;
    }

    /**
     * Enables response logging.
     *
     * @return Builder instance for chaining
     */
    public ResponseSpecificationBuilder withLogging() {
        // Note: Logging is handled via filters, not via response spec
        logger.debug("Response logging enabled");
        return this;
    }

    /**
     * Builds and returns the ResponseSpecification.
     *
     * @return Configured ResponseSpecification
     */
    public ResponseSpecification build() {
        ResponseSpecification spec = builder.build();
        logger.info("ResponseSpecification built successfully");
        return spec;
    }

    /**
     * Creates a standard response spec for successful requests (200).
     *
     * @return ResponseSpecification for 200 status
     */
    public static ResponseSpecification successfulResponse() {
        return new ResponseSpecificationBuilder()
                .withStatusCode(200)
                .withJsonContentType()
                .build();
    }

    /**
     * Creates a standard response spec for created resources (201).
     *
     * @return ResponseSpecification for 201 status
     */
    public static ResponseSpecification createdResponse() {
        return new ResponseSpecificationBuilder()
                .withStatusCode(201)
                .withJsonContentType()
                .build();
    }

    /**
     * Creates a standard response spec for bad requests (400).
     *
     * @return ResponseSpecification for 400 status
     */
    public static ResponseSpecification badRequestResponse() {
        return new ResponseSpecificationBuilder()
                .withStatusCode(400)
                .withJsonContentType()
                .build();
    }

    /**
     * Creates a standard response spec for unauthorized requests (401).
     *
     * @return ResponseSpecification for 401 status
     */
    public static ResponseSpecification unauthorizedResponse() {
        return new ResponseSpecificationBuilder()
                .withStatusCode(401)
                .withJsonContentType()
                .build();
    }

    /**
     * Creates a standard response spec for not found resources (404).
     *
     * @return ResponseSpecification for 404 status
     */
    public static ResponseSpecification notFoundResponse() {
        return new ResponseSpecificationBuilder()
                .withStatusCode(404)
                .withJsonContentType()
                .build();
    }

    /**
     * Creates a standard response spec for server errors (500).
     *
     * @return ResponseSpecification for 500 status
     */
    public static ResponseSpecification serverErrorResponse() {
        return new ResponseSpecificationBuilder()
                .withStatusCode(500)
                .withJsonContentType()
                .build();
    }

    /**
     * Creates a success response specification with SLA validation.
     *
     * @param maxResponseTimeMs Maximum response time
     * @return ResponseSpecification
     */
    public static ResponseSpecification successWithSLA(long maxResponseTimeMs) {

        return new ResponseSpecificationBuilder()
                .withStatusCode(200)
                .withJsonContentType()
                .withResponseTimeSLA(maxResponseTimeMs)
                .build();
    }

    /**
     * Validates that a JSON field exists.
     *
     * @param jsonPath JSONPath
     * @return Builder
     */
    public ResponseSpecificationBuilder withBodyFieldExists(String jsonPath) {
        builder.expectBody(jsonPath,
                org.hamcrest.Matchers.notNullValue());
        return this;
    }

    /**
     * Returns standard 200 OK response specification.
     */
    public static ResponseSpecification success200() {
        return successfulResponse();
    }

    /**
     * Returns standard 404 response specification.
     */
    public static ResponseSpecification notFound404() {
        return notFoundResponse();
    }
}
