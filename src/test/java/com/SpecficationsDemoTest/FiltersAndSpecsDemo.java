package com.SpecficationsDemoTest;

import com.automation.filters.*;
import com.automation.specifications.RequestSpecificationBuilder;
import com.automation.specifications.ResponseSpecificationBuilder;
import com.filters.*;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static io.restassured.RestAssured.given;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

/**
 * FiltersAndSpecsDemo — shows how to use every filter and spec class.
 *
 * API USED: https://reqres.in (free public test API — no auth needed in reality)
 * We simulate token auth / error scenarios for demo purposes.
 *
 * HOW TO READ THIS FILE:
 *   Each test is self-contained — it shows one filter/spec in action.
 *   Read the comments above each test to understand WHAT and WHY.
 */
public class FiltersAndSpecsDemo {

    // Base URL for reqres.in — free public REST API
    private static final String BASE_URL = "https://reqres.in";

    // Shared token for auth filter demos
    private static String bearerToken;

    /**
     * One-time setup — runs before all tests in this class.
     * Obtain auth token (simulated here — in real project: POST /auth/login).
     */
    @BeforeClass
    public void setup() {
        // In a real project: call login API, extract token from response
        // Here we use reqres.in's test token endpoint
        Response loginResponse = given()
                .baseUri(BASE_URL)
                .contentType("application/json")
                .body("{\"email\": \"eve.holt@reqres.in\", \"password\": \"cityslicka\"}")
                .post("/api/login");

        if (loginResponse.getStatusCode() == 200) {
            bearerToken = loginResponse.jsonPath().getString("token");
            System.out.println("Login OK. Token: " + bearerToken);
        } else {
            // Fallback token for demos that don't actually verify auth
            bearerToken = "demo-token-12345";
        }
    }

    // ================================================================
    // SECTION 1: RequestSpecificationBuilder Demos
    // ================================================================

    /**
     * DEMO 1A: Basic RequestSpecificationBuilder usage.
     *
     * Shows the SIMPLEST use case — base URI + JSON + GET request.
     * This is what 80% of tests will look like.
     */
    @Test
    public void demo_RequestSpec_BasicGet() {
        System.out.println("\n=== DEMO 1A: RequestSpec - Basic GET ===");

        // Build spec once
        RequestSpecification spec = new RequestSpecificationBuilder()
                .withBaseUri(BASE_URL)
                .withJsonContentType()
                .build();

        // Use spec in test — no need to repeat URI/headers
        Response response = given()
                .spec(spec)
                .when()
                .get("/api/users/2");

        System.out.println("Status: " + response.getStatusCode());
        System.out.println("Name: " + response.jsonPath().getString("data.first_name"));

        assertThat(response.getStatusCode(), is(200));
        assertThat(response.jsonPath().getString("data.email"), notNullValue());
    }

    /**
     * DEMO 1B: RequestSpecificationBuilder with query + path params.
     *
     * Shows how path params ({id}) and query params (?page=2) are added.
     */
    @Test
    public void demo_RequestSpec_ParamsDemo() {
        System.out.println("\n=== DEMO 1B: RequestSpec - Params ===");

        // Build spec with path param pre-configured
        RequestSpecification specWithPathParam = new RequestSpecificationBuilder()
                .withBaseUri(BASE_URL)
                .withJsonContentType()
                .withPathParam("userId", "3")
                .build();

        // Path param fills in {userId} placeholder
        Response singleUserResponse = given()
                .spec(specWithPathParam)
                .when()
                .get("/api/users/{userId}");

        assertThat(singleUserResponse.getStatusCode(), is(200));
        assertThat(singleUserResponse.jsonPath().getString("data.id"), equalTo("3"));

        // Query param in spec — ?page=2
        RequestSpecification specWithQueryParam = new RequestSpecificationBuilder()
                .withBaseUri(BASE_URL)
                .withJsonContentType()
                .withQueryParam("page", "2")
                .build();

        Response pagedResponse = given()
                .spec(specWithQueryParam)
                .when()
                .get("/api/users");

        assertThat(pagedResponse.getStatusCode(), is(200));
        assertThat(pagedResponse.jsonPath().getInt("page"), is(2));
        System.out.println("Page: " + pagedResponse.jsonPath().getInt("page"));
    }

    // ================================================================
    // SECTION 2: ResponseSpecificationBuilder Demos
    // ================================================================

