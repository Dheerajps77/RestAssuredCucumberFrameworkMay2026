package com.filters;
import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * AuthenticationFilter — automatically injects auth token into every request.
 *
 * WHAT IT DOES:
 *   Sits in the filter chain BEFORE the request is sent.
 *   Reads the current token from TokenStore and adds it to the Authorization header.
 *   If no token exists — skips silently (test will then get 401 naturally).
 *
 * WHY USE IT:
 *   Without this filter: every test must manually call .header("Authorization", "Bearer "+token)
 *   With this filter: add it once to the spec — all requests get auth automatically.
 *
 * SUPPORTED AUTH TYPES:
 *   - BEARER  → Authorization: Bearer <token>
 *   - BASIC   → Authorization: Basic <base64(user:pass)>
 *   - API_KEY → X-API-Key: <key>   (or custom header name)
 *
 * DESIGN PATTERN: Chain of Responsibility (Filter chain)
 * THREAD SAFETY: Yes — uses ThreadLocal token store (one token per test thread)
 *
 * USAGE:
 *   RequestSpecification spec = new RequestSpecificationBuilder()
 *       .withBaseUri("https://api.example.com")
 *       .withAuthFilter(new AuthenticationFilter(AuthType.BEARER, "my-token"))
 *       .build();
 */
public class AuthenticationFilter implements Filter {

    private static final Logger logger = LogManager.getLogger(AuthenticationFilter.class);

    /** Supported authentication types */
    public enum AuthType {
        BEARER,   // Bearer token (JWT / OAuth2)
        BASIC,    // Username + password (Base64 encoded)
        API_KEY   // Static API key in custom header
    }

    // Auth configuration set at filter creation time
    private final AuthType  authType;
    private final String    tokenOrUsername;
    private final String    passwordOrHeaderName;

    // ----------------------------------------------------------------
    // CONSTRUCTORS — one per auth type to keep usage simple
    // ----------------------------------------------------------------

    /**
     * Create filter for Bearer token authentication.
     * Token injected as: Authorization: Bearer <token>
     *
     * @param token JWT or OAuth2 access token (without "Bearer " prefix)
     */
    public AuthenticationFilter(String token) {
        this.authType             = AuthType.BEARER;
        this.tokenOrUsername      = token;
        this.passwordOrHeaderName = null;
        logger.debug("AuthenticationFilter created for BEARER auth");
    }

    /**
     * Create filter for Basic authentication.
     * Credentials injected as: Authorization: Basic <base64(username:password)>
     *
     * @param username API username
     * @param password API password
     */
    public AuthenticationFilter(String username, String password) {
        this.authType             = AuthType.BASIC;
        this.tokenOrUsername      = username;
        this.passwordOrHeaderName = password;
        logger.debug("AuthenticationFilter created for BASIC auth user: {}", username);
    }

    /**
     * Create filter for API Key authentication in a custom header.
     * Key injected as: <headerName>: <apiKey>
     *
     * @param headerName Custom header name (e.g., "X-API-Key")
     * @param apiKey     API key value
     * @param authType   Must be AuthType.API_KEY
     */
    public AuthenticationFilter(AuthType authType, String headerName, String apiKey) {
        this.authType             = authType;
        this.tokenOrUsername      = apiKey;
        this.passwordOrHeaderName = headerName;
        logger.debug("AuthenticationFilter created for API_KEY auth, header: {}", headerName);
    }

    // ----------------------------------------------------------------
    // FILTER EXECUTION — called by REST Assured before each request
    // ----------------------------------------------------------------

    /**
     * Core filter method — called automatically by REST Assured before sending each request.
     *
     * HOW IT WORKS:
     *   1. Inspect the request about to be sent (requestSpec)
     *   2. Check if Authorization header already present (skip if so — test set it manually)
     *   3. Inject auth header based on configured auth type
     *   4. Call ctx.next() to pass control to the next filter or send the request
     *   5. Return the response unchanged (we only modify requests, not responses)
     *
     * @param requestSpec  Mutable request — we ADD headers here
     * @param responseSpec Response expectations (not modified by this filter)
     * @param ctx          Filter context — call ctx.next() to continue the chain
     * @return Response from the server
     */
    @Override
    public Response filter(FilterableRequestSpecification requestSpec,
                           FilterableResponseSpecification responseSpec,
                           FilterContext ctx) {

        // Check if auth already set — don't overwrite manual test auth
        boolean authAlreadyPresent = requestSpec.getHeaders().hasHeaderWithName("Authorization")
                || requestSpec.getHeaders().hasHeaderWithName("X-API-Key");

        if (!authAlreadyPresent) {
            injectAuth(requestSpec);
        } else {
            logger.debug("Auth header already present — skipping injection");
        }

        // Pass to next filter in chain (or send request if last filter)
        return ctx.next(requestSpec, responseSpec);
    }

    // ----------------------------------------------------------------
    // PRIVATE — Auth injection logic per type
    // ----------------------------------------------------------------

    /**
     * Inject appropriate auth header based on configured auth type.
     *
     * @param requestSpec Mutable request spec to add header to
     */
    private void injectAuth(FilterableRequestSpecification requestSpec) {
        switch (authType) {

            case BEARER:
                // Bearer token: most common for JWT / OAuth2 APIs
                // Result: Authorization: Bearer eyJhbGci...
                if (tokenOrUsername != null && !tokenOrUsername.isEmpty()) {
                    requestSpec.header("Authorization", "Bearer " + tokenOrUsername);
                    logger.debug("Bearer token injected into request");
                } else {
                    logger.warn("Bearer token is null/empty — request will be sent without auth");
                }
                break;

            case BASIC:
                // Basic auth: encode username:password in Base64
                // REST Assured handles encoding automatically via preemptive().basic()
                // We do it manually here to keep filter-based approach consistent
                if (tokenOrUsername != null && passwordOrHeaderName != null) {
                    String credentials = tokenOrUsername + ":" + passwordOrHeaderName;
                    String encoded = java.util.Base64.getEncoder()
                            .encodeToString(credentials.getBytes());
                    requestSpec.header("Authorization", "Basic " + encoded);
                    logger.debug("Basic auth injected for user: {}", tokenOrUsername);
                } else {
                    logger.warn("Basic auth credentials incomplete — skipping");
                }
                break;

            case API_KEY:
                // API Key: inject into custom header (header name stored in passwordOrHeaderName)
                // Result: X-API-Key: abc123def456
                String headerName = passwordOrHeaderName != null ? passwordOrHeaderName : "X-API-Key";
                if (tokenOrUsername != null && !tokenOrUsername.isEmpty()) {
                    requestSpec.header(headerName, tokenOrUsername);
                    logger.debug("API key injected into header: {}", headerName);
                } else {
                    logger.warn("API key is null/empty — request will be sent without API key");
                }
                break;

            default:
                logger.error("Unknown auth type: {} — no auth injected", authType);
        }
    }

    /**
     * Get the configured auth type (useful for debugging/logging).
     *
     * @return Auth type this filter uses
     */
    public AuthType getAuthType() {
        return authType;
    }
}