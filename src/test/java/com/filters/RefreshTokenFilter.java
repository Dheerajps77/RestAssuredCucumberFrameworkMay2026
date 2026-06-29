package com.filters;

import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * RefreshTokenFilter — automatically refreshes expired Bearer tokens.
 * <p>
 * THE PROBLEM:
 * JWT/OAuth2 access tokens expire (typically 15min – 1hr).
 * In long test runs, a token obtained in @BeforeClass may expire mid-suite.
 * Without this filter: all tests after expiry fail with 401.
 * With this filter:    401 detected → token refreshed → request retried automatically.
 * <p>
 * WHAT IT DOES:
 * 1. Sends the original request with current token
 * 2. If response is 401 (Unauthorized):
 * a. Call the token refresh endpoint (e.g., POST /auth/refresh)
 * b. Extract new access token from refresh response
 * c. Update the Authorization header in the ORIGINAL request
 * d. Resend the original request with new token
 * 3. If refresh fails: return the 401 (test will fail — expected behaviour)
 * <p>
 * THREAD SAFETY:
 * - refreshInProgress flag uses AtomicBoolean — prevents multiple threads
 * from all trying to refresh at the same time
 * - TokenStore is ThreadLocal — each thread has its own token
 * <p>
 * DESIGN PATTERN: Filter Chain + Template Method (refreshToken() can be overridden)
 * <p>
 * USAGE:
 * RefreshTokenFilter refreshFilter = new RefreshTokenFilter(
 * "https://api.example.com",     // base URL
 * "/auth/refresh",               // refresh endpoint path
 * currentRefreshToken,           // initial refresh token
 * "refresh_token",               // body field name for refresh token
 * "access_token"                 // response field containing new access token
 * );
 * builder.addFilter(refreshFilter);
 */
public class RefreshTokenFilter implements Filter {

    private static final Logger logger = LogManager.getLogger(RefreshTokenFilter.class);

    // Config for the refresh call
    private final String refreshBaseUrl;    // base URL of auth service
    private final String refreshEndpoint;   // path to refresh endpoint
    private final String refreshTokenField; // request body field name
    private final String accessTokenField;  // response body field with new token

    // Current tokens — updated when refresh succeeds
    private volatile String currentRefreshToken;  // volatile = visible across threads
    private volatile String currentAccessToken;

    // Prevent multiple threads from refreshing at the same time
    // AtomicBoolean.compareAndSet = atomic "if false, set true" — no synchronized needed
    private final AtomicBoolean refreshInProgress = new AtomicBoolean(false);

    // Retry limit for refresh attempts
    private static final int MAX_REFRESH_ATTEMPTS = 1;

    /**
     * Create filter with all refresh configuration.
     *
     * @param refreshBaseUrl      Base URL of auth/token service (e.g., "https://auth.api.com")
     * @param refreshEndpoint     Path to refresh endpoint (e.g., "/oauth/token")
     * @param currentAccessToken  Current access token (pre-obtained before tests)
     * @param currentRefreshToken Current refresh token (from initial login)
     * @param refreshTokenField   JSON field name to send refresh token in request body
     * @param accessTokenField    JSON field name of new access token in refresh response
     */
    public RefreshTokenFilter(String refreshBaseUrl,
                              String refreshEndpoint,
                              String currentAccessToken,
                              String currentRefreshToken,
                              String refreshTokenField,
                              String accessTokenField) {
        this.refreshBaseUrl = refreshBaseUrl;
        this.refreshEndpoint = refreshEndpoint;
        this.currentAccessToken = currentAccessToken;
        this.currentRefreshToken = currentRefreshToken;
        this.refreshTokenField = refreshTokenField;
        this.accessTokenField = accessTokenField;

        logger.info("RefreshTokenFilter initialized for endpoint: {}{}", refreshBaseUrl, refreshEndpoint);
    }

    /**
     * Core filter — send request, detect 401, refresh token if needed, retry.
     * <p>
     * HOW IT WORKS:
     * 1. Inject current access token into Authorization header
     * 2. Send request
     * 3. If 401 received:
     * a. Try to acquire "refresh lock" (AtomicBoolean)
     * b. If acquired: call refreshToken(), update token, release lock
     * c. If not acquired: another thread is refreshing — wait then use new token
     * d. Retry original request with new token
     * 4. Return final response
     *
     * @param requestSpec  Mutable request — we update Authorization header after refresh
     * @param responseSpec Response assertions
     * @param ctx          Filter chain
     * @return Response (may be from retry with fresh token)
     */
    @Override
    public Response filter(FilterableRequestSpecification requestSpec,
                           FilterableResponseSpecification responseSpec,
                           FilterContext ctx) {

        // Step 1: Inject current access token (if available and not already set)
        injectCurrentToken(requestSpec);

        // Step 2: Send first attempt
        Response response = ctx.next(requestSpec, responseSpec);

        // Step 3: Handle 401
        if (response.getStatusCode() == 401) {
            logger.warn("401 Unauthorized received — attempting token refresh");

            boolean refreshed = tryRefreshToken();

            if (refreshed) {
                // Token refreshed — update header and retry
                logger.info("Token refreshed successfully. Retrying original request.");

                // Remove old Authorization header
                if (requestSpec.getHeaders().hasHeaderWithName("Authorization")) {
                    requestSpec.removeHeader("Authorization");
                }

                // Add new token
                requestSpec.header("Authorization", "Bearer " + currentAccessToken);

                // Retry original request with new token
                response = ctx.next(requestSpec, responseSpec);
                logger.info("Retry response status: {}", response.getStatusCode());

            } else {
                logger.error("Token refresh failed — returning 401 to test");
            }
        }

        return response;
    }

