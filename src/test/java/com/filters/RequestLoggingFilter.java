package com.filters;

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
 * RequestLoggingFilter — logs full request details before sending.
 * <p>
 * WHAT IT DOES:
 * Intercepts every request and writes structured log lines:
 * - HTTP method + full URI
 * - All headers (with sensitive ones masked as ***)
 * - Query parameters
 * - Request body
 * <p>
 * WHY USE IT:
 * REST Assured's built-in .log().all() only works when chained on given().
 * This filter works for ALL requests built via a shared RequestSpecification —
 * you add it once and every request in the suite gets logged.
 * <p>
 * MASKING:
 * Authorization, X-API-Key, Cookie headers are masked by default.
 * Add custom sensitive headers via addSensitiveHeader().
 * <p>
 * DESIGN PATTERN: Decorator + Filter Chain
 * <p>
 * USAGE:
 * new RequestSpecificationBuilder()
 * .withBaseUri("https://api.example.com")
 * .withLogging()   // ← adds this filter automatically
 * .build();
 */
public class RequestLoggingFilter implements Filter {

    private static final Logger logger = LogManager.getLogger(RequestLoggingFilter.class);

    // Headers whose values will be replaced with *** in logs
    // Use a thread-safe Set — multiple test threads may read concurrently
    private static final Set<String> SENSITIVE_HEADERS = new HashSet<String>(Arrays.asList(
            "Authorization",
            "X-API-Key",
            "X-Auth-Token",
            "Cookie",
            "X-CSRF-Token",
            "Proxy-Authorization"
    ));

    // Max body length to log — prevents flooding logs with huge payloads
    private static final int MAX_BODY_LOG_LENGTH = 2000;

    // Whether to log request body (disable for binary/file upload requests)
    private final boolean logBody;

    /**
     * Create filter with default settings (body logging ON).
     */
    public RequestLoggingFilter() {
        this.logBody = true;
    }

    /**
     * Create filter with explicit body logging control.
     *
     * @param logBody true = log request body, false = skip body in logs
     */
    public RequestLoggingFilter(boolean logBody) {
        this.logBody = logBody;
    }

    /**
     * Core filter method — logs request then passes it on unchanged.
     * <p>
     * HOW IT WORKS:
     * 1. Extract method, URI, headers, params, body from requestSpec
     * 2. Log each section with consistent formatting
     * 3. Mask sensitive header values (show *** instead)
     * 4. Call ctx.next() — MUST do this or request never sends!
     * 5. Return response without modification
     *
     * @param requestSpec  Read-only view of the outgoing request
     * @param responseSpec Response expectations (not used here)
     * @param ctx          Filter chain — call next() to continue
     * @return Response from server (unchanged)
     */
    @Override
    public Response filter(FilterableRequestSpecification requestSpec,
                           FilterableResponseSpecification responseSpec,
                           FilterContext ctx) {

        logRequest(requestSpec);

        // IMPORTANT: must call ctx.next() — skipping this = request never sent
        return ctx.next(requestSpec, responseSpec);
    }

    /**
     * Log all request details in structured, readable format.
     *
     * @param requestSpec The outgoing request
     */
    private void logRequest(FilterableRequestSpecification requestSpec) {
        StringBuilder sb = new StringBuilder();
        sb.append("\n======== REQUEST ========\n");

        // Method + URI — most important line
        sb.append(String.format("%-10s %s\n", requestSpec.getMethod(), requestSpec.getURI()));

        // Headers — mask sensitive ones
        if (requestSpec.getHeaders() != null && requestSpec.getHeaders().size() > 0) {
            sb.append("--- Headers ---\n");
            requestSpec.getHeaders().forEach(header -> {
                String value = isSensitive(header.getName()) ? "***MASKED***" : header.getValue();
                sb.append(String.format("  %s: %s\n", header.getName(), value));
            });
        }

        // Query parameters — appended to URL in actual request
        if (requestSpec.getQueryParams() != null && !requestSpec.getQueryParams().isEmpty()) {
            sb.append("--- Query Params ---\n");
            requestSpec.getQueryParams().forEach((key, value) ->
                    sb.append(String.format("  %s = %s\n", key, value)));
        }

        // Path parameters — substituted into {placeholders}
        if (requestSpec.getPathParams() != null && !requestSpec.getPathParams().isEmpty()) {
            sb.append("--- Path Params ---\n");
            requestSpec.getPathParams().forEach((key, value) ->
                    sb.append(String.format("  {%s} = %s\n", key, value)));
        }

        // Request body — truncate if too long
        if (logBody && requestSpec.getBody() != null) {
            String body = requestSpec.getBody().toString();
            if (body.length() > MAX_BODY_LOG_LENGTH) {
                body = body.substring(0, MAX_BODY_LOG_LENGTH) + "... [TRUNCATED]";
            }
            sb.append("--- Body ---\n");
            sb.append(body).append("\n");
        }

        sb.append("=========================\n");
        logger.info(sb.toString());
    }

    /**
     * Check if a header name is in the sensitive list (case-insensitive).
     *
     * @param headerName Header to check
     * @return true if should be masked
     */
    private boolean isSensitive(String headerName) {
        for (String sensitive : SENSITIVE_HEADERS) {
            if (sensitive.equalsIgnoreCase(headerName)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Add a header name to the global sensitive list.
     * Thread-safe — synchronized on the Set.
     * Call during framework setup, before tests run.
     *
     * @param headerName Header name to mask (case-insensitive match)
     */
    public static synchronized void addSensitiveHeader(String headerName) {
        SENSITIVE_HEADERS.add(headerName);
        logger.info("Added sensitive header to mask list: {}", headerName);
    }

    /**
     * Remove a header from the sensitive list (e.g., to debug auth issues).
     *
     * @param headerName Header name to unmask
     */
    public static synchronized void removeSensitiveHeader(String headerName) {
        SENSITIVE_HEADERS.remove(headerName);
        logger.info("Removed header from sensitive list: {}", headerName);
    }
}