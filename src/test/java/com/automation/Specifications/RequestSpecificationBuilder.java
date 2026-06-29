package com.automation.Specifications;

import com.filters.*;
import com.filters.AuthenticationFilter;
import com.filters.RequestLoggingFilter;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SSLConfig;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.basic;

/**
 * RequestSpecificationBuilder — central place to build all API request configs.
 * <p>
 * WHAT IT DOES:
 * Wraps REST Assured's RequestSpecBuilder with project-specific defaults.
 * Every test uses this instead of writing raw given().header().auth() chains.
 * <p>
 * WHY USE IT:
 * - One place to change base URI for all tests
 * - Consistent headers/auth across the framework
 * - Easy to add/remove filters globally
 * <p>
 * DESIGN PATTERN: Builder Pattern (method chaining — each method returns 'this')
 * <p>
 * USAGE:
 * RequestSpecification spec = new RequestSpecificationBuilder()
 * .withBaseUri("https://api.example.com")
 * .withJsonContentType()
 * .withBearerToken(token)
 * .withLogging()
 * .build();
 */
public class RequestSpecificationBuilder {

    private static final Logger logger = LogManager.getLogger(RequestSpecificationBuilder.class);

    // Default timeouts — override via withConnectTimeout() / withReadTimeout()
    private static final int DEFAULT_CONNECT_TIMEOUT_MS = 30_000;
    private static final int DEFAULT_READ_TIMEOUT_MS = 30_000;

    // Internal REST Assured builder — all configuration goes here
    private final RequestSpecBuilder builder;

    // Track headers separately for logging/debugging purposes
    private final Map<String, String> headers = new HashMap<String, String>();

    /**
     * Constructor — initialise internal builder.
     * Each test creates its own instance (not singleton) because specs can differ per test.
     */
    public RequestSpecificationBuilder() {
        this.builder = new RequestSpecBuilder();
        logger.debug("RequestSpecificationBuilder created");
    }

    // ----------------------------------------------------------------
    // BASE URI + PATH
    // ----------------------------------------------------------------

    /**
     * Set base URI for all requests built with this spec.
     * Example: "https://api.company.com"
     *
     * @param baseUri Base URL of the API under test
     * @return this builder (for chaining)
     */
    public RequestSpecificationBuilder withBaseUri(String baseUri) {
        builder.setBaseUri(baseUri);
        logger.debug("Base URI: {}", baseUri);
        return this;
    }

    /**
     * Set base path (prefix appended to every endpoint).
     * Example: "/api/v1" → full path becomes base URI + "/api/v1" + endpoint
     *
     * @param basePath Path prefix like "/api/v1"
     * @return this builder
     */
    public RequestSpecificationBuilder withBasePath(String basePath) {
        builder.setBasePath(basePath);
        logger.debug("Base path: {}", basePath);
        return this;
    }

    // ----------------------------------------------------------------
    // CONTENT TYPE
    // ----------------------------------------------------------------

    /**
     * Set Content-Type and Accept headers to application/json.
     * Use for 95% of REST API tests — JSON is the default format.
     *
     * @return this builder
     */
    public RequestSpecificationBuilder withJsonContentType() {
        builder.setContentType(ContentType.JSON);
        builder.addHeader("Accept", ContentType.JSON.toString());
        logger.debug("Content-Type set to JSON");
        return this;
    }

    /**
     * Set custom Content-Type (e.g., XML, multipart/form-data).
     *
     * @param contentType REST Assured ContentType enum value
     * @return this builder
     */
    public RequestSpecificationBuilder withContentType(ContentType contentType) {
        builder.setContentType(contentType);
        logger.debug("Content-Type: {}", contentType);
        return this;
    }

    // ----------------------------------------------------------------
    // HEADERS
    // ----------------------------------------------------------------

