# Enterprise Rest Assured Architecture Master Guide

Author Perspective: 10+ Years SDET / API Automation Architect

---

# TABLE OF CONTENTS

1. What Can Be Set/Add in RequestSpecification, ResponseSpecification and Filters
2. Complete Authentication Handling in Rest Assured
3. Serialization and Deserialization using Jackson and Gson
4. Enterprise Best Practices
5. Common Interview Questions
6. Real Project Architecture Thinking

---

# 1. WHAT CAN BE SET/ADD IN REQUESTSPECIFICATION, RESPONSESPECIFICATION AND FILTER?

---

Term	Simple Definition

1. RequestSpecification = A reusable setup/configuration for sending API requests. It stores things like base URL, 
                          headers, authentication, query params, cookies, content type, etc., 
                          so you don’t repeat them in every test.

2. ResponseSpecification = A reusable validation setup for API responses. It stores expected validations like 
                           status code, content type, response time, headers, and schema checks.

3. FilterRequestSpecification = A RequestSpecification that also contains Filters. It not only stores request 
                                configuration but also applies runtime behaviors like logging, retry, authentication injection, 
                                performance tracking, and tracing before/after API execution.

5. FilterResponseSpecification = A centralized response validation layer used along with Filters to validate enterprise-level 
                               checks like SLA, security headers, governance rules, response standards, and compliance validations after API execution.

# 1.1 RequestSpecification Deep Understanding

## What is RequestSpecification?

RequestSpecification is a reusable request blueprint.

It centralizes:

- Base URI
- Base Path
- Headers
- Authentication
- Query Params
- Path Params
- Cookies
- SSL
- Proxy
- Timeouts
- Body
- Multipart
- Filters
- Logging
- Encoding

Instead of repeating request configuration in every test.

---

# Internal Architecture

```text
RequestSpecification
        |
        +---- Base URI
        +---- Base Path
        +---- Headers
        +---- Auth
        +---- Query Params
        +---- Path Params
        +---- Cookies
        +---- SSL
        +---- Proxy
        +---- Timeouts
        +---- Multipart
        +---- Filters
```

---

# What Can Be Set/Add in RequestSpecification?

| Feature           | Method                      | Enterprise Purpose         |
|-------------------|-----------------------------|----------------------------|
| Base URI          | setBaseUri()                | Environment centralization |
| Base Path         | setBasePath()               | Versioning                 |
| Port              | setPort()                   | Multi-port environments    |
| Headers           | addHeader()                 | Client metadata            |
| Multiple Headers  | headers()                   | Dynamic request setup      |
| Query Params      | addQueryParam()             | Pagination/filtering       |
| Path Params       | addPathParam()              | Dynamic resources          |
| Form Params       | addFormParam()              | Form APIs                  |
| Cookies           | addCookie()                 | Session management         |
| Authentication    | setAuth()                   | Security                   |
| OAuth             | oauth2()                    | Token-based auth           |
| Content Type      | setContentType()            | Payload type               |
| Accept Type       | header("Accept")            | Response negotiation       |
| Body              | setBody()                   | Payload handling           |
| Multipart         | multiPart()                 | File uploads               |
| SSL               | setRelaxedHTTPSValidation() | Lower env SSL bypass       |
| Proxy             | setProxy()                  | Corporate networks         |
| Logging           | log()                       | Debugging                  |
| Filters           | addFilter()                 | Runtime middleware         |
| Timeouts          | setConfig()                 | Network governance         |
| Encoder Config    | encoderConfig()             | Encoding handling          |
| Decoder Config    | decoderConfig()             | Response decoding          |
| Redirect Config   | redirectConfig()            | Redirect handling          |
| Session ID        | sessionId()                 | Session management         |
| Charset           | setCharset()                | Encoding standards         |

---

# Enterprise RequestSpecification Utility

```java
package framework.specifications;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

public final class RequestSpecificationManager {

    private RequestSpecificationManager() {
    }

    public static RequestSpecification
    getRequestSpecification() {

        return new RequestSpecBuilder()

                .setBaseUri("https://api.company.com")
                .setBasePath("/v1")
                .setContentType(ContentType.JSON)
                .addHeader("client-id","mobile-app")
                .addHeader("Accept","application/json")
                .setRelaxedHTTPSValidation()
                .log(LogDetail.ALL)
                .setConfig(RestAssuredConfig.config().httpClient(
                                        HttpClientConfig.httpClientConfig()
                                                .setParam("http.connection.timeout",10000)
                                                .setParam("http.socket.timeout",10000)))
                .build();
    }
}
```

---

# 1.2 ResponseSpecification Deep Understanding

## What is ResponseSpecification?

