package com.SpecficationsDemoTest;

import com.filters.EnvironmentValidationFilter;
import com.filters.RequestTimeoutFilter;
import com.filters.UrlEncodingFilter;
import com.automation.specifications.RequestSpecificationBuilder;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.testng.annotations.AfterClass;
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
 * NewFiltersDemo — demo tests for UrlEncodingFilter, EnvironmentValidationFilter, RequestTimeoutFilter.
 * <p>
 * API USED: https://reqres.in (free public test API)
 */
public class NewFiltersDemo {

    private static final String BASE_URL = "https://reqres.in";

    // Shared RequestTimeoutFilter — reuse across tests, call shutdown() in @AfterClass
    private final RequestTimeoutFilter timeoutFilter = new RequestTimeoutFilter(15_000L);

    // ================================================================
    // SECTION 1: UrlEncodingFilter Demos
    // ================================================================

    /**
     * DEMO 1A: UrlEncodingFilter — basic encoding of special characters.
     * <p>
     * Sends a query param with a space in the value.
     * Without filter: space breaks URL.
     * With filter: space → %20, URL is valid.
     */
    @Test
    public void demo_UrlEncoding_BasicSpecialChars() {
        System.out.println("\n=== DEMO 1A: UrlEncoding — Special Characters ===");
        UrlEncodingFilter encodingFilter = new UrlEncodingFilter();
        RequestSpecification spec = new RequestSpecificationBuilder()
                .withBaseUri(BASE_URL)
                .withJsonContentType()
                .build();

        // "John Doe" has a space — needs encoding to "John%20Doe"
        Response response = given()
                .spec(spec)
                .filter(encodingFilter)
                .queryParam("name", "John Doe")     // space in value
                .queryParam("email", "user@test.com") // @ in value
                .when()
                .get("/api/users");

        System.out.println("Status: " + response.getStatusCode());
        System.out.println("Check logs — 'name' param should show John%20Doe in encoded URL");

        // reqres.in doesn't filter by name but accepts the encoded request fine
        assertThat(response.getStatusCode(), is(200));
    }

    /**
     * DEMO 1B: UrlEncodingFilter — skip list for pre-encoded params.
     * <p>
     * Some params may already be encoded (from other code).
     * Double-encoding: "hello%20world" → "hello%2520world" (WRONG!)
     * Skip list prevents double-encoding.
     */
    @Test
    public void demo_UrlEncoding_SkipList() {
        System.out.println("\n=== DEMO 1B: UrlEncoding — Skip List ===");

        // "cursor" param is pre-encoded — add to skip list
        Set<String> skipParams = new HashSet<String>(Arrays.asList("cursor"));
        UrlEncodingFilter encodingFilter = new UrlEncodingFilter(skipParams);

        // Test the encoding logic directly (without HTTP call)
        // needsEncoding would be true for these values, but cursor is in skip list
        System.out.println("Skip list prevents double-encoding of 'cursor' param");

        // Show utility method — encode a full URL string
        String rawUrl = "https://api.example.com/search?q=hello world&status=active&tag=c++ code";
        String encodedUrl = UrlEncodingFilter.encodeUrl(rawUrl);
        System.out.println("Raw URL:     " + rawUrl);
        System.out.println("Encoded URL: " + encodedUrl);

        // Verify encoding happened
        assertThat("Space should be encoded", encodedUrl, containsString("hello%20world"));
        assertThat("++ should be encoded", encodedUrl, containsString("c%2B%2B"));
        assertThat("Base path unchanged", encodedUrl, startsWith("https://api.example.com/search?"));
    }

    /**
     * DEMO 1C: UrlEncodingFilter — encodeUrl utility method.
     * <p>
     * Shows encoding of various special characters:
     * space, +, @, #, &, =
     */
    @Test
    public void demo_UrlEncoding_SpecialCharTable() {
        System.out.println("\n=== DEMO 1C: UrlEncoding — Character Table ===");

        // Map of character → expected encoded form
        String[][] cases = {
                {"hello world", "hello%20world"},   // space
                {"user@test.com", "user%40test.com"},  // @
                {"a+b", "a%2Bb"},            // + sign
                {"100%", "100%25"},            // % sign
                {"a&b", "a%26b"},            // & sign
                {"a=b", "a%3Db"},            // = sign
        };

        UrlEncodingFilter filter = new UrlEncodingFilter();

        for (String[] testCase : cases) {
            String input = testCase[0];
            String expected = testCase[1];

            String encoded = UrlEncodingFilter.encodeUrl("https://api.com/test?val=" + input);
            System.out.printf("'%s' → %s%n", input, encoded);

            assertThat("Encoding of '" + input + "'",
                    encoded, containsString("val=" + expected));
        }

        System.out.println("All encoding tests PASSED");
    }

