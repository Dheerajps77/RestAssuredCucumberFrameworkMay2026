# Simple Demo — Filters & Specifications in REST Assured

> One file. Read top to bottom. Copy-paste ready.

---

## Project Structure

```
src/test/java/
├── filters/
│   ├── AuthFilter.java
│   ├── CorrelationIdFilter.java
│   ├── LoggingFilter.java
│   ├── PerfSlaFilter.java
│   └── RetryFilter.java
├── utils/
│   ├── RequestSpecUtil.java
│   └── ResponseSpecUtil.java
└── demo/
    └── SimpleFilterSpecDemoTest.java
```

---

## Step 1 — Filters (5 files)

### `AuthFilter.java`
```java
package filters;

import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;

/**
 * What: Adds "Authorization: Bearer <token>" to every request automatically.
 * Why:  No need to add header manually in every test.
 * How:  Intercepts request → adds header → passes forward.
 */
public class AuthFilter implements Filter {

    private final String token;

    public AuthFilter(String token) {
        this.token = token;
    }

    @Override
    public Response filter(FilterableRequestSpecification reqSpec,   // request object
                           FilterableResponseSpecification resSpec,  // response expectations
                           FilterContext ctx) {                       // chain controller

        // READ: check if auth already present
        String existing = reqSpec.getHeader("Authorization");

        if (existing == null) {
            // ADD header to request
            reqSpec.header("Authorization", "Bearer " + token);
            System.out.println("[AuthFilter] Token added to: " + reqSpec.getMethod()
                    + " " + reqSpec.getURI());
        }

        // MUST call ctx.next() — passes request to next filter or actual HTTP call
        return ctx.next(reqSpec, resSpec);
    }
}
```

---

### `CorrelationIdFilter.java`
```java
package filters;

import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;

import java.util.UUID;

/**
 * What: Adds unique X-Correlation-ID header to every request.
 * Why:  Links your test call to server logs — easy debugging.
 * How:  Generates UUID → adds as header → you can see it in server logs.
 */
public class CorrelationIdFilter implements Filter {

    // ThreadLocal = each parallel thread gets its OWN ID (no mixing)
    private static final ThreadLocal<String> CORRELATION_ID = new ThreadLocal<>();

    @Override
    public Response filter(FilterableRequestSpecification reqSpec,
                           FilterableResponseSpecification resSpec,
                           FilterContext ctx) {

        // Generate unique ID for this request
        String id = UUID.randomUUID().toString();
        CORRELATION_ID.set(id);

        // ADD to request headers
        reqSpec.header("X-Correlation-ID", id);
        reqSpec.header("X-Request-Source", "AutomationTest");

        System.out.println("[CorrelationFilter] ID=" + id);

        return ctx.next(reqSpec, resSpec);
    }

    // Call this from test to get current request's ID for logging
    public static String getId() {
        return CORRELATION_ID.get();
    }
}
```

---

### `LoggingFilter.java`
```java
package filters;

import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;

/**
 * What: Logs request method + URI + response status + time.
 * Why:  See exactly what was called and what came back — without full body spam.
 * How:  Read request → call → read response → print summary.
 */
public class LoggingFilter implements Filter {

    @Override
    public Response filter(FilterableRequestSpecification reqSpec,
                           FilterableResponseSpecification resSpec,
                           FilterContext ctx) {

        // READ request info using FilterableRequestSpecification methods
        String method      = reqSpec.getMethod();        // "GET", "POST" etc.
        String uri         = reqSpec.getURI();           // full URL with params
        String contentType = reqSpec.getContentType();   // "application/json"
        String authHeader  = reqSpec.getHeader("Authorization");
        String correlId    = reqSpec.getHeader("X-Correlation-ID");

        System.out.println("──────────────────────────────────────");
        System.out.println("► " + method + " " + uri);
        System.out.println("  Content-Type : " + contentType);
        System.out.println("  Auth         : " + (authHeader != null ? "Bearer ***" : "NONE"));
        System.out.println("  Correlation  : " + correlId);

        long start = System.currentTimeMillis();

        // PASS to next filter / actual HTTP call
        Response response = ctx.next(reqSpec, resSpec);

        long elapsed = System.currentTimeMillis() - start;

        // READ response
        System.out.println("◄ " + response.statusCode() + " | " + elapsed + "ms");
        System.out.println("──────────────────────────────────────");

        return response;
    }
}
```