Reusable response validation blueprint.

It centralizes:

- Status Code
- Content Type
- Response Time
- Headers
- Cookies
- Schema Validation
- Body Validation
- SLA Validation
- Compliance Validation

---

# Internal Architecture

```text
ResponseSpecification
        |
        +---- Status Code
        +---- Content Type
        +---- Response Time
        +---- Headers
        +---- Cookies
        +---- Body Validation
        +---- Schema Validation
```

---

# What Can Be Set/Add in ResponseSpecification?

| Feature            | Method               | Enterprise Purpose    |
|--------------------|----------------------|-----------------------|
| Status Code        | expectStatusCode()   | HTTP governance       |
| Status Line        | expectStatusLine()   | Protocol validation   |
| Content Type       | expectContentType()  | Contract validation   |
| Headers            | expectHeader()       | Security/compliance   |
| Cookies            | expectCookie()       | Session validation    |
| Response Time      | expectResponseTime() | SLA governance        |
| Body Validation    | expectBody()         | Data governance       |
| Schema Validation  | matchesJsonSchema()  | Contract testing      |
| Charset Validation | expectCharset()      | Encoding validation   |
| Root Path          | rootPath()           | Nested validation     |
| Logging            | log()                | Validation visibility |

---

# Enterprise ResponseSpecification Utility

```java
package framework.specifications;

import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.ResponseSpecification;

import static org.hamcrest.Matchers.lessThan;
import static org.hamcrest.Matchers.notNullValue;

public final class ResponseSpecificationManager {

    private ResponseSpecificationManager() {
    }

    public static ResponseSpecification
    successResponseSpecification() {

        return new ResponseSpecBuilder()
                .expectStatusCode(200)
                .expectContentType(ContentType.JSON)
                .expectResponseTime(lessThan(5000L))
                .expectBody("data",notNullValue())
                .expectHeader("X-Frame-Options","DENY")
                .build();
    }
}
```

---

# 1.3 Filter Deep Understanding

## What is Filter?

Filter is runtime middleware/interceptor.

It intercepts:

- Request before execution
- Response after execution

Filters are used for:

- Retry
- Logging
- Correlation IDs
- Authentication
- Performance tracking
- Metrics
- Distributed tracing
- Security validation
- Encryption
- Chaos testing
- Observability

---

# Internal Architecture

```text
Request
   |
   v
Filter 1
   |
Filter 2
   |
Filter 3
   |
HTTP Request
   |
Server
   |
HTTP Response
   |
Filter 3
   |
Filter 2
   |
Filter 1
```

---

# What Can Be Added in Filters?

| Feature                  | Enterprise Purpose        |
|--------------------------|---------------------------|
| Retry Logic              | Resilience                |
| Authentication Injection | Centralized security      |
| OAuth Refresh            | Token lifecycle           |
| Logging                  | Observability             |
| Correlation IDs          | Distributed tracing       |
| Metrics Collection       | Monitoring                |
| Performance Tracking     | SLA governance            |
| Encryption               | Security                  |
| Decryption               | Data protection           |
| Request Mutation         | Negative testing          |
| Response Mutation        | Runtime transformation    |
| Circuit Breaker          | Stability                 |
| Chaos Injection          | Resilience testing        |
| Header Validation        | Compliance                |
| Audit Logging            | Governance                |
| Rate Limiting            | Traffic governance        |
| HMAC Signature           | Banking APIs              |
| Request Masking          | Sensitive data protection |

---

# Enterprise RetryFilter Utility

```java
package framework.filters;

import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;

public class RetryFilter implements Filter {

    private final int maxRetry;
    public RetryFilter(int maxRetry) {
        this.maxRetry = maxRetry;
    }

    @Override
    public Response filter(FilterableRequestSpecification req,FilterableResponseSpecification res,FilterContext ctx) {
        Response response = null;

        for (int i = 1; i <= maxRetry; i++) {
            response = ctx.next(req, res);
            if (response.statusCode() < 500) {
                return response;
            }
            System.out.println("Retry Attempt : " + i);
        }
        return response;
    }
}
```

---

# 2. COMPLETE AUTHENTICATION HANDLING IN REST ASSURED

---

# Why Authentication Matters?

Enterprise APIs require:

- identity validation
- access governance
- token lifecycle
- security enforcement
- API gateway integration
- multi-tenant validation

Authentication handling is one of the MOST IMPORTANT responsibilities of an enterprise API framework.

---

# Types of Authentication in Rest Assured