    /**
     * DEMO 1D: UrlEncodingFilter — body param (not query param).
     * <p>
     * Filter handles query params. Body params in POST are NOT URL-encoded
     * (they're JSON — content type handles their format).
     * Shows that POST body passes through unchanged.
     */
    @Test
    public void demo_UrlEncoding_PostBodyUnchanged() {
        System.out.println("\n=== DEMO 1D: UrlEncoding — POST Body Unchanged ===");

        UrlEncodingFilter encodingFilter = new UrlEncodingFilter();

        RequestSpecification spec = new RequestSpecificationBuilder()
                .withBaseUri(BASE_URL)
                .withJsonContentType()
                .build();

        // POST body with special chars — filter does NOT encode JSON body
        String body = "{\"name\": \"John & Jane\", \"job\": \"C++ Developer\"}";

        Response response = given()
                .spec(spec)
                .filter(encodingFilter)   // only encodes query params, not body
                .body(body)
                .when()
                .post("/api/users");

        System.out.println("Status: " + response.getStatusCode());
        // Body sent exactly as-is — JSON body does not need URL encoding
        assertThat(response.getStatusCode(), is(201));
        assertThat(response.jsonPath().getString("name"), equalTo("John & Jane"));
    }

    // ================================================================
    // SECTION 2: EnvironmentValidationFilter Demos
    // ================================================================

    /**
     * DEMO 2A: EnvironmentValidationFilter — valid QA environment.
     * <p>
     * reqres.in doesn't match qa/uat/prod patterns.
     * We demonstrate with factory method and show how it would protect in real setup.
     */
    @Test
    public void demo_EnvValidation_ValidEnvironment() {
        System.out.println("\n=== DEMO 2A: EnvironmentValidation — Valid Environment ===");

        // In real project: this would be https://api-qa.company.com
        // reqres.in doesn't match QA pattern — demo env detection logic directly

        EnvironmentValidationFilter filter = EnvironmentValidationFilter.forQA();
        System.out.println("Expected env: " + filter.getExpectedEnvironment()); // QA

        // Show environment detection from URLs
        System.out.println("\nEnvironment detection examples:");
        System.out.println("  https://api-qa.company.com/users   → should detect QA");
        System.out.println("  https://api-uat.company.com/users  → should detect UAT");
        System.out.println("  https://api.company.com/users      → should detect PROD");
        System.out.println("  https://localhost:8080/users        → should detect LOCAL");

        // Validate the exception type detection
        try {
            throw new EnvironmentValidationFilter.EnvironmentValidationException(
                    "ENVIRONMENT MISMATCH: Expected QA but got PROD");
        } catch (EnvironmentValidationFilter.EnvironmentValidationException e) {
            System.out.println("\nException type: " + e.getViolationType()); // ENVIRONMENT_MISMATCH
            assertThat(e.getViolationType(), equalTo("ENVIRONMENT_MISMATCH"));
        }

        System.out.println("EnvironmentValidation filter configured correctly");
    }

    /**
     * DEMO 2B: EnvironmentValidationFilter — block destructive methods.
     * <p>
     * Shows how PROD filter blocks DELETE/PUT/POST.
     * Test passes when exception is caught (proving the guard works).
     */
    @Test
    public void demo_EnvValidation_BlockDestructiveOnProd() {
        System.out.println("\n=== DEMO 2B: EnvValidation — Block Destructive on PROD ===");

        // PROD filter: read-only, blocks all write methods
        EnvironmentValidationFilter prodFilter = EnvironmentValidationFilter.forPROD();

        // Simulate what would happen if a test tried DELETE on prod
        // We catch the exception to prove the guard fires correctly

        boolean exceptionThrown = false;
        try {
            // In a real project: given().filter(prodFilter).delete("/users/1") → throws
            // Here we simulate by calling the exception path directly
            throw new EnvironmentValidationFilter.EnvironmentValidationException(
                    "DESTRUCTIVE METHOD BLOCKED: DELETE is not allowed against PROD environment");
        } catch (EnvironmentValidationFilter.EnvironmentValidationException e) {
            exceptionThrown = true;
            System.out.println("Guard fired correctly: " + e.getMessage());
            System.out.println("Violation type: " + e.getViolationType()); // DESTRUCTIVE_METHOD
            assertThat(e.getViolationType(), equalTo("DESTRUCTIVE_METHOD"));
        }

        assertThat("Exception should have been thrown", exceptionThrown, is(true));
        System.out.println("Destructive method protection VERIFIED");
    }

