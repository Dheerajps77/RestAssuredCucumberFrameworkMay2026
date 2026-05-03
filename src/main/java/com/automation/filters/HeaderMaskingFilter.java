package com.automation.filters;

import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Custom filter to mask sensitive headers in logs.
 * Prevents logging of Authorization and other sensitive headers.
 *
 * Design Pattern: Filter Pattern
 */
public class HeaderMaskingFilter implements Filter {
    private static final Logger logger = LogManager.getLogger(HeaderMaskingFilter.class);

    // Set of headers to mask in logs
    private static final Set<String> SENSITIVE_HEADERS = new HashSet<>(Arrays.asList(
            "Authorization",
            "X-API-Key",
            "X-Auth-Token",
            "Cookie",
            "Set-Cookie",
            "X-CSRF-Token"
    ));

    @Override
    public Response filter(FilterableRequestSpecification requestSpec,
                           FilterableResponseSpecification responseSpec,
                           FilterContext ctx) {
        // Log request with masked headers
        logMaskedRequest(requestSpec);

        // Proceed with the request
        Response response = ctx.next(requestSpec, responseSpec);

        // Log response with masked headers
        logMaskedResponse(response);

        return response;
    }

    /**
     * Logs request with sensitive headers masked.
     *
     * @param requestSpec Request specification
     */
    private void logMaskedRequest(FilterableRequestSpecification requestSpec) {
        logger.info("=== REQUEST ===");
        logger.info("Method: {}", requestSpec.getMethod());
        logger.info("URI: {}", requestSpec.getURI());

        if (requestSpec.getQueryParams() != null && !requestSpec.getQueryParams().isEmpty()) {
            logger.info("Query Parameters: {}", requestSpec.getQueryParams());
        }

        if (requestSpec.getHeaders() != null && requestSpec.getHeaders().size() > 0) {
            logger.info("Headers:");
            requestSpec.getHeaders().forEach(header -> {
                String value = isSensitiveHeader(header.getName()) ? "***MASKED***" : header.getValue();
                logger.info("  {}: {}", header.getName(), value);
            });
        }
    }

    /**
     * Logs response with sensitive headers masked.
     *
     * @param response Response object
     */
    private void logMaskedResponse(Response response) {
        logger.info("=== RESPONSE ===");
        logger.info("Status Code: {}", response.getStatusCode());
        logger.info("Content Type: {}", response.getContentType());

        if (response.getHeaders() != null && response.getHeaders().size() > 0) {
            logger.info("Headers:");
            response.getHeaders().forEach(header -> {
                String value = isSensitiveHeader(header.getName()) ? "***MASKED***" : header.getValue();
                logger.info("  {}: {}", header.getName(), value);
            });
        }

        logger.debug("Response Body: {}", response.getBody().asString());
    }

    /**
     * Checks if a header is sensitive and should be masked.
     *
     * @param headerName Header name to check
     * @return true if header is sensitive, false otherwise
     */
    private boolean isSensitiveHeader(String headerName) {
        return SENSITIVE_HEADERS.stream()
                .anyMatch(sensitiveHeader -> sensitiveHeader.equalsIgnoreCase(headerName));
    }

    /**
     * Adds a custom header to the list of sensitive headers.
     *
     * @param headerName Header name to add
     */
    public static void addSensitiveHeader(String headerName) {
        SENSITIVE_HEADERS.add(headerName);
        logger.debug("Sensitive header added: {}", headerName);
    }

    /**
     * Removes a header from the list of sensitive headers.
     *
     * @param headerName Header name to remove
     */
    public static void removeSensitiveHeader(String headerName) {
        SENSITIVE_HEADERS.remove(headerName);
        logger.debug("Sensitive header removed: {}", headerName);
    }
}