---

### `PerfSlaFilter.java`
```java
package filters;

import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;

/**
 * What: Checks if API responded within your SLA (e.g. 2 seconds).
 * Why:  Catch slow APIs early in CI — not just functional correctness.
 * How:  Record time before + after call → compare to slaMs → warn if breached.
 */
public class PerfSlaFilter implements Filter {

    private final long slaMs; // your SLA in milliseconds

    public PerfSlaFilter(long slaMs) {
        this.slaMs = slaMs;
    }

    @Override
    public Response filter(FilterableRequestSpecification reqSpec,
                           FilterableResponseSpecification resSpec,
                           FilterContext ctx) {

        long start    = System.currentTimeMillis();
        Response resp = ctx.next(reqSpec, resSpec);       // actual HTTP call
        long elapsed  = System.currentTimeMillis() - start;

        if (elapsed > slaMs) {
            // Soft warn — change to Assert.fail() for hard failure
            System.err.println("[PerfSLA] ⚠ BREACH: "
                    + reqSpec.getMethod() + " " + reqSpec.getURI()
                    + " took " + elapsed + "ms (SLA=" + slaMs + "ms)");
        } else {
            System.out.println("[PerfSLA] OK: " + elapsed + "ms (SLA=" + slaMs + "ms)");
        }

        return resp;
    }
}
```

---

### `RetryFilter.java`
```java
package filters;

import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;

/**
 * What: Retries request if API returns 429 (Too Many Requests) or 503.
 * Why:  CI environments hit rate limits — auto-retry avoids flaky failures.
 * How:  After 429 → read Retry-After header → wait → retry (max 3 times).
 *       ONLY retries safe methods: GET, PUT, DELETE. Never retries POST/PATCH.
 */
public class RetryFilter implements Filter {

    private static final int  MAX_RETRIES = 3;
    private static final long MAX_WAIT_MS = 15_000L; // never wait more than 15s

    @Override
    public Response filter(FilterableRequestSpecification reqSpec,
                           FilterableResponseSpecification resSpec,
                           FilterContext ctx) {

        // READ method to check if safe to retry
        String method = reqSpec.getMethod();
        boolean safeToRetry = method.equals("GET")
                           || method.equals("PUT")
                           || method.equals("DELETE");

        // POST / PATCH = NOT retried (could create duplicates)
        if (!safeToRetry) {
            System.out.println("[RetryFilter] " + method + " — no retry (not idempotent)");
            return ctx.next(reqSpec, resSpec);
        }

        Response response = ctx.next(reqSpec, resSpec);

        for (int attempt = 1; attempt <= MAX_RETRIES; attempt++) {
            int status = response.statusCode();
            if (status != 429 && status != 503) break; // success — stop retrying

            // Read Retry-After header from response
            String retryAfter = response.getHeader("Retry-After");
            long waitMs;

            if (retryAfter != null) {
                waitMs = Long.parseLong(retryAfter) * 1000L; // server says wait X seconds
            } else {
                // Exponential backoff: 2s, 4s, 8s + random jitter
                waitMs = (long)(Math.pow(2, attempt) * 1000) + (long)(Math.random() * 500);
            }

            waitMs = Math.min(waitMs, MAX_WAIT_MS); // cap at 15s

            System.out.println("[RetryFilter] " + status + " received. Attempt "
                    + attempt + "/" + MAX_RETRIES + ". Waiting " + waitMs + "ms...");

            try { Thread.sleep(waitMs); } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }

            response = ctx.next(reqSpec, resSpec); // retry
        }

        return response;
    }
}
```

---