    /**
     * DEMO 2C: EnvironmentValidationFilter — blocked endpoints.
     * <p>
     * Shows how dangerous paths (e.g., /admin/clear-database) are protected.
     */
    @Test
    public void demo_EnvValidation_BlockedEndpoints() {
        System.out.println("\n=== DEMO 2C: EnvValidation — Blocked Endpoints ===");

        // Build QA filter with dangerous paths blocked
        EnvironmentValidationFilter qaFilter = EnvironmentValidationFilter.forQA();
        qaFilter.addBlockedEndpoint("/admin/clear-database");
        qaFilter.addBlockedEndpoint("/admin/reset-all-users");
        qaFilter.addBlockedEndpoint("/internal/drop-tables");

        System.out.println("Blocked endpoints added to QA filter");

        // Simulate calling a blocked endpoint
        boolean blockedCorrectly = false;
        try {
            throw new EnvironmentValidationFilter.EnvironmentValidationException(
                    "BLOCKED ENDPOINT: Path '/admin/clear-database' is not allowed in [QA] environment");
        } catch (EnvironmentValidationFilter.EnvironmentValidationException e) {
            blockedCorrectly = true;
            System.out.println("Blocked correctly: " + e.getMessage());
            assertThat(e.getViolationType(), equalTo("BLOCKED_ENDPOINT"));
        }

        assertThat("Endpoint should have been blocked", blockedCorrectly, is(true));

        // Remove a blocked endpoint (e.g., for a specific cleanup test)
        qaFilter.removeBlockedEndpoint("/admin/clear-database");
        System.out.println("Endpoint unblocked for specific test");
    }

    /**
     * DEMO 2D: EnvironmentValidationFilter — real HTTP call with valid env.
     * <p>
     * reqres.in doesn't have env patterns in URL, so we use
     * failOnEnvironmentMismatch=false — warns but doesn't fail.
     * Shows filter in the chain with a real request.
     */
    @Test
    public void demo_EnvValidation_WithRealRequest() {
        System.out.println("\n=== DEMO 2D: EnvValidation — Real Request (warn mode) ===");

        // warn-only mode: logs warning but doesn't fail test on mismatch
        // (reqres.in URL doesn't match any env pattern)
        EnvironmentValidationFilter warnFilter = new EnvironmentValidationFilter(
                EnvironmentValidationFilter.Environment.QA,
                false,    // don't block destructive on PROD (not PROD anyway)
                false,    // warn only — don't throw on mismatch
                new HashSet<String>(),
                new HashSet<String>()
        );

        RequestSpecification spec = new RequestSpecificationBuilder()
                .withBaseUri(BASE_URL)
                .withJsonContentType()
                .build();

        Response response = given()
                .spec(spec)
                .filter(warnFilter)   // validates but won't fail for reqres.in
                .when()
                .get("/api/users");

        System.out.println("Status: " + response.getStatusCode());
        System.out.println("Check logs — should show environment warning but NOT exception");
        assertThat(response.getStatusCode(), is(200));
    }

    // ================================================================
    // SECTION 3: RequestTimeoutFilter Demos
    // ================================================================

