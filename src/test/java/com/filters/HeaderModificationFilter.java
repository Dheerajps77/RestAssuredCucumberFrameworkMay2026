package com.filters;

import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * HeaderModificationFilter — add, override, or remove headers from every request.
 * <p>
 * WHAT IT DOES:
 * Intercepts every request and modifies its headers BEFORE sending:
 * - ADD headers that every request must have (app version, tenant ID, etc.)
 * - OVERRIDE existing headers (change Accept or Content-Type globally)
 * - REMOVE headers that should not be sent to specific environments
 * <p>
 * WHY USE IT?
 * Scenario: Every request to your API must include:
 * X-App-Version: 2.1.0
 * X-Tenant-ID: tenant-abc
 * X-Environment: qa
 * Instead of adding these to every test, add this filter ONCE to the shared spec.
 * <p>
 * MODES:
 * ADD_IF_ABSENT  → only add if header not already in request
 * OVERRIDE       → always set, even if already present (overwrite existing value)
 * <p>
 * DESIGN PATTERN: Decorator + Filter Chain
 * <p>
 * USAGE:
 * Map<String, String> addHeaders = new HashMap<>();
 * addHeaders.put("X-App-Version", "2.1.0");
 * addHeaders.put("X-Tenant-ID", "tenant-qa");
 * <p>
 * Set<String> removeHeaders = new HashSet<>(Arrays.asList("X-Debug-Mode"));
 * <p>
 * builder.addFilter(new HeaderModificationFilter(addHeaders, removeHeaders, true));
 */
public class HeaderModificationFilter implements Filter {

    private static final Logger logger = LogManager.getLogger(HeaderModificationFilter.class);

    // Headers to add to every request
    private final Map<String, String> headersToAdd;

    // Headers to remove from every request (e.g., debug headers in prod)
    private final Set<String> headersToRemove;

    // If true: override existing headers. If false: only add if not present.
    private final boolean overrideExisting;

    /**
     * Create filter with headers to ADD only.
     * Won't override headers already in the request.
     *
     * @param headersToAdd Map of header name → value to add
     */
    public HeaderModificationFilter(Map<String, String> headersToAdd) {
        this(headersToAdd, new HashSet<String>(), false);
    }

    /**
     * Create filter with headers to ADD and headers to REMOVE.
     *
     * @param headersToAdd     Headers to inject
     * @param headersToRemove  Header names to strip from request
     * @param overrideExisting true = overwrite existing headers, false = skip if present
     */
    public HeaderModificationFilter(Map<String, String> headersToAdd,
                                    Set<String> headersToRemove,
                                    boolean overrideExisting) {
        // Defensive copies — prevent external modification of filter config
        this.headersToAdd = new HashMap<String, String>(headersToAdd);
        this.headersToRemove = new HashSet<String>(headersToRemove);
        this.overrideExisting = overrideExisting;

        logger.debug("HeaderModificationFilter: adding {} headers, removing {} headers, override={}",
                headersToAdd.size(), headersToRemove.size(), overrideExisting);
    }

    /**
     * Core filter — modify headers before request is sent.
     * <p>
     * HOW IT WORKS:
     * 1. Remove headers in headersToRemove list
     * 2. Add headers in headersToAdd map (with overrideExisting check)
     * 3. Log all modifications for debugging
     * 4. Send request via ctx.next()
     *
     * @param requestSpec  Mutable request — we modify headers here
     * @param responseSpec Response assertions (not modified)
     * @param ctx          Filter chain
     * @return Response from server
     */
    @Override
    public Response filter(FilterableRequestSpecification requestSpec,
                           FilterableResponseSpecification responseSpec,
                           FilterContext ctx) {

        // Step 1: Remove headers that should not be sent
        for (String headerToRemove : headersToRemove) {
            if (requestSpec.getHeaders().hasHeaderWithName(headerToRemove)) {
                requestSpec.removeHeader(headerToRemove);
                logger.debug("Removed header: {}", headerToRemove);
            }
        }

        // Step 2: Add/override headers
        for (Map.Entry<String, String> entry : headersToAdd.entrySet()) {
            String name = entry.getKey();
            String value = entry.getValue();

            boolean alreadyPresent = requestSpec.getHeaders().hasHeaderWithName(name);

            if (!alreadyPresent) {
                // Header not there — always add
                requestSpec.header(name, value);
                logger.debug("Added header: {} = {}", name, value);

            } else if (overrideExisting) {
                // Header exists but we're configured to override
                requestSpec.removeHeader(name);
                requestSpec.header(name, value);
                logger.debug("Overrode header: {} = {}", name, value);

            } else {
                // Header exists and we're not overriding — skip
                logger.debug("Header '{}' already present — skipping (overrideExisting=false)", name);
            }
        }

        // Step 3: Send modified request
        return ctx.next(requestSpec, responseSpec);
    }

    /**
     * Add a single header to inject into all requests.
     * Useful for dynamically adding headers after filter creation.
     *
     * @param name  Header name
     * @param value Header value
     */
    public void addHeader(String name, String value) {
        headersToAdd.put(name, value);
        logger.debug("Header added to modification list: {} = {}", name, value);
    }

    /**
     * Remove a header from the injection list.
     *
     * @param name Header name to stop injecting
     */
    public void removeHeaderFromList(String name) {
        headersToAdd.remove(name);
        logger.debug("Header removed from injection list: {}", name);
    }

    /**
     * Add a header to the removal list (will be stripped from all requests).
     *
     * @param name Header name to strip
     */
    public void stripHeader(String name) {
        headersToRemove.add(name);
        logger.debug("Header added to strip list: {}", name);
    }

    // ----------------------------------------------------------------
    // STATIC FACTORY METHODS — common pre-built configurations
    // ----------------------------------------------------------------

    /**
     * Create filter that injects standard API versioning headers.
     * Useful for testing specific API versions without changing every test.
     *
     * @param version API version string (e.g., "v2", "2.1.0")
     * @return Configured filter
     */
    public static HeaderModificationFilter forApiVersion(String version) {
        Map<String, String> headers = new HashMap<String, String>();
        headers.put("X-API-Version", version);
        headers.put("Accept-Version", version);
        return new HeaderModificationFilter(headers, new HashSet<String>(), true);
    }

    /**
     * Create filter that injects tenant/environment headers.
     * Common in multi-tenant SaaS APIs.
     *
     * @param tenantId    Tenant identifier
     * @param environment Environment name (qa/uat/prod)
     * @return Configured filter
     */
    public static HeaderModificationFilter forTenant(String tenantId, String environment) {
        Map<String, String> headers = new HashMap<String, String>();
        headers.put("X-Tenant-ID", tenantId);
        headers.put("X-Environment", environment);
        return new HeaderModificationFilter(headers);
    }
}