package com.automation.Specifications;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.ResponseSpecification;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hamcrest.Matcher;
import org.hamcrest.Matchers;

/**
 * ResponseSpecificationBuilder — defines what a VALID response looks like.
 *
 * WHAT IT DOES:
 *   Builds a ResponseSpecification that REST Assured automatically validates
 *   against every response. If any expectation fails, the test fails immediately.
 *
 * WHY USE IT:
 *   - Avoid repeating .then().statusCode(200).contentType(JSON) in every test
 *   - One spec can be shared across many tests
 *   - Static factory methods provide ready-made specs for common scenarios
 *
 * DESIGN PATTERN: Builder Pattern + Factory Method (static helpers)
 *
 * USAGE:
 *   // Option 1: Custom spec
 *   ResponseSpecification spec = new ResponseSpecificationBuilder()
 *       .withStatusCode(200)
 *       .withJsonContentType()
 *       .withResponseTimeSLA(2000)
 *       .build();
 *
 *   // Option 2: Pre-built factory spec
 *   given().spec(reqSpec).when().get("/users").then().spec(ResponseSpecificationBuilder.success200());
 */
public class ResponseSpecificationBuilder {

    private static final Logger logger = LogManager.getLogger(ResponseSpecificationBuilder.class);

    // Internal REST Assured builder
    private final ResponseSpecBuilder builder;

    /**
     * Constructor — create fresh builder for each spec.
     */
    public ResponseSpecificationBuilder() {
        this.builder = new ResponseSpecBuilder();
        logger.debug("ResponseSpecificationBuilder created");
    }

    // ----------------------------------------------------------------
    // STATUS CODE VALIDATIONS
    // ----------------------------------------------------------------

    /**
     * Assert response status code equals expected value.
     * Example: withStatusCode(200) — test fails if API returns 404.
     *
     * @param statusCode Expected HTTP status code
     * @return this builder
     */
    public ResponseSpecificationBuilder withStatusCode(int statusCode) {
        builder.expectStatusCode(statusCode);
        logger.debug("Expecting status code: {}", statusCode);
        return this;
    }

    /**
     * Assert response status code is one of several acceptable codes.
     * Useful when API may return 200 or 201 for the same operation.
     *
     * @param statusCodes One or more acceptable status codes
     * @return this builder
     */
    public ResponseSpecificationBuilder withAnyStatusCode(int... statusCodes) {
        // Build an anyOf matcher — passes if code matches ANY in the list
        Integer[] boxed = new Integer[statusCodes.length];
        for (int i = 0; i < statusCodes.length; i++) {
            boxed[i] = statusCodes[i];
        }
        builder.expectStatusCode(Matchers.isOneOf(boxed));
        logger.debug("Expecting any of status codes: {}", statusCodes);
        return this;
    }

    /**
     * Assert status code is in 2xx success range.
     * Useful for tests that only care about success, not exact code.
     *
     * @return this builder
     */
    public ResponseSpecificationBuilder withSuccessStatusCode() {
        builder.expectStatusCode(Matchers.both(Matchers.greaterThanOrEqualTo(200))
                .and(Matchers.lessThan(300)));
        logger.debug("Expecting 2xx success status code");
        return this;
    }

    // ----------------------------------------------------------------
    // CONTENT TYPE VALIDATIONS
    // ----------------------------------------------------------------

    /**
     * Assert response Content-Type matches expected value.
     *
     * @param contentType Expected content type
     * @return this builder
     */
    public ResponseSpecificationBuilder withContentType(ContentType contentType) {
        builder.expectContentType(contentType.toString());
        logger.debug("Expecting Content-Type: {}", contentType);
        return this;
    }

    /**
     * Assert response Content-Type is application/json.
     * Use for all JSON REST API tests.
     *
     * @return this builder
     */
    public ResponseSpecificationBuilder withJsonContentType() {
        return withContentType(ContentType.JSON);
    }

    // ----------------------------------------------------------------
    // RESPONSE TIME (SLA) VALIDATION
    // ----------------------------------------------------------------

    /**
     * Assert response time is within the SLA limit.
     * Fails if response takes longer than maxMs milliseconds.
     * Use to enforce performance contracts in API tests.
     *
     * @param maxMs Maximum acceptable response time in milliseconds
     * @return this builder
     */
    public ResponseSpecificationBuilder withResponseTimeSLA(long maxMs) {
        builder.expectResponseTime(Matchers.lessThan(maxMs));
        logger.debug("Expecting response time < {} ms", maxMs);
        return this;
    }

    // ----------------------------------------------------------------
    // BODY VALIDATIONS
    // ----------------------------------------------------------------

    /**
     * Assert a field in the response body matches a Hamcrest matcher.
     * jsonPath uses dot notation: "user.name", "data[0].id"
     *
     * @param jsonPath JSONPath to the field (e.g., "status", "data.id")
     * @param matcher  Any Hamcrest matcher (equalTo, notNullValue, hasSize, etc.)
     * @return this builder
     */
    public ResponseSpecificationBuilder withBody(String jsonPath, Matcher<?> matcher) {
        builder.expectBody(jsonPath, matcher);
        logger.debug("Body assertion added for path: {}", jsonPath);
        return this;
    }