| Authentication Type        | Enterprise Usage           |
|----------------------------|----------------------------|
| Basic Authentication       | Legacy/internal APIs       |
| Preemptive Basic Auth      | Faster authentication      |
| Digest Authentication      | Secure challenge-response  |
| Form Authentication        | Web login APIs             |
| OAuth1                     | Twitter/legacy APIs        |
| OAuth2                     | Modern enterprise APIs     |
| Bearer Token               | JWT/microservices          |
| API Key                    | Gateway authentication     |
| Session Authentication     | Stateful applications      |
| NTLM Authentication        | Windows enterprise systems |
| Certificate Authentication | Banking/secure systems     |
| JWT Authentication         | Stateless auth             |
| HMAC Signature             | Banking/payment APIs       |

---

# 2.1 Basic Authentication

## Deep Understanding

Credentials encoded using Base64.

```text
username:password
```

encoded and sent in Authorization header.

---

# Utility

```java
public class BasicAuthUtility {
    public static RequestSpecification
    basicAuth(String username,String password) {
        return given()
                .auth()
                .basic(username,password);
    }
}
```

---

# Usage

```java
@Test
public void validateBasicAuth() {

    given()
            .spec(BasicAuthUtility.basicAuth("admin","admin123"))
    .when()
            .get("/users")
    .then()
            .statusCode(200);
}
```

---

# 2.2 Preemptive Basic Authentication

## Deep Understanding

Avoids server challenge.

Improves performance.

---

# Utility

```java
public class PreemptiveBasicAuthUtility {

    public static RequestSpecification
    preemptiveAuth(String username,
                   String password) {

        return given()

                .auth()

                .preemptive()

                .basic(username,
                        password);
    }
}
```

---

# 2.3 Digest Authentication

## Deep Understanding

More secure than Basic Auth.

Uses:
- hashing
- nonce
- challenge-response mechanism

---

# Utility

```java
public class DigestAuthUtility {

    public static RequestSpecification
    digestAuth(String username,
               String password) {

        return given()

                .auth()

                .digest(username,
                        password);
    }
}
```

---

# 2.4 OAuth2 Authentication

## Deep Understanding

Most commonly used enterprise authentication.

Used in:

- Microservices
- API gateways
- Cloud-native systems
- Enterprise APIs

---

# OAuth2 Flow

```text
Client
   |
   v
Auth Server
   |
Access Token
   |
   v
Protected API
```

---

# Token Utility

```java
public class OAuth2Utility {

    private static String token;

    public static synchronized String getToken() {

        if (token == null) {

            Response response =
                    given()

                    .formParam(
                            "client_id",
                            "client")

                    .formParam(
                            "client_secret",
                            "secret")

                    .post(
                            "/oauth/token");

            token = response.jsonPath()
                    .getString(
                            "access_token");
        }

        return token;
    }
}
```

---

# Usage

```java
@Test
public void validateOAuth2() {

    given()

            .auth()

            .oauth2(
                    OAuth2Utility
                            .getToken())

    .when()

            .get("/users")

    .then()

            .statusCode(200);
}
```

---

# 2.5 Bearer Token Authentication

## Deep Understanding

Most microservices use JWT Bearer tokens.

Header format:

```text
Authorization: Bearer token
```

---

# Utility

```java
public class BearerTokenUtility {

    public static RequestSpecification
    bearerToken(String token) {

        return given()

                .header(
                        "Authorization",
                        "Bearer " + token);
    }
}
```

---

# 2.6 API Key Authentication

## Deep Understanding

Used in:

- API gateways
- Public APIs
- Google APIs
- Payment gateways

---

# Utility

```java
public class ApiKeyUtility {

    public static RequestSpecification
    apiKey(String apiKey) {

        return given()

                .header(
                        "x-api-key",
                        apiKey);
    }
}
```

---

# 2.7 JWT Authentication

## Deep Understanding

JWT contains:

- Header
- Payload
- Signature

Used for stateless authentication.

---

# Utility

```java
public class JWTUtility {

    public static RequestSpecification
    jwtAuth(String jwtToken) {

        return given()

                .header(
                        "Authorization",
                        "Bearer " + jwtToken);
    }
}
```

---

# 3. SERIALIZATION AND DESERIALIZATION USING JACKSON AND GSON

---

# What is Serialization?

Converting:

```text
Java Object -> JSON
```

---

# What is Deserialization?

Converting:

```text
JSON -> Java Object
```

---

# Why It Is Important?

Enterprise frameworks avoid:

```java
String json = "{...}";
```

Instead use:

- POJOs
- Object mapping
- DTOs
- Builder patterns

Benefits:

- maintainability
- type safety
- scalability
- cleaner automation

---

# Complex JSON Example

