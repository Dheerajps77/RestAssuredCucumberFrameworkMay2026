# REST Assured Complete Guide: Given-When-Then

## Table of Contents
1. [Overview](#overview)
2. [Complete Given() Methods](#given-methods)
3. [Complete When() Methods](#when-methods)
4. [Complete Then() Methods](#then-methods)
5. [Examples](#examples)
6. [Best Practices](#best-practices)

---

## Overview

REST Assured uses a fluent API pattern with three main methods:
- **given()** - Setup request (authentication, headers, body, etc.)
- **when()** - Execute the HTTP request (GET, POST, PUT, DELETE, etc.)
- **then()** - Assert/Validate the response (status, body, headers, etc.)

### Basic Syntax
```java
given()
    .// Setup request
.when()
    .// Execute HTTP method
.then()
    .// Assert response
.extract()
    .response();
```

---

## Given() Methods - Request Setup

### 1. Base URL Configuration

```java
given()
    .baseUri("https://api.example.com")
    .basePath("/v1/users")
    // Now requests go to https://api.example.com/v1/users
```

### 2. URL Path and Query Parameters

```java
// Simple path
given()
    .get("/users")

// Path with variables
given()
    .pathParam("userId", 123)
    .get("/users/{userId}")

// Query parameters
given()
    .queryParam("page", 1)
    .queryParam("limit", 10)
    .get("/users")
    // GET /users?page=1&limit=10

// Multiple query params (useful for code)
given()
    .queryParams("page", 1, "limit", 10, "sort", "asc")
    .get("/users")

// Using Map for query params
Map<String, String> queryParams = new HashMap<>();
queryParams.put("page", "1");
queryParams.put("limit", "10");
given()
    .queryParams(queryParams)
    .get("/users")
```

### 3. Headers

```java
// Single header
given()
    .header("Authorization", "Bearer token123")
    .header("Content-Type", "application/json")
    .get("/users")

// Multiple headers
given()
    .headers("Authorization", "Bearer token123", 
             "X-Request-ID", "request-123",
             "Accept", "application/json")
    .get("/users")

// Headers from Map
Map<String, String> headers = new HashMap<>();
headers.put("Authorization", "Bearer token123");
headers.put("X-Custom-Header", "value");
given()
    .headers(headers)
    .get("/users")

// Content-Type headers
given()
    .contentType(ContentType.JSON)
    .get("/users")

given()
    .contentType("application/json; charset=UTF-8")
    .get("/users")

// Accept header
given()
    .accept(ContentType.JSON)
    .get("/users")

given()
    .accept("application/json")
    .get("/users")
```

### 4. Request Body

```java
// JSON String body
String jsonBody = "{\"name\": \"John\", \"email\": \"john@example.com\"}";
given()
    .body(jsonBody)
    .post("/users")

// Object body (auto-serialized to JSON)
User user = new User("John", "john@example.com");
given()
    .body(user)
    .post("/users")

// Map body
Map<String, String> requestBody = new HashMap<>();
requestBody.put("name", "John");
requestBody.put("email", "john@example.com");
given()
    .body(requestBody)
    .post("/users")

// Form parameters (for form-data)
given()
    .formParam("username", "john")
    .formParam("password", "secret123")
    .post("/login")

// Multiple form params from map
Map<String, String> formParams = new HashMap<>();
formParams.put("username", "john");
formParams.put("password", "secret123");
given()
    .formParams(formParams)
    .post("/login")

// Form data with encoding
given()
    .formParams("key1", "value 1", "key2", "value 2")
    .post("/form")
```

### 5. Authentication

```java
// Basic Authentication
given()
    .auth().basic("username", "password")
    .get("/users")

// OAuth 2.0
given()
    .auth().oauth2("access_token_value")
    .get("/users")

// API Key in header
given()
    .header("X-API-Key", "your-api-key")
    .get("/users")

// Bearer Token
given()
    .header("Authorization", "Bearer your-token")
    .get("/users")

// Custom authentication header
given()
    .header("Authorization", "Custom scheme token")
    .get("/users")

// No authentication (default)
given()
    .get("/public-endpoint")
```

### 6. Cookies

```java
// Single cookie
given()
    .cookie("session-id", "abc123")
    .get("/users")

// Multiple cookies
given()
    .cookie("session-id", "abc123")
    .cookie("user-pref", "dark-mode")
    .get("/users")

// Cookies from Map
Map<String, String> cookies = new HashMap<>();
cookies.put("session-id", "abc123");
cookies.put("user-pref", "dark-mode");
given()
    .cookies(cookies)
    .get("/users")
```

### 7. Logging

```java
// Log everything (request and response)
given()
    .log().all()
    .get("/users")

// Log only request
given()
    .log().ifValidationFails()
    .get("/users")

// Don't log (default)
given()
    .get("/users")
```

### 8. Request Specifications (Reusable)

```java
// Define once
RequestSpecification requestSpec = new RequestSpecBuilder()
    .setBaseUri("https://api.example.com")
    .setBasePath("/v1")
    .addHeader("Authorization", "Bearer token")
    .setContentType(ContentType.JSON)
    .build();

// Use in multiple tests
given()
    .spec(requestSpec)
    .get("/users")

given()
    .spec(requestSpec)
    .post("/users")

given()
    .spec(requestSpec)
    .body(userData)
    .post("/users")
```

### 9. Timeouts & Retries

```java
// Connection timeout
given()
    .config(RestAssured.config()
        .getHttpClientConfig()
        .setParam(CoreConnectionPNames.CONNECTION_TIMEOUT, 5000))
    .get("/users")

// Socket timeout  
given()
    .config(RestAssured.config()
        .getHttpClientConfig()
        .setParam(CoreConnectionPNames.SO_TIMEOUT, 10000))
    .get("/users")
```

### 10. Proxies

```java
// Set proxy
given()
    .proxy("proxy.example.com", 8080)
    .get("/users")

// Proxy with authentication
given()
    .proxy("proxy.example.com", 8080, "http")
    .auth().preemptive().basic("proxyUser", "proxyPassword")
    .get("/users")
```

---

## When() Methods - HTTP Requests

### HTTP Methods

```java
// GET request
.get()
.get("/users")
.get("/users/{id}")

// POST request
.post()
.post("/users")
.post("/users/action")

// PUT request
.put()
.put("/users/{id}")

// DELETE request
.delete()
.delete("/users/{id}")

// PATCH request
.patch()
.patch("/users/{id}")

// HEAD request (like GET but no body)
.head()
.head("/users")

// OPTIONS request (get allowed methods)
.options()
.options("/users")

// Custom HTTP method
.request(Method.GET)
.request("PATCH")
```

### Complete Examples

```java
// GET with parameters
given()
    .baseUri("https://api.example.com")
    .pathParam("userId", 123)
    .queryParam("include", "profile")
.when()
    .get("/users/{userId}")

// POST with body
given()
    .contentType(ContentType.JSON)
    .body("{\"name\": \"John\", \"email\": \"john@example.com\"}")
.when()
    .post("/users")

// PUT with body
given()
    .contentType(ContentType.JSON)
    .pathParam("userId", 123)
    .body("{\"name\": \"Jane\"}")
.when()
    .put("/users/{userId}")

// DELETE resource
given()
    .pathParam("userId", 123)
.when()
    .delete("/users/{userId}")
```

---

## Then() Methods - Response Assertions

### 1. Status Code Assertions

```java
// Assert specific status code
.then()
    .statusCode(200)

.then()
    .statusCode(201)

.then()
    .statusCode(400)

.then()
    .statusCode(404)

.then()
    .statusCode(500)
```

### 2. Status Line Assertions

```java
// Assert status line
.then()
    .statusLine("HTTP/1.1 200 OK")

// Assert status line contains
.then()
    .statusLine(containsString("200"))
```

### 3. Body Assertions

```java
// Assert body equals
.then()
    .body("name", equalTo("John"))

// Assert body contains
.then()
    .body("email", containsString("@example.com"))

// Assert nested body value
.then()
    .body("user.address.city", equalTo("New York"))

// Assert array element
.then()
    .body("users[0].name", equalTo("John"))

// Assert multiple body values
.then()
    .body("name", equalTo("John"))
    .body("email", equalTo("john@example.com"))
    .body("age", greaterThan(18))

// Assert body is list with items
.then()
    .body("users", hasSize(5))

// Assert body contains item
.then()
    .body("users.name", hasItems("John", "Jane"))

// Assert body not empty
.then()
    .body("users", notNullValue())

// Assert body is empty/null
.then()
    .body("users", nullValue())
```

### 4. Header Assertions

```java
// Assert header exists
.then()
    .header("Content-Type", notNullValue())

// Assert header value
.then()
    .header("Content-Type", equalTo("application/json"))

// Assert header contains
.then()
    .header("Content-Type", containsString("json"))

// Multiple header assertions
.then()
    .header("Content-Type", equalTo("application/json"))
    .header("Server", notNullValue())
```

### 5. Cookie Assertions

```java
// Assert cookie exists
.then()
    .cookie("session-id", notNullValue())

// Assert cookie value
.then()
    .cookie("session-id", equalTo("abc123"))

// Multiple cookie assertions
.then()
    .cookie("session-id", notNullValue())
    .cookie("user-pref", equalTo("dark"))
```

### 6. Content Type & Charset

```java
// Assert content type
.then()
    .contentType(ContentType.JSON)

.then()
    .contentType("application/json")

.then()
    .contentType(containsString("json"))
```

### 7. Response Time

```java
// Assert response time
.then()
    .time(lessThan(5000L))  // Less than 5 seconds

.then()
    .time(greaterThan(100L)) // Greater than 100 ms

.then()
    .time(lessThanOrEqualTo(2000L))

.then()
    .time(comparesEqualTo(1000L))
```

### 8. JSONPath Assertions

```java
// With matcher
.then()
    .body(matchesJsonSchemaInClasspath("schema.json"))

// Using Hamcrest matchers
.then()
    .body(
        "users.size()", is(5),
        "users[0].name", equalTo("John"),
        "users[0].age", greaterThan(18)
    )
```

### 9. Root Path (Convenient for nested JSON)

```java
// Without root path - repetitive
.then()
    .body("user.profile.name", equalTo("John"))
    .body("user.profile.email", equalTo("john@example.com"))
    .body("user.profile.age", greaterThan(18))

// With root path - cleaner
.then()
    .rootPath("user.profile")
    .body("name", equalTo("John"))
    .body("email", equalTo("john@example.com"))
    .body("age", greaterThan(18))
```

### 10. Response Specifications (Reusable)

```java
// Define once
ResponseSpecification responseSpec = new ResponseSpecBuilder()
    .expectStatusCode(200)
    .expectContentType(ContentType.JSON)
    .expectHeader("Content-Type", containsString("json"))
    .build();

// Use in multiple tests
given()
    .get("/users")
.then()
    .spec(responseSpec)

given()
    .get("/posts")
.then()
    .spec(responseSpec)
```

### 11. Logging Response

```java
// Log everything
.then()
    .log().all()
    .statusCode(200)

// Log only body
.then()
    .log().body()
    .statusCode(200)

// Log only on validation failure
.then()
    .log().ifValidationFails()
    .statusCode(200)

// Log headers
.then()
    .log().headers()
    .statusCode(200)
```

### 12. Extract Values from Response

```java
// Extract single value
String name = given()
    .get("/users/123")
.then()
    .statusCode(200)
    .extract()
    .jsonPath()
    .get("name");

// Extract entire response as object
Response response = given()
    .get("/users/123")
.then()
    .statusCode(200)
    .extract()
    .response();

// Extract with path
String email = given()
    .get("/users/123")
.then()
    .statusCode(200)
    .extract()
    .path("email");

// Extract header value
String contentType = given()
    .get("/users/123")
.then()
    .statusCode(200)
    .extract()
    .header("Content-Type");

// Extract cookie value
String sessionId = given()
    .get("/users/123")
.then()
    .statusCode(200)
    .extract()
    .cookie("session-id");

// Extract body as string
String bodyString = given()
    .get("/users/123")
.then()
    .statusCode(200)
    .extract()
    .body()
    .asString();

// Extract body as specific object
User user = given()
    .get("/users/123")
.then()
    .statusCode(200)
    .extract()
    .body()
    .as(User.class);
```

---

## Examples

### Example 1: Complete User API Test

```java
@Test
public void testCreateAndGetUser() {
    // Create user
    User newUser = new User("John Doe", "john@example.com");
    
    int userId = given()
        .baseUri("https://api.example.com")
        .basePath("/v1")
        .contentType(ContentType.JSON)
        .header("Authorization", "Bearer token123")
        .body(newUser)
        .log().all()
    .when()
        .post("/users")
    .then()
        .log().all()
        .statusCode(201)
        .contentType(ContentType.JSON)
        .body("name", equalTo("John Doe"))
        .body("email", equalTo("john@example.com"))
    .extract()
        .jsonPath()
        .getInt("id");
    
    // Get created user
    given()
        .baseUri("https://api.example.com")
        .basePath("/v1")
        .pathParam("userId", userId)
        .header("Authorization", "Bearer token123")
    .when()
        .get("/users/{userId}")
    .then()
        .statusCode(200)
        .body("id", equalTo(userId))
        .body("name", equalTo("John Doe"));
}
```

### Example 2: With Request/Response Specifications

```java
@Before
public void setup() {
    requestSpec = new RequestSpecBuilder()
        .setBaseUri("https://api.example.com")
        .setBasePath("/v1")
        .addHeader("Authorization", "Bearer token123")
        .setContentType(ContentType.JSON)
        .build();

    responseSpec = new ResponseSpecBuilder()
        .expectStatusCode(200)
        .expectContentType(ContentType.JSON)
        .build();
}

@Test
public void testGetUser() {
    given()
        .spec(requestSpec)
        .pathParam("userId", 123)
    .when()
        .get("/users/{userId}")
    .then()
        .spec(responseSpec);
}

@Test
public void testGetAllUsers() {
    given()
        .spec(requestSpec)
    .when()
        .get("/users")
    .then()
        .spec(responseSpec)
        .body("users", hasSize(greaterThan(0)));
}
```

### Example 3: Complex Nested JSON Assertions

```java
@Test
public void testComplexNestedResponse() {
    given()
        .baseUri("https://api.example.com")
    .when()
        .get("/users/123")
    .then()
        .statusCode(200)
        // Nested object assertions
        .body("user.profile.name", equalTo("John"))
        .body("user.profile.address.city", equalTo("New York"))
        .body("user.profile.address.zipCode", equalTo("10001"))
        // Array assertions
        .body("user.skills", hasSize(3))
        .body("user.skills[0]", equalTo("Java"))
        .body("user.skills", hasItems("Java", "Python"))
        // Multiple checks
        .body("user.profile.age", greaterThan(18))
        .body("user.isActive", equalTo(true));
}
```

---

## Best Practices

### 1. Use Request/Response Specifications for DRY Code
```java
// Good - reusable
RequestSpecification spec = new RequestSpecBuilder()
    .setBaseUri("https://api.example.com")
    .addHeader("Authorization", "Bearer token")
    .build();

given().spec(spec).get("/users")

// Bad - repetitive
given()
    .baseUri("https://api.example.com")
    .header("Authorization", "Bearer token")
    .get("/users")
    
given()
    .baseUri("https://api.example.com")
    .header("Authorization", "Bearer token")
    .get("/posts")
```

### 2. Use Root Path for Nested JSON
```java
// Good
.then()
    .rootPath("data.users")
    .body("name", equalTo("John"))
    .body("email", equalTo("john@example.com"))

// Okay but verbose
.then()
    .body("data.users.name", equalTo("John"))
    .body("data.users.email", equalTo("john@example.com"))
```

### 3. Extract Response for Further Use
```java
// Good - extract and use
Response response = given()
    .get("/users/123")
.then()
    .statusCode(200)
    .extract()
    .response();

String name = response.jsonPath().getString("name");
int age = response.jsonPath().getInt("age");

// Less flexible
int id = given().get("/users/123").then().extract().jsonPath().getInt("id");
```

### 4. Use Meaningful Assertions
```java
// Good - clear intent
.then()
    .body("user.age", greaterThan(18))
    .body("user.email", containsString("@"))

// Less clear
.then()
    .body("user.age", equalTo(25))
    .body("user.email", notNullValue())
```

### 5. Log Appropriately
```java
// Good - log on failure
.then()
    .log().ifValidationFails()
    .statusCode(200)

// Less efficient - log everything always
.then()
    .log().all()
    .statusCode(200)
```

### 6. Separate Setup and Assertions
```java
// Good - clear separation
given()
    .baseUri(BASE_URI)
    .header("Authorization", "Bearer " + token)
    .pathParam("userId", userId)
.when()
    .get("/users/{userId}")
.then()
    .assertThat()
    .statusCode(200)
    .body("id", equalTo(userId));

// Less clear
given().baseUri(BASE_URI).header("Authorization", "Bearer " + token).pathParam("userId", userId).when().get("/users/{userId}").then().assertThat().statusCode(200).body("id", equalTo(userId));
```

---

## Conclusion

REST Assured provides a comprehensive and fluent API for:
- **given()** - Setting up requests with all required data, headers, authentication
- **when()** - Executing HTTP methods (GET, POST, PUT, DELETE, etc.)
- **then()** - Asserting response status, headers, body, cookies, and timing

Master these three methods and you'll have professional-grade API testing capabilities!