    /**
     * DEMO 2A: Static factory methods — pre-built response specs.
     *
     * Shows the EASIEST way to validate responses.
     * These cover 90% of test cases without writing custom specs.
     */
    @Test
    public void demo_ResponseSpec_FactoryMethods() {
        System.out.println("\n=== DEMO 2A: ResponseSpec - Factory Methods ===");

        RequestSpecification req = new RequestSpecificationBuilder()
                .withBaseUri(BASE_URL)
                .withJsonContentType()
                .build();

        // Test 1: Use pre-built success200() spec — validates status=200 + JSON content
        given()
                .spec(req)
                .when()
                .get("/api/users/1")
                .then()
                .spec(ResponseSpecificationBuilder.success200()); // <-- pre-built
        System.out.println("GET user → spec success200() PASSED");

        // Test 2: Use pre-built notFound404() spec
        given()
                .spec(req)
                .when()
                .get("/api/users/9999")
                .then()
                .spec(ResponseSpecificationBuilder.notFound404()); // <-- pre-built
        System.out.println("GET missing user → spec notFound404() PASSED");
    }

    /**
     * DEMO 2B: Custom ResponseSpecification with SLA enforcement.
     *
     * Shows how to enforce performance contracts in API tests.
     * Test will FAIL if API takes longer than 5 seconds.
     */
    @Test
    public void demo_ResponseSpec_CustomWithSLA() {
        System.out.println("\n=== DEMO 2B: ResponseSpec - Custom with SLA ===");

        // Custom spec: 200 + JSON + must respond within 5 seconds
        ResponseSpecification customSpec = new ResponseSpecificationBuilder()
                .withStatusCode(200)
                .withJsonContentType()
                .withResponseTimeSLA(5000)                       // fail if > 5000ms
                .withBodyFieldExists("data")                     // 'data' field must exist
                .withHeader("Content-Type")                      // must have Content-Type header
                .build();

        RequestSpecification req = new RequestSpecificationBuilder()
                .withBaseUri(BASE_URL)
                .withJsonContentType()
                .build();

        given()
                .spec(req)
                .when()
                .get("/api/users/1")
                .then()
                .spec(customSpec);

        System.out.println("Custom spec with SLA PASSED");
    }

    // ================================================================
    // SECTION 3: AuthenticationFilter Demo
    // ================================================================

    /**
     * DEMO 3: AuthenticationFilter — auto-inject token.
     *
     * Shows three auth types: Bearer, Basic, API Key.
     * Filter adds auth header automatically — no manual .header("Authorization",...) needed.
     */
    @Test
    public void demo_AuthenticationFilter() {
        System.out.println("\n=== DEMO 3: AuthenticationFilter ===");

        // Bearer token auth — most common for JWT/OAuth2 APIs
        AuthenticationFilter bearerFilter = new AuthenticationFilter(bearerToken);

        RequestSpecification bearerSpec = new RequestSpecificationBuilder()
                .withBaseUri(BASE_URL)
                .withJsonContentType()
                .withAuthFilter(bearerFilter)    // filter injects token automatically
                .build();

        // Request goes out with "Authorization: Bearer <token>" — no manual header needed
        Response response = given()
                .spec(bearerSpec)
                .when()
                .get("/api/users/1");

        System.out.println("Bearer auth request status: " + response.getStatusCode());
        // reqres.in doesn't validate tokens, so this still returns 200

        // Basic auth example (using different constructor)
        AuthenticationFilter basicFilter = new AuthenticationFilter("admin", "password123");
        System.out.println("Basic auth type: " + basicFilter.getAuthType()); // BASIC

        // API Key auth example
        AuthenticationFilter apiKeyFilter = new AuthenticationFilter(
                AuthenticationFilter.AuthType.API_KEY,
                "X-API-Key",
                "my-api-key-abc123"
        );
        System.out.println("API key auth type: " + apiKeyFilter.getAuthType()); // API_KEY
    }

    // ================================================================
    // SECTION 4: Request + Response Logging Filters
    // ================================================================

    /**
     * DEMO 4: RequestLoggingFilter + ResponseLoggingFilter.
     *
     * Shows how to add structured logging to all requests.
     * Sensitive headers (Authorization) are automatically masked in logs.
     */
    @Test
    public void demo_LoggingFilters() {
        System.out.println("\n=== DEMO 4: Logging Filters ===");

        // Both filters added — request logged before send, response logged after receive
        RequestSpecification spec = new RequestSpecificationBuilder()
                .withBaseUri(BASE_URL)
                .withJsonContentType()
                .withBearerToken(bearerToken)  // this will appear as *** in logs
                .withLogging()                 // adds both request + response logging
                .build();

        Response response = given()
                .spec(spec)
                .when()
                .get("/api/users/1");

        // Logs will show:
        // ======== REQUEST ========
        // GET     https://reqres.in/api/users/1
        // --- Headers ---
        //   Authorization: ***MASKED***     <-- masked!
        //   Content-Type: application/json
        // =========================
        // ======== RESPONSE ========
        // Status  : 200 (SUCCESS)
        // ...

        assertThat(response.getStatusCode(), is(200));
        System.out.println("Check logs above — Authorization header should show ***MASKED***");
    }

