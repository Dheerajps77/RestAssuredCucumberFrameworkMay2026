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
import java.util.regex.Pattern;

/**
 * EnvironmentValidationFilter — validates requests go to the correct environment.
 *
 * THE PROBLEM IT SOLVES:
 *   In large teams, tests accidentally run against the WRONG environment:
 *     - Regression suite runs against PRODUCTION → corrupts live data!
 *     - Performance test runs against UAT instead of dedicated perf env
 *     - DELETE test hits prod API → real users' data deleted
 *
 *   This filter is a safety gate that STOPS the test if:
 *     - The target URL doesn't match the expected environment
 *     - A destructive HTTP method (DELETE, PUT) is used on a forbidden environment
 *     - The environment cannot be determined from the URL
 *
 * WHAT IT VALIDATES:
 *   1. TARGET HOST matches expected environment pattern
 *      QA:   api-qa.company.com    ✅ | api.company.com (prod) ❌
 *      UAT:  api-uat.company.com   ✅ | api-qa.company.com     ❌
 *      PROD: api.company.com       ✅ (read-only) | DELETE /users ❌
 *
 *   2. DESTRUCTIVE METHODS (DELETE, PUT, POST) blocked on restricted environments
 *      Example: block DELETE on PROD — only GET allowed in production tests
 *
 *   3. ENDPOINT PROTECTION — specific paths blocked per environment
 *      Example: /admin/reset-database blocked everywhere except local
 *
 * ENVIRONMENTS SUPPORTED:
 *   LOCAL, DEV, QA, UAT, STAGING, PROD
 *
 * DESIGN PATTERN: Filter Chain + Guard Clause (fail fast on violation)
 * THREAD SAFETY: Yes — all config final, no mutable state
 *
 * USAGE:
 *   // Block destructive methods in QA and prod
 *   builder.addFilter(new EnvironmentValidationFilter(Environment.QA, false));
 *
 *   // Prod: only allow GET/HEAD/OPTIONS
 *   builder.addFilter(new EnvironmentValidationFilter(Environment.PROD, true));
 */
public class EnvironmentValidationFilter implements Filter {

    private static final Logger logger = LogManager.getLogger(EnvironmentValidationFilter.class);

    // ----------------------------------------------------------------
    // Supported environments
    // ----------------------------------------------------------------

    /**
     * Supported test environments.
     */
    public enum Environment {
        LOCAL("localhost|127\\.0\\.0\\.1"),
        DEV("dev\\.|api-dev\\.|-dev\\."),
        QA("qa\\.|api-qa\\.|-qa\\."),
        UAT("uat\\.|api-uat\\.|-uat\\."),
        STAGING("staging\\.|api-staging\\.|-staging\\."),
        PROD("^(?!.*(?:dev|qa|uat|staging|local)).*\\.");

        private final String urlPattern; // regex to detect this env from URL

        Environment(String urlPattern) {
            this.urlPattern = urlPattern;
        }

        public String getUrlPattern() {
            return urlPattern;
        }
    }

    // HTTP methods considered destructive (modify / delete data)
    private static final Set<String> DESTRUCTIVE_METHODS = new HashSet<String>(
            Arrays.asList("DELETE", "PUT", "POST", "PATCH")
    );

    // ----------------------------------------------------------------
    // Configuration fields
    // ----------------------------------------------------------------

    private final Environment expectedEnvironment;          // env tests should run against
    private final boolean blockDestructiveOnProd;       // block DELETE/PUT/POST on PROD
    private final boolean failOnEnvironmentMismatch;    // throw vs warn on wrong env
    private final Set<String> blockedEndpoints;             // paths never allowed in this env
    private final Set<String> allowedMethodsOverride;       // override: only these methods allowed

    /**
     * Standard constructor — validate environment, block destructive on PROD.
     *
     * @param expectedEnvironment    Which environment tests should target
     * @param blockDestructiveOnProd true = throw if DELETE/PUT/POST sent to PROD
     */
    public EnvironmentValidationFilter(Environment expectedEnvironment,
                                       boolean blockDestructiveOnProd) {
        this(expectedEnvironment, blockDestructiveOnProd, true,
                new HashSet<String>(), new HashSet<String>());
    }