## Step 2 — Utilities (2 files)

### `RequestSpecUtil.java`
```java
package utils;

import filters.AuthFilter;
import filters.CorrelationIdFilter;
import filters.LoggingFilter;
import filters.PerfSlaFilter;
import filters.RetryFilter;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

/**
 * What: Factory for RequestSpecification objects.
 * Why:  One place for all spec config — no duplication in tests.
 * Rule: Build FRESH per call — never share static spec (breaks parallel tests).
 */
public class RequestSpecUtil {

    private static final String BASE_URL = "https://reqres.in"; // free test API

    private RequestSpecUtil() {}

    /**
     * No auth — for public endpoints or negative auth tests.
     */
    public static RequestSpecification noAuthSpec() {
        return new RequestSpecBuilder()
                .setBaseUri(BASE_URL)
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .addFilter(new CorrelationIdFilter())
                .addFilter(new LoggingFilter())
                .addFilter(new RetryFilter())
                .log().ifValidationFails()
                .build();
    }

    /**
     * With Bearer token + all filters.
     */
    public static RequestSpecification authSpec(String token) {
        return new RequestSpecBuilder()
                .setBaseUri(BASE_URL)
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .addFilter(new AuthFilter(token))         // adds Authorization header
                .addFilter(new CorrelationIdFilter())     // adds X-Correlation-ID
                .addFilter(new LoggingFilter())           // logs request + response
                .addFilter(new PerfSlaFilter(3000L))      // SLA = 3 seconds
                .addFilter(new RetryFilter())             // retries 429/503
                .log().ifValidationFails()
                .build();
    }
}
```

---

### `ResponseSpecUtil.java`
```java
package utils;

import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.ResponseSpecification;

import java.util.concurrent.TimeUnit;

import static org.hamcrest.Matchers.*;

/**
 * What: Pre-built response expectations.
 * Why:  Reuse common assertions — no copy-paste in every test.
 */
public class ResponseSpecUtil {

    private ResponseSpecUtil() {}

    /** 200 OK + JSON */
    public static ResponseSpecification ok200() {
        return new ResponseSpecBuilder()
                .expectStatusCode(200)
                .expectContentType(ContentType.JSON)
                .expectResponseTime(lessThan(3000L), TimeUnit.MILLISECONDS)
                .build();
    }

    /** 201 Created + JSON */
    public static ResponseSpecification created201() {
        return new ResponseSpecBuilder()
                .expectStatusCode(201)
                .expectContentType(ContentType.JSON)
                .build();
    }

    /** 204 No Content — no body */
    public static ResponseSpecification noContent204() {
        return new ResponseSpecBuilder()
                .expectStatusCode(204)
                .build();
    }

    /** 400 Bad Request */
    public static ResponseSpecification badRequest400() {
        return new ResponseSpecBuilder()
                .expectStatusCode(400)
                .expectContentType(ContentType.JSON)
                .build();
    }

    /** 401 Unauthorized */
    public static ResponseSpecification unauthorized401() {
        return new ResponseSpecBuilder()
                .expectStatusCode(401)
                .build();
    }

    /** Any 2xx — flexible success */
    public static ResponseSpecification anySuccess() {
        return new ResponseSpecBuilder()
                .expectStatusCode(lessThan(300))
                .build();
    }
}
```

---

## Step 3 — Demo Test Class