    // ================================================================
    // SECTION 5: RetryFilter Demo
    // ================================================================

    /**
     * DEMO 5: RetryFilter — automatic retry on transient failures.
     *
     * In this demo we call a valid endpoint — in real project this handles 429/503/504.
     * Shows filter setup and retry configuration.
     */
    @Test
    public void demo_RetryFilter() {
        System.out.println("\n=== DEMO 5: RetryFilter ===");

        // Configure retry: up to 3 attempts on 429/503/504, starting with 500ms wait
        RetryFilter retryFilter = new RetryFilter(3, 500L);

        // Also add 500 to retryable codes for this spec (demo only — usually don't retry 500)
        retryFilter.addRetryableCode(500);

        RequestSpecification spec = new RequestSpecificationBuilder()
                .withBaseUri(BASE_URL)
                .withJsonContentType()
                .build();

        // Note: we add the filter manually here to demonstrate
        Response response = given()
                .spec(spec)
                .filter(retryFilter)  // add filter directly to this request
                .when()
                .get("/api/users");

        assertThat(response.getStatusCode(), is(200));
        System.out.println("Max retries configured: " + retryFilter.getMaxRetries());
        System.out.println("Request completed (no retry needed for 200)");
    }

    // ================================================================
    // SECTION 6: RateLimitFilter Demo
    // ================================================================

    /**
     * DEMO 6: RateLimitFilter — throttle request rate.
     *
     * Shows how to prevent tests from exceeding API rate limits.
     * Here: max 5 requests per second.
     */
    @Test
    public void demo_RateLimitFilter() throws InterruptedException {
        System.out.println("\n=== DEMO 6: RateLimitFilter ===");

        // Allow max 5 requests per second
        RateLimitFilter rateLimitFilter = new RateLimitFilter(5, 1);

        RequestSpecification spec = new RequestSpecificationBuilder()
                .withBaseUri(BASE_URL)
                .withJsonContentType()
                .build();

        System.out.println("Sending 3 requests — filter will space them out...");

        for (int i = 1; i <= 3; i++) {
            long startMs = System.currentTimeMillis();

            Response response = given()
                    .spec(spec)
                    .filter(rateLimitFilter)
                    .when()
                    .get("/api/users/" + i);

            long elapsed = System.currentTimeMillis() - startMs;
            System.out.printf("Request %d → status: %d (local elapsed: %dms)%n",
                    i, response.getStatusCode(), elapsed);
        }

        System.out.println("Window request count: " + rateLimitFilter.getCurrentWindowCount());
    }

    // ================================================================
    // SECTION 7: ResponseTimeFilter Demo
    // ================================================================

    /**
     * DEMO 7: ResponseTimeFilter — measure and enforce SLA.
     *
     * Shows how to track response times and fail tests on SLA breach.
     * Warn if >1000ms, fail test if >10000ms.
     */
    @Test
    public void demo_ResponseTimeFilter() {
        System.out.println("\n=== DEMO 7: ResponseTimeFilter ===");

        // warn if >1s, fail test if >10s
        ResponseTimeFilter timeFilter = new ResponseTimeFilter(1000, 10000);

        RequestSpecification spec = new RequestSpecificationBuilder()
                .withBaseUri(BASE_URL)
                .withJsonContentType()
                .build();

        // Filter measures time for each request and logs warn/error if thresholds exceeded
        for (int userId = 1; userId <= 3; userId++) {
            given()
                    .spec(spec)
                    .filter(timeFilter)
                    .when()
                    .get("/api/users/" + userId)
                    .then()
                    .statusCode(200);
        }

        // Print collected stats — call once after multiple requests
        ResponseTimeFilter.printStats();
        System.out.println("Check logs for per-endpoint response time stats");
    }

    // ================================================================
    // SECTION 8: CorrelationIdFilter Demo
    // ================================================================