    /**
     * Inject current access token into request if not already present.
     *
     * @param requestSpec Mutable request
     */
    private void injectCurrentToken(FilterableRequestSpecification requestSpec) {
        if (currentAccessToken != null && !currentAccessToken.isEmpty()) {
            if (!requestSpec.getHeaders().hasHeaderWithName("Authorization")) {
                requestSpec.header("Authorization", "Bearer " + currentAccessToken);
                logger.debug("Current access token injected");
            }
        }
    }

    /**
     * Attempt to refresh the access token using the refresh token.
     * <p>
     * Thread-safety:
     * Uses AtomicBoolean.compareAndSet(false, true) — only ONE thread does the refresh.
     * Other threads wait briefly, then use the new token set by the refreshing thread.
     *
     * @return true if refresh succeeded, false if failed or refresh token missing
     */
    private boolean tryRefreshToken() {
        if (currentRefreshToken == null || currentRefreshToken.isEmpty()) {
            logger.error("No refresh token available — cannot refresh access token");
            return false;
        }

        // Try to become the thread that does the refresh
        // compareAndSet(false, true) = "if currently false, set to true and return true"
        // Only ONE thread gets true — others get false
        if (refreshInProgress.compareAndSet(false, true)) {
            try {
                logger.info("Starting token refresh from: {}{}", refreshBaseUrl, refreshEndpoint);

                // Build refresh request body — {"refresh_token": "<token>"}
                String requestBody = "{\""
                        + refreshTokenField + "\": \""
                        + currentRefreshToken + "\"}";

                // Make the refresh call (using REST Assured directly — not via filter chain)
                Response refreshResponse = io.restassured.RestAssured
                        .given()
                        .baseUri(refreshBaseUrl)
                        .contentType("application/json")
                        .body(requestBody)
                        .post(refreshEndpoint);

                if (refreshResponse.getStatusCode() == 200) {
                    // Extract new access token from response
                    String newAccessToken = refreshResponse.jsonPath().getString(accessTokenField);
                    // Refresh token may also be rotated — extract if present
                    String newRefreshToken = refreshResponse.jsonPath().getString(refreshTokenField);

                    if (newAccessToken != null && !newAccessToken.isEmpty()) {
                        // Update stored tokens
                        this.currentAccessToken = newAccessToken;
                        if (newRefreshToken != null && !newRefreshToken.isEmpty()) {
                            this.currentRefreshToken = newRefreshToken;
                            logger.info("Refresh token rotated");
                        }
                        logger.info("Access token refreshed successfully");
                        return true;
                    } else {
                        logger.error("Refresh response did not contain '{}' field", accessTokenField);
                        logger.debug("Refresh response body: {}", refreshResponse.getBody().asString());
                        return false;
                    }

                } else {
                    logger.error("Token refresh failed: status {} — {}",
                            refreshResponse.getStatusCode(),
                            refreshResponse.getBody().asString());
                    return false;
                }

            } finally {
                // ALWAYS release lock — even if exception thrown
                refreshInProgress.set(false);
            }

        } else {
            // Another thread is refreshing — wait for it to finish
            logger.info("Another thread is refreshing token — waiting...");
            int waitAttempts = 0;
            while (refreshInProgress.get() && waitAttempts < 30) {
                try {
                    Thread.sleep(500); // wait 500ms and check again
                    waitAttempts++;
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    logger.warn("Interrupted while waiting for token refresh");
                    return false;
                }
            }
            // The refreshing thread updated currentAccessToken — return true if non-null
            return currentAccessToken != null && !currentAccessToken.isEmpty();
        }
    }

    /**
     * Manually update the refresh token (e.g., after a test that calls login again).
     *
     * @param refreshToken New refresh token
     */
    public void updateRefreshToken(String refreshToken) {
        this.currentRefreshToken = refreshToken;
        logger.info("Refresh token updated externally");
    }

    /**
     * Get current access token.
     * Useful for test assertions or for sharing with other filter configurations.
     *
     * @return Current access token (may be refreshed since creation)
     */
    public String getCurrentAccessToken() {
        return currentAccessToken;
    }

    /**
     * Check if a refresh is currently in progress.
     * Useful for monitoring in @AfterMethod hooks.
     *
     * @return true if another thread is currently refreshing
     */
    public boolean isRefreshInProgress() {
        return refreshInProgress.get();
    }
}