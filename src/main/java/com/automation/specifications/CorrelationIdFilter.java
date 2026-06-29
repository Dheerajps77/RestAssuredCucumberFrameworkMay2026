package com.automation.specifications;

import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * CorrelationIdFilter — adds a unique ID to every request for distributed tracing.
 * <p>
 * WHAT IS A CORRELATION ID?
 * A unique identifier attached to each API request.
 * Every microservice in the chain passes it forward in their own requests.
 * This lets you search logs across 10 services for ONE string and see the full flow.
 * <p>
 * Without it:    "Error at 14:32:05" — which request? which user?
 * With it:       "X-Correlation-ID: abc-123" → find ALL log lines for this request
 * <p>
 * WHAT THIS FILTER DOES:
 * 1. Before request: generate UUID → add as X-Correlation-ID header
 * 2. Store in ThreadLocal (so parallel tests don't mix up IDs)
 * 3. After response: log if server echoed the correlation ID back
 * 4. Make ID available via getCurrentCorrelationId() for test assertions
 * <p>
 * THREAD SAFETY: Yes — ThreadLocal ensures each test thread has its own ID
 * <p>
 * DESIGN PATTERN: Filter Chain + ThreadLocal
 * <p>
 * USAGE:
 * builder.addFilter(new CorrelationIdFilter());
 * <p>
 * // Get ID in test after call (for log lookup or assertion)
 * String id = CorrelationIdFilter.getCurrentCorrelationId();
 * System.out.println("Look for correlation ID in logs: " + id);
 */
public class CorrelationIdFilter implements Filter {

    private static final Logger logger = LogManager.getLogger(CorrelationIdFilter.class);

    // Header names — customize to match your API / API Gateway config
    private static final String REQUEST_ID_HEADER = "X-Correlation-ID";
    private static final String RESPONSE_ID_HEADER = "X-Correlation-ID"; // server may echo it back

    // ThreadLocal: each test thread has its own correlation ID
    // Never share this across threads — parallel tests would see wrong IDs
    private static final ThreadLocal<String> CURRENT_ID = new ThreadLocal<String>();

    // Optional: store all IDs generated this run (useful for reporting)
    // ConcurrentHashMap = thread-safe (keys = thread name, values = last ID)
    private static final ConcurrentHashMap<String, String> ID_REGISTRY
            = new ConcurrentHashMap<String, String>();

    // Configurable header name (some APIs use X-Request-ID or TraceId)
    private final String requestHeaderName;

    /**
     * Create filter using default X-Correlation-ID header.
     */
    public CorrelationIdFilter() {
        this(REQUEST_ID_HEADER);
    }

    /**
     * Create filter with custom header name.
     * Use when your API or API Gateway expects a different header name.
     *
     * @param requestHeaderName Header name to use (e.g., "X-Request-ID", "TraceId")
     */
    public CorrelationIdFilter(String requestHeaderName) {
        this.requestHeaderName = requestHeaderName;
        logger.debug("CorrelationIdFilter created with header: {}", requestHeaderName);
    }

    /**
     * Core filter — inject correlation ID before request, capture from response.
     * <p>
     * HOW IT WORKS:
     * 1. Check if request already has a correlation ID (respect manually set IDs)
     * 2. If not: generate UUID and add it as request header
     * 3. Store generated ID in ThreadLocal (accessible from test after call)
     * 4. Send request
     * 5. Log if server echoed the ID back in response headers
     *
     * @param requestSpec  Mutable request — we ADD the correlation ID header
     * @param responseSpec Response assertions (not modified)
     * @param ctx          Filter chain
     * @return Response from server
     */
    @Override
    public Response filter(FilterableRequestSpecification requestSpec,
                           FilterableResponseSpecification responseSpec,
                           FilterContext ctx) {

        // Check if ID already present — respect if set manually
        String correlationId = requestSpec.getHeaders().getValue(requestHeaderName);

        if (correlationId == null || correlationId.isEmpty()) {
            // Generate fresh UUID for this request
            correlationId = generateId();
            requestSpec.header(requestHeaderName, correlationId);
            logger.debug("Generated correlation ID: {}", correlationId);
        } else {
            logger.debug("Using existing correlation ID: {}", correlationId);
        }

        // Store in ThreadLocal — test can access via getCurrentCorrelationId()
        CURRENT_ID.set(correlationId);

        // Register with thread name for debugging parallel tests
        ID_REGISTRY.put(Thread.currentThread().getName(), correlationId);

        logger.info("Request [{}] → {} {}", correlationId,
                requestSpec.getMethod(), requestSpec.getURI());

        // Send request
        Response response = ctx.next(requestSpec, responseSpec);

        // Check if server echoed correlation ID in response
        String responseCorrelationId = response.getHeader(RESPONSE_ID_HEADER);
        if (responseCorrelationId != null) {
            if (!responseCorrelationId.equals(correlationId)) {
                logger.warn("Response correlation ID [{}] differs from request ID [{}]",
                        responseCorrelationId, correlationId);
            } else {
                logger.debug("Server echoed correlation ID correctly: {}", responseCorrelationId);
            }
        }

        logger.info("Response [{}] → status: {}, time: {}ms",
                correlationId, response.getStatusCode(), response.getTime());

        return response;
    }

    /**
     * Get the correlation ID used by the most recent request in this thread.
     * Call this AFTER making an API call to get the ID for log searching.
     * <p>
     * Example in test:
     * given().spec(spec).when().get("/users");
     * String id = CorrelationIdFilter.getCurrentCorrelationId();
     * // id = "a1b2c3d4-..." — search this in server logs to trace the request
     *
     * @return Correlation ID of last request, or null if filter not used
     */
    public static String getCurrentCorrelationId() {
        return CURRENT_ID.get();
    }

    /**
     * Clear the stored correlation ID for this thread.
     * Call in @AfterMethod to clean up between tests.
     */
    public static void clearCurrentId() {
        CURRENT_ID.remove();
        ID_REGISTRY.remove(Thread.currentThread().getName());
    }

    /**
     * Generate a unique correlation ID.
     * Format: UUID v4 — e.g., "550e8400-e29b-41d4-a716-446655440000"
     * Guaranteed unique per call; suitable for distributed tracing.
     *
     * @return Unique ID string
     */
    private String generateId() {
        return UUID.randomUUID().toString();
    }

    /**
     * Get all correlation IDs generated in this test run (one per thread).
     * Useful for post-run log analysis or reporting.
     *
     * @return Map of thread name → last correlation ID for that thread
     */
    public static ConcurrentHashMap<String, String> getAllIds() {
        return new ConcurrentHashMap<String, String>(ID_REGISTRY);
    }
}