    /**
     * DEMO 8: CorrelationIdFilter — distributed request tracing.
     *
     * Shows how correlation IDs are added and how to retrieve them for log searching.
     */
    @Test
    public void demo_CorrelationIdFilter() {
        System.out.println("\n=== DEMO 8: CorrelationIdFilter ===");

        RequestSpecification spec = new RequestSpecificationBuilder()
                .withBaseUri(BASE_URL)
                .withJsonContentType()
                .withCorrelationId()  // adds CorrelationIdFilter automatically
                .build();

        given()
                .spec(spec)
                .when()
                .get("/api/users/1")
                .then()
                .statusCode(200);

        // Retrieve the ID that was sent — use this to search server logs
        String correlationId = CorrelationIdFilter.getCurrentCorrelationId();
        System.out.println("To trace this request in server logs, search for: " + correlationId);

        assertThat("Correlation ID should be set", correlationId, notNullValue());
        assertThat("Correlation ID should be UUID format (36 chars)",
                correlationId.length(), is(36));

        // Cleanup
        CorrelationIdFilter.clearCurrentId();
    }

    // ================================================================
    // SECTION 9: HeaderModificationFilter Demo
    // ================================================================

    /**
     * DEMO 9: HeaderModificationFilter — inject custom headers into all requests.
     *
     * Shows how to add API version + tenant headers globally.
     * All requests through this spec automatically get these headers.
     */
    @Test
    public void demo_HeaderModificationFilter() {
        System.out.println("\n=== DEMO 9: HeaderModificationFilter ===");

        // Option A: Use static factory for API versioning
        HeaderModificationFilter versionFilter = HeaderModificationFilter.forApiVersion("v2");

        // Option B: Custom headers map
        Map<String, String> customHeaders = new HashMap<String, String>();
        customHeaders.put("X-App-Name", "AutomationFramework");
        customHeaders.put("X-Test-Run", "regression-suite-001");
        customHeaders.put("X-Environment", "qa");

        Set<String> headersToRemove = new HashSet<String>(Arrays.asList("X-Debug-Info"));

        HeaderModificationFilter customFilter = new HeaderModificationFilter(
                customHeaders, headersToRemove, false);

        RequestSpecification spec = new RequestSpecificationBuilder()
                .withBaseUri(BASE_URL)
                .withJsonContentType()
                .withLogging()  // so we can see injected headers in logs
                .build();

        // Both filters applied — all requests get version + custom headers
        Response response = given()
                .spec(spec)
                .filter(versionFilter)
                .filter(customFilter)
                .when()
                .get("/api/users");

        assertThat(response.getStatusCode(), is(200));
        System.out.println("Check request logs — should show X-App-Name, X-Test-Run, X-Environment headers");

        // Dynamic header add (added AFTER filter creation)
        customFilter.addHeader("X-Dynamic-Header", "added-at-runtime");
        System.out.println("Dynamic header added to filter");
    }

    // ================================================================
    // SECTION 10: SensitiveDataMaskingFilter Demo
    // ================================================================

    /**
     * DEMO 10: SensitiveDataMaskingFilter — mask sensitive data in logs.
     *
     * Shows how password/token values are replaced with *** in log output.
     * The ACTUAL request still sends real values — only LOGS are masked.
     */
    @Test
    public void demo_SensitiveDataMaskingFilter() {
        System.out.println("\n=== DEMO 10: SensitiveDataMaskingFilter ===");

        SensitiveDataMaskingFilter maskingFilter = new SensitiveDataMaskingFilter(true);

        // Test masking directly (without making HTTP call)
        String sensitivePayload = "{"
                + "\"email\": \"user@test.com\","
                + "\"password\": \"mysecretpassword123\","
                + "\"creditCard\": \"4532015112830366\","
                + "\"token\": \"eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9\","
                + "\"name\": \"John Doe\""
                + "}";

        System.out.println("ORIGINAL PAYLOAD:\n" + sensitivePayload);

        String maskedPayload = maskingFilter.maskSensitiveData(sensitivePayload);

        System.out.println("\nMASKED FOR LOGS:\n" + maskedPayload);

        // Assertions — sensitive data must be masked
        assertThat("Password should be masked", maskedPayload, containsString("\"password\": \"***\""));
        assertThat("Token should be masked",    maskedPayload, containsString("\"token\": \"***\""));
        assertThat("Name should NOT be masked", maskedPayload, containsString("John Doe"));

        System.out.println("Sensitive fields count: " + SensitiveDataMaskingFilter.getSensitiveFieldCount());

        // Add custom field — e.g., project-specific secret field
        SensitiveDataMaskingFilter.addSensitiveField("bankAccountNumber");
        System.out.println("Custom sensitive field added");

        // Add filter to spec for actual HTTP requests
        RequestSpecification spec = new RequestSpecificationBuilder()
                .withBaseUri(BASE_URL)
                .withJsonContentType()
                .build();

        // POST with "sensitive" body — masked filter logs safe version
        Response response = given()
                .spec(spec)
                .filter(maskingFilter)
                .body("{\"email\":\"user@test.com\",\"password\":\"test123\"}")
                .when()
                .post("/api/login");

        System.out.println("Login status: " + response.getStatusCode());
        System.out.println("Check logs — password should show *** not 'test123'");
    }