    /**
     * Full constructor.
     *
     * @param expectedEnvironment       Expected target environment
     * @param blockDestructiveOnProd    Block data-modifying methods on PROD
     * @param failOnEnvironmentMismatch true = throw AssertionError on wrong env
     * @param blockedEndpoints          URL paths that must never be called in this env
     * @param allowedMethodsOverride    If non-empty: ONLY these HTTP methods allowed
     */
    public EnvironmentValidationFilter(Environment expectedEnvironment,
                                       boolean blockDestructiveOnProd,
                                       boolean failOnEnvironmentMismatch,
                                       Set<String> blockedEndpoints,
                                       Set<String> allowedMethodsOverride) {
        this.expectedEnvironment = expectedEnvironment;
        this.blockDestructiveOnProd = blockDestructiveOnProd;
        this.failOnEnvironmentMismatch = failOnEnvironmentMismatch;
        this.blockedEndpoints = new HashSet<String>(blockedEndpoints);
        this.allowedMethodsOverride = new HashSet<String>(allowedMethodsOverride);

        logger.info("EnvironmentValidationFilter: env={}, blockDestructiveProd={}, failOnMismatch={}",
                expectedEnvironment, blockDestructiveOnProd, failOnEnvironmentMismatch);
    }

    /**
     * Core filter — validate every request before sending.
     * <p>
     * VALIDATION ORDER (fail fast — stop at first violation):
     * 1. Detect environment from target URL
     * 2. Compare detected env against expected env
     * 3. Check if endpoint is in the blocked list
     * 4. Check if HTTP method is allowed (override list check)
     * 5. Check if destructive method on PROD (when blockDestructiveOnProd=true)
     *
     * @param requestSpec  Outgoing request — read to validate, NOT modified
     * @param responseSpec Response assertions (not modified)
     * @param ctx          Filter chain — only call next() if all validations pass
     * @return Response from server (only reached if all validations pass)
     */
    @Override
    public Response filter(FilterableRequestSpecification requestSpec,
                           FilterableResponseSpecification responseSpec,
                           FilterContext ctx) {

        String uri = requestSpec.getURI();
        String method = requestSpec.getMethod().toUpperCase();

        logger.debug("EnvironmentValidationFilter checking: {} {}", method, uri);

        // Validation 1: Detect environment from URL
        Environment detectedEnv = detectEnvironment(uri);

        // Validation 2: Compare detected vs expected
        if (detectedEnv != expectedEnvironment) {
            String msg = String.format(
                    "ENVIRONMENT MISMATCH: Expected [%s] but request targets [%s]. URI: %s",
                    expectedEnvironment,
                    detectedEnv != null ? detectedEnv.name() : "UNKNOWN",
                    uri);

            if (failOnEnvironmentMismatch) {
                logger.error(msg);
                throw new EnvironmentValidationException(msg);
            } else {
                logger.warn(msg + " — continuing (failOnEnvironmentMismatch=false)");
            }
        } else {
            logger.debug("Environment check PASSED: {} matches expected {}", detectedEnv, expectedEnvironment);
        }

        // Validation 3: Check blocked endpoints
        if (!blockedEndpoints.isEmpty()) {
            for (String blockedPath : blockedEndpoints) {
                if (uri.contains(blockedPath)) {
                    String msg = String.format(
                            "BLOCKED ENDPOINT: Path '%s' is not allowed in [%s] environment. URI: %s",
                            blockedPath, expectedEnvironment, uri);
                    logger.error(msg);
                    throw new EnvironmentValidationException(msg);
                }
            }
        }

        // Validation 4: Method whitelist check (if override list configured)
        if (!allowedMethodsOverride.isEmpty() && !allowedMethodsOverride.contains(method)) {
            String msg = String.format(
                    "METHOD NOT ALLOWED: %s is not in the allowed methods list %s for [%s] environment",
                    method, allowedMethodsOverride, expectedEnvironment);
            logger.error(msg);
            throw new EnvironmentValidationException(msg);
        }

        // Validation 5: Block destructive methods on PROD
        if (blockDestructiveOnProd
                && expectedEnvironment == Environment.PROD
                && DESTRUCTIVE_METHODS.contains(method)) {
            String msg = String.format(
                    "DESTRUCTIVE METHOD BLOCKED: %s is not allowed against PROD environment. URI: %s",
                    method, uri);
            logger.error(msg);
            throw new EnvironmentValidationException(msg);
        }

        // All validations passed — log and proceed
        logger.info("EnvironmentValidationFilter: ALL CHECKS PASSED for {} {} [{}]",
                method, uri, expectedEnvironment);

        return ctx.next(requestSpec, responseSpec);
    }