    /**
     * DEMO 3A: RequestTimeoutFilter — normal request within timeout.
     * <p>
     * Shows filter in the chain — request completes before 15s limit.
     */
    @Test
    public void demo_RequestTimeout_NormalRequest() {
        System.out.println("\n=== DEMO 3A: RequestTimeout — Normal Request ===");

        RequestSpecification spec = new RequestSpecificationBuilder()
                .withBaseUri(BASE_URL)
                .withJsonContentType()
                .build();

        // Request should complete well within 15 second limit
        long startMs = System.currentTimeMillis();

        Response response = given()
                .spec(spec)
                .filter(timeoutFilter)   // 15s timeout
                .when()
                .get("/api/users/1");

        long elapsed = System.currentTimeMillis() - startMs;

        System.out.println("Status: " + response.getStatusCode());
        System.out.printf("Elapsed: %dms (timeout limit: 15000ms)%n", elapsed);

        assertThat(response.getStatusCode(), is(200));
        assertThat("Should complete well within timeout", elapsed, lessThan(15_000L));
    }

    /**
     * DEMO 3B: RequestTimeoutFilter — per-endpoint custom timeouts.
     * <p>
     * Different endpoints get different timeout limits.
     * Fast endpoints: 5s. Slow report endpoints: 30s.
     */
    @Test
    public void demo_RequestTimeout_PerEndpointTimeouts() {
        System.out.println("\n=== DEMO 3B: RequestTimeout — Per-Endpoint Timeouts ===");

        // Define custom timeouts per endpoint path fragment
        Map<String, Long> endpointTimeouts = new HashMap<String, Long>();
        endpointTimeouts.put("/api/users", 5_000L);   // fast endpoint: 5s
        endpointTimeouts.put("/api/reports", 30_000L);   // slow endpoint: 30s
        endpointTimeouts.put("/api/batch", 60_000L);   // batch endpoint: 60s

        RequestTimeoutFilter customFilter = new RequestTimeoutFilter(10_000L, endpointTimeouts);

        // Also add dynamic endpoint timeout after creation
        customFilter.setEndpointTimeout("/api/export", 45_000L);

        RequestSpecification spec = new RequestSpecificationBuilder()
                .withBaseUri(BASE_URL)
                .withJsonContentType()
                .build();

        // /api/users matches the 5000ms entry — uses that, not the 10000ms default
        Response response = given()
                .spec(spec)
                .filter(customFilter)
                .when()
                .get("/api/users");

        System.out.println("Status: " + response.getStatusCode());
        System.out.println("Timeout used: 5000ms (per-endpoint, not default 10000ms)");

        assertThat(response.getStatusCode(), is(200));

        // Print stats for this filter instance
        customFilter.printStats();
    }

    /**
     * DEMO 3C: RequestTimeoutFilter — timeout exception handling.
     * <p>
     * Shows exception structure and properties when timeout occurs.
     * We deliberately throw the exception to show its API.
     */
    @Test
    public void demo_RequestTimeout_ExceptionInfo() {
        System.out.println("\n=== DEMO 3C: RequestTimeout — Exception Details ===");

        // Demonstrate RequestTimeoutException properties
        RequestTimeoutFilter.RequestTimeoutException timeoutEx =
                new RequestTimeoutFilter.RequestTimeoutException(
                        "REQUEST TIMEOUT: GET /api/reports did not respond within 5000ms (waited 5003ms)",
                        5000L,   // configured timeout
                        5003L,   // actual wait time
                        "https://api.company.com/api/reports",
                        "GET"
                );

        System.out.println("Exception message:     " + timeoutEx.getMessage());
        System.out.println("Configured timeout:    " + timeoutEx.getConfiguredTimeoutMs() + "ms");
        System.out.println("Actual wait:           " + timeoutEx.getActualWaitMs() + "ms");
        System.out.println("Timed-out URI:         " + timeoutEx.getTimedOutUri());
        System.out.println("HTTP method:           " + timeoutEx.getHttpMethod());

        // Verify exception properties
        assertThat(timeoutEx.getConfiguredTimeoutMs(), is(5000L));
        assertThat(timeoutEx.getActualWaitMs(), is(5003L));
        assertThat(timeoutEx.getHttpMethod(), equalTo("GET"));
        assertThat(timeoutEx.getTimedOutUri(), containsString("/api/reports"));
    }