    // ================================================================
    // SECTION 11: RefreshTokenFilter Demo
    // ================================================================

    /**
     * DEMO 11: RefreshTokenFilter — auto-refresh on 401.
     *
     * Shows configuration of the refresh filter.
     * In this demo we configure it but don't get a 401 (reqres.in doesn't enforce auth).
     * The pattern shown is what you'd use in a real project with real token expiry.
     */
    @Test
    public void demo_RefreshTokenFilter() {
        System.out.println("\n=== DEMO 11: RefreshTokenFilter ===");

        // Initial tokens (in real project: obtained from @BeforeClass login)
        String initialAccessToken  = bearerToken;
        String initialRefreshToken = "refresh-token-abc123";

        // Configure refresh filter
        // Params: baseUrl, refreshPath, accessToken, refreshToken, requestField, responseField
        RefreshTokenFilter refreshFilter = new RefreshTokenFilter(
                BASE_URL,                // where to call for refresh
                "/api/login",            // refresh endpoint (POST)
                initialAccessToken,      // current access token
                initialRefreshToken,     // current refresh token
                "token",                 // field to send refresh token in body
                "token"                  // field to read new access token from response
        );

        RequestSpecification spec = new RequestSpecificationBuilder()
                .withBaseUri(BASE_URL)
                .withJsonContentType()
                .build();

        // Filter is in the chain — if 401 received, auto-refresh will trigger
        Response response = given()
                .spec(spec)
                .filter(refreshFilter)
                .when()
                .get("/api/users/1");

        System.out.println("Status: " + response.getStatusCode());
        System.out.println("Current access token: " + refreshFilter.getCurrentAccessToken());
        System.out.println("Refresh in progress: " + refreshFilter.isRefreshInProgress());

        assertThat(response.getStatusCode(), is(200));
        System.out.println("If 401 had occurred, filter would have auto-refreshed the token");
    }

    // ================================================================
    // SECTION 12: ALL FILTERS COMBINED (Enterprise-style full spec)
    // ================================================================

    /**
     * DEMO 12: Enterprise-grade spec with all filters combined.
     *
     * This is what a PRODUCTION test spec looks like — all filters stacked.
     * One spec shared across an entire test suite.
     */
    @Test
    public void demo_AllFiltersEnterprise() {
        System.out.println("\n=== DEMO 12: ALL FILTERS — Enterprise Style ===");

        // Tenant/environment headers for all requests
        Map<String, String> envHeaders = new HashMap<String, String>();
        envHeaders.put("X-App-Version", "3.0.0");
        envHeaders.put("X-Environment", "qa");
        envHeaders.put("X-Tenant-ID",   "tenant-001");

        // Build enterprise spec — all filters included
        RequestSpecification enterpriseSpec = new RequestSpecificationBuilder()
                .withBaseUri(BASE_URL)
                .withJsonContentType()
                .withBearerToken(bearerToken)               // 1. Auth
                .withCorrelationId()                        // 2. Tracing
                .withLogging()                              // 3. Logging (with masking)
                .withRetry(2)                               // 4. Retry on 429/503
                .withHeaders(envHeaders)                    // 5. Standard headers
                .build();

        // Pre-built response spec with SLA
        ResponseSpecification successSpec = ResponseSpecificationBuilder.successWithSLA(5000);

        // Make the call — all filters fire in order
        given()
                .spec(enterpriseSpec)
                .when()
                .get("/api/users")
                .then()
                .spec(successSpec);

        // Print tracing info
        System.out.println("Correlation ID: " + CorrelationIdFilter.getCurrentCorrelationId());
        System.out.println("Enterprise spec test PASSED");

        // Print performance stats
        ResponseTimeFilter.printStats();

        // Cleanup
        CorrelationIdFilter.clearCurrentId();
    }

    /**
     * Runs after all tests in the suite.
     * Print final stats and cleanup.
     */
    @AfterSuite
    public void afterSuite() {
        System.out.println("\n=== SUITE COMPLETE ===");
        ResponseTimeFilter.printStats();
        ResponseTimeFilter.clearStats();
        CorrelationIdFilter.clearCurrentId();
    }
}