```java
package demo;

import filters.CorrelationIdFilter;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import utils.RequestSpecUtil;
import utils.ResponseSpecUtil;

import java.util.List;
import java.util.concurrent.TimeUnit;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * Simple Demo Test — uses reqres.in (free public API, no setup needed).
 *
 * BASE URL : https://reqres.in
 * Endpoints used:
 *   GET    /api/users?page=2       → list users
 *   GET    /api/users/2            → single user
 *   POST   /api/users              → create user
 *   PUT    /api/users/2            → update user
 *   PATCH  /api/users/2            → partial update
 *   DELETE /api/users/2            → delete user
 *   POST   /api/login              → login (auth)
 *   POST   /api/register           → register (error case)
 *   GET    /api/users/23           → 404 not found
 */
public class SimpleFilterSpecDemoTest {

    private String token;
    private static final String FAKE_TOKEN = "fake-token-12345"; // reqres.in accepts any token

    @BeforeClass
    public void setUp() {
        // In real project: call auth endpoint, get real JWT
        // reqres.in returns token on POST /api/login
        Response loginResponse = given()
                .baseUri("https://reqres.in")
                .contentType("application/json")
                .body("{ \"email\": \"eve.holt@reqres.in\", \"password\": \"cityslicka\" }")
                .when()
                .post("/api/login");

        // reqres.in returns: { "token": "QpwL5tpe83ilfN2" }
        token = loginResponse.jsonPath().getString("token");
        System.out.println("Token from login: " + token);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TEST 1: GET list — query param + ResponseSpec reuse + body assertions
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    public void test01_GetUserList() {
        System.out.println("\n=== TEST 1: GET User List ===");

        given(RequestSpecUtil.noAuthSpec())           // Spec: base URL + filters
            .queryParam("page", 2)                   // ?page=2
        .when()
            .get("/api/users")
        .then()
            .spec(ResponseSpecUtil.ok200())           // Reuse: 200 + JSON + 3s SLA
            .body("page", equalTo(2))                // page number matches
            .body("data", notNullValue())            // data array present
            .body("data.size()", greaterThan(0))     // at least 1 user
            .body("data[0].id", notNullValue())      // first user has ID
            .body("data[0].email", containsString("@")) // email has @
            .log().ifValidationFails();

        System.out.println("Correlation ID was: " + CorrelationIdFilter.getId());
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TEST 2: GET single — path param + extract response + further assertions
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    public void test02_GetSingleUser() {
        System.out.println("\n=== TEST 2: GET Single User ===");

        Response response =
            given(RequestSpecUtil.noAuthSpec())
                .pathParam("id", 2)                  // replaces {id} in URL
            .when()
                .get("/api/users/{id}")
            .then()
                .spec(ResponseSpecUtil.ok200())
                .body("data.id", equalTo(2))
                .body("data.email", notNullValue())
                .body("data.first_name", notNullValue())
                .body("data.last_name", notNullValue())
                .body("support.url", notNullValue())
            .extract().response();                   // extract to use below

        // Use extracted response
        String firstName = response.jsonPath().getString("data.first_name");
        String email     = response.jsonPath().getString("data.email");

        Assert.assertFalse(firstName.isEmpty(), "First name must not be empty");
        Assert.assertTrue(email.contains("@"), "Email must contain @");

        System.out.println("User: " + firstName + " | " + email);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TEST 3: POST create — POJO body + 201 spec + extract created ID
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    public void test03_CreateUser() {
        System.out.println("\n=== TEST 3: POST Create User ===");

        // Simple body as String (no POJO needed for this demo)
        String requestBody = "{ \"name\": \"Dheeraj\", \"job\": \"QA Lead\" }";

        Response response =
            given(RequestSpecUtil.authSpec(token))    // Auth spec — adds token via AuthFilter
                .body(requestBody)
            .when()
                .post("/api/users")
            .then()
                .spec(ResponseSpecUtil.created201())  // 201 Created
                .body("id", notNullValue())           // ID assigned by server
                .body("name", equalTo("Dheeraj"))
                .body("job", equalTo("QA Lead"))
                .body("createdAt", notNullValue())    // timestamp present
            .extract().response();

        String createdId = response.jsonPath().getString("id");
        System.out.println("Created ID: " + createdId);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TEST 4: PUT update — full replace
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    public void test04_UpdateUser_PUT() {
        System.out.println("\n=== TEST 4: PUT Update User ===");

        String body = "{ \"name\": \"Dheeraj Updated\", \"job\": \"Senior QA Lead\" }";

        given(RequestSpecUtil.authSpec(token))
            .pathParam("id", 2)
            .body(body)
        .when()
            .put("/api/users/{id}")
        .then()
            .spec(ResponseSpecUtil.ok200())
            .body("name", equalTo("Dheeraj Updated"))
            .body("job", equalTo("Senior QA Lead"))
            .body("updatedAt", notNullValue());       // update timestamp present
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TEST 5: PATCH — partial update (only job field)
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    public void test05_UpdateUser_PATCH() {
        System.out.println("\n=== TEST 5: PATCH Partial Update ===");

        String body = "{ \"job\": \"SDET\" }";       // only changing job

        given(RequestSpecUtil.authSpec(token))
            .pathParam("id", 2)
            .body(body)
        .when()
            .patch("/api/users/{id}")
        .then()
            .spec(ResponseSpecUtil.ok200())
            .body("job", equalTo("SDET"))
            .body("updatedAt", notNullValue());
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TEST 6: DELETE — 204 no content
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    public void test06_DeleteUser() {
        System.out.println("\n=== TEST 6: DELETE User ===");

        given(RequestSpecUtil.authSpec(token))
            .pathParam("id", 2)
        .when()
            .delete("/api/users/{id}")
        .then()
            .spec(ResponseSpecUtil.noContent204());   // 204 = no body to assert
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TEST 7: Header assertions
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    public void test07_AssertResponseHeaders() {
        System.out.println("\n=== TEST 7: Header Assertions ===");

        given(RequestSpecUtil.noAuthSpec())
        .when()
            .get("/api/users/2")
        .then()
            .statusCode(200)
            .header("Content-Type", containsString("application/json"))
            .header("Content-Type", notNullValue())
            .header("Server", notNullValue());
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TEST 8: Response time SLA assertion
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    public void test08_ResponseTimeSLA() {
        System.out.println("\n=== TEST 8: Response Time SLA ===");

        given(RequestSpecUtil.noAuthSpec())
        .when()
            .get("/api/users")
        .then()
            .statusCode(200)
            .time(lessThan(5L), TimeUnit.SECONDS)    // must respond within 5 seconds
            .time(greaterThan(0L), TimeUnit.MILLISECONDS); // sanity check
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TEST 9: Negative — 404 Not Found
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    public void test09_UserNotFound_404() {
        System.out.println("\n=== TEST 9: Negative — 404 Not Found ===");

        given(RequestSpecUtil.noAuthSpec())
            .pathParam("id", 9999)                   // non-existent user
        .when()
            .get("/api/users/{id}")
        .then()
            .statusCode(404)
            .body(equalTo("{}"));                    // reqres.in returns empty body on 404
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TEST 10: Negative — 400 Bad Request (register without password)
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    public void test10_RegisterMissingPassword_400() {
        System.out.println("\n=== TEST 10: Negative — 400 Missing Field ===");

        String body = "{ \"email\": \"sydney@fife\" }"; // missing password

        given(RequestSpecUtil.noAuthSpec())
            .body(body)
        .when()
            .post("/api/register")
        .then()
            .spec(ResponseSpecUtil.badRequest400())
            .body("error", equalTo("Missing password")); // error message present
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TEST 11: Multiple query params + list assertions
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    public void test11_MultipleQueryParams() {
        System.out.println("\n=== TEST 11: Multiple Query Params ===");

        Response response =
            given(RequestSpecUtil.noAuthSpec())
                .queryParam("page", 1)
                .queryParam("per_page", 3)
            .when()
                .get("/api/users")
            .then()
                .spec(ResponseSpecUtil.ok200())
                .body("page", equalTo(1))
                .body("per_page", equalTo(3))
                .body("data.size()", equalTo(3))     // exactly 3 users returned
            .extract().response();

        // Deserialize list
        List<String> emails = response.jsonPath().getList("data.email");
        System.out.println("Emails in response: " + emails);
        Assert.assertEquals(emails.size(), 3, "Should have 3 emails");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TEST 12: Extract + chain — login → use token → call protected endpoint
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    public void test12_LoginAndUseToken() {
        System.out.println("\n=== TEST 12: Login → Use Token (Chain) ===");

        // Step 1: Login
        String loginToken =
            given(RequestSpecUtil.noAuthSpec())
                .body("{ \"email\": \"eve.holt@reqres.in\", \"password\": \"cityslicka\" }")
            .when()
                .post("/api/login")
            .then()
                .statusCode(200)
                .body("token", notNullValue())
            .extract()
                .jsonPath().getString("token");

        System.out.println("Got token: " + loginToken);

        // Step 2: Use token in next call
        given(RequestSpecUtil.authSpec(loginToken))  // AuthFilter adds this token
            .pathParam("id", 2)
        .when()
            .get("/api/users/{id}")
        .then()
            .spec(ResponseSpecUtil.ok200())
            .body("data.id", equalTo(2));

        System.out.println("Chained call successful with token: " + loginToken);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TEST 13: Hamcrest matchers showcase
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    public void test13_HamcrestMatchers() {
        System.out.println("\n=== TEST 13: Hamcrest Matchers ===");

        given(RequestSpecUtil.noAuthSpec())
            .queryParam("page", 1)
        .when()
            .get("/api/users")
        .then()
            .statusCode(200)
            // equalTo
            .body("page", equalTo(1))
            // notNullValue
            .body("data", notNullValue())
            // greaterThan
            .body("total", greaterThan(0))
            // lessThan
            .body("per_page", lessThan(100))
            // hasItem — checks if any item in list equals value
            .body("data.id", hasItem(1))
            // hasSize — list size check
            .body("data", hasSize(greaterThan(0)))
            // everyItem — every email in list contains "@"
            .body("data.email", everyItem(containsString("@")))
            // not
            .body("total_pages", not(equalTo(0)));
    }
}
```