    /**
     * Add single header to every request.
     * Example: withHeader("X-App-Version", "2.1.0")
     *
     * @param name  Header name
     * @param value Header value
     * @return this builder
     */
    public RequestSpecificationBuilder withHeader(String name, String value) {
        headers.put(name, value);
        builder.addHeader(name, value);
        logger.debug("Header added: {} = {}", name, value);
        return this;
    }

    /**
     * Add multiple headers at once from a Map.
     * Useful when loading headers from config/properties files.
     *
     * @param headersMap Map of header name → value
     * @return this builder
     */
    public RequestSpecificationBuilder withHeaders(Map<String, String> headersMap) {
        for (Map.Entry<String, String> entry : headersMap.entrySet()) {
            headers.put(entry.getKey(), entry.getValue());
            builder.addHeader(entry.getKey(), entry.getValue());
        }
        logger.debug("Multiple headers added: {}", headersMap.keySet());
        return this;
    }

    // ----------------------------------------------------------------
    // AUTHENTICATION
    // ----------------------------------------------------------------

    /**
     * Add Bearer token in Authorization header.
     * This is the most common auth for modern REST APIs and OAuth2.
     * Produces: Authorization: Bearer eyJhbGci...
     *
     * @param token JWT or OAuth2 access token (without "Bearer " prefix)
     * @return this builder
     */
    public RequestSpecificationBuilder withBearerToken(String token) {
        builder.addHeader("Authorization", "Bearer " + token);
        logger.debug("Bearer token added to Authorization header");
        return this;
    }

    /**
     * Add HTTP Basic Authentication.
     * REST Assured Base64-encodes username:password automatically.
     * Produces: Authorization: Basic dXNlcjpwYXNz
     *
     * @param username API username
     * @param password API password
     * @return this builder
     */
    public RequestSpecificationBuilder withBasicAuth(String username, String password) {
        builder.setAuth(basic(username, password));
        logger.debug("Basic auth added for user: {}", username);
        return this;
    }

    /**
     * Add API Key as a header (common pattern for API key auth).
     * Example: withApiKey("X-API-Key", "abc123")
     *
     * @param headerName Header to put key in (e.g., "X-API-Key")
     * @param apiKey     API key value
     * @return this builder
     */
    public RequestSpecificationBuilder withApiKey(String headerName, String apiKey) {
        builder.addHeader(headerName, apiKey);
        logger.debug("API key header added: {}", headerName);
        return this;
    }

    // ----------------------------------------------------------------
    // PARAMETERS
    // ----------------------------------------------------------------

    /**
     * Add a query parameter appended to the URL.
     * Example: withQueryParam("status", "active") → ?status=active
     *
     * @param name  Parameter name
     * @param value Parameter value (any Object — toString() called)
     * @return this builder
     */
    public RequestSpecificationBuilder withQueryParam(String name, Object value) {
        builder.addQueryParam(name, value);
        logger.debug("Query param: {} = {}", name, value);
        return this;
    }

    /**
     * Add a path parameter used to replace {placeholder} in endpoint paths.
     * Example: withPathParam("id", 101) + endpoint "/users/{id}" → /users/101
     *
     * @param name  Placeholder name (without braces)
     * @param value Value to substitute
     * @return this builder
     */
    public RequestSpecificationBuilder withPathParam(String name, Object value) {
        builder.addPathParam(name, value);
        logger.debug("Path param: {} = {}", name, value);
        return this;
    }

    // ----------------------------------------------------------------
    // COOKIES
    // ----------------------------------------------------------------

    /**
     * Add a cookie to the request.
     * Used for session-based authentication or stateful APIs.
     *
     * @param name  Cookie name
     * @param value Cookie value
     * @return this builder
     */
    public RequestSpecificationBuilder withCookie(String name, String value) {
        builder.addCookie(name, value);
        logger.debug("Cookie added: {}", name);
        return this;
    }

    // ----------------------------------------------------------------
    // FILTERS — plug in cross-cutting behaviours
    // ----------------------------------------------------------------