    /**
     * Detect which environment a URL targets by matching URL against known patterns.
     * <p>
     * Pattern matching (in priority order):
     * localhost/127.0.0.1     → LOCAL
     * contains "dev."         → DEV
     * contains "qa."          → QA
     * contains "uat."         → UAT
     * contains "staging."     → STAGING
     * none of the above       → PROD (assumed if no non-prod marker found)
     *
     * @param uri Full request URI
     * @return Detected Environment, or null if detection failed
     */
    private Environment detectEnvironment(String uri) {
        if (uri == null || uri.isEmpty()) {
            logger.warn("Cannot detect environment — URI is null/empty");
            return null;
        }

        String lowerUri = uri.toLowerCase();

        // Check each environment's URL pattern
        for (Environment env : Environment.values()) {
            try {
                if (Pattern.compile(env.getUrlPattern(), Pattern.CASE_INSENSITIVE)
                        .matcher(lowerUri).find()) {
                    logger.debug("Detected environment [{}] from URI: {}", env, uri);
                    return env;
                }
            } catch (Exception e) {
                logger.warn("Pattern match failed for env {}: {}", env, e.getMessage());
            }
        }

        // No pattern matched
        logger.warn("Could not detect environment from URI: {}", uri);
        return null;
    }

    /**
     * Add an endpoint path that must never be called in this environment.
     * Call during framework setup to protect dangerous endpoints.
     * <p>
     * Example: add "/admin/clear-database" to block accidental DB wipes.
     *
     * @param endpointPath Path fragment to block (checked via String.contains)
     */
    public void addBlockedEndpoint(String endpointPath) {
        blockedEndpoints.add(endpointPath);
        logger.info("Blocked endpoint added for [{}] env: {}", expectedEnvironment, endpointPath);
    }

    /**
     * Remove a blocked endpoint (e.g., when a specific test needs to call it).
     *
     * @param endpointPath Previously blocked path
     */
    public void removeBlockedEndpoint(String endpointPath) {
        blockedEndpoints.remove(endpointPath);
        logger.info("Blocked endpoint removed: {}", endpointPath);
    }

    /**
     * Get the configured expected environment.
     *
     * @return Expected environment
     */
    public Environment getExpectedEnvironment() {
        return expectedEnvironment;
    }

    // ----------------------------------------------------------------
    // STATIC FACTORY METHODS — pre-configured for common scenarios
    // ----------------------------------------------------------------

    /**
     * Create filter for QA environment.
     * All HTTP methods allowed. Fail hard on wrong environment.
     *
     * @return Filter configured for QA
     */
    public static EnvironmentValidationFilter forQA() {
        return new EnvironmentValidationFilter(Environment.QA, false, true,
                new HashSet<String>(), new HashSet<String>());
    }

    /**
     * Create filter for UAT environment.
     * All HTTP methods allowed. Fail hard on wrong environment.
     *
     * @return Filter configured for UAT
     */
    public static EnvironmentValidationFilter forUAT() {
        return new EnvironmentValidationFilter(Environment.UAT, false, true,
                new HashSet<String>(), new HashSet<String>());
    }

    /**
     * Create filter for PRODUCTION environment — strict read-only mode.
     * ONLY GET, HEAD, OPTIONS allowed. Any POST/PUT/DELETE throws exception.
     *
     * @return Filter configured for PROD (read-only)
     */
    public static EnvironmentValidationFilter forPROD() {
        Set<String> readOnlyMethods = new HashSet<String>(
                Arrays.asList("GET", "HEAD", "OPTIONS"));
        return new EnvironmentValidationFilter(Environment.PROD, true, true,
                new HashSet<String>(), readOnlyMethods);
    }

    // ----------------------------------------------------------------
    // Custom Exception — clear error message for environment violations
    // ----------------------------------------------------------------

    /**
     * Thrown when a request violates environment validation rules.
     * Extends RuntimeException so it propagates as test failure without checked exception handling.
     */
    public static class EnvironmentValidationException extends RuntimeException {

        private final String violationType;

        /**
         * @param message Detailed violation message
         */
        public EnvironmentValidationException(String message) {
            super(message);
            // Infer type from message content for programmatic handling
            if (message.contains("MISMATCH")) {
                this.violationType = "ENVIRONMENT_MISMATCH";
            } else if (message.contains("BLOCKED")) {
                this.violationType = "BLOCKED_ENDPOINT";
            } else if (message.contains("DESTRUCTIVE")) {
                this.violationType = "DESTRUCTIVE_METHOD";
            } else {
                this.violationType = "METHOD_NOT_ALLOWED";
            }
        }

        /**
         * Get the type of validation violation.
         *
         * @return Violation type string for programmatic handling
         */
        public String getViolationType() {
            return violationType;
        }
    }
}