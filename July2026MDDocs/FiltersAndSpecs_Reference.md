# Specifications & Filters — Complete Reference Guide
## REST Assured + Cucumber Framework | `com.automation`

---

## TABLE OF CONTENTS

1. [What Are Specifications?](#1-what-are-specifications)
2. [What Are Filters?](#2-what-are-filters)
3. [Filter Execution Order](#3-filter-execution-order)
4. [Package Structure](#4-package-structure)
5. [RequestSpecificationBuilder](#5-requestspecificationbuilder)
6. [ResponseSpecificationBuilder](#6-responsespecificationbuilder)
7. [AuthenticationFilter](#7-authenticationfilter)
8. [RequestLoggingFilter](#8-requestloggingfilter)
9. [ResponseLoggingFilter](#9-responseloggingfilter)
10. [RetryFilter](#10-retryfilter)
11. [RateLimitFilter](#11-ratelimitfilter)
12. [ResponseTimeFilter](#12-responsetimefilter)
13. [CorrelationIdFilter](#13-correlationidfilter)
14. [HeaderModificationFilter](#14-headermodificationfilter)
15. [SensitiveDataMaskingFilter](#15-sensitivedatamaskingfilter)
16. [RefreshTokenFilter](#16-refreshtokenfilter)
17. [Enterprise Combined Usage](#17-enterprise-combined-usage)
18. [Interview Questions & Answers](#18-interview-questions--answers)
19. [Common Mistakes](#19-common-mistakes)

---

# 1. WHAT ARE SPECIFICATIONS?

A **Specification** in REST Assured is a reusable configuration object.

Instead of writing this in every test:

```java
// WITHOUT spec — repeated in every test (BAD)
given()
    .baseUri("https://api.company.com")
    .header("Content-Type", "application/json")
    .header("Authorization", "Bearer " + token)
    .header("X-App-Version", "2.0")
    .when()
    .get("/users")
    .then()
    .statusCode(200)
    .contentType("application/json");
```

You write it ONCE in a spec, reuse everywhere:

```java
// WITH spec — configured once (GOOD)
RequestSpecification  reqSpec  = new RequestSpecificationBuilder()
    .withBaseUri("https://api.company.com")
    .withJsonContentType()
    .withBearerToken(token)
    .build();

ResponseSpecification resSpec = ResponseSpecificationBuilder.success200();

// Every test becomes 3 lines
given().spec(reqSpec).when().get("/users").then().spec(resSpec);
```

### Two Types of Specs

| Spec                    | Controls                                        | Built With                     |
|-------------------------|-------------------------------------------------|--------------------------------|
| `RequestSpecification`  | Base URI, headers, auth, params, filters        | `RequestSpecificationBuilder`  |
| `ResponseSpecification` | Status code, content type, SLA, body assertions | `ResponseSpecificationBuilder` |

---

# 2. WHAT ARE FILTERS?

A **Filter** intercepts every request or response and adds cross-cutting behavior.

Think of filters like airport security checkpoints — every person (request) goes through them in order before boarding (reaching the server).

```
Test Code
    ↓
[ AuthenticationFilter ]    ← adds Bearer token
    ↓
[ CorrelationIdFilter ]     ← adds X-Correlation-ID header
    ↓
[ RateLimitFilter ]         ← waits if sending too fast
    ↓
[ RequestLoggingFilter ]    ← logs request details
    ↓
    HTTP REQUEST SENT ───────────────────────► Server
                                                  │
    HTTP RESPONSE RECEIVED ◄─────────────────────┘
    ↓
[ ResponseLoggingFilter ]   ← logs response details
    ↓
[ ResponseTimeFilter ]      ← checks SLA, records stats
    ↓
Test Assertions (.then().statusCode(200)...)
```

### REST Assured Filter Interface

Every filter implements this one method:

```java
public interface Filter {
    Response filter(FilterableRequestSpecification  requestSpec,   // mutable request
                    FilterableResponseSpecification responseSpec,  // mutable response expectations
                    FilterContext                   ctx);          // call ctx.next() to continue chain
}
```

**Key rule:** Always call `ctx.next(requestSpec, responseSpec)` inside your filter — otherwise the request is never sent!

---

# 3. FILTER EXECUTION ORDER

Filters execute in the ORDER they are added to the spec.

```java
builder
    .addFilter(new AuthenticationFilter(token))    // 1st — runs first (pre-request)
    .addFilter(new CorrelationIdFilter())          // 2nd
    .addFilter(new RequestLoggingFilter())         // 3rd
    .addFilter(new RetryFilter(3));               // 4th — runs last (wraps ctx.next in loop)
```

**Important:** Post-request logic (after `ctx.next()`) runs in REVERSE order:

```
Pre-request:  Auth → Correlation → Logging → Retry → [REQUEST] →
Post-request: [RESPONSE] → Retry (checks if retry needed) → Logging (logs response) → ...
```

### Recommended Order

| Position   | Filter                       | Reason                                                         |
|------------|------------------------------|----------------------------------------------------------------|
| 1st        | `AuthenticationFilter`       | Token must be set before logging (so logging sees auth header) |
| 2nd        | `CorrelationIdFilter`        | ID must be set before logging                                  |
| 3rd        | `HeaderModificationFilter`   | Custom headers set before logging                              |
| 4th        | `RateLimitFilter`            | Throttle before logging (avoid logging when waiting)           |
| 5th        | `RequestLoggingFilter`       | Log final request with all headers set                         |
| 6th        | `RetryFilter`                | Outermost — wraps entire send+receive in retry loop            |
| 7th        | `ResponseLoggingFilter`      | Logs response (inside RetryFilter's loop)                      |
| 8th        | `ResponseTimeFilter`         | Times each attempt (inside RetryFilter's loop)                 |
| 9th        | `SensitiveDataMaskingFilter` | Applied at logging time                                        |
| 10th       | `RefreshTokenFilter`         | Outermost — catches 401, refreshes, retries everything         |

---

# 4. PACKAGE STRUCTURE

```
src/main/java/com/automation/
├── specifications/
│   ├── RequestSpecificationBuilder.java      ← NEW (enhanced)
│   ├── ResponseSpecificationBuilder.java     ← NEW (enhanced)
│   └── RequestSpecificationManager.java      ← EXISTING
│
└── filters/
    ├── AuthenticationFilter.java             ← NEW
    ├── RequestLoggingFilter.java             ← NEW
    ├── ResponseLoggingFilter.java            ← NEW
    ├── RetryFilter.java                      ← NEW
    ├── RateLimitFilter.java                  ← NEW
    ├── ResponseTimeFilter.java               ← NEW
    ├── CorrelationIdFilter.java              ← NEW
    ├── HeaderModificationFilter.java         ← NEW
    ├── SensitiveDataMaskingFilter.java       ← NEW
    ├── RefreshTokenFilter.java               ← NEW
    └── HeaderMaskingFilter.java              ← EXISTING (kept)

src/test/java/com/automation/demo/
└── FiltersAndSpecsDemo.java                  ← NEW (demo tests)
```

---

# 5. REQUESTSPECIFICATIONBUILDER

**File:** `com/automation/specifications/RequestSpecificationBuilder.java`
**Approx. Lines:** 200

### What It Does
Single place to build all outgoing request configuration. Wraps REST Assured's `RequestSpecBuilder` with project-specific defaults and filter integration.

### Methods Reference

| Method                                 | Parameters                  | What It Does                                  |
|----------------------------------------|-----------------------------|-----------------------------------------------|
| `withBaseUri(String)`                  | `"https://api.company.com"` | Set base URL for all requests                 |
| `withBasePath(String)`                 | `"/api/v1"`                 | Set path prefix (appended to base URI)        |
| `withJsonContentType()`                | —                           | Set Content-Type + Accept to application/json |
| `withContentType(ContentType)`         | `ContentType.XML`           | Set custom content type                       |
| `withHeader(String, String)`           | `"X-App", "v2"`             | Add single header                             |
| `withHeaders(Map)`                     | `Map<String,String>`        | Add multiple headers at once                  |
| `withBearerToken(String)`              | `"eyJhbGci..."`             | Add `Authorization: Bearer <token>`           |
| `withBasicAuth(String, String)`        | `"user", "pass"`            | Add `Authorization: Basic <base64>`           |
| `withApiKey(String, String)`           | `"X-API-Key", "abc"`        | Add API key header                            |
| `withQueryParam(String, Object)`       | `"page", 2`                 | Add URL query parameter                       |
| `withPathParam(String, Object)`        | `"id", 101`                 | Add path parameter for `{id}` placeholder     |
| `withCookie(String, String)`           | `"session", "xyz"`          | Add cookie                                    |
| `withLogging()`                        | —                           | Add Request + Response logging filters        |
| `withCorrelationId()`                  | —                           | Add CorrelationIdFilter                       |
| `withRetry(int)`                       | `3`                         | Add RetryFilter with max retries              |
| `withAuthFilter(AuthenticationFilter)` | —                           | Add custom AuthenticationFilter               |
| `withConnectTimeout(int)`              | `5000`                      | Set connection timeout in ms                  |
| `withReadTimeout(int)`                 | `30000`                     | Set read timeout in ms                        |
| `withRelaxedSSL()`                     | —                           | Disable SSL cert validation (test env only!)  |
| `build()`                              | —                           | Build and return `RequestSpecification`       |

### Usage Examples

```java
// Simple GET spec
RequestSpecification getSpec = new RequestSpecificationBuilder()
    .withBaseUri("https://reqres.in")
    .withJsonContentType()
    .build();

// Full enterprise spec
RequestSpecification fullSpec = new RequestSpecificationBuilder()
    .withBaseUri(ConfigReader.getInstance(Environment.QA).getBaseUri())
    .withBasePath("/api/v2")
    .withJsonContentType()
    .withBearerToken(TokenManager.getInstance().getBearerToken())
    .withHeader("X-App-Version", "3.0.0")
    .withLogging()
    .withCorrelationId()
    .withRetry(3)
    .withConnectTimeout(10_000)
    .withReadTimeout(30_000)
    .build();

// Reuse in tests
given().spec(fullSpec).when().get("/users").then().statusCode(200);
given().spec(fullSpec).when().get("/orders").then().statusCode(200);
```

### Design Pattern
**Builder Pattern** — method chaining (each method returns `this`).
Each `withXxx()` call configures one aspect; `build()` produces the final object.

---

# 6. RESPONSESPECIFICATIONBUILDER

**File:** `com/automation/specifications/ResponseSpecificationBuilder.java`
**Approx. Lines:** 200

### What It Does
Defines what a VALID response looks like. REST Assured automatically validates every response against it — if any expectation fails, the test fails immediately.

### Methods Reference

| Method                          | Parameters                    | What It Validates                |
|---------------------------------|-------------------------------|----------------------------------|
| `withStatusCode(int)`           | `200`                         | Exact status code match          |
| `withAnyStatusCode(int...)`     | `200, 201`                    | Status code is one of the list   |
| `withSuccessStatusCode()`       | —                             | Status is in 200–299 range       |
| `withContentType(ContentType)`  | `ContentType.JSON`            | Exact content type               |
| `withJsonContentType()`         | —                             | Content-Type is application/json |
| `withResponseTimeSLA(long)`     | `2000`                        | Response time < 2000ms           |
| `withBody(String, Matcher)`     | `"data.id", notNullValue()`   | JSONPath + Hamcrest matcher      |
| `withBodyField(String, String)` | `"status", "active"`          | JSONPath field equals string     |
| `withBodyFieldExists(String)`   | `"data"`                      | JSONPath field is not null       |
| `withHeader(String)`            | `"Content-Type"`              | Header exists (any value)        |
| `withHeader(String, String)`    | `"Cache-Control", "no-cache"` | Header equals specific value     |
| `build()`                       | —                             | Build `ResponseSpecification`    |

### Static Factory Methods (Pre-built Specs)

```java
ResponseSpecificationBuilder.success200()         // 200 + JSON
ResponseSpecificationBuilder.created201()         // 201 + JSON
ResponseSpecificationBuilder.noContent204()       // 204 (no body)
ResponseSpecificationBuilder.badRequest400()      // 400 + JSON
ResponseSpecificationBuilder.unauthorized401()    // 401
ResponseSpecificationBuilder.forbidden403()       // 403
ResponseSpecificationBuilder.notFound404()        // 404 + JSON
ResponseSpecificationBuilder.unprocessable422()   // 422 + JSON
ResponseSpecificationBuilder.serverError500()     // 500 + JSON
ResponseSpecificationBuilder.successWithSLA(2000) // 200 + JSON + < 2s
```

### Usage Examples

```java
// Option 1: Pre-built factory — simplest
given().spec(req).when().get("/users/1").then()
    .spec(ResponseSpecificationBuilder.success200());

// Option 2: Custom spec for specific endpoint
ResponseSpecification userSpec = new ResponseSpecificationBuilder()
    .withStatusCode(200)
    .withJsonContentType()
    .withResponseTimeSLA(1000)            // must respond in 1 second
    .withBodyFieldExists("data.id")       // id must exist
    .withBodyField("data.email", "janet.weaver@reqres.in")
    .withHeader("Content-Type")           // header must be present
    .build();

given().spec(req).when().get("/users/2").then().spec(userSpec);

// Option 3: Inline for one-off assertions
given().spec(req).when().get("/users/1").then()
    .statusCode(200)
    .spec(new ResponseSpecificationBuilder()
        .withResponseTimeSLA(3000)
        .build());
```

---

# 7. AUTHENTICATIONFILTER

**File:** `com/automation/filters/AuthenticationFilter.java`
**Approx. Lines:** 150

### What It Does
Automatically injects authentication headers into every request. Supports Bearer token, Basic auth, and API Key.

### When To Use vs Manual Auth

| Approach                         | When to Use                                                |
|----------------------------------|------------------------------------------------------------|
| `AuthenticationFilter`           | All tests in suite use same auth. Add once to shared spec. |
| Manual `.withBearerToken(token)` | One-off test that needs different auth than shared spec.   |

### Constructors

```java
// Bearer token
new AuthenticationFilter("eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")

// Basic auth (username + password)
new AuthenticationFilter("admin", "password123")

// API Key in custom header
new AuthenticationFilter(AuthType.API_KEY, "X-API-Key", "abc123def456")
```

### What Gets Added to Request

```
BEARER:   Authorization: Bearer eyJhbGci...
BASIC:    Authorization: Basic YWRtaW46cGFzc3dvcmQxMjM=
API_KEY:  X-API-Key: abc123def456
```

### Key Behavior
If `Authorization` or `X-API-Key` header already present in request → filter SKIPS injection (respects manually set auth).

### Usage

```java
// One shared filter instance for entire suite
AuthenticationFilter authFilter = new AuthenticationFilter(token);

RequestSpecification spec = new RequestSpecificationBuilder()
    .withBaseUri(BASE_URL)
    .withAuthFilter(authFilter)  // token injected in every request
    .build();

// All tests use this spec — never need to set auth manually
given().spec(spec).when().get("/users").then().statusCode(200);
given().spec(spec).when().post("/users").body(body).then().statusCode(201);
```

---

# 8. REQUESTLOGGINGFILTER

**File:** `com/automation/filters/RequestLoggingFilter.java`
**Approx. Lines:** 170

### What It Does
Logs full request details (method, URI, headers, params, body) BEFORE the request is sent. Sensitive headers automatically masked with `***`.

### What Gets Logged

```
======== REQUEST ========
GET        https://api.company.com/users/101
--- Headers ---
  Content-Type: application/json
  Authorization: ***MASKED***          ← masked automatically
  X-Correlation-ID: a1b2c3d4-...
--- Query Params ---
  status = active
--- Body ---
{"name": "John", "role": "admin"}
=========================
```

### Sensitive Headers (Masked by Default)

`Authorization`, `X-API-Key`, `X-Auth-Token`, `Cookie`, `X-CSRF-Token`, `Proxy-Authorization`

Add custom ones: `RequestLoggingFilter.addSensitiveHeader("X-Internal-Key")`

### Constructors

```java
new RequestLoggingFilter()           // log body ON (default)
new RequestLoggingFilter(false)      // skip body logging (file uploads etc.)
```

### Difference from REST Assured Built-in

|           | REST Assured `.log().all()`   | `RequestLoggingFilter`       |
|-----------|-------------------------------|------------------------------|
| Scope     | One request only              | ALL requests via spec        |
| Placement | Chain on `given()`            | Add to spec once             |
| Masking   | No masking                    | Auto-masks sensitive headers |

---

# 9. RESPONSELOGGINGFILTER

**File:** `com/automation/filters/ResponseLoggingFilter.java`
**Approx. Lines:** 180

### What It Does
Logs response details (status, headers, body, time) AFTER receiving from server. Log level auto-selects: INFO for 2xx, WARN for 4xx, ERROR for 5xx.

### What Gets Logged

```
======== RESPONSE ========
Status  : 200 (SUCCESS)
For     : GET https://api.company.com/users/1
Time    : 142 ms
--- Headers ---
  Content-Type: application/json; charset=utf-8
  Set-Cookie: ***MASKED***            ← masked automatically
--- Body ---
{"data": {"id": 1, "email": "george@reqres.in"}}
==========================
```

### Constructors

```java
new ResponseLoggingFilter()             // always log all responses
new ResponseLoggingFilter(true)         // only log 4xx/5xx responses
new ResponseLoggingFilter(true, 500)    // failure-only, body max 500 chars
```

### Usage Pattern
Add AFTER `RequestLoggingFilter` in filter chain:

```java
builder
    .addFilter(new RequestLoggingFilter())   // logs before send
    .addFilter(new ResponseLoggingFilter()); // logs after receive
```

Or use convenience shortcut: `.withLogging()` adds both automatically.

---

# 10. RETRYFILTER

**File:** `com/automation/filters/RetryFilter.java`
**Approx. Lines:** 200

### What It Does
Automatically retries requests on transient errors (429, 503, 504) with exponential backoff.

### Retryable vs Non-Retryable Codes

| Code   | Retry?         | Reason                              |
|--------|----------------|-------------------------------------|
| 429    | ✅ Yes          | Rate limit — wait and retry         |
| 503    | ✅ Yes          | Server temporarily overloaded       |
| 504    | ✅ Yes          | Gateway timeout — backend slow      |
| 400    | ❌ No           | Bad request — retrying won't fix it |
| 401    | ❌ No           | Auth issue — need token refresh     |
| 404    | ❌ No           | Resource doesn't exist              |
| 500    | ❌ No (default) | May be permanent error              |

### Exponential Backoff Formula

```
Attempt 1: wait = baseWait × 2^0 = 1000ms
Attempt 2: wait = baseWait × 2^1 = 2000ms
Attempt 3: wait = baseWait × 2^2 = 4000ms
```

If server returns `Retry-After: 30` header → waits 30 seconds (whichever is longer).

### Constructors

```java
new RetryFilter(3)              // 3 retries, 1000ms base wait (default)
new RetryFilter(3, 500L)        // 3 retries, 500ms base wait
new RetryFilter(3, 1000L, new HashSet<>(Arrays.asList(429, 503)))  // custom codes
```

### Usage

```java
// In spec (all requests get retry)
RequestSpecification spec = new RequestSpecificationBuilder()
    .withBaseUri(BASE_URL)
    .withRetry(3)           // max 3 retries
    .build();

// Per-request (only this request gets retry)
RetryFilter retryFilter = new RetryFilter(2);
given().spec(spec).filter(retryFilter).when().get("/users");
```

---

# 11. RATELIMITFILTER

**File:** `com/automation/filters/RateLimitFilter.java`
**Approx. Lines:** 200

### What It Does
Controls how fast tests send requests. Prevents test suite from triggering rate-limiting (429) on the API under test.

### Two-Level Protection

1. **Pre-send throttle** — enforces minimum gap between requests (client-side)
2. **Post-receive** — if 429 received, reads `Retry-After` header and waits

### How Min Gap Is Calculated

```
maxRequests = 10, windowSeconds = 1
minGap = 1000ms / 10 = 100ms between requests
```

### Constructors

```java
new RateLimitFilter(10, 1)       // max 10 req/sec
new RateLimitFilter(5, 1, 3)     // max 5 req/sec, max 3 concurrent requests
```

### Thread Safety
`AtomicInteger` + `AtomicLong` for counters. `Semaphore` for concurrency control.
Safe for parallel test execution.

### Usage

```java
RateLimitFilter rateLimiter = new RateLimitFilter(10, 1); // 10 req/sec

RequestSpecification spec = new RequestSpecificationBuilder()
    .withBaseUri(BASE_URL)
    .build();

// Parallel tests all share same rate limiter — won't exceed 10 req/sec total
given().spec(spec).filter(rateLimiter).when().get("/users");
```

---

# 12. RESPONSETIMEFILTER

**File:** `com/automation/filters/ResponseTimeFilter.java`
**Approx. Lines:** 180

### What It Does
Measures response time for each request. Logs warning if slow, fails test (throws AssertionError) if exceeds hard limit. Collects stats per endpoint.

### Two Thresholds

| Threshold         | Behaviour                         |
|-------------------|-----------------------------------|
| `warnThresholdMs` | Log WARNING — test still PASSES   |
| `failThresholdMs` | Throw AssertionError — test FAILS |

### Constructors

```java
new ResponseTimeFilter(1000, 5000)         // warn >1s, fail >5s
new ResponseTimeFilter(1000, 5000, false)  // warn >1s, log but don't fail >5s
```

### Stats Collection

```java
ResponseTimeFilter.printStats();   // prints table at end of suite
// Output:
// Endpoint                                   Count  Min(ms)  Max(ms)  Avg(ms)
// GET /api/users                                10      142      876      234
// POST /api/users                                5      312     1204      567
```

Call in `@AfterSuite`:

```java
@AfterSuite
public void printPerformanceReport() {
    ResponseTimeFilter.printStats();
    ResponseTimeFilter.clearStats();
}
```

---

# 13. CORRELATIONIDFILTER

**File:** `com/automation/filters/CorrelationIdFilter.java`
**Approx. Lines:** 160

### What It Does
Adds a unique `X-Correlation-ID` UUID header to every request. Stores the ID in ThreadLocal for retrieval after the call.

### Why Correlation ID Matters

```
Test sends:  GET /orders/500  with X-Correlation-ID: a1b2c3d4-e5f6-...

Order Service log:   [a1b2c3d4] Received GET /orders/500
Payment Service log: [a1b2c3d4] Fetching payment for order 500
Inventory log:       [a1b2c3d4] Checking stock...
Notification log:    [a1b2c3d4] Sending confirmation email

→ Search ONE ID across ALL service logs to trace the entire flow
```

### Thread Safety
`ThreadLocal<String>` — each parallel test thread has its own correlation ID. No mixing.

### Usage

```java
// Add to spec
RequestSpecification spec = new RequestSpecificationBuilder()
    .withBaseUri(BASE_URL)
    .withCorrelationId()    // CorrelationIdFilter added automatically
    .build();

given().spec(spec).when().get("/orders/500");

// Retrieve ID for log search / test reporting
String id = CorrelationIdFilter.getCurrentCorrelationId();
logger.info("Trace this request: {}", id);

// Cleanup after test
CorrelationIdFilter.clearCurrentId();
```

### Custom Header Name

```java
// Some APIs use different header names
new CorrelationIdFilter("X-Request-ID")   // default is X-Correlation-ID
new CorrelationIdFilter("TraceId")
```

---

# 14. HEADERMODIFICATIONFILTER

**File:** `com/automation/filters/HeaderModificationFilter.java`
**Approx. Lines:** 180

### What It Does
Adds, overrides, or removes headers from every request. Useful for injecting environment metadata, API version headers, or tenant IDs globally.

### Three Operations

| Operation       | How                      | When                                        |
|-----------------|--------------------------|---------------------------------------------|
| ADD (if absent) | `overrideExisting=false` | Header added only if not already in request |
| OVERRIDE        | `overrideExisting=true`  | Header set regardless of existing value     |
| REMOVE          | `headersToRemove` set    | Header stripped from request                |

### Constructors

```java
// Add headers only (no override, no removal)
new HeaderModificationFilter(headersMap)

// Add + remove + override control
new HeaderModificationFilter(headersToAdd, headersToRemove, overrideExisting)
```

### Static Factory Methods

```java
// API version headers
HeaderModificationFilter.forApiVersion("v2")
// Adds: X-API-Version: v2, Accept-Version: v2

// Tenant headers
HeaderModificationFilter.forTenant("tenant-001", "qa")
// Adds: X-Tenant-ID: tenant-001, X-Environment: qa
```

### Usage

```java
Map<String, String> headers = new HashMap<>();
headers.put("X-App-Name", "TestSuite");
headers.put("X-Test-Run-ID", "regression-20260629");

Set<String> removeHeaders = new HashSet<>(Arrays.asList("X-Debug-Mode"));

HeaderModificationFilter filter = new HeaderModificationFilter(headers, removeHeaders, false);

// Dynamic updates after creation
filter.addHeader("X-Feature-Flag", "new-checkout");
filter.stripHeader("X-Legacy-Header");

RequestSpecification spec = new RequestSpecificationBuilder()
    .withBaseUri(BASE_URL)
    .build();

given().spec(spec).filter(filter).when().get("/users");
```

---

# 15. SENSITIVEDATAMASKINGFILTER

**File:** `com/automation/filters/SensitiveDataMaskingFilter.java`
**Approx. Lines:** 240

### What It Does
Masks sensitive values (passwords, tokens, credit card numbers) in LOG output. Does NOT modify actual request/response data.

### Critical Distinction

```
Actual request body sent to server:    {"password": "mysecret123"}   ← REAL VALUE
What appears in logs:                  {"password": "***"}            ← MASKED
```

Tests still work correctly because the filter never touches the actual body — only the log copy.

### What Gets Masked

**JSON Fields (by name):**
`password`, `passwd`, `secret`, `token`, `accessToken`, `apiKey`, `creditCard`, `cvv`, `pin`, `ssn`, `privateKey`, `clientSecret` + more

**Pattern-Based:**
- Credit cards: `4532-0151-1283-0366` → `****-****-****-0366` (last 4 kept)
- SSN: `123-45-6789` → `***-**-6789` (last 4 kept)

### Usage

```java
SensitiveDataMaskingFilter maskingFilter = new SensitiveDataMaskingFilter();

// Add project-specific sensitive fields
SensitiveDataMaskingFilter.addSensitiveField("bankAccountNumber");
SensitiveDataMaskingFilter.addSensitiveField("nationalIdNumber");

RequestSpecification spec = new RequestSpecificationBuilder()
    .withBaseUri(BASE_URL)
    .build();

// POST login — password will show *** in logs
given()
    .spec(spec)
    .filter(maskingFilter)
    .body("{\"email\":\"user@test.com\",\"password\":\"secret123\"}")
    .when()
    .post("/auth/login");

// Test masking logic directly (unit test the filter)
String masked = maskingFilter.maskSensitiveData("{\"password\":\"test\"}");
assertThat(masked, containsString("\"password\": \"***\""));
```

### Compliance Use Case

| Regulation   | Requirement             | This Filter Helps       |
|--------------|-------------------------|-------------------------|
| GDPR         | Don't log personal data | Masks SSN, PII fields   |
| PCI-DSS      | Don't log card numbers  | Masks credit card, CVV  |
| SOC2         | Protect credentials     | Masks passwords, tokens |

---

# 16. REFRESHTOKENFILTER

**File:** `com/automation/filters/RefreshTokenFilter.java`
**Approx. Lines:** 250

### What It Does
Automatically refreshes expired access tokens when a 401 is received, then retries the original request with the new token.

### The Problem It Solves

```
@BeforeClass: Login → get token (valid for 15 min)
Test 1 (0:01):  GET /users       → 200 OK       (token valid)
Test 2 (0:08):  POST /orders     → 200 OK       (token valid)
Test 3 (0:16):  DELETE /users/1  → 401 UNAUTH   (token EXPIRED!)
                ↓
WITHOUT RefreshTokenFilter:  Test 3 FAILS
WITH    RefreshTokenFilter:  Filter auto-refreshes → retries → Test 3 PASSES
```

### Refresh Flow

```
1. Send DELETE /users/1 with old token
2. Server returns 401
3. Filter calls POST /auth/refresh with refresh token
4. Server returns new access token
5. Filter updates Authorization header in original request
6. Filter RETRIES DELETE /users/1 with new token
7. Server returns 204 — test passes
```

### Thread Safety
`AtomicBoolean refreshInProgress` prevents multiple test threads from all trying to refresh simultaneously. Only one thread refreshes; others wait for it to finish then use the new token.

### Constructor

```java
new RefreshTokenFilter(
    "https://api.company.com",    // base URL
    "/auth/refresh",              // refresh endpoint path
    currentAccessToken,           // initial access token (from login)
    currentRefreshToken,          // initial refresh token (from login)
    "refresh_token",              // field name in refresh request body
    "access_token"                // field name in refresh response body
)
```

### Usage

```java
// Typical setup in @BeforeClass
Response loginResponse = given()
    .body("{\"email\":\"user@test.com\",\"password\":\"pass\"}")
    .post("/auth/login");

String accessToken  = loginResponse.jsonPath().getString("access_token");
String refreshToken = loginResponse.jsonPath().getString("refresh_token");

RefreshTokenFilter refreshFilter = new RefreshTokenFilter(
    BASE_URL, "/auth/refresh",
    accessToken, refreshToken,
    "refresh_token", "access_token"
);

// All tests use this spec — token auto-refreshes on 401
RequestSpecification spec = new RequestSpecificationBuilder()
    .withBaseUri(BASE_URL)
    .withJsonContentType()
    .build();

given().spec(spec).filter(refreshFilter).when().delete("/users/1");
```

---

# 17. ENTERPRISE COMBINED USAGE

### Full Enterprise Spec (All Filters)

```java
// One-time setup — shared across entire test suite
public class BaseTest {

    protected static RequestSpecification ENTERPRISE_SPEC;
    protected static RefreshTokenFilter   REFRESH_FILTER;

    @BeforeSuite
    public static void suiteSetup() {
        // 1. Login and get tokens
        Response loginResp = given()
            .baseUri(BASE_URL)
            .contentType("application/json")
            .body("{\"email\":\"test@company.com\",\"password\":\"testpass\"}")
            .post("/auth/login");

        String accessToken  = loginResp.jsonPath().getString("access_token");
        String refreshToken = loginResp.jsonPath().getString("refresh_token");

        // 2. Configure all filters
        REFRESH_FILTER = new RefreshTokenFilter(
            BASE_URL, "/auth/refresh",
            accessToken, refreshToken,
            "refresh_token", "access_token"
        );

        Map<String, String> standardHeaders = new HashMap<>();
        standardHeaders.put("X-App-Version", "3.0.0");
        standardHeaders.put("X-Environment", "qa");
        standardHeaders.put("X-Tenant-ID",   "tenant-001");

        // 3. Build enterprise spec
        ENTERPRISE_SPEC = new RequestSpecificationBuilder()
            .withBaseUri(BASE_URL)
            .withJsonContentType()
            .withCorrelationId()                               // tracing
            .withHeaders(standardHeaders)                      // env metadata
            .withLogging()                                     // request + response logging
            .withRetry(3)                                      // auto-retry on 429/503
            .withConnectTimeout(10_000)
            .withReadTimeout(30_000)
            .build();
    }

    @AfterSuite
    public static void suiteTeardown() {
        ResponseTimeFilter.printStats();
        ResponseTimeFilter.clearStats();
        CorrelationIdFilter.clearCurrentId();
    }
}
```

### Test Using Enterprise Spec

```java
public class UserApiTests extends BaseTest {

    @Test
    public void createUserTest() {
        String body = "{\"name\":\"John\",\"job\":\"Engineer\"}";

        Response response = given()
            .spec(ENTERPRISE_SPEC)      // all filters fire automatically
            .filter(REFRESH_FILTER)     // auto-refresh if 401
            .body(body)
            .when()
            .post("/users")
            .then()
            .spec(ResponseSpecificationBuilder.created201())
            .extract().response();

        String userId = response.jsonPath().getString("id");
        String correlationId = CorrelationIdFilter.getCurrentCorrelationId();

        System.out.println("Created user: " + userId);
        System.out.println("Trace ID: " + correlationId);

        assertThat(userId, notNullValue());
    }
}
```

### Filter Chain Visualization

```
given().spec(ENTERPRISE_SPEC).filter(REFRESH_FILTER).body(body).post("/users")
                                    │
                ┌───────────────────┼───────────────────┐
                ▼                   ▼                   ▼
        [CorrelationId]    [HeaderModification]  [RequestLogging]
        Add UUID header    Add X-App-Version     Log request (masked)
                │                   │                   │
                └───────────────────┴───────────────────┘
                                    │
                            [RetryFilter]
                            Retry on 429/503
                                    │
                             [SEND REQUEST]
                                    │
                            [RECEIVE RESPONSE]
                                    │
                            [RetryFilter] ← checks if retry needed
                                    │
                         [ResponseLogging] ← logs response
                                    │
                         [ResponseTimeFilter] ← checks SLA
                                    │
                         [RefreshTokenFilter] ← checks for 401, refreshes
                                    │
                         Test assertions (.then().spec(created201()))
```

---

# 18. INTERVIEW QUESTIONS & ANSWERS

### Specifications

**Q: What is the difference between RequestSpecification and RequestSpecBuilder?**

`RequestSpecBuilder` is the mutable builder (add methods). `RequestSpecification` is the final immutable object built by calling `.build()`. The builder pattern separates configuration from use.

**Q: Can you share one RequestSpecification across multiple tests in parallel?**

Yes — `RequestSpecification` is immutable after `build()`. Safe to share. But if your spec includes a filter that holds mutable state (like `RefreshTokenFilter`), that filter needs to be thread-safe too.

**Q: When would you use ResponseSpecification over inline `.then().statusCode(200)`?**

When multiple tests need the same set of validations. ResponseSpecification defines it once, applied to many tests — avoids duplication and enforces consistent validation standards.

### Filters

**Q: What happens if you forget to call `ctx.next()` in a filter?**

The request is NEVER sent. `ctx.next()` is what passes the request to the next filter or ultimately to the HTTP client. Without it, you'll get a hanging test or NullPointerException.

**Q: What is the difference between a filter and `.log().all()` in REST Assured?**

`.log().all()` applies to a single request chain and has no masking. A Filter applies to ALL requests built with that spec, supports masking, and can contain business logic (retry, rate limit, etc.).

**Q: How do you make a filter thread-safe for parallel test execution?**

Use `ThreadLocal` for per-thread state (correlation IDs, tokens). Use `AtomicInteger`/`AtomicLong` for shared counters. Use `ConcurrentHashMap` instead of `HashMap` for shared maps. Avoid `synchronized` blocks where atomic operations suffice.

**Q: In what order do filters execute?**

Pre-request code runs in ADD order (1st added = 1st executed). Post-request code (after `ctx.next()`) runs in REVERSE order (last added = first to process response). This is standard chain of responsibility.

**Q: Why use RetryFilter instead of a loop in the test itself?**

RetryFilter is reusable across all tests. A retry loop duplicates logic in every test. Separation of concerns — tests focus on what to test, filters handle how to handle transient failures.

**Q: What is exponential backoff and why use it?**

Wait time doubles with each retry: 1s → 2s → 4s. Without it, all retrying threads hit the struggling server at the same time ("retry storm"), making the problem worse. Exponential backoff spaces out load naturally.

**Q: What is a Correlation ID and why is it important in microservices testing?**

A unique ID (UUID) attached to each request. Every service in the chain logs it. When debugging a failure, search ONE ID across ALL service logs to see the complete request flow. Without it, you can't connect a test failure to a specific server log entry.

**Q: Why does RefreshTokenFilter use AtomicBoolean instead of synchronized?**

`AtomicBoolean.compareAndSet(false, true)` is an atomic operation — it checks the current value AND sets it in one indivisible step. With `synchronized`, threads queue up and each may try to refresh. With `AtomicBoolean`, only the thread that successfully CAS from false→true does the refresh; others know they should wait.

---

# 19. COMMON MISTAKES

### Mistake 1: Forgetting ctx.next()

```java
// WRONG — request never sent!
public Response filter(..., FilterContext ctx) {
    modifyRequest(requestSpec);
    return null;  // BUG: ctx.next() never called
}

// CORRECT
public Response filter(..., FilterContext ctx) {
    modifyRequest(requestSpec);
    return ctx.next(requestSpec, responseSpec);  // must call this
}
```

### Mistake 2: Modifying the Response Body

```java
// WRONG — breaks all downstream assertions!
public Response filter(..., FilterContext ctx) {
    Response response = ctx.next(requestSpec, responseSpec);
    response.getBody().asString().replace("password", "***");  // this does NOTHING
    return response;  // body unchanged — String is immutable
}

// CORRECT — mask only for LOGGING, never modify actual response
public Response filter(..., FilterContext ctx) {
    Response response = ctx.next(requestSpec, responseSpec);
    String logCopy = maskSensitiveData(response.getBody().asString()); // copy for logs
    logger.info(logCopy);
    return response;  // return ORIGINAL unchanged response
}
```

### Mistake 3: Non-Thread-Safe Filter State

```java
// WRONG — shared int = race condition in parallel tests
public class BadFilter implements Filter {
    private int requestCount = 0;  // NOT thread-safe!

    public Response filter(...) {
        requestCount++;  // multiple threads can corrupt this
        ...
    }
}

// CORRECT — atomic counter
public class GoodFilter implements Filter {
    private final AtomicInteger requestCount = new AtomicInteger(0);

    public Response filter(...) {
        requestCount.incrementAndGet();  // thread-safe
        ...
    }
}
```

### Mistake 4: Building Spec Inside a Loop

```java
// WRONG — builds new spec (and initializes all filters) on every iteration
for (int i = 0; i < 100; i++) {
    RequestSpecification spec = new RequestSpecificationBuilder()  // expensive!
        .withBaseUri(BASE_URL)
        .build();
    given().spec(spec).when().get("/users/" + i);
}

// CORRECT — build once, reuse
RequestSpecification spec = new RequestSpecificationBuilder()
    .withBaseUri(BASE_URL)
    .build();
for (int i = 0; i < 100; i++) {
    given().spec(spec).when().get("/users/" + i);
}
```

### Mistake 5: Retrying Non-Idempotent Requests

```java
// DANGEROUS — retrying POST creates duplicate records!
RetryFilter badRetry = new RetryFilter(3);
badRetry.addRetryableCode(500);  // 500 on POST might mean resource was created then crashed

// BETTER — only retry GET requests, or only retry specific safe codes
RetryFilter safeRetry = new RetryFilter(3);
// Default retryable: only 429, 503, 504 — safe to retry these on POST too
// Remove 500 from POST retry — server might have processed the request before crashing
```

### Mistake 6: Not Cleaning Up ThreadLocal

```java
// WRONG — ThreadLocal memory leak in long-running test suites
@AfterMethod
public void teardown() {
    // Nothing — CorrelationIdFilter.CURRENT_ID accumulates in thread pool!
}

// CORRECT — clean up ThreadLocal after each test
@AfterMethod
public void teardown() {
    CorrelationIdFilter.clearCurrentId();  // frees ThreadLocal memory
}
```

---

*End of document. All 12 classes covered: 2 Specification builders + 10 Filters.*
*Integration: `com.automation.filters` + `com.automation.specifications` packages.*
*Demo: `FiltersAndSpecsDemo.java` — 12 demo tests covering every class.*