    /**
     * Add built-in request/response logging to console.
     * Logs the full request (URI, method, headers, body) before sending.
     * Use for debugging only — disable in CI to keep logs clean.
     *
     * @return this builder
     */
    public RequestSpecificationBuilder withLogging() {
        builder.addFilter(new com.filters.RequestLoggingFilter());
        builder.addFilter(new ResponseLoggingFilter());
        logger.debug("Request/Response logging filters added");
        return this;
    }

    /**
     * Add automatic correlation ID to every request.
     * Correlation ID helps trace a single request across microservices in logs.
     *
     * @return this builder
     */
    public RequestSpecificationBuilder withCorrelationId() {
        builder.addFilter(new CorrelationIdFilter());
        logger.debug("CorrelationId filter added");
        return this;
    }

    /**
     * Add automatic retry on transient failures (429, 503, 504).
     * Uses exponential backoff between retries.
     *
     * @param maxRetries Max number of retry attempts
     * @return this builder
     */
    public RequestSpecificationBuilder withRetry(int maxRetries) {
        builder.addFilter(new RetryFilter(maxRetries));
        logger.debug("Retry filter added — max retries: {}", maxRetries);
        return this;
    }

    /**
     * Add authentication filter for automatic token injection + refresh.
     *
     * @param authFilter Pre-configured AuthenticationFilter
     * @return this builder
     */
    public RequestSpecificationBuilder withAuthFilter(com.filters.AuthenticationFilter authFilter) {
        builder.addFilter(authFilter);
        logger.debug("AuthenticationFilter added");
        return this;
    }

    // ----------------------------------------------------------------
    // TIMEOUTS
    // ----------------------------------------------------------------

    /**
     * Set connection timeout — how long to wait to ESTABLISH connection.
     * Default: 30 seconds. Reduce for fast-fail in tests.
     *
     * @param timeoutMs Timeout in milliseconds
     * @return this builder
     */
    public RequestSpecificationBuilder withConnectTimeout(int timeoutMs) {
        builder.setConfig(RestAssuredConfig.config()
                .httpClient(HttpClientConfig.httpClientConfig()
                        .setParam("http.connection.timeout", timeoutMs)));
        logger.debug("Connect timeout: {} ms", timeoutMs);
        return this;
    }

    /**
     * Set read timeout — how long to wait to RECEIVE response data.
     * Default: 30 seconds. Important for slow APIs or large payloads.
     *
     * @param timeoutMs Timeout in milliseconds
     * @return this builder
     */
    public RequestSpecificationBuilder withReadTimeout(int timeoutMs) {
        builder.setConfig(RestAssuredConfig.config()
                .httpClient(HttpClientConfig.httpClientConfig()
                        .setParam("http.socket.timeout", timeoutMs)));
        logger.debug("Read timeout: {} ms", timeoutMs);
        return this;
    }

    // ----------------------------------------------------------------
    // SSL
    // ----------------------------------------------------------------

    /**
     * Disable SSL certificate validation.
     * USE ONLY IN TEST ENVIRONMENTS — never in production or against live data.
     * Needed when testing against self-signed certs in QA/Dev environments.
     *
     * @return this builder
     */
    public RequestSpecificationBuilder withRelaxedSSL() {
        builder.setConfig(RestAssuredConfig.config()
                .sslConfig(SSLConfig.sslConfig().relaxedHTTPSValidation()));
        logger.warn("SSL validation DISABLED — use only in test environments");
        return this;
    }

    // ----------------------------------------------------------------
    // BUILD
    // ----------------------------------------------------------------

    /**
     * Build and return the final RequestSpecification.
     * Call this last after all configuration methods.
     *
     * @return Configured RequestSpecification ready for given().spec(...)
     */
    public RequestSpecification build() {
        logger.info("RequestSpecification built with {} custom headers", headers.size());
        return builder.build();
    }
}
