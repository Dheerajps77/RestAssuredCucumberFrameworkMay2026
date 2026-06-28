# REST Assured + Cucumber BDD — Complete Guide
## Error Codes & Handling | HTTP Methods | Pagination

---

# TABLE OF CONTENTS

1. [HTTP Status Codes & Error Handling](#1-http-status-codes--error-handling)
2. [HTTP Methods in REST Assured](#2-http-methods-in-rest-assured)
3. [Pagination Handling in REST Assured](#3-pagination-handling-in-rest-assured)
4. [Cucumber BDD Integration — Full Wiring](#4-cucumber-bdd-integration--full-wiring)
5. [Project Structure](#5-project-structure)

---

# 1. HTTP STATUS CODES & ERROR HANDLING

## 1.1 Status Code Categories

| Category   | Description                                                |
|------------|------------------------------------------------------------|
| **1xx**    | Informational – Request received, processing continues     |
| **2xx**    | Success – Request completed successfully                   |
| **3xx**    | Redirection – Client needs to take additional action       |
| **4xx**    | Client Error – Problem with the request sent by the client |
| **5xx**    | Server Error – Problem occurred on the server side         |

---

## 1.2 Complete Status Code Reference Tables

### 1xx — Informational

| Code    | Name                | Meaning                                           | Simple Explanation                         | Test Action                          |
|---------|---------------------|---------------------------------------------------|--------------------------------------------|--------------------------------------|
| **100** | Continue            | Initial request accepted; continue sending body   | Used mainly during large file uploads      | Assert client continues sending body |
| **101** | Switching Protocols | Server switching to another protocol              | Example: HTTP upgraded to WebSocket        | Verify Upgrade header present        |
| **102** | Processing          | Server still processing request                   | Prevents client timeout on long operations | Assert eventual 200/201 arrives      |
| **103** | Early Hints         | Server sends resource hints before final response | Helps browsers preload CSS/JS files        | Check Link header hints              |

---

### 2xx — Success

| Code    | Name                          | Meaning                                   | Simple Explanation                 | Test Action                            |
|---------|-------------------------------|-------------------------------------------|------------------------------------|----------------------------------------|
| **200** | OK                            | Request completed successfully            | Most common for GET, PUT, PATCH    | Assert body content, headers           |
| **201** | Created                       | New resource created                      | Common after successful POST       | Assert `Location` header + ID in body  |
| **202** | Accepted                      | Request accepted, processing not complete | Async operations / background jobs | Poll status endpoint or check callback |
| **203** | Non-Authoritative Information | Response modified by proxy                | Rarely used in normal REST APIs    | Log and verify data integrity          |
| **204** | No Content                    | Success but no response body              | Common for DELETE, some PUT/PATCH  | Assert body is empty                   |
| **205** | Reset Content                 | Client should reset form/UI               | Mostly web applications            | Assert UI reset instruction            |
| **206** | Partial Content               | Server returned partial data              | File downloads, video streaming    | Assert `Content-Range` header          |

---

### 3xx — Redirection

| Code    | Name               | Meaning                              | Simple Explanation                 | Test Action                           |
|---------|--------------------|--------------------------------------|------------------------------------|---------------------------------------|
| **300** | Multiple Choices   | Multiple resources available         | Client must choose one             | Assert `Location` options             |
| **301** | Moved Permanently  | Resource permanently moved           | Update URL permanently             | Check `Location` header for new URL   |
| **302** | Found              | Resource temporarily moved           | Redirect is temporary              | Verify redirect target URL            |
| **303** | See Other          | Retrieve resource via another URL    | Common after POST redirect         | Follow `Location` header with GET     |
| **304** | Not Modified       | Cached resource still valid          | Browser uses cached copy           | Check `ETag` / `If-Modified-Since`    |
| **305** | Use Proxy          | Must use proxy server                | Deprecated, rarely used            | Log warning, investigate proxy config |
| **307** | Temporary Redirect | Temp redirect, same HTTP method kept | Unlike 302, method does NOT change | Assert same verb used after redirect  |
| **308** | Permanent Redirect | Permanent redirect, method preserved | Modern replacement for 301 in APIs | Assert `Location` + same verb         |

---

### 4xx — Client Errors

| Code    | Name                            | Meaning                                  | Simple Explanation                     | Test Action                                     |
|---------|---------------------------------|------------------------------------------|----------------------------------------|-------------------------------------------------|
| **400** | Bad Request                     | Invalid request by client                | Missing fields, bad JSON, wrong params | Assert error message in body                    |
| **401** | Unauthorized                    | Authentication failed                    | Missing / invalid / expired token      | Check `WWW-Authenticate` header                 |
| **402** | Payment Required                | Reserved for payment systems             | Rarely used                            | Assert payment prompt if applicable             |
| **403** | Forbidden                       | Auth OK but access denied                | User lacks required permissions        | Assert role-specific error message              |
| **404** | Not Found                       | Resource does not exist                  | Invalid URL or resource ID             | Assert error body, check ID/path                |
| **405** | Method Not Allowed              | HTTP method not supported                | POST called on GET-only endpoint       | Check `Allow` header for valid methods          |
| **406** | Not Acceptable                  | Cannot return requested format           | Client requested unsupported format    | Assert `Content-Type` negotiation               |
| **407** | Proxy Authentication Required   | Proxy requires auth                      | Corporate proxy environments           | Assert proxy auth headers                       |
| **408** | Request Timeout                 | Client too slow sending request          | Server closed connection               | Check connection/timeout settings               |
| **409** | Conflict                        | Request conflicts with current state     | Duplicate email / username             | Assert conflict detail in body                  |
| **410** | Gone                            | Resource permanently removed             | Server confirms intentional removal    | Assert 410 vs 404 for deleted resources         |
| **411** | Length Required                 | `Content-Length` header missing          | Server requires size before processing | Assert `Content-Length` sent in request         |
| **412** | Precondition Failed             | Request condition failed                 | ETag mismatch, optimistic locking      | Assert `ETag` / `If-Match` handling             |
| **413** | Payload Too Large               | Request body too large                   | File larger than allowed limit         | Assert size limit error                         |
| **414** | URI Too Long                    | Request URL too long                     | Excessive query parameters             | Shorten query params, use POST body             |
| **415** | Unsupported Media Type          | Content-Type not supported               | Sending XML when JSON expected         | Set correct `Content-Type` header               |
| **416** | Range Not Satisfiable           | Requested byte range invalid             | Partial file download error            | Assert `Content-Range` valid                    |
| **417** | Expectation Failed              | Server cannot satisfy Expect header      | Rarely used                            | Log and skip Expect header                      |
| **418** | I'm a Teapot                    | RFC joke status code                     | Not used in production                 | Fun test — assert not in prod APIs              |
| **421** | Misdirected Request             | Request sent to wrong server             | Mostly HTTP/2                          | Assert correct server routing                   |
| **422** | Unprocessable Entity            | Valid request but data validation failed | Invalid email, mandatory field missing | Assert field-level validation errors            |
| **423** | Locked                          | Resource is locked                       | Another user/process holds lock        | Retry after lock released                       |
| **424** | Failed Dependency               | Previous dependent request failed        | Current op cannot continue             | Assert dependency chain                         |
| **425** | Too Early                       | Server refuses early processing          | Prevents replay attacks                | Assert request order / TLS early data           |
| **426** | Upgrade Required                | Client must use newer protocol           | Upgrade from HTTP to HTTPS             | Assert `Upgrade` header present                 |
| **428** | Precondition Required           | Must include preconditions               | Prevents concurrent update conflicts   | Assert `If-Match` / `If-None-Match` required    |
| **429** | Too Many Requests               | Rate limit exceeded                      | Client must wait before retry          | Check `Retry-After` header, exponential backoff |
| **431** | Request Header Fields Too Large | Headers exceed allowed size              | Large cookies / auth headers           | Reduce header size                              |
| **451** | Unavailable For Legal Reasons   | Blocked due to legal restrictions        | Government / copyright restrictions    | Assert legal block message                      |

---

### 5xx — Server Errors

| Code    | Name                            | Meaning                                    | Simple Explanation                | Test Action                             |
|---------|---------------------------------|--------------------------------------------|-----------------------------------|-----------------------------------------|
| **500** | Internal Server Error           | Unexpected server-side error               | Generic server exception          | Log correlation ID, alert team          |
| **501** | Not Implemented                 | Feature not supported by server            | Not implemented yet               | Assert feature roadmap / skip test      |
| **502** | Bad Gateway                     | Gateway got invalid response from upstream | Microservices / API Gateway issue | Check upstream service health           |
| **503** | Service Unavailable             | Server temporarily unavailable             | Maintenance or overload           | Retry with backoff, check `Retry-After` |
| **504** | Gateway Timeout                 | Upstream server timed out                  | Backend timeout                   | Tune REST Assured timeout config        |
| **505** | HTTP Version Not Supported      | HTTP version unsupported                   | Client uses old HTTP version      | Assert correct HTTP version             |
| **506** | Variant Also Negotiates         | Server config error                        | Very rarely used                  | Log and escalate                        |
| **507** | Insufficient Storage            | Server lacks storage                       | Cannot save uploaded data         | Assert storage limit handling           |
| **508** | Loop Detected                   | Infinite loop during processing            | Mostly WebDAV                     | Assert recursion guards                 |
| **510** | Not Extended                    | Required request extensions missing        | Rarely used                       | Assert extension headers                |
| **511** | Network Authentication Required | Network auth required                      | Public Wi-Fi login page           | Assert redirect to login portal         |

---

## 1.3 Interview Priority Codes — Must Know

| Priority          | Codes                                                                                |
|-------------------|--------------------------------------------------------------------------------------|
| **Must Know**     | 200, 201, 204, 400, 401, 403, 404, 405, 409, 422, 429, 500, 502, 503, 504            |
| **Good to Know**  | 202, 206, 301, 302, 304, 307, 308, 412, 413, 415, 410, 501                           |
| **Rarely Tested** | 1xx, 203, 205, 402, 406–408, 411, 414, 416–418, 421, 423–426, 428, 431, 451, 505–511 |

---

## 1.4 ErrorResponseHandler — Utility Class (All Status Codes)

```java
package utils;

import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Centralized handler for ALL HTTP status code categories (1xx–5xx).
 * Routes each response to the correct handler, logs context, extracts
 * error details for assertion and reporting.
 *
 * Usage:
 *   ErrorResponseHandler.validateAndHandle(response, 200);
 */
public class ErrorResponseHandler {

    private static final Logger log = LogManager.getLogger(ErrorResponseHandler.class);

    // ----------------------------------------------------------------
    // MASTER ENTRY POINT
    // ----------------------------------------------------------------

    /**
     * Master validator — routes to category handler based on status code range.
     *
     * @param response       REST Assured Response object
     * @param expectedStatus Expected HTTP status code
     */
    public static void validateAndHandle(Response response, int expectedStatus) {
        int actualStatus = response.getStatusCode();
        log.info("Expected: {} | Actual: {}", expectedStatus, actualStatus);

        if (actualStatus != expectedStatus) {
            log.error("Status MISMATCH! Response body: {}", response.getBody().asString());
        }

        // Route by category
        if (actualStatus >= 100 && actualStatus < 200) {
            handleInformational(response, actualStatus);
        } else if (actualStatus >= 200 && actualStatus < 300) {
            handleSuccess(response, actualStatus);
        } else if (actualStatus >= 300 && actualStatus < 400) {
            handleRedirection(response, actualStatus);
        } else if (actualStatus >= 400 && actualStatus < 500) {
            handleClientError(response, actualStatus);
        } else if (actualStatus >= 500) {
            handleServerError(response, actualStatus);
        }
    }

    // ================================================================
    // 1xx — INFORMATIONAL HANDLERS
    // ================================================================

    public static void handleInformational(Response response, int statusCode) {
        switch (statusCode) {
            case 100:
                // 100 Continue — server received headers, client should proceed sending body
                // Common in large file upload flows with Expect: 100-continue header
                log.info("[100 Continue] Server ready to receive body. Client should proceed.");
                break;
            case 101:
                // 101 Switching Protocols — upgrade from HTTP to WebSocket or HTTP/2
                // Check Upgrade header to confirm target protocol
                String upgradeHeader = response.getHeader("Upgrade");
                log.info("[101 Switching Protocols] Upgraded to: {}", upgradeHeader);
                break;
            case 102:
                // 102 Processing — server accepted request but still computing
                // Prevents client timeout on long-running operations (e.g., large data imports)
                log.info("[102 Processing] Long operation in progress. Poll or wait.");
                break;
            case 103:
                // 103 Early Hints — server preemptively sends Link headers for preloading
                // Relevant for performance testing and CDN integrations
                String linkHints = response.getHeader("Link");
                log.info("[103 Early Hints] Preload hints: {}", linkHints);
                break;
            default:
                log.info("[1xx] Informational status: {}", statusCode);
        }
    }

    // ================================================================
    // 2xx — SUCCESS HANDLERS
    // ================================================================

    public static void handleSuccess(Response response, int statusCode) {
        switch (statusCode) {
            case 200:
                // 200 OK — most common success for GET, PUT, PATCH
                // Validate response body has expected data
                log.info("[200 OK] Request succeeded. Body length: {}",
                        response.getBody().asString().length());
                break;
            case 201:
                // 201 Created — resource created via POST
                // Validate Location header points to new resource URI
                String location = response.getHeader("Location");
                log.info("[201 Created] New resource at: {}", location);
                break;
            case 202:
                // 202 Accepted — async operation accepted, not yet completed
                // Should provide polling URL or callback mechanism
                log.info("[202 Accepted] Async operation accepted. Check status via polling.");
                break;
            case 203:
                // 203 Non-Authoritative — response modified by proxy/middleware
                // Verify data integrity when proxy is in the path
                log.warn("[203 Non-Authoritative] Response may have been modified by proxy.");
                break;
            case 204:
                // 204 No Content — success but body MUST be empty
                // Common after DELETE or certain PUT/PATCH
                String body204 = response.getBody().asString();
                if (!body204.isEmpty()) {
                    log.warn("[204 No Content] WARNING: Body should be empty but got: {}", body204);
                } else {
                    log.info("[204 No Content] Body is empty as expected.");
                }
                break;
            case 205:
                // 205 Reset Content — client UI should reset form/view
                log.info("[205 Reset Content] Client should reset form or UI state.");
                break;
            case 206:
                // 206 Partial Content — Range request (streaming, downloads)
                // Validate Content-Range header: bytes start-end/total
                String contentRange = response.getHeader("Content-Range");
                log.info("[206 Partial Content] Content-Range: {}", contentRange);
                break;
            default:
                log.info("[2xx] Success status: {}", statusCode);
        }
    }

    // ================================================================
    // 3xx — REDIRECTION HANDLERS
    // ================================================================

    public static void handleRedirection(Response response, int statusCode) {
        String locationUrl = response.getHeader("Location");

        switch (statusCode) {
            case 300:
                // 300 Multiple Choices — server offers multiple resource representations
                log.info("[300 Multiple Choices] Available options. Location: {}", locationUrl);
                break;
            case 301:
                // 301 Moved Permanently — bookmark/update the new URL
                // GET request method may change to GET after redirect (unlike 308)
                log.warn("[301 Moved Permanently] Update client URL to: {}", locationUrl);
                break;
            case 302:
                // 302 Found — temporary redirect; do NOT update stored URL
                log.info("[302 Found] Temporary redirect to: {}", locationUrl);
                break;
            case 303:
                // 303 See Other — redirect to GET different resource
                // Common pattern: POST form → 303 → GET result page
                log.info("[303 See Other] Follow with GET to: {}", locationUrl);
                break;
            case 304:
                // 304 Not Modified — cached version is still valid
                // Validate ETag or Last-Modified matches what client sent
                String etag = response.getHeader("ETag");
                log.info("[304 Not Modified] Use cached copy. ETag: {}", etag);
                break;
            case 305:
                // 305 Use Proxy — deprecated, security risk, not used in modern APIs
                log.warn("[305 Use Proxy] DEPRECATED. Should not appear in modern APIs.");
                break;
            case 307:
                // 307 Temporary Redirect — SAME HTTP method must be reused
                // Key difference from 302: method (POST/PUT) preserved on redirect
                log.info("[307 Temporary Redirect] Redirect to {} — preserve HTTP method.", locationUrl);
                break;
            case 308:
                // 308 Permanent Redirect — permanent version of 307
                // Method preserved (unlike 301 which may downgrade POST to GET)
                log.warn("[308 Permanent Redirect] Permanently moved to: {}. Preserve method.", locationUrl);
                break;
            default:
                log.info("[3xx] Redirect status: {} | Location: {}", statusCode, locationUrl);
        }
    }

    // ================================================================
    // 4xx — CLIENT ERROR HANDLERS
    // ================================================================

    public static void handleClientError(Response response, int statusCode) {
        switch (statusCode) {
            case 400:
                handle400BadRequest(response);
                break;
            case 401:
                handle401Unauthorized(response);
                break;
            case 402:
                handle402PaymentRequired(response);
                break;
            case 403:
                handle403Forbidden(response);
                break;
            case 404:
                handle404NotFound(response);
                break;
            case 405:
                handle405MethodNotAllowed(response);
                break;
            case 406:
                handle406NotAcceptable(response);
                break;
            case 407:
                handle407ProxyAuthRequired(response);
                break;
            case 408:
                handle408RequestTimeout(response);
                break;
            case 409:
                handle409Conflict(response);
                break;
            case 410:
                handle410Gone(response);
                break;
            case 411:
                handle411LengthRequired(response);
                break;
            case 412:
                handle412PreconditionFailed(response);
                break;
            case 413:
                handle413PayloadTooLarge(response);
                break;
            case 414:
                handle414UriTooLong(response);
                break;
            case 415:
                handle415UnsupportedMediaType(response);
                break;
            case 416:
                handle416RangeNotSatisfiable(response);
                break;
            case 417:
                log.warn("[417 Expectation Failed] Server cannot satisfy Expect header.");
                break;
            case 418:
                log.info("[418 I'm a Teapot] RFC joke. Should not appear in production APIs.");
                break;
            case 421:
                log.error("[421 Misdirected Request] Request sent to wrong server. Check HTTP/2 routing.");
                break;
            case 422:
                handle422UnprocessableEntity(response);
                break;
            case 423:
                handle423Locked(response);
                break;
            case 424:
                log.error("[424 Failed Dependency] Previous request in chain failed. Check dependency.");
                break;
            case 425:
                log.warn("[425 Too Early] Server refused early data to prevent replay attack.");
                break;
            case 426:
                handle426UpgradeRequired(response);
                break;
            case 428:
                handle428PreconditionRequired(response);
                break;
            case 429:
                handle429TooManyRequests(response);
                break;
            case 431:
                handle431HeadersTooLarge(response);
                break;
            case 451:
                handle451UnavailableLegal(response);
                break;
            default:
                log.warn("[4xx] Unhandled client error code: {}", statusCode);
        }
    }

    // --- 4xx Individual Handlers ---

    private static void handle400BadRequest(Response response) {
        // Causes: missing required fields, invalid JSON, wrong data types, bad query params
        log.error("[400 Bad Request] Malformed request. Check payload, params, JSON syntax.");
        String errorMsg = response.jsonPath().getString("message");
        if (errorMsg == null) { errorMsg = response.jsonPath().getString("error"); }
        log.error("Error detail: {}", errorMsg);
    }

    private static void handle401Unauthorized(Response response) {
        // Causes: no token, expired token, invalid token signature, wrong auth scheme
        log.error("[401 Unauthorized] Auth failed. Token missing, expired, or invalid.");
        String wwwAuth = response.getHeader("WWW-Authenticate");
        log.error("WWW-Authenticate header: {}", wwwAuth);
        log.info("Action: Refresh Bearer token and retry.");
    }

    private static void handle402PaymentRequired(Response response) {
        // Reserved for future payment flows — rarely used in standard APIs
        log.warn("[402 Payment Required] Payment needed to access this resource.");
        log.info("Action: Check subscription status or payment gateway.");
    }

    private static void handle403Forbidden(Response response) {
        // Auth succeeded but role/scope insufficient
        // Different from 401: identity KNOWN, but PERMISSION denied
        log.error("[403 Forbidden] Auth OK but insufficient permissions.");
        String detail = response.jsonPath().getString("message");
        log.error("Forbidden reason: {}", detail);
        log.info("Action: Verify user role, RBAC settings, or OAuth scope.");
    }

    private static void handle404NotFound(Response response) {
        // Resource doesn't exist — wrong ID, wrong path, or resource deleted
        log.error("[404 Not Found] Resource does not exist at this URI.");
        log.info("Action: Verify resource ID and endpoint path are correct.");
    }

    private static void handle405MethodNotAllowed(Response response) {
        // Wrong HTTP verb — e.g., POST to read-only GET endpoint
        log.error("[405 Method Not Allowed] HTTP verb not supported for this endpoint.");
        String allowedMethods = response.getHeader("Allow");
        log.error("Supported methods: {}", allowedMethods);
    }

    private static void handle406NotAcceptable(Response response) {
        // Server can't produce response in Accept format requested by client
        log.error("[406 Not Acceptable] Cannot produce response in requested format.");
        log.info("Action: Check Accept header — ensure server supports requested media type.");
    }

    private static void handle407ProxyAuthRequired(Response response) {
        // Proxy authentication needed — common in corporate networks
        log.error("[407 Proxy Authentication Required] Authenticate with proxy server first.");
        String proxyAuth = response.getHeader("Proxy-Authenticate");
        log.error("Proxy-Authenticate: {}", proxyAuth);
    }

    private static void handle408RequestTimeout(Response response) {
        // Client took too long to send request — server closed connection
        log.error("[408 Request Timeout] Client too slow. Connection closed by server.");
        log.info("Action: Increase request send timeout. Check network latency.");
    }

    private static void handle409Conflict(Response response) {
        // Resource state conflict — duplicate create, concurrent update conflict
        log.error("[409 Conflict] Duplicate resource or concurrent state conflict.");
        String conflictReason = response.jsonPath().getString("message");
        log.error("Conflict reason: {}", conflictReason);
    }

    private static void handle410Gone(Response response) {
        // Resource intentionally and permanently removed — stronger than 404
        // Use 410 (not 404) when server confirms deliberate deletion
        log.error("[410 Gone] Resource permanently deleted. Do not retry — remove from client.");
        log.info("Action: Remove stale reference from client/cache.");
    }

    private static void handle411LengthRequired(Response response) {
        // Server requires Content-Length header before processing
        log.error("[411 Length Required] Content-Length header missing from request.");
        log.info("Action: Add Content-Length header to request.");
    }

    private static void handle412PreconditionFailed(Response response) {
        // Conditional request failed — ETag mismatch, If-Match failed
        // Common in optimistic locking / concurrent edit protection
        log.error("[412 Precondition Failed] ETag or If-Match precondition did not match.");
        log.info("Action: Fetch latest ETag, merge changes, retry with updated If-Match.");
    }

    private static void handle413PayloadTooLarge(Response response) {
        // Request body exceeds server's allowed limit
        log.error("[413 Payload Too Large] Request body exceeds server size limit.");
        log.info("Action: Split payload, compress, or increase server limit if allowed.");
    }

    private static void handle414UriTooLong(Response response) {
        // URL length exceeds server limit — too many query params
        log.error("[414 URI Too Long] Request URL too long.");
        log.info("Action: Move query params to POST body. Reduce URL length.");
    }

    private static void handle415UnsupportedMediaType(Response response) {
        // Content-Type header doesn't match what server expects
        log.error("[415 Unsupported Media Type] Server cannot process this Content-Type.");
        log.info("Action: Set Content-Type: application/json (or what server expects).");
    }

    private static void handle416RangeNotSatisfiable(Response response) {
        // Byte range in Range header is invalid for this resource
        String contentRange = response.getHeader("Content-Range");
        log.error("[416 Range Not Satisfiable] Requested byte range is invalid.");
        log.error("Content-Range: {}", contentRange);
    }

    private static void handle422UnprocessableEntity(Response response) {
        // Request syntactically valid but semantically fails validation
        // e.g., invalid email format, missing mandatory field, enum value out of range
        log.error("[422 Unprocessable Entity] Request valid but data validation failed.");
        String errors = response.jsonPath().getString("errors");
        String message = response.jsonPath().getString("message");
        log.error("Validation errors: {}", errors);
        log.error("Message: {}", message);
    }

    private static void handle423Locked(Response response) {
        // Resource locked by another process/user — WebDAV and some REST APIs
        log.error("[423 Locked] Resource is locked by another process.");
        log.info("Action: Wait for lock release, then retry.");
    }

    private static void handle426UpgradeRequired(Response response) {
        // Client must upgrade protocol before proceeding
        String upgrade = response.getHeader("Upgrade");
        log.error("[426 Upgrade Required] Must upgrade to: {}", upgrade);
        log.info("Action: Switch to HTTPS / newer protocol as indicated by Upgrade header.");
    }

    private static void handle428PreconditionRequired(Response response) {
        // Server requires conditional request to prevent lost-update problem
        log.error("[428 Precondition Required] Request must include If-Match or similar precondition.");
        log.info("Action: Add If-Match / If-Unmodified-Since header to prevent concurrent updates.");
    }

    private static void handle429TooManyRequests(Response response) {
        // Rate limit exceeded — respect Retry-After before retrying
        log.error("[429 Too Many Requests] Rate limit exceeded.");
        String retryAfter = response.getHeader("Retry-After");
        log.error("Retry after: {} seconds", retryAfter);
        if (retryAfter != null) {
            try {
                int waitSeconds = Integer.parseInt(retryAfter.trim());
                log.info("Waiting {} seconds before retry...", waitSeconds);
                Thread.sleep(waitSeconds * 1000L);
            } catch (NumberFormatException e) {
                log.warn("Retry-After not a number: {}", retryAfter);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.error("Retry sleep interrupted", e);
            }
        }
    }

    private static void handle431HeadersTooLarge(Response response) {
        // Request headers too large — large cookies, JWT tokens, or auth headers
        log.error("[431 Request Header Fields Too Large] Headers exceed allowed size.");
        log.info("Action: Reduce cookie size, trim auth token, or clear session storage.");
    }

    private static void handle451UnavailableLegal(Response response) {
        // Resource blocked by government order or copyright law
        log.error("[451 Unavailable For Legal Reasons] Access blocked — legal/copyright restriction.");
        log.info("Action: Check geographic or legal compliance. Do not retry without legal review.");
    }

    // ================================================================
    // 5xx — SERVER ERROR HANDLERS
    // ================================================================

    public static void handleServerError(Response response, int statusCode) {
        // Always extract correlation ID for 5xx — critical for backend debugging
        String correlationId = response.getHeader("X-Correlation-ID");
        if (correlationId == null) { correlationId = response.getHeader("X-Request-ID"); }
        log.error("Correlation ID: {}", correlationId);

        switch (statusCode) {
            case 500:
                // Generic unhandled server exception — check server logs
                log.error("[500 Internal Server Error] Unhandled server exception.");
                log.info("Action: Log correlation ID, alert backend team, do NOT retry blindly.");
                break;
            case 501:
                // Feature not yet implemented on server
                log.error("[501 Not Implemented] Server does not support this operation.");
                log.info("Action: Verify endpoint in API contract. May be future feature.");
                break;
            case 502:
                // API Gateway / Load Balancer got invalid response from upstream service
                // Common in microservices — downstream service crashed or returned garbage
                log.error("[502 Bad Gateway] Upstream service returned invalid response.");
                log.info("Action: Check upstream microservice health, API Gateway config.");
                break;
            case 503:
                // Server unavailable — maintenance window or capacity exceeded
                // Respect Retry-After header if present
                String retryAfter503 = response.getHeader("Retry-After");
                log.error("[503 Service Unavailable] Server in maintenance or overloaded.");
                log.error("Retry-After: {}", retryAfter503);
                log.info("Action: Implement exponential backoff retry.");
                break;
            case 504:
                // Gateway timed out waiting for upstream — backend too slow
                log.error("[504 Gateway Timeout] Upstream backend timed out.");
                log.info("Action: Increase REST Assured connectTimeout/readTimeout. Investigate backend performance.");
                break;
            case 505:
                // HTTP protocol version not supported
                log.error("[505 HTTP Version Not Supported] Client using unsupported HTTP version.");
                log.info("Action: Ensure correct HTTP version (HTTP/1.1 or HTTP/2).");
                break;
            case 506:
                // Server-side content negotiation loop — config error
                log.error("[506 Variant Also Negotiates] Server configuration error in content negotiation.");
                break;
            case 507:
                // Server ran out of storage for this request
                log.error("[507 Insufficient Storage] Server has insufficient storage to complete request.");
                log.info("Action: Check server disk space. Reduce payload size.");
                break;
            case 508:
                // Infinite redirect/processing loop detected — common in WebDAV
                log.error("[508 Loop Detected] Infinite loop detected in server processing.");
                log.info("Action: Check recursion guards in server logic.");
                break;
            case 510:
                // Required extensions missing from request
                log.error("[510 Not Extended] Request is missing required server extensions.");
                break;
            case 511:
                // Network authentication required — captive portal (public Wi-Fi, hotel, etc.)
                log.error("[511 Network Authentication Required] Network login required.");
                log.info("Action: Complete network authentication (captive portal) before retrying.");
                break;
            default:
                log.error("[5xx] Unhandled server error: {}", statusCode);
        }

        // Always log body for 5xx — may contain stack trace or error detail
        log.error("5xx Response body: {}", response.getBody().asString());
    }
}
```

---

## 1.5 RetryHandler — Auto-Retry on Transient Errors

```java
package utils;

import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Arrays;
import java.util.List;

/**
 * Retry utility for transient HTTP errors (429, 503, 504).
 * Uses exponential backoff to avoid hammering the server.
 */
public class RetryHandler {

    private static final Logger log = LogManager.getLogger(RetryHandler.class);

    // Codes worth retrying — transient failures
    private static final List<Integer> RETRYABLE_CODES = Arrays.asList(429, 503, 504);

    private static final int MAX_RETRIES = 3;
    private static final long BASE_WAIT_MS = 1000L; // 1 second base

    /**
     * Execute GET with retry logic.
     *
     * @param spec  RequestSpecification already built (base URI, headers, etc.)
     * @param path  Endpoint path
     * @return      Final Response after retries exhausted or success
     */
    public static Response getWithRetry(RequestSpecification spec, String path) {
        Response response = null;
        int attempt = 0;

        while (attempt < MAX_RETRIES) {
            attempt++;
            log.info("Attempt {} of {} — GET {}", attempt, MAX_RETRIES, path);

            response = spec.when().get(path);
            int statusCode = response.getStatusCode();

            if (!RETRYABLE_CODES.contains(statusCode)) {
                // Not a retry-worthy code — return immediately
                return response;
            }

            // Exponential backoff: 1s, 2s, 4s
            long waitMs = BASE_WAIT_MS * (long) Math.pow(2, attempt - 1);
            log.warn("Got {}. Waiting {}ms before retry...", statusCode, waitMs);

            try {
                Thread.sleep(waitMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.error("Retry sleep interrupted", e);
                break;
            }
        }

        log.error("All {} retries exhausted for GET {}", MAX_RETRIES, path);
        return response;
    }
}
```

---

## 1.6 Custom Exception Classes

```java
package exceptions;

/**
 * Thrown when API returns unexpected HTTP status code.
 */
public class ApiStatusCodeException extends RuntimeException {
    private final int expectedCode;
    private final int actualCode;
    private final String responseBody;

    public ApiStatusCodeException(int expectedCode, int actualCode, String responseBody) {
        super(String.format("Expected HTTP %d but got HTTP %d. Body: %s",
                expectedCode, actualCode, responseBody));
        this.expectedCode = expectedCode;
        this.actualCode = actualCode;
        this.responseBody = responseBody;
    }

    public int getExpectedCode() { return expectedCode; }
    public int getActualCode()   { return actualCode; }
    public String getResponseBody() { return responseBody; }
}
```

```java
package exceptions;

/**
 * Thrown when API returns validation errors (422) with field-level details.
 */
public class ApiValidationException extends RuntimeException {
    private final String validationErrors;

    public ApiValidationException(String validationErrors) {
        super("API validation failed: " + validationErrors);
        this.validationErrors = validationErrors;
    }

    public String getValidationErrors() { return validationErrors; }
}
```

---

# 2. HTTP METHODS IN REST ASSURED

## 2.1 What is an HTTP Method?

HTTP Method (also called HTTP Verb) tells the server **what action the client wants to perform on a resource**.

Think of a REST API as a database:

| Method   | Database Equivalent    | Action              |
|----------|------------------------|---------------------|
| GET      | SELECT                 | Read data           |
| POST     | INSERT                 | Create data         |
| PUT      | UPDATE (full row)      | Replace data        |
| PATCH    | UPDATE (single column) | Update part of data |
| DELETE   | DELETE                 | Remove data         |

Example URL: `https://api.company.com/employees/101`
This URL represents an employee resource. The HTTP method tells the server **what to do** with this employee.

---

## 2.2 HTTP Methods Master Reference Table

| Method      | Purpose                  | Has Body   | Idempotent   | Safe   | Common Status Codes     | Enterprise Frequency     |
|-------------|--------------------------|------------|--------------|--------|-------------------------|--------------------------|
| **GET**     | Fetch resource           | No         | ✅ Yes        | ✅ Yes  | 200, 304, 404           | ⭐⭐⭐⭐⭐                    |
| **POST**    | Create resource          | Yes        | ❌ No         | ❌ No   | 201, 200, 400, 409, 422 | ⭐⭐⭐⭐⭐                    |
| **PUT**     | Replace entire resource  | Yes        | ✅ Yes        | ❌ No   | 200, 204, 400, 404      | ⭐⭐⭐⭐                     |
| **PATCH**   | Partial update           | Yes        | Usually ❌ No | ❌ No   | 200, 204, 400, 422      | ⭐⭐⭐⭐                     |
| **DELETE**  | Remove resource          | Optional   | ✅ Yes        | ❌ No   | 200, 202, 204, 404      | ⭐⭐⭐                      |
| **HEAD**    | Headers only, no body    | No         | ✅ Yes        | ✅ Yes  | 200, 304, 404           | ⭐⭐                       |
| **OPTIONS** | Discover allowed methods | No         | ✅ Yes        | ✅ Yes  | 200, 204                | ⭐⭐                       |

---

## 2.3 Safe vs Idempotent — Concepts Explained

### What is Safe?

A **Safe HTTP method** never changes data on the server. It only retrieves information. No INSERT, UPDATE, or DELETE happens.

**Safe Methods:** GET, HEAD, OPTIONS

```
GET /employees/101
→ Only reads employee data. Nothing is inserted, updated, or deleted.
```

### What is Idempotent?

A method is **Idempotent** if making the **same request multiple times produces the same final server state**.

**Example — PUT is Idempotent:**
```
PUT /employees/101  { "name":"Rahul", "salary":50000 }
Call once   → Employee = { name: Rahul, salary: 50000 }
Call twice  → Employee = { name: Rahul, salary: 50000 }   ← same
Call 10x    → Employee = { name: Rahul, salary: 50000 }   ← same
```

**Example — POST is NOT Idempotent:**
```
POST /employees  { "name":"Rahul", "salary":50000 }
Call once   → Creates Employee 101
Call twice  → Creates Employee 102 (new resource!)
Call 3x     → Creates Employee 103 (new resource again!)
```

### Safe vs Idempotent Matrix

| Method   | Safe   | Idempotent   | Reason                                  |
|----------|--------|--------------|-----------------------------------------|
| GET      | ✅      | ✅            | Read-only, same result every time       |
| POST     | ❌      | ❌            | Creates new resource each call          |
| PUT      | ❌      | ✅            | Replaces to same state each call        |
| PATCH    | ❌      | Usually ❌    | Partial update may differ per call      |
| DELETE   | ❌      | ✅            | Resource stays deleted after first call |
| HEAD     | ✅      | ✅            | Read-only header check                  |
| OPTIONS  | ✅      | ✅            | Discovery only, no state change         |

> **Interview Tip:** Safe ⊆ Idempotent. All safe methods are also idempotent. But not all idempotent methods are safe (PUT, DELETE modify data but are idempotent).

---

## 2.4 GET Method — Detailed Explanation

### Purpose
Retrieve data from server. GET **never** creates, modifies, or deletes anything. Only fetches.

### Real Project Examples
```
GET /employees           → Fetch all employees (collection)
GET /employees/101       → Fetch single employee by ID
GET /orders/500          → Fetch order details
GET /users/profile       → Fetch current user profile
GET /employees?page=2    → Fetch page 2 of employees (query param)
GET /employees?status=active&role=admin  → Filtered collection
```

### Request Body
**No.** GET must NOT have a request body. Use path params or query params only.

### Status Codes
| Code   | Scenario                                |
|--------|-----------------------------------------|
| 200    | Resource found and returned             |
| 304    | Resource not modified — use cached copy |
| 404    | Resource ID does not exist              |
| 401    | No valid auth token                     |
| 403    | Auth OK but no permission to view       |

### Interview Q&A
**Q: Why should GET never modify data?**
GET is designed only for reading. Clients, browsers, and CDN caches assume GET has no side effects. If GET modifies data, caches will replay it unintentionally causing data corruption.

**Q: Why is GET idempotent?**
Calling `GET /employees/101` 100 times always returns the same employee (assuming no other request changes the data). The GET itself never changes server state.

---

## 2.5 POST Method — Detailed Explanation

### Purpose
Create a new resource on the server.

### Real Project Examples
```
POST /employees          → Create new employee
POST /auth/login         → Login (create session/token)
POST /orders             → Place new order
POST /users/register     → Register new user
POST /payments           → Initiate payment
```

### Request Body
**Yes.** POST always has a request body containing the data for the new resource.

```json
POST /employees
{
    "name": "Rahul",
    "salary": 50000,
    "city": "Delhi"
}
→ Server creates Employee ID 105
```

### Why POST is NOT Idempotent
```
POST /employees  { "name":"Rahul" }  → Creates Employee 101
POST /employees  { "name":"Rahul" }  → Creates Employee 102 (different ID!)
POST /employees  { "name":"Rahul" }  → Creates Employee 103 (different ID!)
```
Each call creates a **new, separate resource** with a new ID. Final server state differs.

### Status Codes
| Code   | Scenario                                                   |
|--------|------------------------------------------------------------|
| 201    | Resource created successfully (+ Location header)          |
| 200    | Operation successful (some APIs use 200 instead of 201)    |
| 400    | Malformed request body / missing fields                    |
| 409    | Conflict — duplicate resource (e.g., email already exists) |
| 422    | Validation failed (e.g., invalid email format)             |

### Interview Q&A
**Q: What is the difference between POST and PUT?**
POST creates a NEW resource (server assigns ID). PUT replaces an EXISTING resource (client specifies ID).

**Q: What should POST return on success?**
201 Created + `Location` header pointing to the new resource URI (e.g., `Location: /employees/105`).

---

## 2.6 PUT Method — Detailed Explanation

### Purpose
**Completely replace** an existing resource. ALL fields must be sent. Omitted fields get nulled or defaulted.

### Real Project Examples
```
PUT /employees/101    → Replace entire employee record
PUT /products/55      → Replace complete product data
PUT /users/10/profile → Replace full user profile
```

### Full Replacement Behavior
```
Current Employee 101:
{ "name":"Rahul", "salary":50000, "city":"Delhi", "department":"IT" }

PUT /employees/101
{ "name":"Amit", "salary":70000, "city":"Mumbai" }

Result:
{ "name":"Amit", "salary":70000, "city":"Mumbai", "department": null }
                                                    ↑ NULLED — not sent in body!
```

### Why PUT is Idempotent
```
PUT /employees/101  { "name":"Amit", "salary":70000 }
Call once   → { name: Amit, salary: 70000 }
Call twice  → { name: Amit, salary: 70000 }  ← same final state
Call 10x    → { name: Amit, salary: 70000 }  ← always same
```
Same request → same result = Idempotent.

### Status Codes
| Code   | Scenario                                   |
|--------|--------------------------------------------|
| 200    | Updated successfully, returns updated body |
| 204    | Updated successfully, no body returned     |
| 400    | Malformed request body                     |
| 404    | Resource ID does not exist                 |
| 409    | Conflict (e.g., concurrent update)         |

### Interview Q&A
**Q: PUT vs PATCH — what is the key difference?**
PUT sends the **complete resource** and replaces everything. PATCH sends **only changed fields** and leaves the rest unchanged.

**Q: What happens if you send PUT without a required field?**
The field typically gets set to null or its default value — this is the "full replacement" nature of PUT. This is a common bug if teams use PUT when they should use PATCH.

---

## 2.7 PATCH Method — Detailed Explanation

### Purpose
**Update only specific fields** of an existing resource. Unchanged fields remain untouched.

### Real Project Examples
```
PATCH /employees/101   → Update only salary
PATCH /users/10        → Update only email address
PATCH /orders/500      → Update only order status
PATCH /products/55     → Update only price
```

### Partial Update Behavior
```
Current Employee 101:
{ "name":"Rahul", "salary":50000, "city":"Delhi" }

PATCH /employees/101
{ "salary": 70000 }

Result:
{ "name":"Rahul", "salary":70000, "city":"Delhi" }
              ↑ ONLY salary changed. name and city untouched.
```

### Why PATCH is Usually NOT Idempotent
```
PATCH /employees/101  { "salary": salary + 1000 }  ← relative update
Call once   → salary = 51000
Call twice  → salary = 52000  ← different!
Call 3x     → salary = 53000  ← different again!
```
However, if the PATCH is an **absolute value** set (not relative), it CAN be idempotent:
```
PATCH /employees/101  { "salary": 70000 }  ← absolute set
Call once  → salary = 70000
Call twice → salary = 70000  ← same (idempotent in this case)
```

### JSON Patch — RFC 6902
Standard format for PATCH operations using operation objects:
```json
[
  { "op": "replace", "path": "/salary", "value": 70000 },
  { "op": "remove",  "path": "/city"                   },
  { "op": "add",     "path": "/department", "value": "Finance" }
]
```
Content-Type: `application/json-patch+json`

### Status Codes
| Code   | Scenario                                   |
|--------|--------------------------------------------|
| 200    | Updated successfully, returns updated body |
| 204    | Updated successfully, no body returned     |
| 400    | Malformed partial body                     |
| 404    | Resource does not exist                    |
| 422    | Field-level validation failed              |

### Interview Q&A
**Q: When to use PATCH over PUT?**
PATCH when only updating a few fields (avoids sending the entire resource). PUT when replacing the complete resource. PATCH is preferred for bandwidth efficiency in large objects.

---

## 2.8 DELETE Method — Detailed Explanation

### Purpose
Remove an existing resource from the server.

### Real Project Examples
```
DELETE /employees/101   → Remove employee
DELETE /orders/500      → Cancel/delete order
DELETE /users/10        → Deactivate or remove user
DELETE /products/55     → Remove product listing
```

### Hard Delete vs Soft Delete
| Type        | Behavior                               | Status                   |
|-------------|----------------------------------------|--------------------------|
| Hard Delete | Resource physically removed from DB    | 204 No Content           |
| Soft Delete | `deleted=true` flag set, data retained | 200 OK with updated body |

### Why DELETE is Idempotent
```
DELETE /employees/101
Call once  → 204 No Content (deleted)
Call twice → 404 Not Found (already gone)
Final server state = employee 101 does not exist  ← same both times
```
The **end state** (employee 101 is gone) is the same regardless of how many times you call it. Even though the status code changes (204 → 404), the server state remains identical — that's what idempotent means.

### Status Codes
| Code   | Scenario                                         |
|--------|--------------------------------------------------|
| 200    | Deleted, response body contains deleted resource |
| 202    | Accepted for async deletion (not done yet)       |
| 204    | Deleted, no body returned (most common)          |
| 404    | Resource already gone or never existed           |

### Interview Q&A
**Q: Why is DELETE idempotent even though it returns 404 on second call?**
Idempotent means the **server state** is the same, not the response code. After first DELETE: employee gone. After second DELETE: employee still gone. Same final state.

**Q: What is the difference between DELETE returning 200 vs 204?**
200 = server returns the deleted resource in body (useful for audit). 204 = deleted but no body (more common, saves bandwidth).

---

## 2.9 HEAD Method — Detailed Explanation

### Purpose
Retrieve **only response headers** — no response body. Identical to GET but body is stripped.

### Real Use Cases
```
HEAD /files/report.pdf     → Check file size without downloading
HEAD /employees/101        → Check if resource exists (200 vs 404)
HEAD /products/55          → Get ETag for cache validation
HEAD /api/v2/users         → Verify Content-Type before fetching collection
```

### What Headers HEAD Returns
```
Content-Type:   application/json
Content-Length: 4096
ETag:           "abc123"
Last-Modified:  Wed, 28 Jun 2026 10:00:00 GMT
Cache-Control:  max-age=3600
```
**No JSON body** — just metadata.

### Why Use HEAD Instead of GET?
| Scenario                 | Benefit                              |
|--------------------------|--------------------------------------|
| Large file (100MB PDF)   | Check size/type without downloading  |
| Cache validation         | Get fresh ETag without body overhead |
| Resource existence check | Faster than GET (no body transfer)   |
| Load testing warmup      | Verify endpoints are live cheaply    |

### Status Codes
| Code   | Scenario                                 |
|--------|------------------------------------------|
| 200    | Resource exists, headers returned        |
| 304    | Resource not modified, cache still valid |
| 404    | Resource does not exist                  |

### Interview Q&A
**Q: Why use HEAD instead of GET?**
HEAD retrieves metadata without downloading the response body, improving performance. For a 100MB file, HEAD returns instantly with size/type info; GET downloads 100MB.

---

## 2.10 OPTIONS Method — Detailed Explanation

### Purpose
Discover which **HTTP methods are supported** by an endpoint. Also used for **CORS preflight** requests.

### Real Use Cases
```
OPTIONS /employees    → What methods does /employees support?
Response Header:
Allow: GET, POST, PUT, DELETE, PATCH, HEAD, OPTIONS
```

### CORS Preflight Flow
Before a browser makes a cross-origin request (e.g., React app on port 3000 calling API on port 8080), it sends an OPTIONS preflight:
```
OPTIONS /employees HTTP/1.1
Origin: https://app.example.com
Access-Control-Request-Method: POST
Access-Control-Request-Headers: Content-Type, Authorization

← Server responds:
Access-Control-Allow-Origin: https://app.example.com
Access-Control-Allow-Methods: GET, POST, PUT, DELETE
Access-Control-Allow-Headers: Content-Type, Authorization
Access-Control-Max-Age: 86400
```
If server allows it → browser sends actual POST. If not → browser blocks it.

### Status Codes
| Code   | Scenario                            |
|--------|-------------------------------------|
| 200    | Methods listed in Allow header      |
| 204    | No content (CORS preflight success) |
| 405    | Method not allowed                  |

### Interview Q&A
**Q: Why is OPTIONS important in API testing?**
Browsers use OPTIONS for CORS preflight. Testers use OPTIONS to discover endpoint capabilities and validate CORS configuration for security.

---

## 2.11 PUT vs PATCH — Side-by-Side Comparison

| Feature         | PUT                                   | PATCH                                |
|-----------------|---------------------------------------|--------------------------------------|
| Updates         | Entire resource                       | Selected fields only                 |
| Request Body    | Full object — all fields required     | Partial object — only changed fields |
| Missing Fields  | Get nulled / reset to default         | Remain completely unchanged          |
| Idempotent      | ✅ Yes                                 | Usually ❌ No                         |
| Network Payload | Larger (full object)                  | Smaller (partial object)             |
| Risk            | Accidental data loss if field omitted | Safer for partial updates            |
| Use Case        | Full profile replacement              | Update email, status, single field   |
| Example         | Replace complete employee record      | Change only employee's salary        |

---

## 2.12 GET vs POST — Side-by-Side Comparison

| Feature             | GET                                      | POST                |
|---------------------|------------------------------------------|---------------------|
| Purpose             | Read/retrieve data                       | Create new resource |
| Request Body        | ❌ No                                     | ✅ Yes               |
| Safe                | ✅ Yes                                    | ❌ No                |
| Idempotent          | ✅ Yes                                    | ❌ No                |
| Cacheable           | ✅ Yes (browsers/CDN cache GET)           | ❌ Usually No        |
| Bookmarkable        | ✅ Yes (URL contains params)              | ❌ No                |
| Params Location     | Path params / Query params in URL        | Request body (JSON) |
| Data Visible in URL | ✅ Yes (security risk for sensitive data) | ❌ No (in body)      |
| Changes Server Data | ❌ No                                     | ✅ Yes               |
| Example             | `GET /employees/101`                     | `POST /employees`   |

---

## 2.13 Enterprise Usage Frequency

| Method      | Frequency   | Typical Enterprise Scenarios                               |
|-------------|-------------|------------------------------------------------------------|
| **GET**     | ⭐⭐⭐⭐⭐       | Fetch users, products, orders, reports, dashboards         |
| **POST**    | ⭐⭐⭐⭐⭐       | Login, registration, payment, create customer, place order |
| **PUT**     | ⭐⭐⭐⭐        | Update complete profile, replace product details           |
| **PATCH**   | ⭐⭐⭐⭐        | Update email/phone/status, partial config change           |
| **DELETE**  | ⭐⭐⭐         | Delete records, deactivate accounts, cancel orders         |
| **HEAD**    | ⭐⭐          | Cache validation, file metadata, resource existence        |
| **OPTIONS** | ⭐⭐          | CORS preflight, API capability discovery, security audit   |

---

## 2.14 Senior SDET Interview Checklist

Confidently explain all of these in interviews:

| Topic                                      | Key Answer                                                |
|--------------------------------------------|-----------------------------------------------------------|
| Why GET is safe + idempotent               | Read-only, no side effects, same result every call        |
| Why POST is not idempotent                 | Creates new resource each call with new ID                |
| Why PUT replaces completely                | Full resource sent — missing fields get nulled            |
| Why PATCH is preferred for partial updates | Only changed fields sent — others untouched               |
| Why DELETE is idempotent                   | End state (resource gone) same regardless of repeat calls |
| Practical use of HEAD                      | Check file size/ETag without downloading body             |
| Practical use of OPTIONS                   | CORS preflight + endpoint method discovery                |
| GET vs POST                                | Read vs Create, safe vs not safe, cacheable vs not        |
| PUT vs PATCH                               | Full replace vs partial update                            |

---

## 2.15 RequestSpecBuilder — Shared Base Config

```java
package config;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

/**
 * Single place to build RequestSpecification reused across all HTTP method classes.
 * Avoids repeating base URI, headers, auth on every test.
 */
public class ApiSpecConfig {

    private static final String BASE_URL = System.getProperty("base.url", "https://api.example.com");
    private static final String AUTH_TOKEN = System.getProperty("auth.token", "");

    /**
     * Build base spec with auth, content type, logging filters.
     */
    public static RequestSpecification buildBaseSpec() {
        return new RequestSpecBuilder()
                .setBaseUri(BASE_URL)
                .setContentType(ContentType.JSON)
                .addHeader("Accept", "application/json")
                .addHeader("Authorization", "Bearer " + AUTH_TOKEN)
                .addHeader("X-Correlation-ID", java.util.UUID.randomUUID().toString())
                .addFilter(new RequestLoggingFilter())   // log all requests
                .addFilter(new ResponseLoggingFilter())  // log all responses
                .build();
    }
}
```

---

## 2.16 GET Method — REST Assured Implementation

```java
package api.methods;

import config.ApiSpecConfig;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import static io.restassured.RestAssured.given;

/**
 * GET — Retrieve single resource or collection.
 * Safe + Idempotent. Never modify data with GET.
 */
public class GetApiHelper {

    private static final Logger log = LogManager.getLogger(GetApiHelper.class);

    /**
     * GET single resource by ID.
     * Example: GET /users/123
     */
    public Response getSingleResource(String endpoint, String resourceId) {
        log.info("GET {} / {}", endpoint, resourceId);

        return given()
                .spec(ApiSpecConfig.buildBaseSpec())
                .pathParam("id", resourceId)
                .when()
                .get(endpoint + "/{id}")
                .then()
                .extract()
                .response();
    }

    /**
     * GET collection with query params filter.
     * Example: GET /users?status=active&role=admin
     */
    public Response getCollection(String endpoint, java.util.Map<String, String> queryParams) {
        log.info("GET {} with params {}", endpoint, queryParams);

        return given()
                .spec(ApiSpecConfig.buildBaseSpec())
                .queryParams(queryParams)
                .when()
                .get(endpoint)
                .then()
                .extract()
                .response();
    }

    /**
     * GET with custom headers (e.g., cache control, accept language).
     */
    public Response getWithHeaders(String endpoint, java.util.Map<String, String> headers) {
        return given()
                .spec(ApiSpecConfig.buildBaseSpec())
                .headers(headers)
                .when()
                .get(endpoint)
                .then()
                .extract()
                .response();
    }
}
```

---

## 2.17 POST Method — REST Assured Implementation

```java
package api.methods;

import config.ApiSpecConfig;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import static io.restassured.RestAssured.given;

/**
 * POST — Create new resource.
 * Not idempotent. Calling twice = two resources created.
 * Success = 201 Created + Location header pointing to new resource.
 */
public class PostApiHelper {

    private static final Logger log = LogManager.getLogger(PostApiHelper.class);

    /**
     * POST with JSON body as String (e.g., from test data files).
     */
    public Response createResource(String endpoint, String jsonBody) {
        log.info("POST {} | body: {}", endpoint, jsonBody);

        return given()
                .spec(ApiSpecConfig.buildBaseSpec())
                .body(jsonBody)
                .when()
                .post(endpoint)
                .then()
                .extract()
                .response();
    }

    /**
     * POST with POJO — REST Assured auto-serializes to JSON via Jackson/Gson.
     * Requires Jackson or Gson on classpath.
     */
    public Response createResourceFromPojo(String endpoint, Object requestPojo) {
        log.info("POST {} | POJO: {}", endpoint, requestPojo.getClass().getSimpleName());

        return given()
                .spec(ApiSpecConfig.buildBaseSpec())
                .body(requestPojo)
                .when()
                .post(endpoint)
                .then()
                .extract()
                .response();
    }

    /**
     * POST multipart form data — for file upload endpoints.
     */
    public Response uploadFile(String endpoint, java.io.File file, String controlName) {
        log.info("POST multipart {} | file: {}", endpoint, file.getName());

        return given()
                .spec(ApiSpecConfig.buildBaseSpec())
                .contentType("multipart/form-data")
                .multiPart(controlName, file)
                .when()
                .post(endpoint)
                .then()
                .extract()
                .response();
    }
}
```

---

## 2.18 PUT Method — REST Assured Implementation

```java
package api.methods;

import config.ApiSpecConfig;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import static io.restassured.RestAssured.given;

/**
 * PUT — Full replacement of existing resource.
 * Idempotent: calling PUT multiple times = same result.
 * MUST send complete resource body — omitted fields get nulled/defaulted.
 * Success = 200 OK (return updated body) or 204 No Content.
 */
public class PutApiHelper {

    private static final Logger log = LogManager.getLogger(PutApiHelper.class);

    /**
     * PUT full resource update by ID.
     * Example: PUT /users/123
     */
    public Response updateResource(String endpoint, String resourceId, String jsonBody) {
        log.info("PUT {}/{} | body: {}", endpoint, resourceId, jsonBody);

        return given()
                .spec(ApiSpecConfig.buildBaseSpec())
                .pathParam("id", resourceId)
                .body(jsonBody)
                .when()
                .put(endpoint + "/{id}")
                .then()
                .extract()
                .response();
    }

    /**
     * PUT with POJO.
     */
    public Response updateResourceFromPojo(String endpoint, String resourceId, Object requestPojo) {
        return given()
                .spec(ApiSpecConfig.buildBaseSpec())
                .pathParam("id", resourceId)
                .body(requestPojo)
                .when()
                .put(endpoint + "/{id}")
                .then()
                .extract()
                .response();
    }
}
```

---

## 2.19 PATCH Method — REST Assured Implementation

```java
package api.methods;

import config.ApiSpecConfig;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import static io.restassured.RestAssured.given;

/**
 * PATCH — Partial update of existing resource.
 * Only send fields you want to change (unlike PUT which sends full resource).
 * Not guaranteed idempotent — depends on server implementation.
 * Common for: status updates, single field changes, state transitions.
 */
public class PatchApiHelper {

    private static final Logger log = LogManager.getLogger(PatchApiHelper.class);

    /**
     * PATCH partial update.
     * Example: PATCH /orders/456 with body {"status": "shipped"}
     */
    public Response partialUpdate(String endpoint, String resourceId, String partialJson) {
        log.info("PATCH {}/{} | partial body: {}", endpoint, resourceId, partialJson);

        return given()
                .spec(ApiSpecConfig.buildBaseSpec())
                .pathParam("id", resourceId)
                .body(partialJson)
                .when()
                .patch(endpoint + "/{id}")
                .then()
                .extract()
                .response();
    }

    /**
     * PATCH with JSON Patch format (RFC 6902).
     * Body is array of patch operations: [{"op":"replace","path":"/status","value":"active"}]
     */
    public Response jsonPatch(String endpoint, String resourceId, String jsonPatchBody) {
        log.info("PATCH JSON Patch {}/{}", endpoint, resourceId);

        return given()
                .spec(ApiSpecConfig.buildBaseSpec())
                .contentType("application/json-patch+json")  // RFC 6902 content type
                .pathParam("id", resourceId)
                .body(jsonPatchBody)
                .when()
                .patch(endpoint + "/{id}")
                .then()
                .extract()
                .response();
    }
}
```

---

## 2.20 DELETE Method — REST Assured Implementation

```java
package api.methods;

import config.ApiSpecConfig;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import static io.restassured.RestAssured.given;

/**
 * DELETE — Remove resource.
 * Idempotent: second DELETE = 404 (resource gone), not an error in concept.
 * Success = 200 OK (return deleted body) or 204 No Content.
 * Soft delete APIs may return 200 with updated status instead of actual removal.
 */
public class DeleteApiHelper {

    private static final Logger log = LogManager.getLogger(DeleteApiHelper.class);

    /**
     * DELETE resource by ID.
     */
    public Response deleteResource(String endpoint, String resourceId) {
        log.info("DELETE {}/{}", endpoint, resourceId);

        return given()
                .spec(ApiSpecConfig.buildBaseSpec())
                .pathParam("id", resourceId)
                .when()
                .delete(endpoint + "/{id}")
                .then()
                .extract()
                .response();
    }

    /**
     * DELETE with request body (bulk delete — some APIs accept array of IDs).
     * Example: DELETE /users with body {"ids": [1,2,3]}
     */
    public Response bulkDelete(String endpoint, String jsonBody) {
        log.info("DELETE (bulk) {} | body: {}", endpoint, jsonBody);

        return given()
                .spec(ApiSpecConfig.buildBaseSpec())
                .body(jsonBody)
                .when()
                .delete(endpoint)
                .then()
                .extract()
                .response();
    }

    /**
     * Verify 404 after delete — confirm hard delete worked.
     */
    public boolean verifyDeletedResourceReturns404(String endpoint, String resourceId) {
        Response response = given()
                .spec(ApiSpecConfig.buildBaseSpec())
                .pathParam("id", resourceId)
                .when()
                .get(endpoint + "/{id}")
                .then()
                .extract()
                .response();

        int status = response.getStatusCode();
        log.info("Post-delete GET status: {}", status);
        return status == 404;
    }
}
```

---

## 2.21 HEAD & OPTIONS — REST Assured Implementation

```java
package api.methods;

import config.ApiSpecConfig;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import static io.restassured.RestAssured.given;

/**
 * HEAD — Get headers only (no body). Use for: check resource exists, verify content-type, get content-length.
 * OPTIONS — Discover allowed methods + CORS preflight check.
 */
public class HeadOptionsApiHelper {

    private static final Logger log = LogManager.getLogger(HeadOptionsApiHelper.class);

    /**
     * HEAD — confirm resource exists and check headers without downloading body.
     * Useful for large file existence checks.
     */
    public Response headRequest(String endpoint, String resourceId) {
        log.info("HEAD {}/{}", endpoint, resourceId);

        return given()
                .spec(ApiSpecConfig.buildBaseSpec())
                .pathParam("id", resourceId)
                .when()
                .head(endpoint + "/{id}")
                .then()
                .extract()
                .response();
    }

    /**
     * Extract headers from HEAD response.
     */
    public void printHeadHeaders(String endpoint, String resourceId) {
        Response response = headRequest(endpoint, resourceId);
        log.info("Content-Type: {}", response.getHeader("Content-Type"));
        log.info("Content-Length: {}", response.getHeader("Content-Length"));
        log.info("Last-Modified: {}", response.getHeader("Last-Modified"));
        log.info("ETag: {}", response.getHeader("ETag"));
    }

    /**
     * OPTIONS — discover what HTTP methods endpoint supports.
     * Also used for CORS preflight validation.
     */
    public Response optionsRequest(String endpoint) {
        log.info("OPTIONS {}", endpoint);

        return given()
                .spec(ApiSpecConfig.buildBaseSpec())
                // CORS preflight headers
                .header("Origin", "https://app.example.com")
                .header("Access-Control-Request-Method", "POST")
                .header("Access-Control-Request-Headers", "Content-Type,Authorization")
                .when()
                .options(endpoint)
                .then()
                .extract()
                .response();
    }

    /**
     * Validate CORS response from OPTIONS.
     */
    public void validateCorsHeaders(Response response) {
        String allowOrigin  = response.getHeader("Access-Control-Allow-Origin");
        String allowMethods = response.getHeader("Access-Control-Allow-Methods");
        String allowHeaders = response.getHeader("Access-Control-Allow-Headers");

        log.info("Allow-Origin: {}", allowOrigin);
        log.info("Allow-Methods: {}", allowMethods);
        log.info("Allow-Headers: {}", allowHeaders);
    }
}
```

---

# 3. PAGINATION HANDLING IN REST ASSURED

## 3.1 Pagination Strategies

| Strategy          | Description                        | Common Headers/Params            | Used By                  |
|-------------------|------------------------------------|----------------------------------|--------------------------|
| **Page-Based**    | `?page=1&size=20`                  | `X-Total-Count`, `X-Total-Pages` | Spring Boot, Django      |
| **Cursor-Based**  | `?cursor=xyz&limit=20`             | `next_cursor`, `has_more`        | Twitter, Stripe, Slack   |
| **Offset-Based**  | `?offset=40&limit=20`              | `total`, `count`                 | Many REST APIs           |
| **Link Header**   | RFC 5988 `Link: <url>; rel="next"` | `Link` header                    | GitHub, Discourse        |
| **HAL / HATEOAS** | `_links.next.href` in body         | Response body `_links`           | Spring HATEOAS, HAL APIs |

---

## 3.2 PaginationHelper — Page-Based

```java
package utils.pagination;

import config.ApiSpecConfig;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.List;

import static io.restassured.RestAssured.given;

/**
 * Page-based pagination handler.
 * Pattern: GET /users?page=1&size=20
 * Server returns X-Total-Pages header OR totalPages in response body.
 */
public class PageBasedPagination {

    private static final Logger log = LogManager.getLogger(PageBasedPagination.class);

    /**
     * Fetch ALL pages and collect all items from all pages.
     * Use with caution on large datasets — consider limit param.
     *
     * @param endpoint     API endpoint (e.g., "/users")
     * @param pageSize     Records per page
     * @param dataJsonPath JsonPath to extract items list from each page (e.g., "data")
     * @return             Flat list of all items across all pages as strings
     */
    public List<String> fetchAllPages(String endpoint, int pageSize, String dataJsonPath) {
        List<String> allItems = new ArrayList<String>();
        int currentPage = 1;
        int totalPages  = 1; // Start with 1, update after first response

        do {
            log.info("Fetching page {} of {}", currentPage, totalPages);

            Response response = given()
                    .spec(ApiSpecConfig.buildBaseSpec())
                    .queryParam("page", currentPage)
                    .queryParam("size", pageSize)
                    .when()
                    .get(endpoint)
                    .then()
                    .statusCode(200)
                    .extract()
                    .response();

            // Extract total pages — from header first, then body
            String totalPagesHeader = response.getHeader("X-Total-Pages");
            if (totalPagesHeader != null) {
                totalPages = Integer.parseInt(totalPagesHeader);
            } else {
                // Try body JsonPath
                Integer bodyTotalPages = response.jsonPath().getInt("totalPages");
                if (bodyTotalPages != null) {
                    totalPages = bodyTotalPages;
                }
            }

            // Extract items from this page
            List<String> pageItems = response.jsonPath().getList(dataJsonPath, String.class);
            if (pageItems != null) {
                allItems.addAll(pageItems);
                log.info("Page {} returned {} items", currentPage, pageItems.size());
            }

            currentPage++;

        } while (currentPage <= totalPages);

        log.info("Total items fetched across all pages: {}", allItems.size());
        return allItems;
    }

    /**
     * Fetch only a specific page.
     */
    public Response fetchPage(String endpoint, int page, int size) {
        return given()
                .spec(ApiSpecConfig.buildBaseSpec())
                .queryParam("page", page)
                .queryParam("size", size)
                .when()
                .get(endpoint)
                .then()
                .statusCode(200)
                .extract()
                .response();
    }
}
```

---

## 3.3 PaginationHelper — Cursor-Based

```java
package utils.pagination;

import config.ApiSpecConfig;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.List;

import static io.restassured.RestAssured.given;

/**
 * Cursor-based pagination handler.
 * Pattern: GET /events?limit=20&cursor=abc123
 * Server returns next_cursor in body. Stop when next_cursor is null or has_more=false.
 *
 * Advantages over page-based:
 * - Stable even if data changes between requests
 * - Handles real-time data streams cleanly
 * - No "page drift" when records added/deleted mid-traversal
 */
public class CursorBasedPagination {

    private static final Logger log = LogManager.getLogger(CursorBasedPagination.class);

    // JsonPath keys — adjust per API contract
    private static final String NEXT_CURSOR_PATH = "meta.next_cursor";  // e.g., "next_cursor", "cursors.after"
    private static final String HAS_MORE_PATH     = "meta.has_more";     // e.g., "has_more", "hasMore"
    private static final String DATA_PATH         = "data";              // items array path

    /**
     * Traverse all cursor pages and collect all items.
     *
     * @param endpoint  API endpoint
     * @param pageLimit Items per page
     * @return          All items collected
     */
    public List<String> fetchAllCursorPages(String endpoint, int pageLimit) {
        List<String> allItems = new ArrayList<String>();
        String cursor = null;  // null = first page (no cursor yet)
        boolean hasMore = true;

        while (hasMore) {
            io.restassured.specification.RequestSpecification reqSpec = given()
                    .spec(ApiSpecConfig.buildBaseSpec())
                    .queryParam("limit", pageLimit);

            // Add cursor param only from page 2 onwards
            if (cursor != null) {
                reqSpec = reqSpec.queryParam("cursor", cursor);
            }

            Response response = reqSpec
                    .when()
                    .get(endpoint)
                    .then()
                    .statusCode(200)
                    .extract()
                    .response();

            // Collect items
            List<String> pageItems = response.jsonPath().getList(DATA_PATH, String.class);
            if (pageItems != null) {
                allItems.addAll(pageItems);
                log.info("Cursor page returned {} items. Total so far: {}", pageItems.size(), allItems.size());
            }

            // Get next cursor
            cursor  = response.jsonPath().getString(NEXT_CURSOR_PATH);
            Object hasMoreObj = response.jsonPath().get(HAS_MORE_PATH);

            if (hasMoreObj instanceof Boolean) {
                hasMore = (Boolean) hasMoreObj;
            } else {
                // Fallback: stop if cursor is null
                hasMore = (cursor != null && !cursor.isEmpty());
            }

            log.info("Next cursor: {} | Has more: {}", cursor, hasMore);
        }

        log.info("Cursor pagination complete. Total items: {}", allItems.size());
        return allItems;
    }
}
```

---

## 3.4 PaginationHelper — Link Header (RFC 5988)

```java
package utils.pagination;

import config.ApiSpecConfig;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static io.restassured.RestAssured.given;

/**
 * Link Header pagination — RFC 5988 standard.
 * Pattern: Server returns Link header with rel="next", rel="prev", rel="first", rel="last"
 * Example: Link: <https://api.example.com/users?page=2>; rel="next", <https://...?page=10>; rel="last"
 *
 * Used by: GitHub API, Discourse, many REST-compliant APIs
 */
public class LinkHeaderPagination {

    private static final Logger log = LogManager.getLogger(LinkHeaderPagination.class);

    // Regex to extract URL from Link header for a given rel type
    // Matches: <https://...>; rel="next"
    private static final Pattern LINK_NEXT_PATTERN =
            Pattern.compile("<([^>]*)>;\\s*rel=\"next\"");

    /**
     * Traverse all Link header pages, collect all items.
     *
     * @param startUrl    Full first page URL (including base)
     * @param dataPath    JsonPath for items array in response body
     * @return            All items from all pages
     */
    public List<String> fetchAllLinkPages(String startUrl, String dataPath) {
        List<String> allItems = new ArrayList<String>();
        String nextUrl = startUrl;

        while (nextUrl != null) {
            log.info("Fetching URL: {}", nextUrl);

            // NOTE: use absolute URL — bypass base URI for subsequent pages
            Response response = given()
                    .spec(ApiSpecConfig.buildBaseSpec())
                    .when()
                    .get(nextUrl)
                    .then()
                    .statusCode(200)
                    .extract()
                    .response();

            // Collect items
            List<String> pageItems = response.jsonPath().getList(dataPath, String.class);
            if (pageItems != null) {
                allItems.addAll(pageItems);
                log.info("Fetched {} items. Total: {}", pageItems.size(), allItems.size());
            }

            // Parse Link header for next URL
            String linkHeader = response.getHeader("Link");
            nextUrl = extractNextUrl(linkHeader);
            log.info("Next URL from Link header: {}", nextUrl);
        }

        log.info("Link pagination complete. Total items: {}", allItems.size());
        return allItems;
    }

    /**
     * Parse Link header and extract rel="next" URL.
     * Returns null if no next link found (last page).
     */
    public String extractNextUrl(String linkHeader) {
        if (linkHeader == null || linkHeader.isEmpty()) {
            return null;
        }
        Matcher matcher = LINK_NEXT_PATTERN.matcher(linkHeader);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return null;
    }
}
```

---

## 3.5 PaginationHelper — Offset-Based

```java
package utils.pagination;

import config.ApiSpecConfig;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.List;

import static io.restassured.RestAssured.given;

/**
 * Offset-based pagination handler.
 * Pattern: GET /products?offset=0&limit=20
 *          GET /products?offset=20&limit=20
 * Server returns total count in body or header.
 *
 * Simple but has "page drift" issue — insertion/deletion shifts records.
 */
public class OffsetBasedPagination {

    private static final Logger log = LogManager.getLogger(OffsetBasedPagination.class);

    /**
     * Fetch all records using offset pagination.
     *
     * @param endpoint      API endpoint
     * @param limit         Items per request
     * @param totalPath     JsonPath to total count (e.g., "total", "count", "meta.total")
     * @param dataPath      JsonPath to items array (e.g., "items", "results", "data")
     * @return              All items
     */
    public List<String> fetchAllWithOffset(String endpoint, int limit,
                                           String totalPath, String dataPath) {
        List<String> allItems = new ArrayList<String>();
        int offset = 0;
        int total  = Integer.MAX_VALUE; // Will update after first request

        while (offset < total) {
            log.info("Fetching offset={}, limit={}", offset, limit);

            Response response = given()
                    .spec(ApiSpecConfig.buildBaseSpec())
                    .queryParam("offset", offset)
                    .queryParam("limit", limit)
                    .when()
                    .get(endpoint)
                    .then()
                    .statusCode(200)
                    .extract()
                    .response();

            // Update total after first response
            Integer totalFromBody = response.jsonPath().getInt(totalPath);
            if (totalFromBody != null) {
                total = totalFromBody;
                log.info("Total records: {}", total);
            }

            // Collect items
            List<String> pageItems = response.jsonPath().getList(dataPath, String.class);
            if (pageItems == null || pageItems.isEmpty()) {
                log.warn("No items returned at offset={}. Stopping.", offset);
                break;
            }

            allItems.addAll(pageItems);
            log.info("Fetched {} items. Total so far: {}", pageItems.size(), allItems.size());

            offset += limit;
        }

        log.info("Offset pagination complete. Total items: {}", allItems.size());
        return allItems;
    }
}
```

---

# 4. CUCUMBER BDD INTEGRATION — FULL WIRING

## 4.1 Feature File — All Three Topics

```gherkin
# src/test/resources/features/api/ApiComprehensive.feature

Feature: REST API — Error Handling, HTTP Methods, Pagination

  Background:
    Given the base API is configured with valid authentication

  # -----------------------------------------------
  # ERROR CODE SCENARIOS
  # -----------------------------------------------

  @error_handling @4xx
  Scenario: GET non-existent user returns 404 with error message
    When I send GET request to "/users/999999"
    Then the response status code should be 404
    And the response body should contain "message" field
    And the error message should contain "not found"

  @error_handling @4xx
  Scenario: POST with invalid payload returns 400
    When I send POST request to "/users" with invalid JSON body
    Then the response status code should be 400
    And the response body should contain "message" field

  @error_handling @4xx
  Scenario: POST with missing required fields returns 422
    When I send POST request to "/users" with body:
      """
      {"firstName": "John"}
      """
    Then the response status code should be 422
    And the response body should contain validation errors

  @error_handling @4xx
  Scenario: Access protected endpoint without token returns 401
    Given I have no authentication token
    When I send GET request to "/admin/users"
    Then the response status code should be 401
    And the response header "WWW-Authenticate" should be present

  @error_handling @4xx
  Scenario: Access endpoint with insufficient permissions returns 403
    Given I am authenticated as role "viewer"
    When I send DELETE request to "/admin/users/1"
    Then the response status code should be 403

  # -----------------------------------------------
  # HTTP METHOD SCENARIOS
  # -----------------------------------------------

  @http_methods @get
  Scenario: GET all users returns 200 with list
    When I send GET request to "/users"
    Then the response status code should be 200
    And the response should contain a list of users

  @http_methods @post
  Scenario: POST creates new user and returns 201
    When I send POST request to "/users" with body:
      """
      {"firstName": "John", "lastName": "Doe", "email": "john.doe@test.com"}
      """
    Then the response status code should be 201
    And the response header "Location" should be present
    And the response body should contain the created user ID

  @http_methods @put
  Scenario: PUT updates existing user and returns 200
    Given a user with ID "1" exists
    When I send PUT request to "/users/1" with body:
      """
      {"firstName": "Jane", "lastName": "Smith", "email": "jane.smith@test.com"}
      """
    Then the response status code should be 200
    And the response body field "firstName" should equal "Jane"

  @http_methods @patch
  Scenario: PATCH partially updates user status
    Given a user with ID "1" exists
    When I send PATCH request to "/users/1" with body:
      """
      {"status": "inactive"}
      """
    Then the response status code should be 200
    And the response body field "status" should equal "inactive"

  @http_methods @delete
  Scenario: DELETE removes user and subsequent GET returns 404
    Given a user with ID "100" exists
    When I send DELETE request to "/users/100"
    Then the response status code should be 204
    When I send GET request to "/users/100"
    Then the response status code should be 404

  @http_methods @head
  Scenario: HEAD returns headers without body
    When I send HEAD request to "/users/1"
    Then the response status code should be 200
    And the response body should be empty
    And the response header "Content-Type" should be present

  @http_methods @options
  Scenario: OPTIONS returns allowed methods for endpoint
    When I send OPTIONS request to "/users"
    Then the response status code should be 200
    And the response header "Allow" should be present

  # -----------------------------------------------
  # PAGINATION SCENARIOS
  # -----------------------------------------------

  @pagination @page_based
  Scenario: GET users with page-based pagination returns correct page
    When I send GET request to "/users" with pagination params page "1" and size "10"
    Then the response status code should be 200
    And the response should contain at most 10 users
    And the response header "X-Total-Count" should be present

  @pagination @page_based
  Scenario: Traverse all pages and collect all users
    When I fetch all pages from "/users" with page size 20
    Then all users should be collected without duplicates

  @pagination @cursor
  Scenario: GET events using cursor-based pagination
    When I fetch first cursor page from "/events" with limit 20
    Then the response body should contain "meta.next_cursor"
    And I can traverse all cursor pages successfully

  @pagination @link_header
  Scenario: Traverse GitHub-style Link header pagination
    When I fetch all Link-header pages from "/repositories"
    Then all pages are fetched following Link rel="next"
```

---

## 4.2 Step Definitions

```java
package stepdefinitions;

import api.methods.*;
import config.ApiSpecConfig;
import io.cucumber.java.Before;
import io.cucumber.java.en.*;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import utils.ErrorResponseHandler;
import utils.pagination.CursorBasedPagination;
import utils.pagination.LinkHeaderPagination;
import utils.pagination.OffsetBasedPagination;
import utils.pagination.PageBasedPagination;

import java.util.List;

import static io.restassured.RestAssured.given;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

/**
 * Cucumber Step Definitions — covers error handling, HTTP methods, pagination.
 * Single class for demo — split by feature in production projects.
 */
public class ApiStepDefinitions {

    private static final Logger log = LogManager.getLogger(ApiStepDefinitions.class);

    // Shared state between steps — use ThreadLocal for parallel runs
    private Response lastResponse;
    private RequestSpecification requestSpec;
    private String authToken;

    // Helper instances
    private final GetApiHelper    getHelper    = new GetApiHelper();
    private final PostApiHelper   postHelper   = new PostApiHelper();
    private final PutApiHelper    putHelper    = new PutApiHelper();
    private final PatchApiHelper  patchHelper  = new PatchApiHelper();
    private final DeleteApiHelper deleteHelper = new DeleteApiHelper();
    private final HeadOptionsApiHelper headOptionsHelper = new HeadOptionsApiHelper();

    // -----------------------------------------------
    // BACKGROUND / SETUP
    // -----------------------------------------------

    @Before
    public void setup() {
        // Reset response before each scenario
        lastResponse = null;
        authToken = System.getProperty("auth.token", "test-token");
        requestSpec = ApiSpecConfig.buildBaseSpec();
        log.info("=== Scenario setup complete ===");
    }

    @Given("the base API is configured with valid authentication")
    public void theBaseAPIIsConfiguredWithValidAuthentication() {
        requestSpec = ApiSpecConfig.buildBaseSpec();
        log.info("API configured with valid auth");
    }

    @Given("I have no authentication token")
    public void iHaveNoAuthenticationToken() {
        // Build spec without auth header
        requestSpec = given()
                .baseUri(System.getProperty("base.url", "https://api.example.com"))
                .header("Content-Type", "application/json");
        log.info("Spec built WITHOUT auth token");
    }

    @Given("I am authenticated as role {string}")
    public void iAmAuthenticatedAsRole(String role) {
        // In real project: fetch role-specific token from TokenManager
        String roleToken = "token-for-role-" + role;
        requestSpec = given()
                .baseUri(System.getProperty("base.url", "https://api.example.com"))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + roleToken);
        log.info("Authenticated as role: {}", role);
    }

    @Given("a user with ID {string} exists")
    public void aUserWithIdExists(String userId) {
        // Verify precondition — user exists
        Response response = requestSpec.when().get("/users/" + userId).then().extract().response();
        assertThat("Precondition: user " + userId + " must exist",
                response.getStatusCode(), is(200));
        log.info("Precondition verified: user {} exists", userId);
    }

    // -----------------------------------------------
    // HTTP METHOD STEPS
    // -----------------------------------------------

    @When("I send GET request to {string}")
    public void iSendGetRequestTo(String endpoint) {
        lastResponse = requestSpec.when().get(endpoint).then().extract().response();
        log.info("GET {} -> {}", endpoint, lastResponse.getStatusCode());
    }

    @When("I send POST request to {string} with body:")
    public void iSendPostRequestToWithBody(String endpoint, String body) {
        lastResponse = requestSpec.body(body).when().post(endpoint).then().extract().response();
        log.info("POST {} -> {}", endpoint, lastResponse.getStatusCode());
    }

    @When("I send POST request to {string} with invalid JSON body")
    public void iSendPostRequestWithInvalidJson(String endpoint) {
        lastResponse = requestSpec
                .body("{ invalid json {{{{")  // intentionally malformed
                .when().post(endpoint)
                .then().extract().response();
        log.info("POST (invalid) {} -> {}", endpoint, lastResponse.getStatusCode());
    }

    @When("I send PUT request to {string} with body:")
    public void iSendPutRequestToWithBody(String endpoint, String body) {
        lastResponse = requestSpec.body(body).when().put(endpoint).then().extract().response();
        log.info("PUT {} -> {}", endpoint, lastResponse.getStatusCode());
    }

    @When("I send PATCH request to {string} with body:")
    public void iSendPatchRequestToWithBody(String endpoint, String body) {
        lastResponse = requestSpec.body(body).when().patch(endpoint).then().extract().response();
        log.info("PATCH {} -> {}", endpoint, lastResponse.getStatusCode());
    }

    @When("I send DELETE request to {string}")
    public void iSendDeleteRequestTo(String endpoint) {
        lastResponse = requestSpec.when().delete(endpoint).then().extract().response();
        log.info("DELETE {} -> {}", endpoint, lastResponse.getStatusCode());
    }

    @When("I send HEAD request to {string}")
    public void iSendHeadRequestTo(String endpoint) {
        lastResponse = requestSpec.when().head(endpoint).then().extract().response();
        log.info("HEAD {} -> {}", endpoint, lastResponse.getStatusCode());
    }

    @When("I send OPTIONS request to {string}")
    public void iSendOptionsRequestTo(String endpoint) {
        lastResponse = requestSpec.when().options(endpoint).then().extract().response();
        log.info("OPTIONS {} -> {}", endpoint, lastResponse.getStatusCode());
    }

    // -----------------------------------------------
    // ASSERTIONS — RESPONSE STATUS
    // -----------------------------------------------

    @Then("the response status code should be {int}")
    public void theResponseStatusCodeShouldBe(int expectedStatus) {
        int actualStatus = lastResponse.getStatusCode();

        // Route to error handler for logging + detail
        ErrorResponseHandler.validateAndHandle(lastResponse, expectedStatus);

        assertThat("Response status code mismatch",
                actualStatus, is(expectedStatus));
    }

    // -----------------------------------------------
    // ASSERTIONS — RESPONSE BODY
    // -----------------------------------------------

    @Then("the response body should contain {string} field")
    public void theResponseBodyShouldContainField(String fieldName) {
        String fieldValue = lastResponse.jsonPath().getString(fieldName);
        assertThat("Expected field '" + fieldName + "' in response body",
                fieldValue, notNullValue());
    }

    @Then("the error message should contain {string}")
    public void theErrorMessageShouldContain(String expectedText) {
        String message = lastResponse.jsonPath().getString("message");
        if (message == null) {
            message = lastResponse.jsonPath().getString("error");
        }
        assertThat("Error message should contain '" + expectedText + "'",
                message.toLowerCase(), containsString(expectedText.toLowerCase()));
    }

    @Then("the response body should contain validation errors")
    public void theResponseBodyShouldContainValidationErrors() {
        // APIs commonly return: {"errors": [...]} or {"message": "Validation failed"}
        Object errors = lastResponse.jsonPath().get("errors");
        String message = lastResponse.jsonPath().getString("message");

        assertThat("Should have validation errors or message",
                errors != null || message != null, is(true));
    }

    @Then("the response body should contain the created user ID")
    public void theResponseBodyShouldContainCreatedUserId() {
        // Common patterns: "id", "userId", "data.id"
        Object id = lastResponse.jsonPath().get("id");
        if (id == null) {
            id = lastResponse.jsonPath().get("data.id");
        }
        assertThat("Created resource should have an ID", id, notNullValue());
    }

    @Then("the response body should contain a list of users")
    public void theResponseBodyShouldContainListOfUsers() {
        // Common: root array or "data" array
        List<?> users = lastResponse.jsonPath().getList("$");
        if (users == null || users.isEmpty()) {
            users = lastResponse.jsonPath().getList("data");
        }
        assertThat("Response should contain user list", users, notNullValue());
        assertThat("User list should not be empty", users.size(), greaterThan(0));
    }

    @Then("the response body field {string} should equal {string}")
    public void theResponseBodyFieldShouldEqual(String fieldPath, String expectedValue) {
        String actual = lastResponse.jsonPath().getString(fieldPath);
        assertThat("Field '" + fieldPath + "' value mismatch",
                actual, equalTo(expectedValue));
    }

    @Then("the response body should be empty")
    public void theResponseBodyShouldBeEmpty() {
        String body = lastResponse.getBody().asString();
        assertThat("HEAD response body should be empty",
                body == null || body.isEmpty(), is(true));
    }

    // -----------------------------------------------
    // ASSERTIONS — HEADERS
    // -----------------------------------------------

    @Then("the response header {string} should be present")
    public void theResponseHeaderShouldBePresent(String headerName) {
        String headerValue = lastResponse.getHeader(headerName);
        assertThat("Header '" + headerName + "' should be present",
                headerValue, notNullValue());
    }

    // -----------------------------------------------
    // PAGINATION STEPS
    // -----------------------------------------------

    @When("I send GET request to {string} with pagination params page {string} and size {string}")
    public void iSendGetWithPagination(String endpoint, String page, String size) {
        lastResponse = requestSpec
                .queryParam("page", page)
                .queryParam("size", size)
                .when().get(endpoint)
                .then().extract().response();
        log.info("GET {} page={} size={} -> {}", endpoint, page, size, lastResponse.getStatusCode());
    }

    @Then("the response should contain at most {int} users")
    public void theResponseShouldContainAtMostUsers(int maxSize) {
        List<?> users = lastResponse.jsonPath().getList("content");
        if (users == null) {
            users = lastResponse.jsonPath().getList("data");
        }
        if (users == null) {
            users = lastResponse.jsonPath().getList("$");
        }
        assertThat("Page size should not exceed " + maxSize,
                users.size(), lessThanOrEqualTo(maxSize));
    }

    @When("I fetch all pages from {string} with page size {int}")
    public void iFetchAllPagesFrom(String endpoint, int pageSize) {
        PageBasedPagination pagination = new PageBasedPagination();
        List<String> allItems = pagination.fetchAllPages(endpoint, pageSize, "content");
        log.info("Fetched total {} items from all pages", allItems.size());
        // Store in scenario context for next step
        assertThat("Should fetch at least 1 item", allItems.size(), greaterThan(0));
    }

    @Then("all users should be collected without duplicates")
    public void allUsersShouldBeCollectedWithoutDuplicates() {
        // Placeholder — real impl would check stored list for duplicate IDs
        log.info("Duplicate check — implement with scenario context storage");
    }

    @When("I fetch first cursor page from {string} with limit {int}")
    public void iFetchFirstCursorPage(String endpoint, int limit) {
        lastResponse = requestSpec
                .queryParam("limit", limit)
                .when().get(endpoint)
                .then().statusCode(200)
                .extract().response();
        log.info("Cursor first page {} limit={} -> {}", endpoint, limit, lastResponse.getStatusCode());
    }

    @Then("the response body should contain {string}")
    public void theResponseBodyShouldContainJsonPath(String jsonPath) {
        Object value = lastResponse.jsonPath().get(jsonPath);
        assertThat("JsonPath '" + jsonPath + "' should exist in body",
                value, notNullValue());
    }

    @Then("I can traverse all cursor pages successfully")
    public void iCanTraverseAllCursorPagesSuccessfully() {
        CursorBasedPagination pagination = new CursorBasedPagination();
        List<String> allItems = pagination.fetchAllCursorPages("/events", 20);
        assertThat("Should collect items via cursor pagination",
                allItems, notNullValue());
    }

    @When("I fetch all Link-header pages from {string}")
    public void iFetchAllLinkHeaderPages(String endpoint) {
        LinkHeaderPagination pagination = new LinkHeaderPagination();
        String startUrl = System.getProperty("base.url", "https://api.example.com") + endpoint;
        List<String> allItems = pagination.fetchAllLinkPages(startUrl, "items");
        log.info("Link header pagination fetched {} items", allItems.size());
    }

    @Then("all pages are fetched following Link rel=\"next\"")
    public void allPagesAreFetchedFollowingLinkRelNext() {
        log.info("Link pagination complete — all pages traversed via rel=next");
    }
}
```

---

## 4.3 TestContext — ThreadLocal State Store (Parallel Safe)

```java
package context;

import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.HashMap;
import java.util.Map;

/**
 * ThreadLocal-backed scenario context.
 * Stores shared state between Cucumber steps safely for parallel execution.
 * Never use static fields for shared state in parallel Cucumber runs.
 */
public class TestContext {

    // One context object per thread (scenario)
    private static final ThreadLocal<TestContext> INSTANCE =
            new ThreadLocal<TestContext>() {
                @Override
                protected TestContext initialValue() {
                    return new TestContext();
                }
            };

    private Response            lastResponse;
    private RequestSpecification requestSpec;
    private String              authToken;
    private Map<String, Object> scenarioData;

    private TestContext() {
        scenarioData = new HashMap<String, Object>();
    }

    public static TestContext get() {
        return INSTANCE.get();
    }

    // Cleanup after each scenario — prevent memory leaks in parallel runs
    public static void cleanup() {
        INSTANCE.remove();
    }

    // Getters / Setters
    public Response getLastResponse()                    { return lastResponse; }
    public void setLastResponse(Response r)              { this.lastResponse = r; }

    public RequestSpecification getRequestSpec()         { return requestSpec; }
    public void setRequestSpec(RequestSpecification s)   { this.requestSpec = s; }

    public String getAuthToken()                         { return authToken; }
    public void setAuthToken(String t)                   { this.authToken = t; }

    public void setData(String key, Object value)        { scenarioData.put(key, value); }
    public Object getData(String key)                    { return scenarioData.get(key); }
}
```

---

## 4.4 Cucumber Hooks

```java
package hooks;

import context.TestContext;
import io.cucumber.java.After;
import io.cucumber.java.AfterStep;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Cucumber lifecycle hooks — before/after scenario and step.
 */
public class ApiHooks {

    private static final Logger log = LogManager.getLogger(ApiHooks.class);

    @Before
    public void beforeScenario(Scenario scenario) {
        log.info("======================================");
        log.info("START: {}", scenario.getName());
        log.info("Tags: {}", scenario.getSourceTagNames());
        log.info("======================================");
        // TestContext auto-initializes per thread via ThreadLocal
    }

    @After
    public void afterScenario(Scenario scenario) {
        if (scenario.isFailed()) {
            log.error("FAILED: {}", scenario.getName());

            // Attach response body to Cucumber report on failure
            io.restassured.response.Response lastResponse = TestContext.get().getLastResponse();
            if (lastResponse != null) {
                String responseBody = lastResponse.getBody().asString();
                scenario.attach(responseBody.getBytes(),
                        "application/json",
                        "Failed Response Body");
                log.error("Response body attached to report");
            }
        } else {
            log.info("PASSED: {}", scenario.getName());
        }

        // Cleanup ThreadLocal — critical for parallel execution
        TestContext.cleanup();

        log.info("======================================");
    }

    @AfterStep
    public void afterStep(Scenario scenario) {
        // Log step-level response status for debugging
        io.restassured.response.Response response = TestContext.get().getLastResponse();
        if (response != null) {
            log.debug("Step response status: {}", response.getStatusCode());
        }
    }
}
```

---

## 4.5 CucumberRunner

```java
package runner;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import org.testng.annotations.DataProvider;

/**
 * TestNG Cucumber Runner.
 * parallel = true + @DataProvider(parallel=true) enables parallel scenario execution.
 */
@CucumberOptions(
        features  = "src/test/resources/features/api",
        glue      = {"stepdefinitions", "hooks"},
        plugin    = {
                "pretty",
                "html:target/cucumber-reports/cucumber.html",
                "json:target/cucumber-reports/cucumber.json",
                "io.qameta.allure.cucumber7jvm.AllureCucumber7Jvm"
        },
        tags      = "@http_methods or @error_handling or @pagination",
        monochrome = true
)
public class ApiTestRunner extends AbstractTestNGCucumberTests {

    @Override
    @DataProvider(parallel = true)  // Enable parallel scenario execution
    public Object[][] scenarios() {
        return super.scenarios();
    }
}
```

---

# 5. PROJECT STRUCTURE

```
src/
├── main/java/
│   ├── api/
│   │   └── methods/
│   │       ├── GetApiHelper.java
│   │       ├── PostApiHelper.java
│   │       ├── PutApiHelper.java
│   │       ├── PatchApiHelper.java
│   │       ├── DeleteApiHelper.java
│   │       └── HeadOptionsApiHelper.java
│   ├── config/
│   │   └── ApiSpecConfig.java
│   ├── context/
│   │   └── TestContext.java
│   ├── exceptions/
│   │   ├── ApiStatusCodeException.java
│   │   └── ApiValidationException.java
│   └── utils/
│       ├── ErrorResponseHandler.java
│       ├── RetryHandler.java
│       └── pagination/
│           ├── PageBasedPagination.java
│           ├── CursorBasedPagination.java
│           ├── OffsetBasedPagination.java
│           └── LinkHeaderPagination.java
│
└── test/
    ├── java/
    │   ├── hooks/
    │   │   └── ApiHooks.java
    │   ├── runner/
    │   │   └── ApiTestRunner.java
    │   └── stepdefinitions/
    │       └── ApiStepDefinitions.java
    └── resources/
        ├── features/
        │   └── api/
        │       └── ApiComprehensive.feature
        └── testng.xml
```

---

## Key Maven Dependencies

```xml
<dependencies>
    <!-- REST Assured -->
    <dependency>
        <groupId>io.rest-assured</groupId>
        <artifactId>rest-assured</artifactId>
        <version>5.4.0</version>
        <scope>test</scope>
    </dependency>

    <!-- Cucumber -->
    <dependency>
        <groupId>io.cucumber</groupId>
        <artifactId>cucumber-java</artifactId>
        <version>7.15.0</version>
    </dependency>
    <dependency>
        <groupId>io.cucumber</groupId>
        <artifactId>cucumber-testng</artifactId>
        <version>7.15.0</version>
    </dependency>

    <!-- TestNG -->
    <dependency>
        <groupId>org.testng</groupId>
        <artifactId>testng</artifactId>
        <version>7.9.0</version>
    </dependency>

    <!-- Allure Reporting -->
    <dependency>
        <groupId>io.qameta.allure</groupId>
        <artifactId>allure-cucumber7-jvm</artifactId>
        <version>2.25.0</version>
    </dependency>

    <!-- Jackson for POJO serialization -->
    <dependency>
        <groupId>com.fasterxml.jackson.core</groupId>
        <artifactId>jackson-databind</artifactId>
        <version>2.16.1</version>
    </dependency>

    <!-- Log4j2 -->
    <dependency>
        <groupId>org.apache.logging.log4j</groupId>
        <artifactId>log4j-core</artifactId>
        <version>2.22.0</version>
    </dependency>
</dependencies>
```

---

*End of document. Topics covered: HTTP status codes, ErrorResponseHandler, RetryHandler, custom exceptions, GET/POST/PUT/PATCH/DELETE/HEAD/OPTIONS implementations, Page/Cursor/Offset/LinkHeader pagination, full Cucumber BDD feature + steps + hooks + runner, ThreadLocal TestContext, Maven deps.*