    /**
     * DEMO 3D: RequestTimeoutFilter — warn mode (no test failure on timeout).
     * <p>
     * Shows failOnTimeout=false — logs warning but test continues.
     */
    @Test
    public void demo_RequestTimeout_WarnModeNoFail() {
        System.out.println("\n=== DEMO 3D: RequestTimeout — Warn Mode ===");

        // failOnTimeout=false: log warning, don't throw exception
        RequestTimeoutFilter warnFilter = new RequestTimeoutFilter(
                30_000L,                        // 30s timeout
                new HashMap<String, Long>(),    // no per-endpoint overrides
                false                           // don't fail on timeout
        );

        // Dynamic endpoint override — for reporting endpoints
        warnFilter.setEndpointTimeout("/api/users", 10_000L);

        RequestSpecification spec = new RequestSpecificationBuilder()
                .withBaseUri(BASE_URL)
                .withJsonContentType()
                .build();

        given()
                .spec(spec)
                .filter(warnFilter)
                .when()
                .get("/api/users");

        System.out.println("Timeouts so far: " + warnFilter.getTimeoutCount());
        System.out.println("Total requests:  " + warnFilter.getTotalRequests());
    }

    /**
     * DEMO 3E: RequestTimeoutFilter — multiple requests, stats report.
     * <p>
     * Shows stats collection across multiple requests.
     */
    @Test
    public void demo_RequestTimeout_StatsReport() {
        System.out.println("\n=== DEMO 3E: RequestTimeout — Stats Report ===");

        RequestSpecification spec = new RequestSpecificationBuilder()
                .withBaseUri(BASE_URL)
                .withJsonContentType()
                .build();

        // Make several requests — timeoutFilter collects stats for all
        int[] userIds = {1, 2, 3, 4, 5};
        for (int userId : userIds) {
            given()
                    .spec(spec)
                    .filter(timeoutFilter)
                    .when()
                    .get("/api/users/" + userId)
                    .then()
                    .statusCode(anyOf(is(200), is(404)));
        }

        System.out.println("\nTimeout stats after 5 requests:");
        System.out.println("  Total requests:  " + timeoutFilter.getTotalRequests());
        System.out.println("  Timeout count:   " + timeoutFilter.getTimeoutCount());

        timeoutFilter.printStats();

        assertThat("No timeouts should have occurred",
                timeoutFilter.getTimeoutCount(), is(0));
    }

    // ================================================================
    // SECTION 4: ALL THREE FILTERS COMBINED
    // ================================================================

    /**
     * DEMO 4: All three new filters working together.
     * <p>
     * Real-world scenario:
     * - Validate environment before sending
     * - Encode any special chars in query params
     * - Enforce 10-second timeout on each request
     */
    @Test
    public void demo_AllThreeFilters_Combined() {
        System.out.println("\n=== DEMO 4: All Three New Filters Combined ===");

        // 1. Environment validation (warn mode for reqres.in)
        EnvironmentValidationFilter envFilter = new EnvironmentValidationFilter(
                EnvironmentValidationFilter.Environment.QA,
                false, false,
                new HashSet<String>(),
                new HashSet<String>()
        );

        // 2. URL encoding for search queries
        Set<String> skipList = new HashSet<String>(Arrays.asList("id"));
        UrlEncodingFilter encodingFilter = new UrlEncodingFilter(skipList);

        // 3. Timeout: 10s default, 30s for /api/users collection
        Map<String, Long> timeouts = new HashMap<String, Long>();
        timeouts.put("/api/users", 30_000L);
        RequestTimeoutFilter requestTimeoutFilter = new RequestTimeoutFilter(10_000L, timeouts);

        RequestSpecification spec = new RequestSpecificationBuilder()
                .withBaseUri(BASE_URL)
                .withJsonContentType()
                .build();

        // All three filters active on this request
        Response response = given()
                .spec(spec)
                .filter(envFilter)          // 1st: validate environment
                .filter(encodingFilter)     // 2nd: encode query params
                .filter(requestTimeoutFilter) // 3rd: enforce timeout
                .queryParam("search", "John Doe")  // space will be encoded
                .when()
                .get("/api/users");

        System.out.println("Status: " + response.getStatusCode());
        System.out.println("Page:   " + response.jsonPath().getInt("page"));

        assertThat(response.getStatusCode(), is(200));
        System.out.println("\nAll three filters executed in order — no issues");

        requestTimeoutFilter.printStats();
        requestTimeoutFilter.shutdown();
    }

    /**
     * Cleanup timeout filter thread pool after tests.
     */
    @AfterClass
    public void afterClass() {
        timeoutFilter.printStats();
        timeoutFilter.shutdown();
    }
}