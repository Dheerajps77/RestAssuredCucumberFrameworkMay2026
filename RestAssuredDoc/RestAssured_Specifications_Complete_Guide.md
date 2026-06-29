# REST Assured — Complete Specifications & Filters Guide
> **Audience:** 4-Year SDET | Stack: REST Assured + Java + Cucumber BDD  
> **Covers:** All key methods of 4 interfaces + Utility classes + Demo classes + Interceptor concept

---

## Table of Contents
1. [What is Interceptor in Filter?](#1-what-is-interceptor-in-filter)
2. [The 4 Interfaces — Bird's Eye View](#2-the-4-interfaces--birds-eye-view)
3. [RequestSpecification — All Methods](#3-requestspecification--all-methods)
4. [ResponseSpecification — All Methods](#4-responsespecification--all-methods)
5. [FilterableRequestSpecification — All Methods](#5-filterablerequestspecification--all-methods)
6. [FilterableResponseSpecification — All Methods](#6-filterableresponsespecification--all-methods)
7. [Utility Classes — Full Implementation](#7-utility-classes--full-implementation)
8. [Demo Class — All in Action](#8-demo-class--all-in-action)
9. [Filter Implementations — All Types](#9-filter-implementations--all-types)
10. [Quick Reference Table](#10-quick-reference-table)

---

## 1. What is Interceptor in Filter?

### Simple English Definition
> **Interceptor = Someone standing at the door who checks/modifies your request BEFORE it goes in, and 
> checks/modifies the response BEFORE it comes back to you.**

Think of it like a **security guard at an office building:**
- You (Test) want to enter (API call)
- Guard (Filter/Interceptor) stops you
- Checks your ID (adds Auth token)
- Stamps your visitor badge (adds Correlation ID)
- Lets you in (sends actual HTTP request)
- When you exit (response comes back) — guard checks what you're carrying (logs response, measures time)

### Technical Definition
In REST Assured, a **Filter is the Interceptor mechanism**.  
It intercepts the HTTP request-response cycle **before** REST Assured sends the request and **after** it receives the response.

```
Your Test Code
     |
     ▼
[Filter 1] → [Filter 2] → [Filter 3]   ← INTERCEPTOR CHAIN
     |
     ▼
  HTTP Request → API Server
     |
  HTTP Response ← API Server
     |
[Filter 3] → [Filter 2] → [Filter 1]   ← RESPONSE INTERCEPTOR CHAIN
     |
     ▼
Your Test Code gets Response
```

What Can a Filter Do?
    A filter can:
    
1. Add Authentication Token 
2. Log Request
3. Log Response 
4. Retry API 
5. Handle Rate Limit 
6. Measure Response Time 
7. Add Correlation ID 
8. Modify Headers 
9. Mask Sensitive Data 
10. Refresh Token Automatically


### Why "Interceptor" word is used?
- **Intercept** = catch/stop in the middle
- Filter INTERCEPTS the call → does its job → passes it forward
- Pattern: **Chain of Responsibility** (each filter handles one job, passes to next)

### What Can Interceptor DO?
| Action              | Example                               |
|---------------------|---------------------------------------|
| **Add** to request  | Add Auth header, Correlation ID       |
| **Modify** request  | Change URL, add query param           |
| **Read** request    | Log what is being sent                |
| **Block** request   | Stop call if env is production        |
| **Read** response   | Log response body                     |
| **Modify** response | Add custom headers to response object |
| **Retry** request   | Call again if 429/503                 |
| **Measure** time    | Calculate response duration           |

---

## 2. The 4 Interfaces — Bird's Eye View

```
REST Assured Interfaces Hierarchy
═══════════════════════════════════════════════════════

RequestSpecification                 ResponseSpecification
  ↑ extends                              ↑ extends
FilterableRequestSpecification     FilterableResponseSpecification
  (used INSIDE filters only)           (used INSIDE filters only)

═══════════════════════════════════════════════════════
```

| Interface                         | Where Used                      | Purpose                                                 |
|-----------------------------------|---------------------------------|---------------------------------------------------------|
| `RequestSpecification`            | In tests, builders              | Build request (URL, headers, body, auth)                |
| `ResponseSpecification`           | In tests, builders              | Define expected response (status, body, headers)        |
| `FilterableRequestSpecification`  | Inside `Filter.filter()` method | Read + modify request DURING interception               |
| `FilterableResponseSpecification` | Inside `Filter.filter()` method | Read + modify response expectations DURING interception |

---

## 3. RequestSpecification — All Methods

> **Simple Definition:** Blueprint of your HTTP request. Like filling a form before submitting — URL goes here, headers go here, body goes here.

### 3.1 URL & Base Config Methods

```java
// Method: baseUri(String uri)
// What: Sets base URL for all requests
// When: In spec builder, so every call uses same base
given().baseUri("https://api.example.com")

// Method: basePath(String path)
// What: Sets common path prefix
// When: API version prefix like /api/v2 for all endpoints
given().basePath("/api/v2")

// Method: port(int port)
// What: Sets custom port
// When: Local server on 8080, or microservice on specific port
given().port(8080)
```

### 3.2 Header Methods

```java
// Method: header(String name, Object value)
// What: Add ONE header
// When: Add single custom header
given().header("X-Custom-Header", "value")

// Method: header(Header header)
// What: Add header using Header object
// When: Pre-built Header object with params
given().header(new Header("Accept", "application/json"))

// Method: headers(Headers headers)
// What: Add multiple headers at once via Headers object
given().headers(new Headers(
    new Header("Content-Type", "application/json"),
    new Header("Accept", "application/json")
))

// Method: headers(Map<String,?> headers)
// What: Add multiple headers via Map
// When: Headers built dynamically in test data
Map<String, String> headerMap = new HashMap<>();
headerMap.put("Authorization", "Bearer " + token);
headerMap.put("X-Request-ID", UUID.randomUUID().toString());
given().headers(headerMap)

// Method: headers(String name, Object value, Object... nameValuePairs)
// What: Inline multiple headers as key-value pairs
given().headers("Content-Type", "application/json",
                "Accept", "application/json",
                "X-Tenant-ID", "tenant_001")
```

### 3.3 Content-Type & Accept Methods

```java
// Method: contentType(String contentType)
// What: Sets Content-Type header
// When: Telling server what format body is in
given().contentType("application/json")

// Method: contentType(ContentType contentType)
// What: Sets Content-Type using enum (preferred)
given().contentType(ContentType.JSON)
given().contentType(ContentType.XML)
given().contentType(ContentType.TEXT)
given().contentType(ContentType.BINARY)

// Method: accept(String mediaTypes)
// What: Sets Accept header — what format you want response in
given().accept("application/json")

// Method: accept(ContentType contentType)
// What: Sets Accept header using enum
given().accept(ContentType.JSON)
```

### 3.4 Body Methods

```java
// Method: body(Object object)
// What: Set request body — auto-serializes POJO to JSON
// When: Sending Java object as request body
given().body(new UserPojo("John", "john@test.com"))

// Method: body(String body)
// What: Set request body as raw String
// When: Sending raw JSON string, testing malformed JSON
given().body("{ \"name\": \"John\", \"email\": \"john@test.com\" }")

// Method: body(byte[] body)
// What: Set binary body
// When: File upload as bytes, binary data
given().body(Files.readAllBytes(Paths.get("data.bin")))

// Method: body(InputStream body)
// What: Set body from InputStream
// When: Streaming large payloads
given().body(new FileInputStream("large-file.json"))
```

### 3.5 Authentication Methods

```java
// Method: auth().basic(String username, String password)
// What: HTTP Basic Authentication (Base64 encoded user:pass in header)
// When: Old APIs using Basic Auth
given().auth().basic("admin", "password123")

// Method: auth().preemptive().basic(String username, String password)
// What: Basic Auth WITHOUT waiting for 401 challenge first
// When: Server doesn't send WWW-Authenticate challenge
given().auth().preemptive().basic("admin", "password123")

// Method: auth().bearer(String token)
// What: OAuth2 Bearer token auth
// When: Modern REST APIs with JWT/OAuth2
given().auth().bearer(TokenManager.getToken())

// Method: auth().oauth2(String accessToken)
// What: OAuth2 token — same as bearer() but older API name
given().auth().oauth2(TokenManager.getToken())

// Method: auth().digest(String username, String password)
// What: HTTP Digest Authentication (more secure than Basic)
// When: APIs using Digest Auth
given().auth().digest("user", "pass")

// Method: auth().none()
// What: Explicitly removes any auth — call goes without auth
// When: Testing unauthenticated endpoint, or negative tests
given().auth().none()

// Method: auth().certificate(String pathToJks, String password)
// What: SSL Client Certificate Authentication (mTLS)
// When: BFSI/Banking APIs requiring client cert
given().auth().certificate("client-cert.jks", "password")
```

### 3.6 Query & Path Parameter Methods

```java
// Method: queryParam(String paramName, Object... parameterValues)
// What: Adds ?key=value to URL
// When: GET requests with filters/search params
given().queryParam("status", "ACTIVE")
given().queryParam("page", 1)
given().queryParam("size", 20)

// Method: queryParams(Map<String,?> parametersMap)
// What: Add multiple query params via Map
Map<String, Object> params = new HashMap<>();
params.put("status", "ACTIVE");
    params.put("role", "ADMIN");
given().queryParams(params)

// Method: queryParams(String name, Object value, Object... nameValuePairs)
// What: Multiple query params inline
given().queryParams("status", "ACTIVE", "role", "ADMIN", "page", 1)

// Method: pathParam(String paramName, Object parameterValue)
// What: Replaces {placeholder} in URL path
// When: /users/{id} → /users/123
given().pathParam("id", 123)
given().pathParam("userId", 456).pathParam("orderId", 789)

// Method: pathParams(Map<String,?> parameterValues)
// What: Multiple path params via Map
Map<String, Object> pathParams = new HashMap<>();
pathParams.put("userId", 456);
pathParams.put("orderId", 789);
given().pathParams(pathParams)
```

### 3.7 Cookie Methods

```java
// Method: cookie(String name, Object value)
// What: Add single cookie
// When: Session cookie, CSRF token in cookie
given().cookie("JSESSIONID", "abc123xyz")

// Method: cookie(Cookie cookie)
// What: Add cookie using Cookie object (with path, domain, expiry)
given().cookie(new Cookie.Builder("authToken", "xyz")
    .setPath("/")
    .setSecured(true)
    .build())

// Method: cookies(Cookies cookies)
// What: Add multiple cookies
given().cookies(new Cookies(
    new Cookie.Builder("session", "abc").build(),
    new Cookie.Builder("csrf", "def").build()
))

// Method: cookies(Map<String,?> cookies)
// What: Add multiple cookies via Map
Map<String, String> cookieMap = new HashMap<>();
cookieMap.put("session", "abc123");
cookieMap.put("lang", "en");
given().cookies(cookieMap)
```

### 3.8 Multipart / File Upload Methods

```java
// Method: multiPart(File file)
// What: Add file to multipart request (field name defaults to "file")
given().multiPart(new File("document.pdf"))

// Method: multiPart(String controlName, File file)
// What: Add file with specific field name
given().multiPart("uploadFile", new File("document.pdf"))

// Method: multiPart(String controlName, File file, String mimeType)
// What: File upload with explicit MIME type
given().multiPart("document", new File("report.pdf"), "application/pdf")

// Method: multiPart(String controlName, String fileName, byte[] bytes)
// What: Upload bytes as file with a name
given().multiPart("file", "generated.json", jsonBytes)

// Method: multiPart(String controlName, Object object, String mimeType)
// What: Upload serialized object as multipart
given().multiPart("metadata", userObject, "application/json")

// Method: multiPart(MultiPartSpecification spec)
// What: Full multipart config using builder
given().multiPart(new MultiPartSpecBuilder("file content")
    .fileName("test.txt")
    .controlName("document")
    .mimeType("text/plain")
    .build())
```

### 3.9 Filter Methods (on RequestSpec)

```java
// Method: filter(Filter filter)
// What: Attach one filter/interceptor to this request
given().filter(new AuthFilter())

// Method: filters(List<Filter> filters)
// What: Attach multiple filters
given().filters(Arrays.asList(new AuthFilter(), new LoggingFilter()))

// Method: filters(Filter filter, Filter... additionalFilters)
// What: Inline multiple filters
given().filters(new AuthFilter(), new CorrelationIdFilter(), new PerfFilter())

// Method: noFilters()
// What: Remove all filters for this request
// When: Testing without auth, or healthcheck endpoint
given().noFilters()

// Method: noFilter(Class filterClass)
// What: Remove specific filter type
given().noFilter(LoggingFilter.class)
```

### 3.10 Logging Methods

```java
// Method: log().all()
// What: Log everything — method, URI, headers, body
given().log().all()

// Method: log().headers()
// What: Log only request headers
given().log().headers()

// Method: log().body()
// What: Log only request body
given().log().body()

// Method: log().params()
// What: Log only parameters (query + path)
given().log().params()

// Method: log().uri()
// What: Log only the final URI
given().log().uri()

// Method: log().ifValidationFails()
// What: Log request ONLY when test assertion fails
// When: Production CI — don't spam logs, only show on failure
given().log().ifValidationFails()

// Method: log().ifError()
// What: Log only on error response (4xx/5xx)
given().log().ifError()
```

### 3.11 SSL Methods (on RequestSpec)

```java
// Method: relaxedHTTPSValidation()
// What: Disable SSL certificate validation
// When: QA env with self-signed cert — NEVER in prod
given().relaxedHTTPSValidation()

// Method: trustStore(String pathToJks, String password)
// What: Use custom TrustStore for SSL validation
given().trustStore("truststore.jks", "password")

// Method: keyStore(String pathToJks, String password)
// What: Client certificate for mTLS
given().keyStore("client-keystore.p12", "clientpass")
```

### 3.12 Timeout & Config Methods

```java
// Method: config(RestAssuredConfig config)
// What: Set full REST Assured config (timeouts, encoder, ObjectMapper etc.)
given().config(RestAssured.config()
    .httpClient(HttpClientConfig.httpClientConfig()
        .setParam(CoreConnectionPNames.CONNECTION_TIMEOUT, 5000)
        .setParam(CoreConnectionPNames.SO_TIMEOUT, 10000)))

// Method: urlEncodingEnabled(boolean isEnabled)
// What: Toggle URL encoding of special chars in params
// When: Param value has & or = — disable encoding to send raw
given().urlEncodingEnabled(false)

// Method: redirects().follow(boolean follow)
// What: Control if REST Assured follows HTTP redirects
given().redirects().follow(false)  // Don't follow 301/302

// Method: redirects().max(int maxNumberOfRedirects)
// What: Max redirect hops before stopping
given().redirects().max(3)
```

### 3.13 Proxy Methods

```java
// Method: proxy(String host, int port)
// What: Route request through proxy server
// When: Corporate network needs proxy to reach external API
given().proxy("proxy.company.com", 8080)

// Method: proxy(ProxySpecification spec)
// What: Full proxy config with auth
given().proxy(ProxySpecification.host("proxy.company.com")
    .withPort(8080)
    .withAuth("proxyUser", "proxyPass"))
```

---

## 4. ResponseSpecification — All Methods

> **Simple Definition:** Your "expected outcome checklist." Before the test runs, you say "I expect status 200, I expect JSON body, I expect field 'status' = 'ACTIVE'." ResponseSpecification holds that checklist.

### 4.1 Status Code Methods

```java
// Method: statusCode(int expectedStatusCode)
// What: Assert exact HTTP status code
then().statusCode(200)
then().statusCode(201)   // Created
then().statusCode(204)   // No Content
then().statusCode(400)   // Bad Request
then().statusCode(401)   // Unauthorized
then().statusCode(403)   // Forbidden
then().statusCode(404)   // Not Found
then().statusCode(429)   // Too Many Requests
then().statusCode(500)   // Server Error

// Method: statusCode(Matcher<? super Integer> matcher)
// What: Assert status code using Hamcrest matcher — more flexible
then().statusCode(lessThan(300))           // Any 2xx
then().statusCode(greaterThanOrEqualTo(400)) // Any error
then().statusCode(anyOf(equalTo(200), equalTo(201)))  // 200 OR 201
then().statusCode(not(equalTo(500)))       // Not 500
```

### 4.2 Status Line Methods

```java
// Method: statusLine(String expectedStatusLine)
// What: Assert full HTTP status line (not just code)
then().statusLine("HTTP/1.1 200 OK")
then().statusLine("HTTP/1.1 201 Created")

// Method: statusLine(Matcher<? super String> matcher)
// What: Status line with Hamcrest
then().statusLine(containsString("OK"))
then().statusLine(startsWith("HTTP/1.1 2"))
```

### 4.3 Content-Type Methods

```java
// Method: contentType(String contentType)
// What: Assert Content-Type header in response
then().contentType("application/json")
then().contentType("application/xml")

// Method: contentType(ContentType contentType)
// What: Assert Content-Type using enum
then().contentType(ContentType.JSON)
then().contentType(ContentType.XML)

// Method: contentType(Matcher<? super String> matcher)
// What: Assert Content-Type with Hamcrest
then().contentType(containsString("application/json"))
then().contentType(not(containsString("text/html")))
```

### 4.4 Body Methods

```java
// Method: body(String path, Matcher matcher, Object... additionalKeyMatcherPairs)
// What: Assert response body field using JsonPath/XmlPath + Hamcrest
then().body("status", equalTo("ACTIVE"))
then().body("id", greaterThan(0))
then().body("name", notNullValue())
then().body("email", containsString("@"))
then().body("roles", hasItem("ADMIN"))
then().body("users.size()", equalTo(5))

// Multiple assertions in ONE body() call:
then().body("status", equalTo("ACTIVE"),
            "name", notNullValue(),
            "id", greaterThan(0))

// Method: body(Matcher matcher)
// What: Assert entire body as string
then().body(containsString("success"))
then().body(equalTo("{\"status\":\"ok\"}"))

// Method: body(String path, List<Argument> arguments, Matcher matcher, ...)
// What: Parameterized path assertion
then().body("users[0].name", equalTo("John"))
then().body("orders.find { it.status == 'ACTIVE' }.id", notNullValue())

// Method: body(ResponseBodyExtractionOptions body)
// What: Schema validation — validates entire body structure
then().body(matchesJsonSchemaInClasspath("schema/user.json"))
```

### 4.5 Header Methods

```java
// Method: header(String headerName, String expectedValue)
// What: Assert response has header with exact value
then().header("Content-Type", "application/json;charset=UTF-8")
then().header("X-Request-ID", "abc-123")

// Method: header(String headerName, Matcher matcher)
// What: Assert header with Hamcrest
then().header("Content-Type", containsString("application/json"))
then().header("Content-Length", notNullValue())
then().header("X-Rate-Limit-Remaining", greaterThan("0"))

// Method: headers(String headerName, Matcher matcher, Object... nameMatcherPairs)
// What: Assert multiple headers inline
then().headers("Content-Type", containsString("json"),
               "X-Request-ID", notNullValue(),
               "Cache-Control", equalTo("no-cache"))

// Method: headers(Map<String, ?> expectedHeaders)
// What: Assert multiple headers via Map
Map<String, String> expectedHeaders = new HashMap<>();
expectedHeaders.put("Content-Type", "application/json");
expectedHeaders.put("X-Powered-By", "Express");
then().headers(expectedHeaders)
```

### 4.6 Cookie Methods

```java
// Method: cookie(String cookieName)
// What: Assert cookie exists in response
then().cookie("JSESSIONID")

// Method: cookie(String cookieName, String expectedValue)
// What: Assert cookie exists with exact value
then().cookie("lang", "en")

// Method: cookie(String cookieName, Matcher matcher)
// What: Assert cookie value with Hamcrest
then().cookie("sessionId", notNullValue())
then().cookie("userId", not(emptyString()))
```

### 4.7 Time Methods

```java
// Method: time(Matcher<Long> matcher)
// What: Assert response time in milliseconds
then().time(lessThan(2000L))        // Under 2 seconds
then().time(greaterThan(100L))      // Sanity check — not too fast (caching?)

// Method: time(Matcher<Long> matcher, TimeUnit timeUnit)
// What: Assert response time with custom time unit
then().time(lessThan(2L), TimeUnit.SECONDS)
then().time(lessThan(500L), TimeUnit.MILLISECONDS)
```

### 4.8 Logging Methods (on Response)

```java
// Method: log().all()
// What: Log everything in response
then().log().all()

// Method: log().body()
// What: Log only response body
then().log().body()

// Method: log().headers()
// What: Log only response headers
then().log().headers()

// Method: log().status()
// What: Log only status code + line
then().log().status()

// Method: log().cookies()
// What: Log response cookies
then().log().cookies()

// Method: log().ifValidationFails()
// What: Log response ONLY when assertion fails — use in CI
then().log().ifValidationFails()

// Method: log().ifError()
// What: Log response only on 4xx/5xx
then().log().ifError()
```

### 4.9 Spec Methods

```java
// Method: spec(ResponseSpecification responseSpec)
// What: Apply pre-built ResponseSpecification
// When: Reuse common response expectations
then().spec(ResponseSpecUtil.success200())

// Can chain custom + spec:
then().spec(ResponseSpecUtil.success200())
      .body("userId", notNullValue())
      .time(lessThan(2000L))
```

---

## 5. FilterableRequestSpecification — All Methods

> **Simple Definition:** Super-powered version of RequestSpecification available ONLY inside a Filter. You can not just SET things — you can also READ and REMOVE things that were already set. It's like having an X-ray + edit power over the request.

> **Key Point:** `FilterableRequestSpecification` EXTENDS `RequestSpecification`. So it has ALL methods from Section 3 PLUS the extra read/remove methods below.

### 5.1 Read Methods (Not in RequestSpecification)

```java
// Inside Filter:
public Response filter(FilterableRequestSpecification reqSpec,
                       FilterableResponseSpecification resSpec,
                       FilterContext ctx) {

    // Method: getMethod()
    // What: Read HTTP method (GET/POST/PUT/DELETE etc.)
    String method = reqSpec.getMethod();    // "GET"

    // Method: getURI()
    // What: Read complete final URI (base + path + query params)
    String fullUri = reqSpec.getURI();      // "https://api.example.com/api/v2/users?status=ACTIVE"

    // Method: getBaseUri()
    // What: Read just the base URI
    String base = reqSpec.getBaseUri();     // "https://api.example.com"

    // Method: getBasePath()
    // What: Read the base path
    String basePath = reqSpec.getBasePath(); // "/api/v2"

    // Method: getHeaders()
    // What: Read ALL headers currently set on request
    Headers headers = reqSpec.getHeaders();
    for (Header h : headers) {
        System.out.println(h.getName() + " = " + h.getValue());
    }

    // Method: getHeader(String name)
    // What: Read specific header value by name
    String authHeader = reqSpec.getHeader("Authorization");  // "Bearer xyz..."
    String contentType = reqSpec.getHeader("Content-Type");  // "application/json"

    // Method: getCookies()
    // What: Read all cookies set on request
    Cookies cookies = reqSpec.getCookies();

    // Method: getCookie(String name)
    // What: Read specific cookie value
    String sessionId = reqSpec.getCookie("JSESSIONID");

    // Method: getBody()
    // What: Read request body (returns Object)
    Object body = reqSpec.getBody();
    System.out.println("Body: " + body.toString());

    // Method: getQueryParams()
    // What: Read all query parameters as Map
    Map<String, String> queryParams = reqSpec.getQueryParams();

    // Method: getQueryParam(String name)
    // What: Read specific query param value
    String statusParam = reqSpec.getQueryParam("status");

    // Method: getPathParams()
    // What: Read all path parameters
    Map<String, String> pathParams = reqSpec.getPathParams();

    // Method: getFormParams()
    // What: Read form parameters (for form submission requests)
    Map<String, String> formParams = reqSpec.getFormParams();

    // Method: getMultiPartParams()
    // What: Read multipart file upload params
    List<MultiPartSpecification> multiParts = reqSpec.getMultiPartParams();

    // Method: getContentType()
    // What: Read Content-Type header value
    String contentType2 = reqSpec.getContentType();  // "application/json"

    // Method: getFilters()
    // What: Read list of all filters attached
    List<Filter> filters = reqSpec.getFilters();

    return ctx.next(reqSpec, resSpec);
}
```

### 5.2 Modify / Remove Methods (Not in RequestSpecification)

```java
// Method: removeHeader(String name)
// What: Remove specific header
// When: Remove auth header for anonymous call in filter
reqSpec.removeHeader("Authorization");

// Method: removeHeaders()
// What: Remove ALL headers
reqSpec.removeHeaders();

// Method: removeCookie(String name)
// What: Remove specific cookie
reqSpec.removeCookie("JSESSIONID");

// Method: removeCookies()
// What: Remove ALL cookies
reqSpec.removeCookies();

// Method: removeQueryParam(String name)
// What: Remove specific query param
reqSpec.removeQueryParam("debug");

// Method: replaceHeader(String name, String newValue)
// What: Replace existing header value (remove + add)
// When: Token refresh inside filter — replace old token with new
reqSpec.replaceHeader("Authorization", "Bearer " + TokenManager.getToken());

// Method: replaceHeaders(Headers newHeaders)
// What: Replace ALL headers
reqSpec.replaceHeaders(new Headers(
    new Header("Authorization", "Bearer newToken"),
    new Header("Content-Type", "application/json")
));

// Method: replaceCookie(String name, String newValue)
// What: Replace cookie value
reqSpec.replaceCookie("sessionId", "newSession123");

// Method: replaceQueryParam(String name, Object... newParameterValues)
// What: Replace query param value
reqSpec.replaceQueryParam("version", "v3");
```

---

## 6. FilterableResponseSpecification — All Methods

> **Simple Definition:** Available inside Filter to read or change what the test EXPECTS from the response. Rarely used compared to FilterableRequestSpecification, but useful for adding global expectations.

> **Key Point:** Extends `ResponseSpecification`. Has ALL methods from Section 4 PLUS read methods below.

```java
// Inside Filter:
public Response filter(FilterableRequestSpecification reqSpec,
                       FilterableResponseSpecification resSpec,
                       FilterContext ctx) {

    // Method: getExpectedStatusCodes()
    // What: Read list of status codes test expects
    List<Matcher<Integer>> expectedCodes = resSpec.getExpectedStatusCodes();

    // Method: getExpectedResponseTime()
    // What: Read if test has time assertion set
    Matcher<Long> timeMatcher = resSpec.getExpectedResponseTime();

    // Adding global expectations FROM filter:
    // (inherited from ResponseSpecification)

    // Method: statusCode(int code) — inherited
    // What: Add status code expectation from inside filter
    // When: Every response must be non-5xx — add globally in filter
    resSpec.statusCode(not(greaterThanOrEqualTo(500)));

    // Method: header(String name, Matcher matcher) — inherited
    // What: Add header assertion globally
    // When: Every response MUST have X-Request-ID header
    resSpec.header("X-Request-ID", notNullValue());

    // Method: time(Matcher<Long> matcher) — inherited
    // What: Add global SLA assertion
    resSpec.time(lessThan(3000L));

    return ctx.next(reqSpec, resSpec);
}
```

---

## 7. Utility Classes — Full Implementation

### 7.1 `RequestSpecUtil.java`

```java
package utils;

import filters.AuthFilter;
import filters.CorrelationIdFilter;
import filters.PerfSlaFilter;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.apache.http.params.CoreConnectionPNames;

import java.util.Map;

/**
 * Utility: Builds RequestSpecification.
 * Rule: NEVER static shared spec — build fresh per call for thread safety.
 */
public class RequestSpecUtil {

    private RequestSpecUtil() {}

    /**
     * Base spec — JSON, base URL, common filters.
     * No auth — inject token separately per call.
     */
    public static RequestSpecification getBaseSpec() {
        return new RequestSpecBuilder()
                .setBaseUri(ConfigReader.get("baseUrl"))
                .setBasePath(ConfigReader.get("basePath"))   // e.g. /api/v2
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .addFilter(new AllureRestAssured())           // Allure reporting
                .addFilter(new CorrelationIdFilter())         // Tracing
                .log().ifValidationFails()
                .build();
    }

    /**
     * Spec with Bearer token for given role.
     * Role: "ADMIN", "USER", "READ_ONLY" etc.
     */
    public static RequestSpecification getAuthSpec(String role) {
        return new RequestSpecBuilder()
                .setBaseUri(ConfigReader.get("baseUrl"))
                .setBasePath(ConfigReader.get("basePath"))
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .addHeader("Authorization", "Bearer " + TokenManager.getToken(role))
                .addFilter(new AllureRestAssured())
                .addFilter(new CorrelationIdFilter())
                .addFilter(new PerfSlaFilter(2000L))          // SLA: 2s
                .log().ifValidationFails()
                .build();
    }

    /**
     * Spec for multipart file upload.
     * Content-Type NOT set here — REST Assured sets multipart/form-data automatically.
     */
    public static RequestSpecification getFileUploadSpec(String role) {
        return new RequestSpecBuilder()
                .setBaseUri(ConfigReader.get("baseUrl"))
                .addHeader("Authorization", "Bearer " + TokenManager.getToken(role))
                .addFilter(new AllureRestAssured())
                .build();
    }

    /**
     * Spec with custom headers — useful for tenant-specific or test-specific headers.
     */
    public static RequestSpecification getSpecWithHeaders(String role, Map<String, String> extraHeaders) {
        RequestSpecBuilder builder = new RequestSpecBuilder()
                .setBaseUri(ConfigReader.get("baseUrl"))
                .setBasePath(ConfigReader.get("basePath"))
                .setContentType(ContentType.JSON)
                .addHeader("Authorization", "Bearer " + TokenManager.getToken(role))
                .addFilter(new AllureRestAssured());

        for (Map.Entry<String, String> entry : extraHeaders.entrySet()) {
            builder.addHeader(entry.getKey(), entry.getValue());
        }

        return builder.build();
    }

    /**
     * Spec for XML APIs.
     */
    public static RequestSpecification getXmlSpec(String role) {
        return new RequestSpecBuilder()
                .setBaseUri(ConfigReader.get("baseUrl"))
                .setContentType(ContentType.XML)
                .setAccept(ContentType.XML)
                .addHeader("Authorization", "Bearer " + TokenManager.getToken(role))
                .addFilter(new AllureRestAssured())
                .build();
    }

    /**
     * No-auth spec — for public endpoints or negative auth tests.
     */
    public static RequestSpecification getNoAuthSpec() {
        return new RequestSpecBuilder()
                .setBaseUri(ConfigReader.get("baseUrl"))
                .setBasePath(ConfigReader.get("basePath"))
                .setContentType(ContentType.JSON)
                .addFilter(new AllureRestAssured())
                .log().all()
                .build();
    }
}
```

### 7.2 `ResponseSpecUtil.java`

```java
package utils;

import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.ResponseSpecification;

import java.util.concurrent.TimeUnit;

import static org.hamcrest.Matchers.*;

/**
 * Utility: Pre-built ResponseSpecification objects.
 * Use these to reduce repetition in step definitions.
 */
public class ResponseSpecUtil {

    private ResponseSpecUtil() {}

    /** 200 OK + JSON body */
    public static ResponseSpecification success200() {
        return new ResponseSpecBuilder()
                .expectStatusCode(200)
                .expectContentType(ContentType.JSON)
                .expectResponseTime(lessThan(3000L), TimeUnit.MILLISECONDS)
                .build();
    }

    /** 201 Created + JSON body */
    public static ResponseSpecification created201() {
        return new ResponseSpecBuilder()
                .expectStatusCode(201)
                .expectContentType(ContentType.JSON)
                .expectResponseTime(lessThan(5000L), TimeUnit.MILLISECONDS)
                .build();
    }

    /** 204 No Content — no body assertion */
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
                .expectContentType(ContentType.JSON)
                .build();
    }

    /** 403 Forbidden */
    public static ResponseSpecification forbidden403() {
        return new ResponseSpecBuilder()
                .expectStatusCode(403)
                .expectContentType(ContentType.JSON)
                .build();
    }

    /** 404 Not Found */
    public static ResponseSpecification notFound404() {
        return new ResponseSpecBuilder()
                .expectStatusCode(404)
                .expectContentType(ContentType.JSON)
                .build();
    }

    /** Any 2xx status */
    public static ResponseSpecification anySuccess2xx() {
        return new ResponseSpecBuilder()
                .expectStatusCode(lessThan(300))
                .build();
    }

    /** Flexible — custom status code */
    public static ResponseSpecification withStatus(int statusCode) {
        return new ResponseSpecBuilder()
                .expectStatusCode(statusCode)
                .expectContentType(ContentType.JSON)
                .build();
    }

    /** PDF download response */
    public static ResponseSpecification pdfDownload200() {
        return new ResponseSpecBuilder()
                .expectStatusCode(200)
                .expectHeader("Content-Type", containsString("application/pdf"))
                .expectResponseTime(lessThan(10000L), TimeUnit.MILLISECONDS)
                .build();
    }
}
```

### 7.3 `CorrelationIdFilter.java`

```java
package filters;

import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;

import java.util.UUID;

/**
 * Interceptor: Adds X-Correlation-ID to every request.
 * Also stamps X-Request-Source so server logs know it's automation.
 */
public class CorrelationIdFilter implements Filter {

    // ThreadLocal: each parallel thread gets its own ID
    private static final ThreadLocal<String> CURRENT_CORRELATION_ID = new ThreadLocal<>();

    @Override
    public Response filter(FilterableRequestSpecification reqSpec,
                           FilterableResponseSpecification resSpec,
                           FilterContext ctx) {

        String correlationId = UUID.randomUUID().toString();
        CURRENT_CORRELATION_ID.set(correlationId);

        // READ: check if correlation ID already set (by outer service)
        String existingId = reqSpec.getHeader("X-Correlation-ID");
        if (existingId == null) {
            reqSpec.header("X-Correlation-ID", correlationId);
        }

        reqSpec.header("X-Request-Source", "AutomationSuite");
        reqSpec.header("X-Test-Env", ConfigReader.get("env"));

        System.out.println("[CorrelationFilter] ID: " + correlationId
                + " | URI: " + reqSpec.getURI()
                + " | Method: " + reqSpec.getMethod());

        return ctx.next(reqSpec, resSpec);
    }

    public static String getCurrentId() {
        return CURRENT_CORRELATION_ID.get();
    }

    public static void clear() {
        CURRENT_CORRELATION_ID.remove();
    }
}
```

### 7.4 `AuthFilter.java`

```java
package filters;

import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;
import utils.TokenManager;

/**
 * Interceptor: Injects Bearer token into every request.
 * Also handles 401 retry with token refresh.
 */
public class AuthFilter implements Filter {

    private final String role;

    public AuthFilter(String role) {
        this.role = role;
    }

    // Default constructor: uses "USER" role
    public AuthFilter() {
        this.role = "USER";
    }

    @Override
    public Response filter(FilterableRequestSpecification reqSpec,
                           FilterableResponseSpecification resSpec,
                           FilterContext ctx) {

        // READ: check if Auth header already exists
        String existingAuth = reqSpec.getHeader("Authorization");
        if (existingAuth == null) {
            reqSpec.header("Authorization", "Bearer " + TokenManager.getToken(role));
        }

        Response response = ctx.next(reqSpec, resSpec);

        // 401 retry: refresh token, retry ONCE
        if (response.statusCode() == 401) {
            System.out.println("[AuthFilter] 401 received. Refreshing token for role: " + role);
            TokenManager.clearToken(role);

            // REPLACE old auth header with new token
            reqSpec.replaceHeader("Authorization", "Bearer " + TokenManager.getToken(role));

            response = ctx.next(reqSpec, resSpec);
        }

        return response;
    }
}
```

### 7.5 `PerfSlaFilter.java`

```java
package filters;

import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;

/**
 * Interceptor: Measures API response time. Warns if SLA breached.
 */
public class PerfSlaFilter implements Filter {

    private final long slaMs;

    public PerfSlaFilter(long slaMs) {
        this.slaMs = slaMs;
    }

    @Override
    public Response filter(FilterableRequestSpecification reqSpec,
                           FilterableResponseSpecification resSpec,
                           FilterContext ctx) {

        long start = System.currentTimeMillis();
        Response response = ctx.next(reqSpec, resSpec);
        long elapsed = System.currentTimeMillis() - start;

        String method = reqSpec.getMethod();
        String uri = reqSpec.getURI();

        System.out.printf("[PerfSLA] %s %s → %dms (SLA: %dms)%n", method, uri, elapsed, slaMs);

        if (elapsed > slaMs) {
            System.err.printf("[PerfSLA] ⚠ SLA BREACH: %dms > %dms for %s %s%n",
                    elapsed, slaMs, method, uri);
            // Soft fail — log only. Change to Assert.fail() for hard fail.
        }

        return response;
    }
}
```

---

## 8. Demo Class — All in Action

```java
package demo;

import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import pojos.UserPojo;
import pojos.OrderPojo;
import utils.RequestSpecUtil;
import utils.ResponseSpecUtil;
import utils.TokenManager;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.*;

/**
 * Demo class: Shows ALL specification + filter methods in real test scenarios.
 * Each test maps to a real API automation use case.
 */
public class SpecificationDemoTest {

    // ─── 1. GET with query params + response body assertions ───────────────────

    @Test(description = "GET users with filters — query params + response assertions")
    public void testGetUsersWithFilters() {

        given(RequestSpecUtil.getAuthSpec("ADMIN"))          // Auth spec with token
            .queryParam("status", "ACTIVE")                  // Query param
            .queryParam("role", "USER")
            .queryParam("page", 0)
            .queryParam("size", 10)
        .when()
            .get("/users")
        .then()
            .spec(ResponseSpecUtil.success200())              // Reuse ResponseSpec
            .body("content.size()", greaterThan(0))          // Array not empty
            .body("content[0].status", equalTo("ACTIVE"))   // First item status
            .body("content[0].id", notNullValue())           // ID present
            .body("totalElements", greaterThan(0))           // Pagination
            .time(lessThan(2L), TimeUnit.SECONDS)            // Response time SLA
            .log().ifValidationFails();                       // Log only on failure
    }

    // ─── 2. GET by path param ──────────────────────────────────────────────────

    @Test(description = "GET single user by ID — path param")
    public void testGetUserById() {

        int userId = 101;

        Response response =
            given(RequestSpecUtil.getAuthSpec("USER"))
                .pathParam("id", userId)                     // Path param replaces {id}
            .when()
                .get("/users/{id}")
            .then()
                .spec(ResponseSpecUtil.success200())
                .body("id", equalTo(userId))                 // ID matches requested
                .body("name", notNullValue())
                .body("email", containsString("@"))
                .body("status", anyOf(                       // Status is one of valid values
                    equalTo("ACTIVE"), equalTo("INACTIVE")))
            .extract().response();                           // Extract for further use

        // Further assertions using extracted response
        String name = response.jsonPath().getString("name");
        Assert.assertFalse(name.isEmpty(), "Name must not be empty");
        System.out.println("User name: " + name);
    }

    // ─── 3. POST — Create resource ────────────────────────────────────────────

    @Test(description = "POST create user — POJO body + 201 assertion")
    public void testCreateUser() {

        UserPojo newUser = new UserPojo();
        newUser.setName("Test User Automation");
        newUser.setEmail("auto_test_" + System.currentTimeMillis() + "@test.com");
        newUser.setRole("USER");

        Response response =
            given(RequestSpecUtil.getAuthSpec("ADMIN"))
                .body(newUser)                               // POJO auto-serialized to JSON
            .when()
                .post("/users")
            .then()
                .spec(ResponseSpecUtil.created201())         // 201 Created expected
                .body("id", notNullValue())                  // ID assigned by server
                .body("name", equalTo(newUser.getName()))   // Name echoed back
                .body("email", equalTo(newUser.getEmail()))
                .header("Location", containsString("/users/")) // Location header in 201
            .extract().response();

        int createdId = response.jsonPath().getInt("id");
        System.out.println("Created user ID: " + createdId);
    }

    // ─── 4. PUT — Full update ─────────────────────────────────────────────────

    @Test(description = "PUT update user — replace entire resource")
    public void testUpdateUser() {

        UserPojo updatedUser = new UserPojo();
        updatedUser.setName("Updated Name");
        updatedUser.setEmail("updated@test.com");
        updatedUser.setStatus("ACTIVE");

        given(RequestSpecUtil.getAuthSpec("ADMIN"))
            .pathParam("id", 101)
            .body(updatedUser)
        .when()
            .put("/users/{id}")
        .then()
            .statusCode(200)
            .body("name", equalTo("Updated Name"))
            .body("email", equalTo("updated@test.com"));
    }

    // ─── 5. PATCH — Partial update ────────────────────────────────────────────

    @Test(description = "PATCH — update only status field")
    public void testPatchUserStatus() {

        String patchBody = "{ \"status\": \"INACTIVE\" }";

        given(RequestSpecUtil.getAuthSpec("ADMIN"))
            .pathParam("id", 101)
            .body(patchBody)                                // Raw JSON for partial update
        .when()
            .patch("/users/{id}")
        .then()
            .statusCode(200)
            .body("status", equalTo("INACTIVE"));
    }

    // ─── 6. DELETE ────────────────────────────────────────────────────────────

    @Test(description = "DELETE user — 204 No Content")
    public void testDeleteUser() {

        given(RequestSpecUtil.getAuthSpec("ADMIN"))
            .pathParam("id", 999)
        .when()
            .delete("/users/{id}")
        .then()
            .spec(ResponseSpecUtil.noContent204());         // 204 = no body to assert
    }

    // ─── 7. JSON Schema Validation ────────────────────────────────────────────

    @Test(description = "Schema validation — contract check")
    public void testUserSchemaValidation() {

        given(RequestSpecUtil.getAuthSpec("USER"))
            .pathParam("id", 101)
        .when()
            .get("/users/{id}")
        .then()
            .statusCode(200)
            .body(matchesJsonSchemaInClasspath("schema/user.json"))  // Contract check
            .body("status", equalTo("ACTIVE"));                       // Business check
    }

    // ─── 8. Header Assertions ─────────────────────────────────────────────────

    @Test(description = "Assert response headers")
    public void testResponseHeaders() {

        given(RequestSpecUtil.getAuthSpec("USER"))
        .when()
            .get("/users")
        .then()
            .statusCode(200)
            .header("Content-Type", containsString("application/json"))
            .header("X-Request-ID", notNullValue())        // Tracing header present
            .header("Cache-Control", notNullValue())
            .header("X-Rate-Limit-Remaining", notNullValue());
    }

    // ─── 9. File Upload ───────────────────────────────────────────────────────

    @Test(description = "File upload — multipart + verify")
    public void testFileUpload() {

        File uploadFile = new File("src/test/resources/testdata/sample.pdf");

        Response response =
            given(RequestSpecUtil.getFileUploadSpec("USER"))
                .multiPart("file", uploadFile, "application/pdf")
                .multiPart("description", "Automation test upload")
                .multiPart("category", "TEST")
            .when()
                .post("/documents/upload")
            .then()
                .statusCode(200)
                .body("fileName", equalTo("sample.pdf"))
                .body("fileSize", greaterThan(0))
                .body("documentId", notNullValue())
            .extract().response();

        String documentId = response.jsonPath().getString("documentId");
        System.out.println("Uploaded Document ID: " + documentId);
    }

    // ─── 10. Cookie in Request ────────────────────────────────────────────────

    @Test(description = "Send cookies in request")
    public void testWithCookies() {

        given(RequestSpecUtil.getBaseSpec())
            .cookie("JSESSIONID", "test-session-abc123")
            .cookie("lang", "en")
        .when()
            .get("/profile")
        .then()
            .statusCode(200);
    }

    // ─── 11. Basic Auth ───────────────────────────────────────────────────────

    @Test(description = "Basic Auth — legacy API")
    public void testBasicAuth() {

        given()
            .baseUri(ConfigReader.get("legacyApiUrl"))
            .auth().preemptive().basic("admin", "password123")
            .contentType("application/json")
        .when()
            .get("/legacy/users")
        .then()
            .statusCode(200);
    }

    // ─── 12. Negative — 401 Unauthorized ─────────────────────────────────────

    @Test(description = "Negative test — no token = 401")
    public void testUnauthorizedAccess() {

        given(RequestSpecUtil.getNoAuthSpec())              // No auth spec
        .when()
            .get("/users")
        .then()
            .spec(ResponseSpecUtil.unauthorized401())
            .body("error", notNullValue())
            .body("message", containsString("Unauthorized"));
    }

    // ─── 13. Negative — 403 Forbidden ────────────────────────────────────────

    @Test(description = "Negative test — wrong role = 403")
    public void testForbiddenAccess() {

        given(RequestSpecUtil.getAuthSpec("READ_ONLY"))     // Read-only user
        .when()
            .delete("/users/101")                           // Delete needs ADMIN
        .then()
            .spec(ResponseSpecUtil.forbidden403())
            .body("error", equalTo("Forbidden"));
    }

    // ─── 14. Custom Headers for Tenant ────────────────────────────────────────

    @Test(description = "Multi-tenant API — custom tenant header")
    public void testMultiTenantRequest() {

        Map<String, String> tenantHeaders = new HashMap<>();
        tenantHeaders.put("X-Tenant-ID", "tenant_acme_corp");
        tenantHeaders.put("X-Tenant-Region", "IN");

        given(RequestSpecUtil.getSpecWithHeaders("ADMIN", tenantHeaders))
        .when()
            .get("/users")
        .then()
            .statusCode(200)
            .body("tenantId", equalTo("tenant_acme_corp"));
    }

    // ─── 15. Extract + chain — Create then Get ────────────────────────────────

    @Test(description = "Chain: Create user → Get user → Verify same data")
    public void testCreateAndVerifyUser() {

        // Step 1: Create
        UserPojo user = new UserPojo("Chain Test User", "chain@test.com");
        Response createResponse =
            given(RequestSpecUtil.getAuthSpec("ADMIN"))
                .body(user)
            .when()
                .post("/users")
            .then()
                .spec(ResponseSpecUtil.created201())
            .extract().response();

        int createdId = createResponse.jsonPath().getInt("id");

        // Step 2: Get the created user
        given(RequestSpecUtil.getAuthSpec("USER"))
            .pathParam("id", createdId)
        .when()
            .get("/users/{id}")
        .then()
            .statusCode(200)
            .body("id", equalTo(createdId))
            .body("name", equalTo("Chain Test User"))
            .body("email", equalTo("chain@test.com"));
    }

    // ─── 16. Response Time SLA ────────────────────────────────────────────────

    @Test(description = "Verify response time SLA")
    public void testResponseTimeSLA() {

        given(RequestSpecUtil.getAuthSpec("USER"))
        .when()
            .get("/users")
        .then()
            .statusCode(200)
            .time(lessThan(2000L))                // Under 2 seconds
            .time(greaterThan(10L));              // Sanity: not instant (cache check)
    }

    // ─── 17. Deserialize response to POJO ────────────────────────────────────

    @Test(description = "Deserialize response body to POJO")
    public void testDeserializeResponse() {

        UserPojo user =
            given(RequestSpecUtil.getAuthSpec("USER"))
                .pathParam("id", 101)
            .when()
                .get("/users/{id}")
            .then()
                .statusCode(200)
            .extract()
                .as(UserPojo.class);               // Auto-deserialize to POJO

        Assert.assertNotNull(user.getId(), "User ID must not be null");
        Assert.assertFalse(user.getName().isEmpty(), "Name must not be empty");
        System.out.println("Deserialized: " + user.getName() + " | " + user.getEmail());
    }

    // ─── 18. List response deserialization ───────────────────────────────────

    @Test(description = "Deserialize list of users")
    public void testDeserializeListResponse() {

        List<UserPojo> users =
            given(RequestSpecUtil.getAuthSpec("ADMIN"))
            .when()
                .get("/users/all")
            .then()
                .statusCode(200)
            .extract()
                .jsonPath().getList(".", UserPojo.class);

        Assert.assertFalse(users.isEmpty(), "User list must not be empty");
        System.out.println("Total users retrieved: " + users.size());
    }
}
```

---

## 9. Filter Implementations — All Types

```java
package filters;

// ─── Logging Filter (request + response) ──────────────────────────────────

import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;

/**
 * Custom logging filter — logs method, URI, status, time.
 * For full request/response body: use RequestLoggingFilter + ResponseLoggingFilter.
 */
public class CustomLoggingFilter implements Filter {

    @Override
    public Response filter(FilterableRequestSpecification reqSpec,
                           FilterableResponseSpecification resSpec,
                           FilterContext ctx) {

        // READ from FilterableRequestSpecification:
        String method = reqSpec.getMethod();
        String uri = reqSpec.getURI();
        String contentType = reqSpec.getContentType();
        String authHeader = reqSpec.getHeader("Authorization");
        String correlationId = reqSpec.getHeader("X-Correlation-ID");

        System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        System.out.println("► REQUEST");
        System.out.println("  Method      : " + method);
        System.out.println("  URI         : " + uri);
        System.out.println("  ContentType : " + contentType);
        System.out.println("  Auth        : " + (authHeader != null ? "Bearer ***" : "NONE"));
        System.out.println("  CorrelID    : " + correlationId);

        long start = System.currentTimeMillis();
        Response response = ctx.next(reqSpec, resSpec);
        long elapsed = System.currentTimeMillis() - start;

        System.out.println("◄ RESPONSE");
        System.out.println("  Status      : " + response.statusCode());
        System.out.println("  Time        : " + elapsed + "ms");
        System.out.println("  ContentType : " + response.contentType());
        System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");

        return response;
    }
}
```

```java
/**
 * Retry Filter — retries GET/PUT/DELETE on 429 or 503.
 * Reads method from FilterableRequestSpecification to check idempotency.
 */
public class RetryFilter implements Filter {

    private static final int MAX_RETRIES = 3;
    private static final long MAX_WAIT_MS = 30_000L;

    @Override
    public Response filter(FilterableRequestSpecification reqSpec,
                           FilterableResponseSpecification resSpec,
                           FilterContext ctx) {

        String method = reqSpec.getMethod();  // READ method to check idempotency

        // Only retry idempotent methods
        boolean idempotent = method.equals("GET") || method.equals("PUT")
                          || method.equals("DELETE") || method.equals("HEAD");

        if (!idempotent) {
            return ctx.next(reqSpec, resSpec);  // POST/PATCH: no retry
        }

        Response response = ctx.next(reqSpec, resSpec);

        for (int attempt = 1; attempt <= MAX_RETRIES; attempt++) {
            if (response.statusCode() != 429 && response.statusCode() != 503) break;

            String retryAfter = response.getHeader("Retry-After");
            long wait = retryAfter != null
                ? Long.parseLong(retryAfter) * 1000L
                : (long)(Math.pow(2, attempt) * 1000) + (long)(Math.random() * 500);

            wait = Math.min(wait, MAX_WAIT_MS);
            System.out.println("[RetryFilter] " + response.statusCode()
                + " on attempt " + attempt + ". Wait: " + wait + "ms");

            try { Thread.sleep(wait); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }

            response = ctx.next(reqSpec, resSpec);
        }

        return response;
    }
}
```

```java
/**
 * Global Security Filter — adds security headers, blocks prod URL in tests.
 */
public class SecurityFilter implements Filter {

    @Override
    public Response filter(FilterableRequestSpecification reqSpec,
                           FilterableResponseSpecification resSpec,
                           FilterContext ctx) {

        // READ URI to block accidental prod calls
        String uri = reqSpec.getURI();
        if (uri.contains("prod.") || uri.contains("production.")) {
            throw new RuntimeException(
                "[SecurityFilter] BLOCKED: Attempt to call PRODUCTION URL in tests: " + uri);
        }

        // ADD security headers
        reqSpec.header("X-Frame-Options", "DENY");
        reqSpec.header("X-Content-Type-Options", "nosniff");

        return ctx.next(reqSpec, resSpec);
    }
}
```

---

## 10. Quick Reference Table

### RequestSpecification Methods

| Method                         | What                   | When                   |
|--------------------------------|------------------------|------------------------|
| `baseUri(String)`              | Set base URL           | Always in spec builder |
| `basePath(String)`             | Set API version prefix | `/api/v2`              |
| `port(int)`                    | Custom port            | Local / microservice   |
| `header(String, Object)`       | Add header             | Auth, custom headers   |
| `headers(Map)`                 | Add multiple headers   | Dynamic header maps    |
| `contentType(ContentType)`     | Set Content-Type       | JSON/XML/TEXT          |
| `accept(ContentType)`          | Set Accept header      | Response format        |
| `body(Object)`                 | Set POJO body          | Auto-serialize         |
| `body(String)`                 | Set raw JSON body      | Negative tests         |
| `auth().bearer(String)`        | Bearer token auth      | OAuth2 APIs            |
| `auth().basic(u, p)`           | Basic auth             | Legacy APIs            |
| `auth().certificate(jks, pwd)` | mTLS                   | BFSI APIs              |
| `queryParam(String, Object)`   | Add `?key=val`         | GET filters            |
| `pathParam(String, Object)`    | Replace `{id}`         | REST path vars         |
| `cookie(String, Object)`       | Add cookie             | Session cookies        |
| `multiPart(String, File)`      | File upload            | Document APIs          |
| `filter(Filter)`               | Add interceptor        | Auth/Log/Retry         |
| `log().all()`                  | Log everything         | Debug                  |
| `log().ifValidationFails()`    | Log on fail            | CI                     |
| `relaxedHTTPSValidation()`     | Skip SSL check         | QA only                |
| `trustStore(jks, pwd)`         | SSL cert store         | Prod                   |

### ResponseSpecification Methods

| Method                      | What                 | When                  | 
|-----------------------------|----------------------|-----------------------|
| `statusCode(int)`           | Assert status        | Every test            |
| `statusCode(Matcher)`       | Assert status flex   | Range check           |
| `contentType(ContentType)`  | Assert Content-Type  | JSON/XML              |
| `body(path, Matcher)`       | Assert field         | Business validation   |
| `body(Matcher)`             | Assert full body     | Schema / string match |
| `header(name, value)`       | Assert header        | Tracing, caching      |
| `header(name, Matcher)`     | Assert header flex   | containsString        |
| `cookie(name)`              | Assert cookie exists | Session               |
| `cookie(name, value)`       | Assert cookie value  | Lang, session         |
| `time(Matcher)`             | Assert response time | SLA checks            |
| `time(Matcher, TimeUnit)`   | Assert time w/ unit  | Seconds / ms          |
| `spec(ResponseSpec)`        | Reuse spec           | DRY pattern           |
| `log().all()`               | Log everything       | Debug                 |
| `log().ifValidationFails()` | Log on fail          | CI                    |

### FilterableRequestSpecification — Extra Methods (Filter Only)

| Method                         | What                  |
|--------------------------------|-----------------------|
| `getMethod()`                  | Read HTTP method      |
| `getURI()`                     | Read full URI         |
| `getBaseUri()`                 | Read base URI         |
| `getBasePath()`                | Read base path        |
| `getHeaders()`                 | Read all headers      |
| `getHeader(name)`              | Read specific header  |
| `getCookies()`                 | Read all cookies      |
| `getCookie(name)`              | Read specific cookie  |
| `getBody()`                    | Read request body     |
| `getQueryParams()`             | Read query params Map |
| `getPathParams()`              | Read path params Map  |
| `getFilters()`                 | Read attached filters |
| `getContentType()`             | Read Content-Type     |
| `removeHeader(name)`           | Remove one header     |
| `removeHeaders()`              | Remove all headers    |
| `replaceHeader(name, val)`     | Replace header value  |
| `removeCookie(name)`           | Remove one cookie     |
| `removeQueryParam(name)`       | Remove query param    |
| `replaceQueryParam(name, val)` | Replace query param   |

### FilterableResponseSpecification — Extra Methods (Filter Only)

| Method                              | What                          |
|-------------------------------------|-------------------------------|
| `getExpectedStatusCodes()`          | Read expected status matchers |
| `getExpectedResponseTime()`         | Read time matcher if set      |
| + all ResponseSpecification methods | Add expectations from filter  |

---

## Summary

```
RequestSpecification        → Build request (headers, body, auth, params)
ResponseSpecification       → Define expectations (status, body, headers, time)
FilterableRequestSpecification  → Read + Modify request INSIDE interceptor
FilterableResponseSpecification → Read + Modify expectations INSIDE interceptor

Filter = Interceptor = Man standing at door
       → stops request → reads/modifies → passes forward → gets response → reads/modifies → returns
```

> **Rule of Thumb:**
> - `RequestSpecification` → Write config INTO request
> - `FilterableRequestSpecification` → Read config OUT OF request (inside filter)
> - Build spec FRESH per call — never share static spec across threads

---
*Guide prepared for 4-Year SDET | REST Assured + Cucumber BDD Framework*
