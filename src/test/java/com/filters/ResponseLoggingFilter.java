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
 * ResponseLoggingFilter — logs full response details after receiving from server.
 *
 * WHAT IT DOES:
 *   Intercepts the response AFTER it arrives and writes structured logs:
 *   - Status code + status line
 *   - All response headers (sensitive ones masked)
 *   - Response body (truncated if too large)
 *   - Response time in milliseconds
 *
 * DIFFERENCE FROM REST ASSURED BUILT-IN:
 *   Built-in .log().ifValidationFails() only logs on assertion errors.
 *   This filter logs ALWAYS — useful for debugging 200s with wrong body content.
 *
 * SELECTIVE LOGGING:
 *   - logOnlyOnFailure = true  → only log if status code is 4xx or 5xx
 *   - logOnlyOnFailure = false → log every response (default)
 *
 * DESIGN PATTERN: Filter Chain + Decorator
 *
 * USAGE:
 *   builder.addFilter(new ResponseLoggingFilter());            // always log
 *   builder.addFilter(new ResponseLoggingFilter(true));       // only on failure
 *   builder.addFilter(new ResponseLoggingFilter(false, 500)); // log only body up to 500 chars
 */
public class ResponseLoggingFilter implements Filter {

    private static final Logger logger = LogManager.getLogger(ResponseLoggingFilter.class);

    // Headers to mask in response logs
    private static final Set<String> SENSITIVE_RESPONSE_HEADERS = new HashSet<String>(Arrays.asList(
            "Set-Cookie",
            "Authorization",
            "X-Auth-Token"
    ));

    // Config fields
    private final boolean logOnlyOnFailure;   // true = skip logging for 2xx responses
    private final int     maxBodyLength;       // truncate body at this char count

    private static final int DEFAULT_MAX_BODY = 3000;

    /**
     * Default constructor — log all responses, body up to 3000 chars.
     */
    public ResponseLoggingFilter() {
        this.logOnlyOnFailure = false;
        this.maxBodyLength    = DEFAULT_MAX_BODY;
    }

    /**
     * Constructor with failure-only flag.
     *
     * @param logOnlyOnFailure true = only log 4xx/5xx, false = log everything
     */
    public ResponseLoggingFilter(boolean logOnlyOnFailure) {
        this.logOnlyOnFailure = logOnlyOnFailure;
        this.maxBodyLength    = DEFAULT_MAX_BODY;
    }

    /**
     * Full constructor.
     *
     * @param logOnlyOnFailure true = only log errors
     * @param maxBodyLength    Max chars of body to include in log
     */
    public ResponseLoggingFilter(boolean logOnlyOnFailure, int maxBodyLength) {
        this.logOnlyOnFailure = logOnlyOnFailure;
        this.maxBodyLength    = maxBodyLength;
    }

    /**
     * Core filter method — receives response, logs it, returns it unchanged.
     *
     * HOW IT WORKS:
     *   1. Call ctx.next() FIRST to actually send the request and get the response
     *   2. Inspect the response
     *   3. If logOnlyOnFailure=true, check if status is 4xx/5xx before logging
     *   4. Log status, headers, body, timing
     *   5. Return the ORIGINAL response (never modify it — other filters / assertions need it)
     *
     * @param requestSpec  Outgoing request (not modified here)
     * @param responseSpec Response assertions (not modified here)
     * @param ctx          Filter chain
     * @return Original response (unchanged)
     */
    @Override
    public Response filter(FilterableRequestSpecification requestSpec,
                           FilterableResponseSpecification responseSpec,
                           FilterContext ctx) {

        // Send request first — get response
        Response response = ctx.next(requestSpec, responseSpec);

        // Decide whether to log based on logOnlyOnFailure setting
        int statusCode = response.getStatusCode();
        boolean isError = statusCode >= 400;

        if (!logOnlyOnFailure || isError) {
            logResponse(response, requestSpec.getMethod(), requestSpec.getURI());
        }

        // Return original response — NEVER modify (other assertions depend on it)
        return response;
    }

    /**
     * Build and write structured response log.
     *
     * @param response Response from server
     * @param method   HTTP method used (for context in log)
     * @param uri      URI called (for context in log)
     */
    private void logResponse(Response response, String method, String uri) {
        StringBuilder sb = new StringBuilder();
        sb.append("\n======== RESPONSE ========\n");

        // Status line — most important
        int statusCode = response.getStatusCode();
        sb.append(String.format("Status  : %d (%s)\n", statusCode, getStatusLabel(statusCode)));
        sb.append(String.format("For     : %s %s\n", method, uri));
        sb.append(String.format("Time    : %d ms\n", response.getTime()));

        // Response headers — mask sensitive ones
        if (response.getHeaders() != null && response.getHeaders().size() > 0) {
            sb.append("--- Headers ---\n");
            response.getHeaders().forEach(header -> {
                String value = isSensitiveHeader(header.getName()) ? "***MASKED***" : header.getValue();
                sb.append(String.format("  %s: %s\n", header.getName(), value));
            });
        }

        // Response body — truncate if large
        String body = response.getBody().asString();
        if (body != null && !body.isEmpty()) {
            sb.append("--- Body ---\n");
            if (body.length() > maxBodyLength) {
                sb.append(body, 0, maxBodyLength).append("\n... [BODY TRUNCATED at ")
                        .append(maxBodyLength).append(" chars, full length: ")
                        .append(body.length()).append("]\n");
            } else {
                sb.append(body).append("\n");
            }
        } else {
            sb.append("--- Body: [empty] ---\n");
        }

        sb.append("==========================\n");

        // Use WARN level for error responses — makes them easier to spot in logs
        if (statusCode >= 500) {
            logger.error(sb.toString());
        } else if (statusCode >= 400) {
            logger.warn(sb.toString());
        } else {
            logger.info(sb.toString());
        }
    }

    /**
     * Convert status code to human-readable label for log.
     *
     * @param statusCode HTTP status code
     * @return Short description string
     */
    private String getStatusLabel(int statusCode) {
        if (statusCode >= 500) return "SERVER ERROR";
        if (statusCode >= 400) return "CLIENT ERROR";
        if (statusCode >= 300) return "REDIRECT";
        if (statusCode >= 200) return "SUCCESS";
        return "INFORMATIONAL";
    }

    /**
     * Check if response header should be masked.
     *
     * @param headerName Header name to check
     * @return true if sensitive
     */
    private boolean isSensitiveHeader(String headerName) {
        for (String sensitive : SENSITIVE_RESPONSE_HEADERS) {
            if (sensitive.equalsIgnoreCase(headerName)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Add custom response header to mask list.
     *
     * @param headerName Header to mask
     */
    public static synchronized void addSensitiveHeader(String headerName) {
        SENSITIVE_RESPONSE_HEADERS.add(headerName);
        logger.info("Added response header to mask list: {}", headerName);
    }
}