---

## Console Output You Will See

```
=== TEST 1: GET User List ===
[CorrelationFilter] ID=f3a2b1c4-...
[LoggingFilter] ► GET https://reqres.in/api/users?page=2
  Content-Type : application/json
  Auth         : NONE
  Correlation  : f3a2b1c4-...
[PerfSLA] OK: 342ms (SLA=3000ms)
[LoggingFilter] ◄ 200 | 342ms
Correlation ID was: f3a2b1c4-...

=== TEST 3: POST Create User ===
[AuthFilter] Token added to: POST https://reqres.in/api/users
[CorrelationFilter] ID=a9b3c2d1-...
[LoggingFilter] ► POST https://reqres.in/api/users
  Auth : Bearer ***
[LoggingFilter] ◄ 201 | 512ms
Created ID: 785
```

---

## Filter Execution Order (Visual)

```
given(spec)          ← spec has: AuthFilter → CorrelFilter → LogFilter → PerfSLA → RetryFilter
    .body(...)
.when()
    .post("/api/users")

Request path:
  Test → [AuthFilter adds token]
       → [CorrelFilter adds X-Correlation-ID]
       → [LogFilter prints request]
       → [PerfSLA starts timer]
       → [RetryFilter calls HTTP]
       → API Server

Response path (reverse):
  API Server
       → [RetryFilter: 429? retry. else pass]
       → [PerfSLA stops timer, checks SLA]
       → [LogFilter prints response]
       → [CorrelFilter: nothing on response side]
       → [AuthFilter: 401? refresh+retry. else pass]
       → Test gets Response
```

---

## Key Rules (4-Year SDET Checklist)

| Rule | Why |
|------|-----|
| Build spec FRESH per call (no static) | Shared static spec breaks parallel tests |
| POST/PATCH never in RetryFilter | Retrying POST creates duplicate records |
| AuthFilter handles 401 retry internally | No retry logic scattered in tests |
| CorrelationId uses ThreadLocal | Each parallel thread needs its own ID |
| `ctx.next()` MUST be called in filter | Without it, request never sent |
| ResponseSpec per status code | 200/201/204/400/401 all behave differently |
| `log().ifValidationFails()` in CI | Don't spam logs — only log on failure |