```json
{
  "employeeId": 101,
  "employeeName": "Dheeraj",
  "department": {
    "deptId": 10,
    "deptName": "QA"
  },
  "skills": [
    "Java",
    "Selenium",
    "RestAssured"
  ],
  "projects": [
    {
      "projectId": 1,
      "projectName": "Banking"
    },
    {
      "projectId": 2,
      "projectName": "Insurance"
    }
  ]
}
```

---

# POJO Classes

---

# Department.java

```java
public class Department {

    private int deptId;
    private String deptName;

    public int getDeptId() {
        return deptId;
    }

    public void setDeptId(int deptId) {
        this.deptId = deptId;
    }

    public String getDeptName() {
        return deptName;
    }

    public void setDeptName(String deptName) {
        this.deptName = deptName;
    }
}
```

---

# Project.java

```java
public class Project {

    private int projectId;
    private String projectName;

    public int getProjectId() {
        return projectId;
    }

    public void setProjectId(int projectId) {
        this.projectId = projectId;
    }

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }
}
```

---

# Employee.java

```java
import java.util.List;

public class Employee {

    private int employeeId;
    private String employeeName;
    private Department department;
    private List<String> skills;
    private List<Project> projects;

    public int getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(int employeeId) {
        this.employeeId = employeeId;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public void setEmployeeName(String employeeName) {
        this.employeeName = employeeName;
    }

    public Department getDepartment() {
        return department;
    }

    public void setDepartment(Department department) {
        this.department = department;
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills;
    }

    public List<Project> getProjects() {
        return projects;
    }

    public void setProjects(List<Project> projects) {
        this.projects = projects;
    }
}
```

---

# JACKSON SERIALIZATION

## Utility

```java
import com.fasterxml.jackson.databind.ObjectMapper;

public class JacksonSerializationUtility {

    public static String serialize(
            Object object) throws Exception {

        ObjectMapper mapper =
                new ObjectMapper();

        return mapper
                .writerWithDefaultPrettyPrinter()
                .writeValueAsString(object);
    }
}
```

---

# JACKSON DESERIALIZATION

## Utility

```java
import com.fasterxml.jackson.databind.ObjectMapper;

public class JacksonDeserializationUtility {

    public static <T> T deserialize(
            String json,
            Class<T> clazz) throws Exception {

        ObjectMapper mapper =
                new ObjectMapper();

        return mapper.readValue(json,
                clazz);
    }
}
```

---

# JACKSON Usage

```java
Employee employee =
        new Employee();

employee.setEmployeeId(101);
employee.setEmployeeName("Dheeraj");

String json =
        JacksonSerializationUtility
                .serialize(employee);

System.out.println(json);
```

---

# GSON SERIALIZATION

## Utility

```java
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

public class GsonSerializationUtility {

    public static String serialize(
            Object object) {

        Gson gson =
                new GsonBuilder()
                        .setPrettyPrinting()
                        .create();

        return gson.toJson(object);
    }
}
```

---

# GSON DESERIALIZATION

## Utility

```java
import com.google.gson.Gson;

public class GsonDeserializationUtility {

    public static <T> T deserialize(
            String json,
            Class<T> clazz) {

        Gson gson = new Gson();

        return gson.fromJson(json,
                clazz);
    }
}
```

---

# JACKSON vs GSON

| Feature | Jackson | Gson |
|---|---|---|
| Performance | Faster | Slightly slower |
| Enterprise Usage | Very high | Medium |
| Spring Boot Integration | Native | External |
| Complex Mapping | Excellent | Good |
| Streaming Support | Excellent | Limited |
| Annotation Support | Rich | Moderate |
| Custom Serializers | Powerful | Simple |
| Memory Usage | Better | Moderate |
| Enterprise Recommendation | Preferred | Lightweight projects |

---

# Enterprise Best Practices

| Area | Best Practice |
|---|---|
| RequestSpecification | Centralize reusable config |
| ResponseSpecification | Centralize validation governance |
| Filters | Centralize middleware logic |
| Authentication | Token lifecycle management |
| Serialization | Use POJO models |
| Deserialization | Avoid hardcoded JSON |
| Security | Mask sensitive data |
| Logging | Centralized logging filters |
| Retry | Use retry filters |
| SLA | Response time validation |
| Thread Safety | Use ThreadLocal |
| Parallel Execution | Stateless utilities |

---

# Senior-Level Framework Thinking

Junior Thinking:

```text
How do I hit API?
```

Senior SDET Thinking:

```text
How do I centrally handle:
- resiliency
- authentication
- governance
- observability
- tracing
- SLA
- security
- scalability
- maintainability
- auditability
for ALL APIs?
```

That is the real difference between:

- API scripting
vs
- Enterprise API architecture.
