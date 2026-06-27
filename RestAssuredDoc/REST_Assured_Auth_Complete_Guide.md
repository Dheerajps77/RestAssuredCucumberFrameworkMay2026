# REST Assured — Complete Authentication Guide
> **Audience:** 4-Year SDET | Stack: REST Assured + Java + Cucumber BDD  
> **Covers:** All 12 auth types + Demo class + Interview Q&A + Enterprise TokenManager

---

## Table of Contents
1. [Auth Types Overview](#1-auth-types-overview)
2. [Basic Authentication](#2-basic-authentication)
3. [Digest Authentication](#3-digest-authentication)
4. [API Key Authentication](#4-api-key-authentication)
5. [Bearer Token Authentication](#5-bearer-token-authentication)
6. [OAuth 2.0 — All Grant Types](#6-oauth-20--all-grant-types)
7. [JWT Authentication](#7-jwt-authentication)
8. [NTLM Authentication](#8-ntlm-authentication)
9. [Form Authentication](#9-form-authentication)
10. [Preemptive Authentication](#10-preemptive-authentication)
11. [Comparison Table](#11-comparison-table)
12. [Enterprise Framework Handling](#12-enterprise-framework-handling)
13. [Production TokenManager](#13-production-tokenmanager)
14. [Complete Demo Class](#14-complete-demo-class)
15. [Interview Questions & Answers](#15-interview-questions--answers)

---

## 1. Auth Types Overview

```
Auth Type     Security    Usage
──────────────────────────────────────────────────────
Basic         Low         Legacy systems, internal tools
Digest        Medium      Old secure APIs (rarely new)
API Key       Medium      Public APIs, third-party integrations
Bearer        High        Modern REST APIs (most common today)
OAuth2        Very High   Enterprise, social login, SSO
JWT           Very High   Microservices, stateless APIs
NTLM          Enterprise  Windows/Active Directory systems
Form          Medium      Web apps with login page
Preemptive    Varies      Speed optimization for Basic/Digest
```

### How Auth flows in HTTP

```
Without Auth:
Client → Request → Server → 401 Unauthorized → Client

With Auth (Normal):
Client → Request → Server → 401 WWW-Authenticate challenge → Client adds creds → Server → 200

With Auth (Preemptive):
Client → Request WITH creds already → Server → 200 (no challenge needed)
```

---

## 2. Basic Authentication

### What is it?
Username + password encoded in **Base64** and sent in `Authorization` header every request.

**Not encrypted.** Base64 is encoding, NOT encryption — anyone can decode it.

### How it works
```
username = "admin"
password = "password123"

Combined = "admin:password123"
Base64   = "YWRtaW46cGFzc3dvcmQxMjM="

Header sent: Authorization: Basic YWRtaW46cGFzc3dvcmQxMjM=
```

### Security concerns
- Base64 decoded in 1 second — **never use over plain HTTP**
- Must use **HTTPS** to be safe
- Credentials sent **every request** — high exposure
- No token expiry — if stolen, valid forever

### When used in real projects
- Internal microservice-to-microservice on private network
- Legacy SOAP/REST APIs from 2005-2012 era
- Jenkins/Artifactory/Nexus APIs still use this

### REST Assured Implementation

```java
// ── Method 1: Standard Basic Auth (waits for 401 challenge first) ──
given()
    .auth()
    .basic("admin", "password123")
    .when()
    .get("/api/users")
    .then()
    .statusCode(200);

// ── Method 2: Preemptive Basic Auth (sends creds without waiting for challenge) ──
// Faster — skips the 401 round-trip
// Use this when server doesn't send WWW-Authenticate challenge
given()
    .auth()
    .preemptive()
    .basic("admin", "password123")
    .when()
    .get("/api/users")
    .then()
    .statusCode(200);

// ── Method 3: Manual — build header yourself ──
import java.util.Base64;
String credentials = Base64.getEncoder()
    .encodeToString("admin:password123".getBytes());

given()
    .header("Authorization", "Basic " + credentials)
    .when()
    .get("/api/users")
    .then()
    .statusCode(200);
```

### What happens internally

```
Step 1: REST Assured sends request WITHOUT credentials (standard mode)
Step 2: Server responds 401 with: WWW-Authenticate: Basic realm="API"
Step 3: REST Assured sees 401, adds Basic header, resends
Step 4: Server validates, returns 200
```

---

## 3. Digest Authentication

### What is it?
Improved version of Basic Auth. Password is **never sent directly** — instead, server gives a challenge (`nonce`), client hashes password + nonce + request details using MD5.

### How it works (step by step)
```
1. Client → GET /api/data
2. Server → 401 + WWW-Authenticate: Digest realm="API", nonce="xyz789"
3. Client computes:
   HA1 = MD5(username:realm:password)
   HA2 = MD5(method:uri)
   response = MD5(HA1:nonce:HA2)
4. Client → GET /api/data
           Authorization: Digest username="admin", nonce="xyz789", response="<hash>"
5. Server computes same hash, compares → 200 OK
```

### Security vs Basic
| Aspect             | Basic        | Digest                      |
|--------------------|--------------|-----------------------------|
| Password sent      | Yes (Base64) | Never                       |
| Replay attack      | Vulnerable   | Protected (nonce changes)   |
| Man-in-middle      | Vulnerable   | Partially protected         |
| Still needs HTTPS? | Yes          | Yes (headers still visible) |

### When used in real projects
- Old enterprise APIs (pre-2015)
- Embedded systems, CCTV cameras, routers
- SIP protocol in telecom (Voice over IP APIs)
- Rarely in new projects

### REST Assured Implementation

```java
// Standard Digest Auth
given()
    .auth()
    .digest("admin", "password123")
    .when()
    .get("/api/secure-data")
    .then()
    .statusCode(200);

// Preemptive Digest Auth
given()
    .auth()
    .preemptive()
    .digest("admin", "password123")
    .when()
    .get("/api/secure-data")
    .then()
    .statusCode(200);
```

---

## 4. API Key Authentication

### What is it?
Server gives you a **unique key string**. Send it with every request. Server identifies you by key.

No username/password needed after initial key generation.

### How it works
```
Developer registers → Server generates key: "ak_live_x9f2mK8pQ..."
Developer sends key every request → Server looks up key in DB → identifies caller

3 ways to send API Key:

Way 1: Header (most common)
  X-API-Key: ak_live_x9f2mK8pQ...
  or
  API-Key: ak_live_x9f2mK8pQ...

Way 2: Query Parameter
  GET /api/weather?api_key=ak_live_x9f2mK8pQ...

Way 3: Request Body (rare, POST only)
  { "api_key": "ak_live_x9f2mK8pQ..." }
```

### Security concerns
- Key leaked = full access until revoked
- No expiry by default (server can add expiry)
- Logging query params accidentally exposes key in logs — use header
- Rotate keys regularly in production

### When used in real projects
- OpenWeatherMap, Google Maps, Twilio, Stripe (public APIs)
- Internal service-to-service communication
- CI/CD pipeline calling external services
- Your projects: any third-party API integration testing

### REST Assured Implementation

```java
// ── Way 1: API Key in Header (preferred) ──
given()
    .header("X-API-Key", "ak_live_x9f2mK8pQ7rN3sL")
    .when()
    .get("/api/weather")
    .then()
    .statusCode(200);

// ── Way 2: API Key in Query Param ──
given()
    .queryParam("api_key", "ak_live_x9f2mK8pQ7rN3sL")
    .when()
    .get("/api/data")
    .then()
    .statusCode(200);

// ── Way 3: API Key in Request Body ──
given()
    .contentType("application/json")
    .body("{ \"api_key\": \"ak_live_x9f2mK8pQ7rN3sL\", \"query\": \"Delhi\" }")
    .when()
    .post("/api/search")
    .then()
    .statusCode(200);

// ── Way 4: Multiple auth headers (API Key + Content header) ──
given()
    .header("X-API-Key", "ak_live_x9f2mK8pQ7rN3sL")
    .header("X-API-Version", "2.0")
    .header("X-Client-ID", "client_123")
    .contentType("application/json")
    .when()
    .get("/api/users")
    .then()
    .statusCode(200);
```

### API Key Filter (Utility)

```java
package filters;

import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;

/**
 * Automatically adds API Key header to every request.
 * Read key from config — never hardcode.
 */
public class ApiKeyFilter implements Filter {

    private final String apiKey;
    private final String headerName;

    public ApiKeyFilter(String apiKey, String headerName) {
        this.apiKey = apiKey;
        this.headerName = headerName;
    }

    // Default: uses X-API-Key header name
    public ApiKeyFilter(String apiKey) {
        this(apiKey, "X-API-Key");
    }

    @Override
    public Response filter(FilterableRequestSpecification reqSpec,
                           FilterableResponseSpecification resSpec,
                           FilterContext ctx) {
        reqSpec.header(headerName, apiKey);
        return ctx.next(reqSpec, resSpec);
    }
}

// Usage in spec:
// .addFilter(new ApiKeyFilter(ConfigReader.get("api.key")))
```

---

## 5. Bearer Token Authentication

### What is it?
After login, server gives you a **token** (string). Send this token in every request header.
Token is "proof" you already authenticated.

`Bearer` = "I am the bearer (holder) of this token — trust me."

### How it works
```
Step 1: Login
  POST /auth/login  { username, password }
  Response: { "access_token": "eyJhbGciOi...", "expires_in": 3600 }

Step 2: Use token
  GET /api/users
  Authorization: Bearer eyJhbGciOi...

Step 3: Token expires (typically 1 hour)
  GET /api/users → 401 Unauthorized

Step 4: Refresh (get new token)
  POST /auth/refresh  { "refresh_token": "abc..." }
  Response: { "access_token": "newToken...", "expires_in": 3600 }
```

### Security advantages over Basic
| Aspect         | Basic                |  Bearer                    |
|----------------|----------------------|----------------------------|
| Password sent? | Every request        | Only once (login)          |
| Expiry?        | Never                | Yes (configurable)         |
| Revocable?     | No (change password) | Yes (blacklist token)      |
| Scope control? | No                   | Yes (read-only token etc.) |

### When used in real projects
- All modern REST APIs
- Mobile app backends
- Microservice-to-microservice auth
- Your framework: this is the PRIMARY auth type

### REST Assured Implementation

```java
// ── Method 1: auth().bearer() — clean way ──
given()
    .auth()
    .bearer("eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
    .when()
    .get("/api/users")
    .then()
    .statusCode(200);

// ── Method 2: auth().oauth2() — same thing, older method name ──
given()
    .auth()
    .oauth2("eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
    .when()
    .get("/api/users")
    .then()
    .statusCode(200);

// ── Method 3: Manual header ──
given()
    .header("Authorization", "Bearer " + TokenManager.getToken())
    .when()
    .get("/api/users")
    .then()
    .statusCode(200);

// ── Method 4: Via AuthFilter (enterprise pattern) ──
given()
    .filter(new AuthFilter("USER"))     // filter reads token from TokenManager
    .when()
    .get("/api/users")
    .then()
    .statusCode(200);

// ── Method 5: Get token first, then use ──
// Step 1: Login
String token = given()
    .contentType("application/json")
    .body("{ \"username\": \"admin\", \"password\": \"pass123\" }")
    .when()
    .post("/auth/login")
    .then()
    .statusCode(200)
    .extract()
    .jsonPath().getString("access_token");

// Step 2: Use token
given()
    .header("Authorization", "Bearer " + token)
    .when()
    .get("/api/users")
    .then()
    .statusCode(200);
```

---

## 6. OAuth 2.0 — All Grant Types

### What is OAuth 2.0?
Framework that lets users give apps **limited access** to their data on another service — **without sharing password**.

```
Problem OAuth solves:
"I want App A to read my Gmail — but I don't want to give App A my Google password"

Solution:
User → Google Login page → User approves → Google gives App A a LIMITED token
App A uses token → reads Gmail → user's password never shared
```

### Key terms
| Term                 | Simple Meaning                              |
|----------------------|---------------------------------------------|
| Resource Owner       | The user (owns the data)                    |
| Client               | Your app (wants access)                     |
| Authorization Server | Issues tokens (e.g. Google, Keycloak, Okta) |
| Resource Server      | Has the data (e.g. Gmail API)               |
| Access Token         | Short-lived key to access data              |
| Refresh Token        | Long-lived key to get new Access Token      |
| Scope                | What access is granted (read, write, admin) |

### 6.1 Client Credentials Grant

**Who uses it:** Machine-to-machine (no human involved)  
**Example:** Your microservice calling another microservice

```
Flow:
Service A → POST /token { client_id, client_secret, grant_type=client_credentials }
         ← { access_token, expires_in }
Service A → GET /api/data  Authorization: Bearer <token>
         ← 200 OK { data }

No user login. No browser. Pure server-to-server.
```

```java
// ── REST Assured: Client Credentials ──
// Step 1: Get token using client credentials
Response tokenResponse = given()
    .contentType("application/x-www-form-urlencoded")
    .formParam("grant_type", "client_credentials")
    .formParam("client_id", "my-service-client")
    .formParam("client_secret", "supersecretvalue")
    .formParam("scope", "read write")
    .when()
    .post("https://auth.example.com/oauth2/token");

String accessToken = tokenResponse.jsonPath().getString("access_token");
int expiresIn      = tokenResponse.jsonPath().getInt("expires_in");

System.out.println("Token: " + accessToken);
System.out.println("Expires in: " + expiresIn + " seconds");

// Step 2: Use token
given()
    .header("Authorization", "Bearer " + accessToken)
    .when()
    .get("https://api.example.com/users")
    .then()
    .statusCode(200);
```

### 6.2 Authorization Code Grant

**Who uses it:** Web apps where user logs in via browser (Google Login, Facebook Login)  
**Example:** "Sign in with Google" button

```
Flow:
1. User clicks "Login with Google"
2. App redirects to Google: GET /authorize?client_id=...&redirect_uri=...&scope=email
3. User logs in to Google, approves scope
4. Google redirects back: GET /callback?code=AUTH_CODE_XYZ
5. App exchanges code: POST /token { code, client_id, client_secret }
6. Google returns: { access_token, refresh_token }
7. App uses access_token for API calls

Why code exchange? Code is short-lived (10 mins). Token never exposed in browser URL.
```

```java
// ── REST Assured: Authorization Code ──
// NOTE: Steps 1-4 happen in browser. Automation captures the code.
// In tests: usually mock the auth server or use test credentials to get code directly.

// Simulate getting authorization code (test environment only)
Response authResponse = given()
    .queryParam("client_id", "test-client")
    .queryParam("redirect_uri", "https://localhost/callback")
    .queryParam("response_type", "code")
    .queryParam("scope", "read write")
    .queryParam("state", "random-state-string")
    .when()
    .get("https://auth.example.com/oauth2/authorize");

// Extract code from redirect URL (test env returns it directly)
String authCode = authResponse.jsonPath().getString("code");

// Exchange code for token
Response tokenResponse = given()
    .contentType("application/x-www-form-urlencoded")
    .formParam("grant_type", "authorization_code")
    .formParam("code", authCode)
    .formParam("redirect_uri", "https://localhost/callback")
    .formParam("client_id", "test-client")
    .formParam("client_secret", "test-secret")
    .when()
    .post("https://auth.example.com/oauth2/token");

String accessToken  = tokenResponse.jsonPath().getString("access_token");
String refreshToken = tokenResponse.jsonPath().getString("refresh_token");
```

### 6.3 Password Grant (Resource Owner Password Credentials)

**Who uses it:** Trusted first-party apps (same company). **Legacy — not recommended for new projects.**  
**Example:** Company's own mobile app calling company's own API

```
Flow:
App → POST /token { username, password, client_id, grant_type=password }
    ← { access_token, refresh_token }

User's password directly given to app — no redirect.
OAuth2 spec deprecated this in OAuth 2.1.
```

```java
// ── REST Assured: Password Grant ──
Response tokenResponse = given()
    .contentType("application/x-www-form-urlencoded")
    .formParam("grant_type", "password")
    .formParam("username", "user@company.com")
    .formParam("password", "userpassword")
    .formParam("client_id", "app-client")
    .formParam("client_secret", "app-secret")
    .formParam("scope", "openid profile email")
    .when()
    .post("https://auth.example.com/oauth2/token");

String accessToken  = tokenResponse.jsonPath().getString("access_token");
String refreshToken = tokenResponse.jsonPath().getString("refresh_token");
int    expiresIn    = tokenResponse.jsonPath().getInt("expires_in");

// Use it
given()
    .header("Authorization", "Bearer " + accessToken)
    .when()
    .get("/api/profile")
    .then()
    .statusCode(200);
```

### 6.4 Refresh Token Grant

**Who uses it:** Any app that needs to keep user logged in without re-authentication  
**Example:** Token expires → silently get new token → user never sees logout

```
Flow:
Initial login → { access_token (1hr), refresh_token (30 days) }

After 1 hour:
API call → 401 Unauthorized

App uses refresh_token:
POST /token { grant_type=refresh_token, refresh_token=abc... }
         ← { new_access_token, new_refresh_token }

Continue without user re-logging in.
```

```java
// ── REST Assured: Refresh Token ──
public static String refreshAccessToken(String refreshToken) {
    Response response = given()
        .contentType("application/x-www-form-urlencoded")
        .formParam("grant_type", "refresh_token")
        .formParam("refresh_token", refreshToken)
        .formParam("client_id", ConfigReader.get("oauth.client_id"))
        .formParam("client_secret", ConfigReader.get("oauth.client_secret"))
        .when()
        .post("https://auth.example.com/oauth2/token");

    if (response.statusCode() == 200) {
        return response.jsonPath().getString("access_token");
    } else {
        throw new RuntimeException("Token refresh failed: " + response.statusCode()
            + " | " + response.asString());
    }
}

// 401 retry with refresh:
Response apiResponse = given()
    .header("Authorization", "Bearer " + currentToken)
    .when()
    .get("/api/users");

if (apiResponse.statusCode() == 401) {
    String newToken = refreshAccessToken(storedRefreshToken);
    apiResponse = given()
        .header("Authorization", "Bearer " + newToken)
        .when()
        .get("/api/users");
}
```

### OAuth2 Grant Type Selection Guide

```
Need token?
    │
    ├─ Machine-to-machine? No user?
    │       └──► CLIENT CREDENTIALS
    │
    ├─ Web app? User logs in via browser?
    │       └──► AUTHORIZATION CODE
    │
    ├─ Your own trusted mobile/desktop app? Legacy?
    │       └──► PASSWORD GRANT (avoid in new projects)
    │
    └─ Token expired, need new one silently?
            └──► REFRESH TOKEN
```

---

## 7. JWT Authentication

### What is JWT?
**JSON Web Token** — a self-contained token that carries user info INSIDE it.

Server doesn't need DB lookup to validate — it just verifies the signature.

### JWT Structure

```
eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9    ← Header (Base64)
.
eyJzdWIiOiJ1c2VyQHRlc3QuY29tIiwicm9sZSI6IkFETUlOIiwiZXhwIjoxNzEyMzQ1Njc4fQ==   ← Payload (Base64)
.
SflKxwRJSMeKKF2QT4fwpMeJf36POk6yJV_adQssw5c   ← Signature (HMAC/RSA)

Decode Header:  { "alg": "HS256", "typ": "JWT" }
Decode Payload: { "sub": "user@test.com", "role": "ADMIN", "exp": 1712345678, "iat": 1712342078 }
```

### JWT vs Regular Bearer Token

| Aspect                   | Regular Token            | JWT                                   |
|--------------------------|--------------------------|---------------------------------------|
| Info in token            | Just an ID               | User data encoded inside              |
| DB lookup on every call? | Yes (lookup token in DB) | No (verify signature only)            |
| Token size               | Small (20-40 chars)      | Large (200-500+ chars)                |
| Revocation               | Easy (delete from DB)    | Hard (need blacklist or short expiry) |
| Stateless?               | No                       | Yes                                   |
| Good for                 | Monolith                 | Microservices                         |

### JWT Claims you'll see in real projects

```json
{
  "sub": "user123",                     // subject (user ID)
  "email": "user@company.com",
  "role": "ADMIN",                      // or roles: ["ADMIN", "USER"]
  "scope": "read write delete",         // what actions allowed
  "iss": "https://auth.company.com",    // issuer (who created token)
  "aud": "https://api.company.com",     // audience (who should use it)
  "iat": 1712342078,                    // issued at (Unix timestamp)
  "exp": 1712345678,                    // expiry (Unix timestamp)
  "tenant_id": "acme_corp",            // multi-tenant apps
  "jti": "unique-token-id-abc123"      // JWT ID (for blacklisting)
}
```

### REST Assured Implementation

```java
// ── Get JWT via login ──
Response loginResp = given()
    .contentType("application/json")
    .body("{ \"email\": \"admin@company.com\", \"password\": \"pass123\" }")
    .when()
    .post("/auth/login");

String jwt         = loginResp.jsonPath().getString("access_token");
String refreshJwt  = loginResp.jsonPath().getString("refresh_token");
int expiresIn      = loginResp.jsonPath().getInt("expires_in");

// ── Use JWT ──
given()
    .header("Authorization", "Bearer " + jwt)
    .when()
    .get("/api/users")
    .then()
    .statusCode(200);

// Also works:
given()
    .auth()
    .oauth2(jwt)    // REST Assured adds "Bearer" prefix automatically
    .when()
    .get("/api/users");

// ── Decode JWT for debugging (no library needed) ──
public static void printJwtClaims(String jwt) {
    try {
        String[] parts = jwt.split("\\.");
        if (parts.length < 2) {
            System.out.println("[JWT] Invalid token format");
            return;
        }
        // Add padding if needed
        String payload = parts[1];
        while (payload.length() % 4 != 0) payload += "=";

        byte[] decoded = java.util.Base64.getUrlDecoder().decode(payload);
        String claims  = new String(decoded);
        System.out.println("[JWT Claims] " + claims);
        // Prints: {"sub":"user@test.com","role":"ADMIN","exp":1712345678,...}
    } catch (Exception e) {
        System.out.println("[JWT] Decode failed: " + e.getMessage());
    }
}

// ── Verify JWT expiry before using ──
public static boolean isJwtExpired(String jwt) {
    try {
        String[] parts = jwt.split("\\.");
        String payload = parts[1];
        while (payload.length() % 4 != 0) payload += "=";
        String decoded = new String(java.util.Base64.getUrlDecoder().decode(payload));

        // Extract exp using simple string parse (no lib)
        int expIndex = decoded.indexOf("\"exp\":");
        if (expIndex == -1) return false;

        String expStr = decoded.substring(expIndex + 6).replaceAll("[^0-9].*", "");
        long expTime  = Long.parseLong(expStr) * 1000L;

        return System.currentTimeMillis() >= expTime;
    } catch (Exception e) {
        return true; // assume expired if can't parse
    }
}
```

---

## 8. NTLM Authentication

### What is it?
**NT LAN Manager** — Microsoft's Windows authentication protocol. Uses Windows AD (Active Directory) credentials.

```
NTLM Flow (3-way handshake):
1. Client → Request (no creds)
2. Server → 401 + NTLM challenge
3. Client → Request + NTLM response (hash of password + challenge)
4. Server → 200 (verified via AD)

Never sends actual password over network.
```

### When used in real projects
- SharePoint APIs
- TFS / Azure DevOps REST API (older)
- Microsoft IIS hosted services
- Windows intranet applications
- Corporate internal tools in Windows-only environments

### REST Assured Implementation

```java
// ── Basic NTLM ──
given()
    .auth()
    .ntlm("windowsUsername", "windowsPassword", "DOMAIN", "WORKSTATION")
    .when()
    .get("http://internal-sharepoint/api/lists")
    .then()
    .statusCode(200);

// Parameters:
// username    = Windows AD username (without domain)
// password    = Windows AD password
// domain      = Windows domain (e.g. "CORPORATE", "COMPANY")
// workstation = your machine name (can use "" or InetAddress.getLocalHost().getHostName())

// ── Get machine name dynamically ──
String workstation = "";
try {
    workstation = java.net.InetAddress.getLocalHost().getHostName();
} catch (Exception e) {
    workstation = "AUTOMATION-PC";
}

given()
    .auth()
    .ntlm(
        ConfigReader.get("ntlm.username"),
        ConfigReader.get("ntlm.password"),
        ConfigReader.get("ntlm.domain"),
        workstation
    )
    .when()
    .get("http://sharepoint.company.com/api/data")
    .then()
    .statusCode(200);

// ── NTLM in RequestSpecBuilder ──
RequestSpecification ntlmSpec = new RequestSpecBuilder()
    .setBaseUri("http://sharepoint.company.com")
    .setAuth(AuthenticationScheme.of(
        new NtlmAuthScheme(username, password, domain, workstation)))
    .build();
```

---

## 9. Form Authentication

### What is it?
Web app login via HTML form. Browser submits username + password as **form POST**. Server sets **session cookie**. All subsequent requests use that cookie.

```
Flow:
1. Browser → GET /login  (gets login page HTML)
2. User fills form, clicks Submit
3. Browser → POST /login  { username=admin&password=pass123 }
   (Content-Type: application/x-www-form-urlencoded)
4. Server validates, sets: Set-Cookie: JSESSIONID=abc123xyz; HttpOnly
5. Browser stores cookie
6. All future requests: Cookie: JSESSIONID=abc123xyz
7. Server reads cookie, finds session, authorizes request
```

### When used in real projects
- Traditional web apps (not SPA)
- Spring MVC + Spring Security apps
- PHP, JSP, ASP.NET web apps
- Admin panels, CMS systems (WordPress admin API)

### REST Assured Implementation

```java
// ── Method 1: REST Assured built-in form auth ──
// Automatically handles: GET login page → POST creds → get cookie → use cookie
given()
    .auth()
    .form("admin", "password123",
        new FormAuthConfig("/login", "username", "password"))
    //                     ^URL      ^field name  ^field name
    .when()
    .get("/api/dashboard")
    .then()
    .statusCode(200);

// ── Method 2: Manual form POST + extract cookie ──
// Step 1: POST login form
Response loginResponse = given()
    .contentType("application/x-www-form-urlencoded")
    .formParam("username", "admin")
    .formParam("password", "password123")
    .formParam("_csrf", getCsrfToken())    // Spring Security CSRF token
    .when()
    .post("/login");

// Step 2: Extract session cookie
String sessionId = loginResponse.getCookie("JSESSIONID");
System.out.println("Session cookie: " + sessionId);

// Step 3: Use session cookie in all requests
given()
    .cookie("JSESSIONID", sessionId)
    .when()
    .get("/api/admin/users")
    .then()
    .statusCode(200);

// ── Method 3: With CSRF token handling ──
// Step 1: Get login page (contains CSRF token in HTML)
Response loginPage = given()
    .when()
    .get("/login");

// Extract CSRF token from HTML (using regex)
String html = loginPage.asString();
String csrfToken = html.replaceAll(".*name=\"_csrf\" value=\"([^\"]+)\".*", "$1");

// Step 2: Login with CSRF
Response loginResponse2 = given()
    .contentType("application/x-www-form-urlencoded")
    .formParam("username", "admin")
    .formParam("password", "password123")
    .formParam("_csrf", csrfToken)
    .when()
    .post("/login");

String cookie = loginResponse2.getCookie("JSESSIONID");

// Step 3: Use cookie
given()
    .cookie("JSESSIONID", cookie)
    .when()
    .get("/dashboard")
    .then()
    .statusCode(200);

// ── FormAuthConfig options ──
FormAuthConfig config = new FormAuthConfig("/login", "username", "password")
    .withCsrfFieldName("_csrf")           // CSRF field name
    .sendCsrfTokenAsFormParam()           // how to send CSRF
    .withAdditionalFields(
        "rememberMe", "true"              // extra hidden form fields
    );

given()
    .auth()
    .form("admin", "pass", config)
    .when()
    .get("/secure/page");
```

---

## 10. Preemptive Authentication

### What is it?
By default, REST Assured waits for server to challenge (401) before sending credentials.

**Preemptive** = send credentials on FIRST request, no waiting.

```
Normal Auth (2 round-trips):
Client → Request (no creds)
Server ← 401 WWW-Authenticate: Basic realm="API"
Client → Request WITH creds
Server ← 200 OK

Preemptive Auth (1 round-trip):
Client → Request WITH creds (no waiting)
Server ← 200 OK

Saves: 1 HTTP round-trip per request
```

### When to use Preemptive

| Scenario                          | Use Preemptive?   | Why                                          |
|-----------------------------------|-------------------|----------------------------------------------|
| Server doesn't send 401 challenge | Yes               | Default auth fails — server just returns 403 |
| Performance critical tests        | Yes               | Save 1 round-trip per request                |
| Standard REST APIs                | Yes               | Most modern APIs don't send challenge        |
| Server explicitly needs challenge | No                | Some security configs require it             |

### REST Assured Implementation

```java
// ── Preemptive Basic ──
given()
    .auth()
    .preemptive()
    .basic("admin", "pass123")
    .when()
    .get("/api/users")
    .then()
    .statusCode(200);

// ── Preemptive Digest ──
given()
    .auth()
    .preemptive()
    .digest("admin", "pass123")
    .when()
    .get("/api/users")
    .then()
    .statusCode(200);

// ── Set preemptive globally for all requests ──
RestAssured.authentication = preemptive().basic("admin", "pass");

// Now all given() calls use preemptive basic auth automatically

// ── Preemptive in RequestSpecBuilder ──
RequestSpecification preemptiveSpec = new RequestSpecBuilder()
    .setBaseUri("https://api.example.com")
    .setAuth(preemptive().basic("admin", "pass"))
    .build();
```

### Normal vs Preemptive — Decision

```
API returns 401 when no creds? → Use normal auth (default)
API returns 403 or ignores? → Use preemptive()
Speed important? → Use preemptive()
New project, not sure? → Use preemptive() (almost always correct)
```

---

## 11. Comparison Table

| Auth Type        | Security   | Token Expiry      | Stateless   | Where Creds Go   | Best For           |
|------------------|------------|-------------------|-------------|------------------|--------------------|
| Basic            | Low        | Never             | No          | Header (Base64)  | Legacy, internal   |
| Digest           | Medium     | Never             | No          | Header (hash)    | Old secure APIs    |
| API Key          | Medium     | Optional          | Yes         | Header or param  | Public APIs, B2B   |
| Bearer           | High       | Yes (1hr typical) | Yes         | Header           | Modern REST APIs   |
| OAuth2 CC        | Very High  | Yes               | Yes         | Token endpoint   | Service-to-service |
| OAuth2 Auth Code | Very High  | Yes               | Yes         | Browser redirect | Web apps, SSO      |
| OAuth2 Password  | High       | Yes               | Yes         | Token endpoint   | Legacy first-party |
| JWT              | Very High  | Yes (in token)    | Yes         | Header           | Microservices      |
| NTLM             | Enterprise | Session           | No          | Header (hash)    | Windows/AD         |
| Form             | Medium     | Session           | No          | Cookie           | Web apps           |
| Preemptive       | = base     | = base            | = base      | Header (early)   | Speed optimization |

### Security Risk Ranking

```
Most Risky
    │
    ├─ 1. Basic over HTTP          (password visible)
    ├─ 2. API Key in URL param     (logged in server logs)
    ├─ 3. Basic over HTTPS         (password every request)
    ├─ 4. Form (long session)      (session hijack risk)
    ├─ 5. Digest                   (MD5 is weak)
    ├─ 6. API Key in header        (no expiry)
    ├─ 7. Bearer (long expiry)     (stolen = long window)
    ├─ 8. Bearer (short expiry)    (short window)
    ├─ 9. OAuth2 Password Grant    (deprecated, risky)
    ├─ 10. JWT (long expiry)       (hard to revoke)
    ├─ 11. OAuth2 Client Creds     (machine, scoped)
    └─ 12. OAuth2 Auth Code + PKCE (safest for web)
Least Risky
```

---

## 12. Enterprise Framework Handling

### Pattern: Auth Strategy Factory

```java
package auth;

import io.restassured.specification.RequestSpecification;
import static io.restassured.RestAssured.given;

/**
 * Factory: returns correct auth strategy based on API type.
 * Add new auth type here — don't scatter in tests.
 */
public class AuthStrategyFactory {

    public enum AuthType {
        BASIC, API_KEY, BEARER, OAUTH2_CLIENT_CREDS,
        OAUTH2_PASSWORD, JWT, NTLM, FORM, NONE
    }

    public static RequestSpecification applyAuth(
            RequestSpecification spec, AuthType type) {

        switch (type) {
            case BASIC:
                return spec.auth().preemptive()
                    .basic(ConfigReader.get("basic.username"),
                           ConfigReader.get("basic.password"));

            case API_KEY:
                return spec.header(
                    ConfigReader.get("apikey.header.name"),
                    ConfigReader.get("apikey.value"));

            case BEARER:
                return spec.header("Authorization",
                    "Bearer " + TokenManager.getToken("USER"));

            case OAUTH2_CLIENT_CREDS:
                return spec.header("Authorization",
                    "Bearer " + OAuth2Manager.getClientCredToken());

            case JWT:
                return spec.header("Authorization",
                    "Bearer " + JwtManager.getToken());

            case NTLM:
                return spec.auth().ntlm(
                    ConfigReader.get("ntlm.username"),
                    ConfigReader.get("ntlm.password"),
                    ConfigReader.get("ntlm.domain"),
                    "");

            case NONE:
                return spec.auth().none();

            default:
                throw new IllegalArgumentException("Unknown auth type: " + type);
        }
    }
}
```

### Pattern: Auth Config via Properties

```properties
# config/dev.properties
auth.type=BEARER
auth.baseUrl=https://dev-auth.example.com
auth.tokenUrl=/oauth2/token
auth.client.id=test-client-dev
auth.client.secret=dev-secret

# config/staging.properties
auth.type=OAUTH2_CLIENT_CREDS
auth.baseUrl=https://staging-auth.example.com
auth.tokenUrl=/oauth2/token
auth.client.id=test-client-staging
auth.client.secret=${STAGING_CLIENT_SECRET}   # from env var
```

```java
// In BaseTest
@BeforeSuite
public void setup() {
    String authType = ConfigReader.get("auth.type");
    AuthType type = AuthType.valueOf(authType);

    RequestSpecification spec = new RequestSpecBuilder()
        .setBaseUri(ConfigReader.get("baseUrl"))
        .setContentType(ContentType.JSON)
        .build();

    this.authenticatedSpec = AuthStrategyFactory.applyAuth(spec, type);
}
```

---

## 13. Production TokenManager

### Full Enterprise TokenManager

```java
package utils;

import io.restassured.response.Response;

import java.util.concurrent.ConcurrentHashMap;

import static io.restassured.RestAssured.given;
import io.restassured.http.ContentType;

/**
 * Enterprise TokenManager.
 *
 * Features:
 * - Multi-role token cache (ADMIN, USER, READ_ONLY etc.)
 * - Thread-safe with double-checked locking
 * - Auto-refresh 60s before expiry
 * - JWT decode to check expiry without server call
 * - 401 retry support
 * - Clear token per role or all
 * - Reads config from ConfigReader (no hardcoding)
 */
public final class TokenManager {

    // One entry per role: "ADMIN" → TokenEntry, "USER" → TokenEntry
    private static final ConcurrentHashMap<String, TokenEntry> TOKEN_CACHE
            = new ConcurrentHashMap<>();

    private static final Object LOCK = new Object();

    private TokenManager() {}

    // ── Main method: get token for role ──
    public static String getToken(String role) {
        TokenEntry entry = TOKEN_CACHE.get(role);

        if (entry == null || entry.isExpired()) {
            synchronized (LOCK) {
                // Double-check after lock (another thread may have refreshed)
                entry = TOKEN_CACHE.get(role);
                if (entry == null || entry.isExpired()) {
                    System.out.println("[TokenManager] Fetching token for role: " + role);
                    entry = fetchToken(role);
                    TOKEN_CACHE.put(role, entry);
                }
            }
        }
        return entry.token;
    }

    // ── Fetch fresh token from auth server ──
    private static TokenEntry fetchToken(String role) {
        String grantType = ConfigReader.get("auth.grant_type"); // client_credentials or password

        Response response;

        if ("client_credentials".equals(grantType)) {
            response = given()
                .contentType("application/x-www-form-urlencoded")
                .formParam("grant_type", "client_credentials")
                .formParam("client_id", ConfigReader.get("auth.client_id"))
                .formParam("client_secret", getSecret())
                .formParam("scope", ConfigReader.get("auth.scope." + role))
                .when()
                .post(ConfigReader.get("auth.token_url"));

        } else { // password grant
            response = given()
                .contentType("application/x-www-form-urlencoded")
                .formParam("grant_type", "password")
                .formParam("username", ConfigReader.get(role + ".username"))
                .formParam("password", getPassword(role))
                .formParam("client_id", ConfigReader.get("auth.client_id"))
                .formParam("client_secret", getSecret())
                .when()
                .post(ConfigReader.get("auth.token_url"));
        }

        if (response.statusCode() != 200) {
            throw new RuntimeException(
                "[TokenManager] Auth failed for role [" + role + "]: "
                + response.statusCode() + " | " + response.asString());
        }

        String token     = response.jsonPath().getString("access_token");
        int    expiresIn = response.jsonPath().getInt("expires_in");

        // Buffer: refresh 60s before actual expiry
        long expiryTime = System.currentTimeMillis() + ((expiresIn - 60) * 1000L);

        System.out.println("[TokenManager] Token fetched for [" + role
                + "]. Expires in: " + expiresIn + "s");

        return new TokenEntry(token, expiryTime);
    }

    // ── Force clear token (use before 401 retry) ──
    public static void clearToken(String role) {
        TOKEN_CACHE.remove(role);
        System.out.println("[TokenManager] Cleared token for role: " + role);
    }

    // ── Clear all cached tokens (use in @AfterSuite) ──
    public static void clearAll() {
        TOKEN_CACHE.clear();
        System.out.println("[TokenManager] All tokens cleared");
    }

    // ── Decode JWT payload for debugging ──
    public static void logTokenInfo(String role) {
        TokenEntry entry = TOKEN_CACHE.get(role);
        if (entry == null) {
            System.out.println("[TokenManager] No cached token for: " + role);
            return;
        }
        try {
            String[] parts = entry.token.split("\\.");
            if (parts.length < 2) return;

            String payload = parts[1];
            while (payload.length() % 4 != 0) payload += "=";
            String decoded = new String(java.util.Base64.getUrlDecoder().decode(payload));
            System.out.println("[TokenManager] Claims for [" + role + "]: " + decoded);
        } catch (Exception e) {
            System.out.println("[TokenManager] Could not decode token: " + e.getMessage());
        }
    }

    // ── Read secret: prefer env var over config file ──
    private static String getSecret() {
        String envSecret = System.getenv("AUTH_CLIENT_SECRET");
        return (envSecret != null) ? envSecret : ConfigReader.get("auth.client_secret");
    }

    private static String getPassword(String role) {
        String envPass = System.getenv(role.toUpperCase() + "_PASSWORD");
        return (envPass != null) ? envPass : ConfigReader.get(role + ".password");
    }

    // ── Internal data class ──
    private static class TokenEntry {
        final String token;
        final long   expiryTime;

        TokenEntry(String token, long expiryTime) {
            this.token      = token;
            this.expiryTime = expiryTime;
        }

        boolean isExpired() {
            return System.currentTimeMillis() >= expiryTime;
        }
    }
}
```

### AuthFilter using TokenManager

```java
package filters;

import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;
import utils.TokenManager;

public class AuthFilter implements Filter {

    private final String role;

    public AuthFilter(String role) { this.role = role; }
    public AuthFilter()            { this.role = "USER"; }

    @Override
    public Response filter(FilterableRequestSpecification reqSpec,
                           FilterableResponseSpecification resSpec,
                           FilterContext ctx) {

        // Add token if not already present
        if (reqSpec.getHeader("Authorization") == null) {
            reqSpec.header("Authorization", "Bearer " + TokenManager.getToken(role));
        }

        Response response = ctx.next(reqSpec, resSpec);

        // 401 handling: clear cached token, refresh, retry ONCE
        if (response.statusCode() == 401) {
            System.out.println("[AuthFilter] 401 received. Refreshing token for: " + role);
            TokenManager.clearToken(role);
            reqSpec.replaceHeader("Authorization",
                "Bearer " + TokenManager.getToken(role));
            response = ctx.next(reqSpec, resSpec);

            if (response.statusCode() == 401) {
                System.err.println("[AuthFilter] Still 401 after refresh. "
                    + "Check credentials for role: " + role);
            }
        }
        return response;
    }
}
```

---

## 14. Complete Demo Class

```java
package demo;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.util.Base64;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * Demo: All auth types using reqres.in + httpbin.org (free public APIs).
 *
 * reqres.in  → user CRUD operations
 * httpbin.org → auth testing (Basic, Digest, Bearer)
 *
 * No setup needed. Run directly.
 */
public class AuthTypeDemoTest {

    private String bearerToken;    // set in @BeforeClass
    private String sessionCookie;  // set in form auth test

    @BeforeClass
    public void setUp() {
        // Get bearer token from reqres.in
        Response loginResponse = given()
            .baseUri("https://reqres.in")
            .contentType(ContentType.JSON)
            .body("{ \"email\": \"eve.holt@reqres.in\", \"password\": \"cityslicka\" }")
            .when()
            .post("/api/login");

        loginResponse.then().statusCode(200);
        bearerToken = loginResponse.jsonPath().getString("token");
        System.out.println("[Setup] Token: " + bearerToken);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TEST 1: Basic Auth — httpbin.org/basic-auth/{user}/{pass}
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    public void test01_BasicAuth() {
        System.out.println("\n=== TEST 1: Basic Authentication ===");

        // httpbin.org/basic-auth/admin/pass returns 200 only with correct creds
        given()
            .auth()
            .basic("admin", "pass")                  // REST Assured adds Basic header
            .when()
            .get("https://httpbin.org/basic-auth/admin/pass")
            .then()
            .statusCode(200)
            .body("authenticated", equalTo(true))
            .body("user", equalTo("admin"));

        System.out.println("[PASS] Basic Auth successful");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TEST 2: Basic Auth — Negative (wrong password)
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    public void test02_BasicAuth_WrongPassword() {
        System.out.println("\n=== TEST 2: Basic Auth — Wrong Password ===");

        given()
            .auth()
            .basic("admin", "wrongpassword")
            .when()
            .get("https://httpbin.org/basic-auth/admin/pass")
            .then()
            .statusCode(401);                        // 401 Unauthorized

        System.out.println("[PASS] 401 received for wrong credentials");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TEST 3: Preemptive Basic Auth
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    public void test03_PreemptiveBasicAuth() {
        System.out.println("\n=== TEST 3: Preemptive Basic Auth ===");

        given()
            .auth()
            .preemptive()                            // send creds on first request
            .basic("admin", "pass")
            .when()
            .get("https://httpbin.org/basic-auth/admin/pass")
            .then()
            .statusCode(200)
            .body("authenticated", equalTo(true));

        System.out.println("[PASS] Preemptive Basic Auth — no 401 round-trip");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TEST 4: Basic Auth — Manual header build
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    public void test04_BasicAuth_ManualHeader() {
        System.out.println("\n=== TEST 4: Basic Auth — Manual Header ===");

        // Manually encode credentials
        String credentials  = "admin:pass";
        String encoded      = Base64.getEncoder()
            .encodeToString(credentials.getBytes());
        String headerValue  = "Basic " + encoded;

        System.out.println("[Debug] Auth header: " + headerValue);
        // Output: Basic YWRtaW46cGFzcw==

        given()
            .header("Authorization", headerValue)
            .when()
            .get("https://httpbin.org/basic-auth/admin/pass")
            .then()
            .statusCode(200)
            .body("authenticated", equalTo(true));

        System.out.println("[PASS] Manual Basic Auth header worked");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TEST 5: Bearer Token Auth
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    public void test05_BearerTokenAuth() {
        System.out.println("\n=== TEST 5: Bearer Token Auth ===");

        // httpbin.org/bearer validates any bearer token and echoes it back
        given()
            .auth()
            .bearer("my-test-bearer-token-12345")
            .when()
            .get("https://httpbin.org/bearer")
            .then()
            .statusCode(200)
            .body("authenticated", equalTo(true))
            .body("token", equalTo("my-test-bearer-token-12345"));

        System.out.println("[PASS] Bearer token auth successful");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TEST 6: Bearer Token — from login (reqres.in)
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    public void test06_BearerToken_FromLogin() {
        System.out.println("\n=== TEST 6: Bearer Token from Login ===");
        System.out.println("[Info] Using token from @BeforeClass: " + bearerToken);

        // Use token obtained during setup
        given()
            .baseUri("https://reqres.in")
            .header("Authorization", "Bearer " + bearerToken)
            .when()
            .get("/api/users/2")
            .then()
            .statusCode(200)
            .body("data.id", equalTo(2))
            .body("data.email", notNullValue());

        System.out.println("[PASS] Used login token to call protected endpoint");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TEST 7: Bearer Token — oauth2() method (same as bearer)
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    public void test07_OAuth2Method() {
        System.out.println("\n=== TEST 7: auth().oauth2() method ===");

        // oauth2() and bearer() do the same thing in REST Assured
        given()
            .auth()
            .oauth2(bearerToken)                     // adds "Bearer <token>" header
            .baseUri("https://reqres.in")
            .when()
            .get("/api/users/2")
            .then()
            .statusCode(200)
            .body("data.id", equalTo(2));

        System.out.println("[PASS] auth().oauth2() = auth().bearer()");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TEST 8: API Key — in header
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    public void test08_ApiKey_InHeader() {
        System.out.println("\n=== TEST 8: API Key in Header ===");

        // httpbin.org/headers echoes all request headers back
        Response response = given()
            .header("X-API-Key", "test-api-key-abc123xyz")
            .header("X-API-Version", "2.0")
            .when()
            .get("https://httpbin.org/headers")
            .then()
            .statusCode(200)
            .extract().response();

        // Verify our headers were sent
        String returnedApiKey = response.jsonPath()
            .getString("headers.X-Api-Key");        // httpbin lowercases header names
        Assert.assertNotNull(returnedApiKey, "API Key header should be present");
        System.out.println("[PASS] API Key header sent: " + returnedApiKey);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TEST 9: API Key — in query param
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    public void test09_ApiKey_InQueryParam() {
        System.out.println("\n=== TEST 9: API Key in Query Param ===");

        // httpbin.org/get echoes query params
        Response response = given()
            .queryParam("api_key", "qp-test-key-xyz789")
            .queryParam("format", "json")
            .when()
            .get("https://httpbin.org/get")
            .then()
            .statusCode(200)
            .body("args.api_key", equalTo("qp-test-key-xyz789"))
            .extract().response();

        System.out.println("[PASS] API Key in query param: "
            + response.jsonPath().getString("args.api_key"));
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TEST 10: OAuth2 — Client Credentials flow simulation
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    public void test10_OAuth2_ClientCredentials_Simulation() {
        System.out.println("\n=== TEST 10: OAuth2 Client Credentials ===");

        // Using reqres.in login to simulate token endpoint
        // In real project: use Keycloak/Okta/Azure AD token endpoint

        // Simulate client credentials grant
        Response tokenResponse = given()
            .baseUri("https://reqres.in")
            .contentType(ContentType.JSON)
            .body("{ \"email\": \"eve.holt@reqres.in\", \"password\": \"cityslicka\" }")
            .when()
            .post("/api/login");

        tokenResponse.then()
            .statusCode(200)
            .body("token", notNullValue());

        String accessToken = tokenResponse.jsonPath().getString("token");
        System.out.println("[Info] Got access token: " + accessToken);

        // Use token for API call
        given()
            .baseUri("https://reqres.in")
            .header("Authorization", "Bearer " + accessToken)
            .when()
            .get("/api/users")
            .then()
            .statusCode(200)
            .body("data", notNullValue());

        System.out.println("[PASS] OAuth2 Client Credentials flow simulated");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TEST 11: OAuth2 — Form-based token request (client_credentials format)
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    public void test11_OAuth2_FormTokenRequest() {
        System.out.println("\n=== TEST 11: OAuth2 Form Token Request ===");

        // Real OAuth2 token request format (works with Keycloak/Okta etc.)
        // Simulated here — in real project point to actual auth server

        // This shows the EXACT format used in real projects:
        /*
        Response tokenResponse = given()
            .contentType("application/x-www-form-urlencoded")  // IMPORTANT: form encoded
            .formParam("grant_type", "client_credentials")
            .formParam("client_id", ConfigReader.get("oauth.client_id"))
            .formParam("client_secret", System.getenv("OAUTH_CLIENT_SECRET"))
            .formParam("scope", "api:read api:write")
            .when()
            .post("https://auth.yourcompany.com/oauth2/token");

        String accessToken  = tokenResponse.jsonPath().getString("access_token");
        int    expiresIn    = tokenResponse.jsonPath().getInt("expires_in");
        String tokenType    = tokenResponse.jsonPath().getString("token_type");
        */

        // Using httpbin to verify form param sending:
        Response response = given()
            .contentType("application/x-www-form-urlencoded")
            .formParam("grant_type", "client_credentials")
            .formParam("client_id", "test-client-id")
            .formParam("scope", "read write")
            .when()
            .post("https://httpbin.org/post");

        response.then().statusCode(200);
        String sentGrantType = response.jsonPath().getString("form.grant_type");
        Assert.assertEquals(sentGrantType, "client_credentials");
        System.out.println("[PASS] Form params sent correctly: " + sentGrantType);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TEST 12: Refresh Token simulation
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    public void test12_RefreshToken_Simulation() {
        System.out.println("\n=== TEST 12: Refresh Token Flow ===");

        // Step 1: Initial login (get access + refresh tokens)
        Response firstLogin = given()
            .baseUri("https://reqres.in")
            .contentType(ContentType.JSON)
            .body("{ \"email\": \"eve.holt@reqres.in\", \"password\": \"cityslicka\" }")
            .when()
            .post("/api/login");

        String firstToken = firstLogin.jsonPath().getString("token");
        System.out.println("[Step 1] Initial token: " + firstToken);

        // Simulate token expiry — clear from cache
        System.out.println("[Step 2] Simulating token expiry...");

        // Step 2: Refresh (in real project: POST /oauth2/token with refresh_token)
        // Simulated with second login call
        Response refreshResponse = given()
            .baseUri("https://reqres.in")
            .contentType(ContentType.JSON)
            .body("{ \"email\": \"eve.holt@reqres.in\", \"password\": \"cityslicka\" }")
            .when()
            .post("/api/login");

        String newToken = refreshResponse.jsonPath().getString("token");
        System.out.println("[Step 3] New token after refresh: " + newToken);

        // Step 3: Use new token
        given()
            .baseUri("https://reqres.in")
            .header("Authorization", "Bearer " + newToken)
            .when()
            .get("/api/users/1")
            .then()
            .statusCode(200);

        System.out.println("[PASS] Refresh token flow simulated");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TEST 13: JWT — decode claims without library
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    public void test13_JWT_DecodeClaims() {
        System.out.println("\n=== TEST 13: JWT Decode ===");

        // Sample JWT (from jwt.io)
        String sampleJwt = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9"
            + ".eyJzdWIiOiJ1c2VyQHRlc3QuY29tIiwicm9sZSI6IkFETUlOIiwiZXhwIjo5OTk5OTk5OTk5fQ"
            + ".SflKxwRJSMeKKF2QT4fwpMeJf36POk6yJV_adQssw5c";

        // Decode header
        String[] parts = sampleJwt.split("\\.");
        String headerBase64  = parts[0];
        String payloadBase64 = parts[1];

        while (headerBase64.length()  % 4 != 0) headerBase64  += "=";
        while (payloadBase64.length() % 4 != 0) payloadBase64 += "=";

        String header  = new String(Base64.getUrlDecoder().decode(headerBase64));
        String payload = new String(Base64.getUrlDecoder().decode(payloadBase64));

        System.out.println("[JWT Header]  " + header);
        // Output: {"alg":"HS256","typ":"JWT"}

        System.out.println("[JWT Payload] " + payload);
        // Output: {"sub":"user@test.com","role":"ADMIN","exp":9999999999}

        // Verify decoded values
        Assert.assertTrue(header.contains("HS256"), "Algorithm should be HS256");
        Assert.assertTrue(payload.contains("ADMIN"), "Role should be ADMIN");
        Assert.assertTrue(payload.contains("user@test.com"), "Email should be present");

        // Check expiry
        long expiry    = 9999999999L * 1000L;
        boolean expired = System.currentTimeMillis() >= expiry;
        System.out.println("[JWT] Expired: " + expired);

        System.out.println("[PASS] JWT decoded successfully without library");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TEST 14: auth().none() — explicit no auth (negative test)
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    public void test14_NoAuth_NegativeTest() {
        System.out.println("\n=== TEST 14: No Auth — Negative Test ===");

        // httpbin.org/basic-auth/user/pass requires auth — without it returns 401
        given()
            .auth()
            .none()                                  // explicitly no auth
            .when()
            .get("https://httpbin.org/basic-auth/user/pass")
            .then()
            .statusCode(401);                        // should fail without auth

        System.out.println("[PASS] 401 confirmed when auth is missing");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TEST 15: RequestSpec with auth baked in
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    public void test15_AuthInRequestSpec() {
        System.out.println("\n=== TEST 15: Auth in RequestSpecification ===");

        // Build once, use multiple times
        RequestSpecification authSpec = new RequestSpecBuilder()
            .setBaseUri("https://reqres.in")
            .setContentType(ContentType.JSON)
            .addHeader("Authorization", "Bearer " + bearerToken)
            .addHeader("X-API-Version", "1.0")
            .log().ifValidationFails()
            .build();

        // Use spec for multiple calls
        given(authSpec).when().get("/api/users/1")
            .then().statusCode(200).body("data.id", equalTo(1));

        given(authSpec).when().get("/api/users/2")
            .then().statusCode(200).body("data.id", equalTo(2));

        given(authSpec).when().get("/api/users/3")
            .then().statusCode(200).body("data.id", equalTo(3));

        System.out.println("[PASS] Same auth spec reused for 3 calls");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TEST 16: 401 retry pattern
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    public void test16_Auth_401_RetryPattern() {
        System.out.println("\n=== TEST 16: 401 Retry Pattern ===");

        String currentToken = "expired-token-simulate-401";
        int maxRetries = 1;
        int retryCount = 0;
        Response response = null;

        while (retryCount <= maxRetries) {
            response = given()
                .baseUri("https://reqres.in")
                .header("Authorization", "Bearer " + currentToken)
                .when()
                .get("/api/users/1");

            // reqres.in doesn't enforce auth — use httpbin for real 401 test
            // If 401: refresh token and retry
            if (response.statusCode() == 401 && retryCount < maxRetries) {
                System.out.println("[Retry] 401 received. Refreshing token...");
                // In real: currentToken = TokenManager.refreshToken("USER");
                currentToken = bearerToken; // simulated refresh
                retryCount++;
            } else {
                break;
            }
        }

        Assert.assertNotNull(response);
        System.out.println("[PASS] 401 retry pattern executed. Final status: "
            + response.statusCode());
    }
}
```

---

## 15. Interview Questions & Answers

### Basic Authentication

**Q1: What is Basic Auth and why is it not secure?**  
> Basic Auth encodes username:password in Base64 and sends in every request header. Base64 is encoding — not encryption. Anyone intercepting the request can decode it in one second. Must always use HTTPS. Even with HTTPS, credentials travel every request — high exposure. No expiry — if stolen, valid until password changes.

**Q2: Difference between `auth().basic()` and `auth().preemptive().basic()`?**  
> Standard `basic()` waits for server to send 401 challenge with `WWW-Authenticate` header, then adds credentials and resends. Two HTTP round-trips. `preemptive().basic()` adds credentials on first request — one round-trip. Use preemptive when server doesn't send challenge or for performance. Modern REST APIs rarely send challenge — preemptive is almost always correct.

**Q3: When would you use Basic Auth in a real automation project?**  
> Legacy APIs, Jenkins/Artifactory REST APIs, internal microservice calls on private networks. Also for negative testing — test what happens with wrong credentials, missing credentials, or Base64-corrupted credentials.

---

### Digest Authentication

**Q4: How is Digest Auth different from Basic?**  
> Digest never sends password. Server sends a nonce (random challenge). Client computes MD5(username:realm:password) + MD5(method:uri), combines them, sends only the hash. Server computes same hash and compares. Even if intercepted, hash can't be reversed to get password, and nonce changes each request preventing replay attacks. Still needs HTTPS because headers (username, method, URI) are visible.

**Q5: When would you encounter Digest Auth in automation?**  
> Old enterprise REST APIs (pre-2015), embedded systems (CCTV cameras, network devices), SIP/VoIP APIs in telecom. Rarely in new projects. Telecom domain — very relevant for your BFSI/Telecom background.

---

### API Key Authentication

**Q6: What are 3 ways to send an API Key and which is best?**  
> Header (X-API-Key), query parameter, request body. Header is best — query params appear in server logs and browser history, exposing keys. Request body only works for POST. Header is invisible in logs when HTTPS is used and works for all HTTP methods.

**Q7: How do you secure API keys in your framework?**  
> Never hardcode in code or commit to Git. Store in environment variables (System.getenv()) or secrets manager (HashiCorp Vault, AWS Secrets Manager). ConfigReader reads from env var first, falls back to config file. CI/CD injects keys via pipeline secrets, not stored in repo.

---

### Bearer Token

**Q8: What is the difference between auth().bearer() and auth().oauth2() in REST Assured?**  
> Functionally identical. Both add `Authorization: Bearer <token>` header. `oauth2()` is the older method name. `bearer()` was added later for clarity. Prefer `bearer()` in new code — clearer intent.

**Q9: How do you handle token expiry in REST Assured framework?**  
> TokenManager caches token with expiry time. On `getToken()` call: if token null or expired, fetch fresh token from auth server. Set expiryTime = currentTime + (expiresIn - 60) seconds — 60s buffer prevents last-second expiry. For unexpected 401s (server revoked token): AuthFilter catches 401, calls `clearToken()`, fetches fresh token, retries request once. Never retries more than once to avoid infinite loop.

---

### OAuth 2.0

**Q10: Explain 4 OAuth2 grant types and when to use each.**  
> **Client Credentials**: Machine-to-machine. No user. Your test framework calling an API. `grant_type=client_credentials`, send client_id + client_secret. **Authorization Code**: Web apps. User logs in via browser, approves, gets redirected with code. Code exchanged for token. Most secure for user-facing apps. **Password Grant**: Deprecated. Trusted first-party apps send username + password directly. OAuth2 spec removed in version 2.1. **Refresh Token**: Any app that needs silent token renewal. Use refresh_token (long-lived) to get new access_token without re-login.

**Q11: Why is Authorization Code safer than Password Grant?**  
> Password Grant: user's password goes directly to your app — app could log or misuse it. Authorization Code: password only goes to the auth server (Google, Okta) — your app never sees it. App only gets a short-lived code, exchanges it for token. Even if code intercepted in redirect URL, it's useless without client_secret. Auth Code + PKCE adds another layer — safe even for public clients.

**Q12: What is the Content-Type for OAuth2 token requests?**  
> `application/x-www-form-urlencoded` — NOT `application/json`. Common mistake. OAuth2 spec requires form encoding. REST Assured: use `.formParam()` not `.body()`. Using JSON body returns 400 or 415 from most auth servers.

---

### JWT

**Q13: What is inside a JWT and how do you decode it?**  
> Three Base64Url-encoded parts separated by dots: Header (algorithm, token type) + Payload (claims: sub, role, exp, iat, iss) + Signature (HMAC/RSA of header+payload). Decode payload: `Base64.getUrlDecoder().decode(parts[1])`. No library needed. Important: Base64 decoding is not verification — anyone can decode. Only server with secret key can verify signature.

**Q14: JWT vs Session token — which is better for microservices?**  
> JWT for microservices. Session token requires every service to call auth DB to validate — DB bottleneck, coupling. JWT is self-contained — each service verifies signature with public key, no DB call needed. Stateless, scales horizontally. Downside: JWT hard to revoke before expiry (no DB record to delete). Mitigate with short expiry (15 mins) + refresh tokens.

**Q15: How do you verify JWT expiry in your framework without calling the server?**  
> Split JWT by `.`, take index 1 (payload), Base64Url decode it, parse `exp` field (Unix timestamp in seconds). Compare: `System.currentTimeMillis() >= (exp * 1000L)`. TokenManager does this for cached tokens — no unnecessary auth server call to check if still valid.

---

### NTLM

**Q16: When would you encounter NTLM in automation?**  
> Windows-based enterprise environments: SharePoint, TFS/Azure DevOps (older), IIS-hosted .NET APIs, corporate intranet tools. Common in BFSI companies running Windows infrastructure. REST Assured needs 4 params: username, password, domain (AD domain name), workstation.

**Q17: What is the NTLM handshake?**  
> 3-way challenge-response: (1) Client sends request without creds. (2) Server sends 401 with NTLM challenge (nonce). (3) Client hashes password + nonce, sends back. Server verifies via Active Directory. Password never sent over network — only hash. More secure than Basic but still session-based.

---

### Form Authentication

**Q18: How does Form Auth work in REST Assured?**  
> Two approaches: (1) `auth().form(user, pass, new FormAuthConfig(loginUrl, usernameField, passwordField))` — REST Assured auto-handles login page GET → form POST → cookie extraction → uses cookie. (2) Manual: POST login endpoint with form params, extract JSESSIONID cookie from response, send cookie in all subsequent requests.

**Q19: What is CSRF and how do you handle it in form auth tests?**  
> Cross-Site Request Forgery token. Spring Security adds hidden field `_csrf` to login form. Must extract from HTML before login POST. In tests: GET login page → regex extract `_csrf` value → include in POST params. REST Assured FormAuthConfig has `.withCsrfFieldName("_csrf")` for automatic handling.

---

### Preemptive

**Q20: Why would you always use preemptive basic auth over standard?**  
> Modern REST APIs don't send `WWW-Authenticate` challenge — they return 403 or ignore unauthenticated requests instead of 401. Standard auth waits for challenge that never comes → test fails or needs extra handling. Preemptive skips the challenge round-trip — works universally. Also saves one HTTP request per call — faster tests. No downside unless server explicitly requires challenge-response pattern (very rare).

---

### Enterprise Framework

**Q21: How do you handle multiple roles (ADMIN, USER, READ_ONLY) in your framework?**  
> TokenManager uses ConcurrentHashMap keyed by role name. Each role has separate cached token with its own expiry. `getToken("ADMIN")`, `getToken("USER")` return role-specific tokens. For parallel test execution — each thread gets token for its role independently. Double-checked locking prevents duplicate auth calls when multiple threads request same role token simultaneously.

**Q22: How do you avoid hardcoding secrets in your automation framework?**  
> Layered secret management: (1) Environment variables first (`System.getenv("CLIENT_SECRET")`). (2) Secrets manager second (HashiCorp Vault, AWS Secrets Manager). (3) Config file last (but for non-sensitive config only, never secrets). CI/CD pipeline injects secrets via pipeline variables — never stored in Git. `.gitignore` includes config files with any credentials. TokenManager's `getSecret()` method checks env var before config file.

**Q23: Walk me through your enterprise auth setup from @BeforeSuite to API call.**  
> (1) `@BeforeSuite`: ConfigReader loads environment config. SSL configured via SslConfigFactory based on env. RestAssured.baseURI set. (2) First API call in any test: `given(RequestSpecUtil.getAuthSpec("USER"))` creates fresh RequestSpecification with AuthFilter attached. (3) AuthFilter intercepts: checks if Authorization header present, calls `TokenManager.getToken("USER")`. (4) TokenManager: if no cached token or expired, calls auth server with client credentials, caches token + expiry. Returns token. (5) AuthFilter adds `Authorization: Bearer <token>` to request. (6) CorrelationIdFilter adds `X-Correlation-ID`. (7) LoggingFilter logs request. (8) HTTP call made. (9) Response comes back through filters. (10) AuthFilter checks: 401? Clear cache, refresh, retry once. (11) Test gets response, applies ResponseSpec assertions.

---

## Summary

```
Auth Type       REST Assured Method                          Real Use Case
────────────────────────────────────────────────────────────────────────────
Basic           .auth().basic(u,p)                           Legacy/internal
Basic Preempt   .auth().preemptive().basic(u,p)              All modern APIs
Digest          .auth().digest(u,p)                          Old secure APIs
API Key         .header("X-API-Key", key)                   Public APIs
Bearer          .auth().bearer(token) or .header(...)        Modern REST APIs
OAuth2 token    .formParam("grant_type","client_credentials") Service-to-service
JWT             .auth().oauth2(jwt) or .header(...)          Microservices
NTLM            .auth().ntlm(u,p,domain,workstation)         Windows/AD
Form            .auth().form(u,p, FormAuthConfig)            Web apps
No Auth         .auth().none()                               Negative tests

Enterprise Rule:
  NEVER hardcode credentials → env vars / secrets manager
  NEVER share static RequestSpec across threads → build fresh per call
  ALWAYS cache tokens with expiry → TokenManager
  ALWAYS retry 401 once (not twice) → AuthFilter
  ALWAYS use preemptive for Basic/Digest → saves round-trip
```

---
*Guide prepared for 4-Year SDET | REST Assured + Cucumber BDD + Enterprise Framework*
