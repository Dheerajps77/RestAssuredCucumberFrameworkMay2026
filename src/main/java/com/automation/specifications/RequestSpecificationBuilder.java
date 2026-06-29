package com.automation.specifications;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.filter.Filter;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.basic;

/**
 * RequestSpecification builder for creating standardized API requests.
 * Supports headers, authentication, query parameters, and cookies.
 * Uses Builder Pattern for flexible configuration.
 *
 * Design Pattern: Builder Pattern + Singleton
 */
public class RequestSpecificationBuilder {
    private static final Logger logger = LogManager.getLogger(RequestSpecificationBuilder.class);

    private final RequestSpecBuilder builder;
    private final Map<String, String> headers = new HashMap<>();
    private String baseUri;
    private String basePath;

    public RequestSpecificationBuilder() {
        this.builder = new RequestSpecBuilder();
        logger.debug("RequestSpecificationBuilder initialized");
    }

    /**
     * Sets base URI for requests.
     *
     * @param baseUri Base URI
     * @return Builder instance for chaining
     */
    public RequestSpecificationBuilder withBaseUri(String baseUri) {
        this.baseUri = baseUri;
        builder.setBaseUri(baseUri);
        logger.debug("Base URI set to: {}", baseUri);
        return this;
    }

    /**
     * Sets base path for requests.
     *
     * @param basePath Base path
     * @return Builder instance for chaining
     */
    public RequestSpecificationBuilder withBasePath(String basePath) {
        this.basePath = basePath;
        builder.setBasePath(basePath);
        logger.debug("Base path set to: {}", basePath);
        return this;
    }

    /**
     * Sets content type to JSON.
     *
     * @return Builder instance for chaining
     */
    public RequestSpecificationBuilder withJsonContentType() {
        builder.setContentType(ContentType.JSON);
        builder.addHeader("Accept", ContentType.JSON.toString());
        logger.debug("Content type set to JSON");
        return this;
    }

    /**
     * Adds header to request.
     *
     * @param headerName Header name
     * @param headerValue Header value
     * @return Builder instance for chaining
     */
    public RequestSpecificationBuilder withHeader(String headerName, String headerValue) {
        headers.put(headerName, headerValue);
        builder.addHeader(headerName, headerValue);
        logger.debug("Header added: {} = {}", headerName, headerValue);
        return this;
    }

    /**
     * Adds multiple headers to request.
     *
     * @param headersMap Map of headers
     * @return Builder instance for chaining
     */
    public RequestSpecificationBuilder withHeaders(Map<String, String> headersMap) {
        headersMap.forEach((key, value) -> {
            headers.put(key, value);
            builder.addHeader(key, value);
        });
        logger.debug("Multiple headers added: {}", headersMap.keySet());
        return this;
    }

    /**
     * Adds Bearer token authentication.
     *
     * @param token Bearer token
     * @return Builder instance for chaining
     */
    public RequestSpecificationBuilder withBearerToken(String token) {
        builder.addHeader("Authorization", "Bearer " + token);
        logger.debug("Bearer token added to Authorization header");
        return this;
    }

    /**
     * Adds Basic authentication.
     *
     * @param username Username
     * @param password Password
     * @return Builder instance for chaining
     */
    public RequestSpecificationBuilder withBasicAuth(String username, String password) {
        builder.setAuth(basic(username, password));
        logger.debug("Basic authentication added for user: {}", username);
        return this;
    }

    /**
     * Adds query parameter.
     *
     * @param paramName Parameter name
     * @param paramValue Parameter value
     * @return Builder instance for chaining
     */
    public RequestSpecificationBuilder withQueryParam(String paramName, Object paramValue) {
        builder.addQueryParam(paramName, paramValue);
        logger.debug("Query parameter added: {} = {}", paramName, paramValue);
        return this;
    }

    /**
     * Adds path parameter.
     *
     * @param paramName Parameter name
     * @param paramValue Parameter value
     * @return Builder instance for chaining
     */
    public RequestSpecificationBuilder withPathParam(String paramName, Object paramValue) {
        builder.addPathParam(paramName, paramValue);
        logger.debug("Path parameter added: {} = {}", paramName, paramValue);
        return this;
    }

    /**
     * Adds cookie.
     *
     * @param cookieName Cookie name
     * @param cookieValue Cookie value
     * @return Builder instance for chaining
     */
    public RequestSpecificationBuilder withCookie(String cookieName, String cookieValue) {
        builder.addCookie(cookieName, cookieValue);
        logger.debug("Cookie added: {} = {}", cookieName, cookieValue);
        return this;
    }

    /**
     * Enables request logging.
     *
     * @return Builder instance for chaining
     */
    public RequestSpecificationBuilder withLogging() {
        builder.addFilter(RequestLoggingFilter.logRequestTo(System.out));
        logger.debug("Request logging enabled");
        return this;
    }

    /**
     * Sets connection timeout.
     *
     * @param timeoutMs Timeout in milliseconds
     * @return Builder instance for chaining
     */
    public RequestSpecificationBuilder withConnectTimeout(int timeoutMs) {
        builder.setConfig(RestAssuredConfig.config()
                .httpClient(HttpClientConfig.httpClientConfig()
                        .setParam("http.connection.timeout", timeoutMs)));
        logger.debug("Connect timeout set to: {} ms", timeoutMs);
        return this;
    }

    /**
     * Builds and returns the RequestSpecification.
     *
     * @return Configured RequestSpecification
     */
    public RequestSpecification build() {
        RequestSpecification spec = builder.build();
        logger.info("RequestSpecification built successfully");
        return spec;
    }

    /**
     * Adds any custom Rest Assured filter.
     *
     * @param filter Rest Assured Filter
     * @return Builder instance
     */
    public RequestSpecificationBuilder withAuthFilter(Filter filter) {
        builder.addFilter(filter);
        logger.debug("Authentication filter added.");
        return this;
    }

    /**
     * Adds any Rest Assured filter.
     */
    public RequestSpecificationBuilder withFilter(Filter filter) {
        builder.addFilter(filter);
        logger.debug("Filter added : {}", filter.getClass().getSimpleName());
        return this;
    }

    /**
     * Adds CorrelationIdFilter.
     */
    public RequestSpecificationBuilder withCorrelationId() {
        builder.addFilter(new CorrelationIdFilter());
        logger.debug("CorrelationIdFilter added.");
        return this;
    }
}