    /**
     * Assert a field in response body equals a specific string value.
     * Shortcut for withBody(path, Matchers.equalTo(value)).
     *
     * @param jsonPath     JSONPath to field
     * @param expectedValue Expected string value
     * @return this builder
     */
    public ResponseSpecificationBuilder withBodyField(String jsonPath, String expectedValue) {
        builder.expectBody(jsonPath, Matchers.equalTo(expectedValue));
        logger.debug("Body field {} should equal: {}", jsonPath, expectedValue);
        return this;
    }

    /**
     * Assert a field exists (is not null) in the response body.
     *
     * @param jsonPath JSONPath to field
     * @return this builder
     */
    public ResponseSpecificationBuilder withBodyFieldExists(String jsonPath) {
        builder.expectBody(jsonPath, Matchers.notNullValue());
        logger.debug("Body field must exist: {}", jsonPath);
        return this;
    }

    // ----------------------------------------------------------------
    // HEADER VALIDATIONS
    // ----------------------------------------------------------------

    /**
     * Assert a response header exists (has any non-null value).
     *
     * @param headerName Name of the expected header
     * @return this builder
     */
    public ResponseSpecificationBuilder withHeader(String headerName) {
        builder.expectHeader(headerName, Matchers.notNullValue(String.class));
        logger.debug("Header must exist: {}", headerName);
        return this;
    }

    /**
     * Assert a response header equals a specific value.
     *
     * @param headerName    Header name
     * @param expectedValue Expected header value
     * @return this builder
     */
    public ResponseSpecificationBuilder withHeader(String headerName, String expectedValue) {
        builder.expectHeader(headerName, Matchers.equalTo(expectedValue));
        logger.debug("Header {} should equal: {}", headerName, expectedValue);
        return this;
    }

    // ----------------------------------------------------------------
    // BUILD
    // ----------------------------------------------------------------

    /**
     * Build and return the final ResponseSpecification.
     * Pass to .then().spec(responseSpec) in your tests.
     *
     * @return Configured ResponseSpecification
     */
    public ResponseSpecification build() {
        logger.info("ResponseSpecification built");
        return builder.build();
    }

    // ================================================================
    // STATIC FACTORY METHODS — Pre-built specs for common scenarios
    // These cover 80% of test cases without needing custom specs.
    // ================================================================

    /**
     * Ready-made spec for successful GET/PUT/PATCH responses.
     * Validates: status 200 + JSON content type.
     */
    public static ResponseSpecification success200() {
        return new ResponseSpecificationBuilder()
                .withStatusCode(200)
                .withJsonContentType()
                .build();
    }

    /**
     * Ready-made spec for successful POST (resource created).
     * Validates: status 201 + JSON content type.
     */
    public static ResponseSpecification created201() {
        return new ResponseSpecificationBuilder()
                .withStatusCode(201)
                .withJsonContentType()
                .build();
    }

    /**
     * Ready-made spec for successful DELETE (no content returned).
     * Validates: status 204 only (no body expected).
     */
    public static ResponseSpecification noContent204() {
        return new ResponseSpecificationBuilder()
                .withStatusCode(204)
                .build();
    }

    /**
     * Ready-made spec for bad request errors.
     * Validates: status 400 + JSON error body.
     */
    public static ResponseSpecification badRequest400() {
        return new ResponseSpecificationBuilder()
                .withStatusCode(400)
                .withJsonContentType()
                .build();
    }

    /**
     * Ready-made spec for unauthorized access errors.
     * Validates: status 401.
     */
    public static ResponseSpecification unauthorized401() {
        return new ResponseSpecificationBuilder()
                .withStatusCode(401)
                .build();
    }

    /**
     * Ready-made spec for forbidden access errors.
     * Validates: status 403.
     */
    public static ResponseSpecification forbidden403() {
        return new ResponseSpecificationBuilder()
                .withStatusCode(403)
                .build();
    }

    /**
     * Ready-made spec for not found errors.
     * Validates: status 404 + JSON error body.
     */
    public static ResponseSpecification notFound404() {
        return new ResponseSpecificationBuilder()
                .withStatusCode(404)
                .withJsonContentType()
                .build();
    }

    /**
     * Ready-made spec for validation failure errors.
     * Validates: status 422 + JSON error body.
     */
    public static ResponseSpecification unprocessable422() {
        return new ResponseSpecificationBuilder()
                .withStatusCode(422)
                .withJsonContentType()
                .build();
    }

    /**
     * Ready-made spec for server errors.
     * Validates: status 500 + JSON error body.
     */
    public static ResponseSpecification serverError500() {
        return new ResponseSpecificationBuilder()
                .withStatusCode(500)
                .withJsonContentType()
                .build();
    }

    /**
     * Ready-made spec for success with SLA enforcement.
     * Validates: status 200 + JSON + response within 2 seconds.
     *
     * @param slaMs Max acceptable response time in milliseconds
     */
    public static ResponseSpecification successWithSLA(long slaMs) {
        return new ResponseSpecificationBuilder()
                .withStatusCode(200)
                .withJsonContentType()
                .withResponseTimeSLA(slaMs)
                .build();
    }
}