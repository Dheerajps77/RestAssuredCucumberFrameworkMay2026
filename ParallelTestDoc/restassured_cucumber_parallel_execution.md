# REST Assured + Cucumber BDD + TestNG + Maven — Parallel Execution Guide

> **Audience:** Senior SDET (10+ yrs) | **No Lambdas | Thread-Safe API Framework**

---

## TABLE OF CONTENTS

1. [What Is API Parallel Execution](#1-what-is-api-parallel-execution)
2. [Project Structure](#2-project-structure)
3. [Maven Dependencies](#3-maven-dependencies)
4. [Configuration](#4-configuration)
5. [Thread-Safe Token Management](#5-thread-safe-token-management)
6. [Thread-Safe RequestSpecification](#6-thread-safe-requestspecification)
7. [ResponseSpecification Management](#7-responsespecification-management)
8. [Environment Configuration](#8-environment-configuration)
9. [Cucumber Feature Files](#9-cucumber-feature-files)
10. [Step Definitions](#10-step-definitions)
11. [Hooks](#11-hooks)
12. [Runner Classes](#12-runner-classes)
13. [TestNG Suite Files](#13-testng-suite-files)
14. [DataProvider Parallel](#14-dataprovider-parallel)
15. [Maven Surefire/Failsafe Parallel](#15-maven-surefirefailsafe-parallel)
16. [Jenkins Parallel](#16-jenkins-parallel)
17. [GitHub Actions Matrix](#17-github-actions-matrix)
18. [Reporting Integration](#18-reporting-integration)
19. [Execution Commands](#19-execution-commands)
20. [Common Issues & Fixes](#20-common-issues--fixes)

---

## 1. What Is API Parallel Execution

**Definition:** Multiple Cucumber scenarios or feature files run simultaneously across separate threads. Each thread owns isolated `RequestSpecification`, isolated auth token, isolated response state. No shared mutable state between threads.

**Why API parallel is different from UI parallel:**

| Concern | UI (Selenium) | API (REST Assured) |
|---|---|---|
| Main isolation need | WebDriver per thread | RequestSpec + Token per thread |
| Port conflicts | No | No |
| State risk | Driver shared | Token, headers, response objects shared |
| Speed | Limited by browser launch | Very fast — HTTP only |
| Thread count | 5–10 typical | 20–50 viable |

**Cucumber parallel mechanics:**  
`AbstractTestNGCucumberTests.scenarios()` returns DataProvider. Each row = one scenario. With `@DataProvider(parallel=true)`, TestNG runs rows in parallel threads. Each thread = one scenario = own token + RequestSpec.

**Flow:**

```
TestNG DataProvider (parallel=true, threadCount=10)
         │
    ┌────┴──────────────────────────────────┐
    │                │                      │
Scenario-1        Scenario-2          Scenario-N
Thread-T1         Thread-T2           Thread-TN
    │                │                      │
TokenManager      TokenManager        TokenManager
.getToken()       .getToken()         .getToken()
→ tok-T1          → tok-T2            → tok-TN
[ThreadLocal]     [ThreadLocal]       [ThreadLocal]
    │                │                      │
RequestSpec-T1   RequestSpec-T2      RequestSpec-TN
Auth: tok-T1     Auth: tok-T2        Auth: tok-TN
[ThreadLocal]    [ThreadLocal]       [ThreadLocal]
    │                │                      │
POST /auth       GET /users          POST /orders
    │                │                      │
response-T1      response-T2         response-TN
[ThreadLocal]    [ThreadLocal]       [ThreadLocal]
    │                │                      │
Assert(200)      Assert(200)         Assert(201)
```

**Key rules:**
1. `TokenManager` — `ThreadLocal<String>` — each thread fetches own token
2. `RequestSpecManager` — `ThreadLocal<RequestSpecification>` — each thread builds own spec
3. Step definition response storage — `ThreadLocal<Response>` — no sharing
4. Hooks `@Before`/`@After` — initialize and clean ThreadLocal state per scenario

---

## 2. Project Structure

```
api-parallel-framework/
├── pom.xml
├── testng-api-parallel.xml
├── testng-api-feature-parallel.xml
├── testng-api-scenario-parallel.xml
│
├── src/main/java/com/enterprise/api/
│   ├── config/
│   │   ├── ConfigReader.java           ← Singleton, reads api-config.properties
│   │   └── EnvironmentConfig.java      ← Env-specific URL + settings
│   ├── client/
│   │   ├── TokenManager.java           ← ThreadLocal<String> — auth token per thread
│   │   ├── RequestSpecManager.java     ← ThreadLocal<RequestSpecification>
│   │   └── ResponseSpecManager.java    ← Reusable ResponseSpecification builders
│   ├── utils/
│   │   ├── JsonUtils.java              ← JSON path helpers
│   │   ├── TestDataUtils.java          ← Load JSON test data files
│   │   └── LogUtils.java              ← Thread-aware logging
│   └── reporting/
│       └── ApiReportManager.java       ← ThreadLocal<ExtentTest>
│
└── src/test/java/com/enterprise/api/
    ├── runners/
    │   ├── ParallelScenarioRunner.java ← Scenario-level parallel
    │   └── ParallelFeatureRunner.java  ← Feature-level parallel
    ├── steps/
    │   ├── AuthSteps.java              ← ThreadLocal<Response>
    │   ├── UserSteps.java
    │   └── OrderSteps.java
    ├── hooks/
    │   └── ApiHooks.java               ← @Before init, @After cleanup
    └── data/
        └── ApiDataProvider.java        ← TestNG DataProvider for raw API tests

src/main/resources/
    ├── api-config.properties
    ├── api-config-qa.properties
    ├── api-config-staging.properties
    ├── log4j2.xml
    ├── extent-config.xml
    └── features/
        ├── auth.feature
        ├── users.feature
        └── orders.feature
```

---

## 3. Maven Dependencies

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0
         http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <groupId>com.enterprise.api</groupId>
    <artifactId>api-parallel-framework</artifactId>
    <version>1.0.0</version>

    <properties>
        <java.version>11</java.version>
        <maven.compiler.source>11</maven.compiler.source>
        <maven.compiler.target>11</maven.compiler.target>
        <restassured.version>5.4.0</restassured.version>
        <cucumber.version>7.15.0</cucumber.version>
        <testng.version>7.9.0</testng.version>
        <allure.version>2.25.0</allure.version>
        <log4j.version>2.23.1</log4j.version>
        <jackson.version>2.16.1</jackson.version>
        <surefire.version>3.2.5</surefire.version>
    </properties>

    <dependencies>

        <!-- REST Assured -->
        <dependency>
            <groupId>io.rest-assured</groupId>
            <artifactId>rest-assured</artifactId>
            <version>${restassured.version}</version>
        </dependency>
        <dependency>
            <groupId>io.rest-assured</groupId>
            <artifactId>json-path</artifactId>
            <version>${restassured.version}</version>
        </dependency>
        <dependency>
            <groupId>io.rest-assured</groupId>
            <artifactId>xml-path</artifactId>
            <version>${restassured.version}</version>
        </dependency>
        <dependency>
            <groupId>io.rest-assured</groupId>
            <artifactId>json-schema-validator</artifactId>
            <version>${restassured.version}</version>
        </dependency>

        <!-- Cucumber -->
        <dependency>
            <groupId>io.cucumber</groupId>
            <artifactId>cucumber-java</artifactId>
            <version>${cucumber.version}</version>
        </dependency>
        <dependency>
            <groupId>io.cucumber</groupId>
            <artifactId>cucumber-testng</artifactId>
            <version>${cucumber.version}</version>
        </dependency>
        <!-- PicoContainer: DI for step definition sharing — thread-safe -->
        <dependency>
            <groupId>io.cucumber</groupId>
            <artifactId>cucumber-picocontainer</artifactId>
            <version>${cucumber.version}</version>
        </dependency>

        <!-- TestNG -->
        <dependency>
            <groupId>org.testng</groupId>
            <artifactId>testng</artifactId>
            <version>${testng.version}</version>
        </dependency>

        <!-- Allure Cucumber7 -->
        <dependency>
            <groupId>io.qameta.allure</groupId>
            <artifactId>allure-cucumber7-jvm</artifactId>
            <version>${allure.version}</version>
        </dependency>

        <!-- ExtentReports Cucumber7 adapter -->
        <dependency>
            <groupId>tech.grasshopper</groupId>
            <artifactId>extentreports-cucumber7-adapter</artifactId>
            <version>1.14.0</version>
        </dependency>

        <!-- Log4j2 -->
        <dependency>
            <groupId>org.apache.logging.log4j</groupId>
            <artifactId>log4j-api</artifactId>
            <version>${log4j.version}</version>
        </dependency>
        <dependency>
            <groupId>org.apache.logging.log4j</groupId>
            <artifactId>log4j-core</artifactId>
            <version>${log4j.version}</version>
        </dependency>

        <!-- Jackson -->
        <dependency>
            <groupId>com.fasterxml.jackson.core</groupId>
            <artifactId>jackson-databind</artifactId>
            <version>${jackson.version}</version>
        </dependency>

        <!-- Hamcrest (REST Assured assertions) -->
        <dependency>
            <groupId>org.hamcrest</groupId>
            <artifactId>hamcrest</artifactId>
            <version>2.2</version>
        </dependency>

        <!-- JSON Schema Validator -->
        <dependency>
            <groupId>com.networknt</groupId>
            <artifactId>json-schema-validator</artifactId>
            <version>1.0.87</version>
        </dependency>

    </dependencies>

    <build>
        <plugins>

            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-surefire-plugin</artifactId>
                <version>${surefire.version}</version>
                <configuration>
                    <suiteXmlFiles>
                        <suiteXmlFile>${testng.suite}</suiteXmlFile>
                    </suiteXmlFiles>
                    <systemPropertyVariables>
                        <env>${env}</env>
                        <thread.count>${thread.count}</thread.count>
                    </systemPropertyVariables>
                </configuration>
            </plugin>

            <!-- Failsafe: integration tests — mvn verify -->
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-failsafe-plugin</artifactId>
                <version>${surefire.version}</version>
                <configuration>
                    <includes>
                        <include>**/*Runner.java</include>
                    </includes>
                    <systemPropertyVariables>
                        <env>${env}</env>
                    </systemPropertyVariables>
                </configuration>
                <executions>
                    <execution>
                        <goals>
                            <goal>integration-test</goal>
                            <goal>verify</goal>
                        </goals>
                    </execution>
                </executions>
            </plugin>

            <plugin>
                <groupId>io.qameta.allure</groupId>
                <artifactId>allure-maven</artifactId>
                <version>2.12.0</version>
            </plugin>

        </plugins>
    </build>

</project>
```

---

## 4. Configuration

### api-config.properties

```properties
# Active environment (override via -Denv=staging)
env=qa

# Base URLs per environment
api.base.url.qa=https://api-qa.enterprise.com
api.base.url.staging=https://api-staging.enterprise.com
api.base.url.prod=https://api.enterprise.com

# Auth endpoints
auth.endpoint=/v1/auth/token
auth.client.id=${CLIENT_ID}
auth.client.secret=${CLIENT_SECRET}
auth.grant.type=client_credentials

# API timeouts (ms)
connection.timeout=10000
read.timeout=30000
socket.timeout=30000

# Test users (per environment override in api-config-qa.properties)
admin.username=admin@enterprise.com
admin.password=Admin@123
user.username=user@enterprise.com
user.password=User@123
manager.username=manager@enterprise.com
manager.password=Manager@123

# Parallel
thread.count=10
retry.count=2

# Reporting
report.path=target/reports/
```

### api-config-qa.properties

```properties
api.base.url.qa=https://api-qa.enterprise.com
auth.client.id=qa-client-id
auth.client.secret=${QA_CLIENT_SECRET}
```

### ConfigReader.java

```java
package com.enterprise.api.config;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Singleton ConfigReader — thread-safe via double-checked locking.
 * System properties override file properties.
 * Environment-specific config loaded: api-config-{env}.properties
 */
public class ConfigReader {

    private static final Logger logger = LogManager.getLogger(ConfigReader.class);
    private static volatile ConfigReader instance;
    private static final Object lock = new Object();
    private final Properties properties;

    private ConfigReader() {
        properties = new Properties();
        loadBaseConfig();
        loadEnvConfig();
    }

    public static ConfigReader getInstance() {
        if (instance == null) {
            synchronized (lock) {
                if (instance == null) {
                    instance = new ConfigReader();
                }
            }
        }
        return instance;
    }

    private void loadBaseConfig() {
        load("api-config.properties");
    }

    private void loadEnvConfig() {
        String env = System.getProperty("env",
            properties.getProperty("env", "qa"));
        load("api-config-" + env + ".properties");
    }

    private void load(String filename) {
        try (InputStream stream =
                 getClass().getClassLoader().getResourceAsStream(filename)) {
            if (stream != null) {
                properties.load(stream);
                logger.info("Config loaded: {}", filename);
            }
        } catch (IOException e) {
            logger.warn("Cannot load {}: {}", filename, e.getMessage());
        }
    }

    public String get(String key) {
        // System property wins (set via -Dkey=value)
        String value = System.getProperty(key);
        if (value == null) {
            value = properties.getProperty(key);
        }
        return value;
    }

    public String get(String key, String defaultValue) {
        String value = get(key);
        return (value != null) ? value : defaultValue;
    }

    public int getInt(String key, int defaultValue) {
        String value = get(key);
        if (value != null) {
            try {
                return Integer.parseInt(value.trim());
            } catch (NumberFormatException e) {
                logger.warn("Invalid int for {}: {}", key, value);
            }
        }
        return defaultValue;
    }

    public String getBaseUrl() {
        String env = get("env", "qa");
        return get("api.base.url." + env);
    }
}
```

---

## 5. Thread-Safe Token Management

**Problem:** Multiple threads share one static token. Thread-1 refreshes token; Thread-2's in-flight request fails with 401.

**Solution:** `ThreadLocal<String>` — each thread fetches and caches its own token. Refresh only affects the thread that calls refresh.

```java
package com.enterprise.api.client;

import com.enterprise.api.config.ConfigReader;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.HashMap;
import java.util.Map;

/**
 * Thread-safe auth token manager.
 *
 * DESIGN:
 *  ThreadLocal<String> — each parallel test thread holds own token.
 *  getToken(): returns cached token for this thread, or fetches new one.
 *  refreshToken(): clears this thread's token — forces re-fetch on next getToken().
 *  clearToken(): @After hook calls this — cleans ThreadLocal to prevent leak.
 *
 * IMPORTANT: Token is fetched once per thread per test scenario.
 *  Not per-step. Fetched lazily in @Before hook via getToken().
 */
public class TokenManager {

    private static final Logger logger = LogManager.getLogger(TokenManager.class);
    private static final ConfigReader config = ConfigReader.getInstance();

    // Each parallel thread has own token slot
    private static final ThreadLocal<String> tokenThreadLocal =
        new ThreadLocal<String>();

    private TokenManager() {}

    /**
     * Returns auth token for current thread.
     * Fetches from API on first call; returns cached on subsequent calls.
     */
    public static String getToken() {
        String token = tokenThreadLocal.get();
        if (token == null) {
            token = fetchToken();
            tokenThreadLocal.set(token);
        }
        return token;
    }

    private static String fetchToken() {
        String baseUrl      = config.getBaseUrl();
        String authEndpoint = config.get("auth.endpoint", "/v1/auth/token");
        String clientId     = config.get("auth.client.id");
        String clientSecret = config.get("auth.client.secret");
        String grantType    = config.get("auth.grant.type", "client_credentials");

        logger.info("Fetching token | thread: {} | url: {}{}",
            Thread.currentThread().getName(), baseUrl, authEndpoint);

        Map<String, String> body = new HashMap<String, String>();
        body.put("client_id",     clientId);
        body.put("client_secret", clientSecret);
        body.put("grant_type",    grantType);

        Response response = RestAssured
            .given()
                .baseUri(baseUrl)
                .contentType("application/json")
                .body(body)
            .when()
                .post(authEndpoint)
            .then()
                .statusCode(200)
                .extract()
                .response();

        String token = response.jsonPath().getString("access_token");

        if (token == null || token.isEmpty()) {
            throw new RuntimeException(
                "Token fetch failed for thread: "
                + Thread.currentThread().getName()
                + " | response: " + response.asString()
            );
        }

        logger.info("Token fetched | thread: {} | length: {}",
            Thread.currentThread().getName(), token.length());

        return token;
    }

    /** Force re-fetch on next getToken() call — use when token expires mid-test */
    public static void refreshToken() {
        tokenThreadLocal.remove();
        logger.debug("Token cleared for refresh | thread: {}",
            Thread.currentThread().getName());
    }

    /** Clean up after scenario — prevents ThreadLocal memory leak */
    public static void clearToken() {
        tokenThreadLocal.remove();
        logger.debug("Token cleared | thread: {}",
            Thread.currentThread().getName());
    }

    /** Check if token exists for current thread (useful in @Before) */
    public static boolean hasToken() {
        return tokenThreadLocal.get() != null;
    }
}
```

---

## 6. Thread-Safe RequestSpecification

**Problem:** Static `RequestSpecification` shared across threads. Thread-1 sets `baseUri=qa`. Thread-2 changes to `staging`. Thread-1's next request hits staging.

**Solution:** `ThreadLocal<RequestSpecification>` — each thread builds own spec with own token.

```java
package com.enterprise.api.client;

import com.enterprise.api.config.ConfigReader;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.PrintStream;

/**
 * Thread-safe RequestSpecification manager.
 *
 * DESIGN:
 *  ThreadLocal<RequestSpecification> — each thread has own spec.
 *  Spec includes: baseUri, ContentType, auth token, correlation headers.
 *  buildRequestSpec() calls TokenManager.getToken() — also ThreadLocal.
 *  resetRequestSpec(): @After clears spec — prevents state bleed between scenarios.
 *
 * WHY important:
 *  RequestSpecification is mutable. If shared, one thread's header changes
 *  corrupt another thread's request mid-flight.
 */
public class RequestSpecManager {

    private static final Logger logger =
        LogManager.getLogger(RequestSpecManager.class);
    private static final ConfigReader config = ConfigReader.getInstance();

    private static final ThreadLocal<RequestSpecification> specThreadLocal =
        new ThreadLocal<RequestSpecification>();

    private RequestSpecManager() {}

    /**
     * Returns RequestSpecification for current thread.
     * Builds new one on first call; returns cached on subsequent calls.
     */
    public static RequestSpecification getRequestSpec() {
        RequestSpecification spec = specThreadLocal.get();
        if (spec == null) {
            spec = buildRequestSpec();
            specThreadLocal.set(spec);
        }
        return spec;
    }

    private static RequestSpecification buildRequestSpec() {
        String baseUrl = config.getBaseUrl();
        String token   = TokenManager.getToken();
        String thread  = Thread.currentThread().getName();

        logger.info("Building RequestSpec | thread: {} | baseUrl: {}",
            thread, baseUrl);

        return new RequestSpecBuilder()
            .setBaseUri(baseUrl)
            .setContentType(ContentType.JSON)
            .setAccept(ContentType.JSON)
            // Bearer token — thread-local, so each spec has own token
            .addHeader("Authorization", "Bearer " + token)
            // Correlation headers — useful for distributed tracing
            .addHeader("X-Request-ID",   generateRequestId())
            .addHeader("X-Correlation-ID", generateCorrelationId())
            .addHeader("X-Thread-Name",  thread)
            // Log all requests and responses for debugging
            .addFilter(new RequestLoggingFilter(LogDetail.ALL))
            .addFilter(new ResponseLoggingFilter(LogDetail.ALL))
            .build();
    }

    /**
     * Build spec with custom base URL (e.g., for external service calls)
     */
    public static RequestSpecification buildCustomSpec(String baseUrl) {
        String token  = TokenManager.getToken();
        String thread = Thread.currentThread().getName();

        return new RequestSpecBuilder()
            .setBaseUri(baseUrl)
            .setContentType(ContentType.JSON)
            .addHeader("Authorization", "Bearer " + token)
            .addHeader("X-Request-ID",  generateRequestId())
            .addHeader("X-Thread-Name", thread)
            .build();
    }

    /** Clean spec after scenario — reset for next scenario in same thread */
    public static void resetRequestSpec() {
        specThreadLocal.remove();
        logger.debug("RequestSpec reset | thread: {}",
            Thread.currentThread().getName());
    }

    private static String generateRequestId() {
        return "req-" + System.currentTimeMillis()
             + "-" + Thread.currentThread().getName()
                          .replaceAll("[^a-zA-Z0-9]", "");
    }

    private static String generateCorrelationId() {
        return "corr-" + Thread.currentThread().getId()
             + "-" + System.nanoTime();
    }
}
```

---

## 7. ResponseSpecification Management

```java
package com.enterprise.api.client;

import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.specification.ResponseSpecification;
import org.hamcrest.Matchers;

/**
 * ResponseSpecification factory — reusable response validation specs.
 *
 * WHY not ThreadLocal:
 *  ResponseSpecification is built fresh each call via ResponseSpecBuilder.
 *  It is immutable once built — safe to return new instance per call.
 *  No shared mutable state.
 */
public class ResponseSpecManager {

    private ResponseSpecManager() {}

    /** 200 or 201 — JSON — under 5 seconds */
    public static ResponseSpecification getSuccessSpec() {
        return new ResponseSpecBuilder()
            .expectStatusCode(Matchers.anyOf(
                Matchers.is(200),
                Matchers.is(201)
            ))
            .expectContentType("application/json")
            .expectResponseTime(Matchers.lessThan(5000L))
            .build();
    }

    /** 200 only */
    public static ResponseSpecification getOkSpec() {
        return new ResponseSpecBuilder()
            .expectStatusCode(200)
            .expectContentType("application/json")
            .build();
    }

    /** 201 Created */
    public static ResponseSpecification getCreatedSpec() {
        return new ResponseSpecBuilder()
            .expectStatusCode(201)
            .expectContentType("application/json")
            .build();
    }

    /** 204 No Content */
    public static ResponseSpecification getNoContentSpec() {
        return new ResponseSpecBuilder()
            .expectStatusCode(204)
            .build();
    }

    /** 400 Bad Request */
    public static ResponseSpecification getBadRequestSpec() {
        return new ResponseSpecBuilder()
            .expectStatusCode(400)
            .build();
    }

    /** 401 Unauthorized */
    public static ResponseSpecification getUnauthorizedSpec() {
        return new ResponseSpecBuilder()
            .expectStatusCode(401)
            .build();
    }

    /** 403 Forbidden */
    public static ResponseSpecification getForbiddenSpec() {
        return new ResponseSpecBuilder()
            .expectStatusCode(403)
            .build();
    }

    /** 404 Not Found */
    public static ResponseSpecification getNotFoundSpec() {
        return new ResponseSpecBuilder()
            .expectStatusCode(404)
            .build();
    }

    /** 2xx success — relaxed check */
    public static ResponseSpecification get2xxSpec() {
        return new ResponseSpecBuilder()
            .expectStatusCode(Matchers.allOf(
                Matchers.greaterThanOrEqualTo(200),
                Matchers.lessThan(300)
            ))
            .build();
    }

    /** Custom status code check */
    public static ResponseSpecification getStatusSpec(int statusCode) {
        return new ResponseSpecBuilder()
            .expectStatusCode(statusCode)
            .build();
    }
}
```

---

## 8. Environment Configuration

```java
package com.enterprise.api.config;

/**
 * EnvironmentConfig — resolves environment-specific settings.
 * Used by RequestSpecManager to get base URL per env.
 */
public class EnvironmentConfig {

    private static final ConfigReader config = ConfigReader.getInstance();

    private EnvironmentConfig() {}

    public static String getBaseUrl() {
        String env = System.getProperty("env",
            config.get("env", "qa"));
        return config.get("api.base.url." + env);
    }

    public static String getBaseUrl(String env) {
        return config.get("api.base.url." + env);
    }

    public static String getAuthEndpoint() {
        return config.get("auth.endpoint", "/v1/auth/token");
    }

    public static int getConnectionTimeout() {
        return config.getInt("connection.timeout", 10000);
    }

    public static int getReadTimeout() {
        return config.getInt("read.timeout", 30000);
    }
}
```

---

## 9. Cucumber Feature Files

### features/auth.feature

```gherkin
@auth @parallel
Feature: Authentication API
  As a client application
  I want to authenticate via the token endpoint
  So that I can access protected resources

  Scenario: Successful authentication returns access token
    Given the auth request uses valid client credentials
    When the client sends POST to "/v1/auth/token"
    Then the response status is 200
    And the response contains field "access_token"
    And the response contains field "token_type"
    And the response contains field "expires_in"

  Scenario: Invalid client credentials return 401
    Given the auth request uses invalid client credentials
    When the client sends POST to "/v1/auth/token"
    Then the response status is 401
    And the response contains field "error"

  Scenario: Missing credentials return 400
    Given the auth request body is empty
    When the client sends POST to "/v1/auth/token"
    Then the response status is 400

  Scenario Outline: Token endpoint with various grant types
    Given the auth request uses grant type "<grantType>"
    When the client sends POST to "/v1/auth/token"
    Then the response status is <status>

    Examples:
      | grantType            | status |
      | client_credentials   | 200    |
      | invalid_grant        | 400    |
      | password             | 400    |
```

### features/users.feature

```gherkin
@users @parallel
Feature: User Management API
  As an admin
  I want to manage users via REST API
  So that I can maintain user accounts

  Background:
    Given the admin user is authenticated

  Scenario: Get all users returns non-empty list
    When the client sends GET to "/v1/users"
    Then the response status is 200
    And the response list is not empty

  Scenario: Create user with valid payload returns 201
    Given the client provides user payload:
      | field     | value                  |
      | firstName | TestUser               |
      | lastName  | Parallel               |
      | email     | testuser@enterprise.com|
      | role      | USER                   |
    When the client sends POST to "/v1/users"
    Then the response status is 201
    And the response contains field "id"
    And the response field "email" equals "testuser@enterprise.com"

  Scenario: Get user by valid ID returns 200
    Given user with ID "1001" exists in the system
    When the client sends GET to "/v1/users/1001"
    Then the response status is 200
    And the response field "id" equals "1001"

  Scenario: Get user by invalid ID returns 404
    When the client sends GET to "/v1/users/999999"
    Then the response status is 404

  Scenario: Update user email returns 200
    Given user with ID "1001" exists in the system
    Given the client provides update payload:
      | field | value                      |
      | email | updated@enterprise.com     |
    When the client sends PUT to "/v1/users/1001"
    Then the response status is 200
    And the response field "email" equals "updated@enterprise.com"

  Scenario: Delete user returns 204
    Given user with ID "1002" exists in the system
    When the client sends DELETE to "/v1/users/1002"
    Then the response status is 204
```

### features/orders.feature

```gherkin
@orders @parallel
Feature: Order Management API

  Background:
    Given the admin user is authenticated

  Scenario: Create order with valid product
    Given the client provides order payload:
      | field     | value   |
      | productId | P001    |
      | quantity  | 2       |
      | currency  | INR     |
    When the client sends POST to "/v1/orders"
    Then the response status is 201
    And the response contains field "orderId"
    And the response field "status" equals "PENDING"

  Scenario Outline: Order status transitions
    Given order "<orderId>" exists with status "<currentStatus>"
    When the client sends PUT to "/v1/orders/<orderId>/status" with body:
      """
      {"status": "<newStatus>"}
      """
    Then the response status is <httpStatus>

    Examples:
      | orderId | currentStatus | newStatus  | httpStatus |
      | O001    | PENDING       | CONFIRMED  | 200        |
      | O002    | CONFIRMED     | SHIPPED    | 200        |
      | O003    | SHIPPED       | DELIVERED  | 200        |
      | O004    | DELIVERED     | PENDING    | 400        |
```

---

## 10. Step Definitions

### ApiHooks.java

```java
package com.enterprise.api.hooks;

import com.enterprise.api.client.RequestSpecManager;
import com.enterprise.api.client.TokenManager;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Cucumber hooks — initialize and clean ThreadLocal state per scenario.
 *
 * CRITICAL FOR PARALLEL:
 *  Each scenario runs in own thread. @Before initializes THIS thread's
 *  token + request spec. @After cleans THIS thread's state.
 *  Without cleanup: scenario-2 in same thread inherits scenario-1's stale state.
 *
 * ORDER: order=1 runs first in @Before, last in @After.
 */
public class ApiHooks {

    private static final Logger logger = LogManager.getLogger(ApiHooks.class);

    /**
     * Before each scenario:
     *  1. Log scenario start with thread name (critical for parallel debugging)
     *  2. Pre-fetch token — avoids cold start in first step
     *  3. Build RequestSpec — ready for step definitions
     */
    @Before(order = 1)
    public void beforeScenario(Scenario scenario) {
        logger.info("=== SCENARIO START: {} | Thread: {} ===",
            scenario.getName(), Thread.currentThread().getName());

        // Pre-warm token — each thread fetches own token
        TokenManager.getToken();

        // Build RequestSpec — includes token from above
        RequestSpecManager.getRequestSpec();

        logger.info("Thread {} ready | token cached | spec built",
            Thread.currentThread().getName());
    }

    /**
     * After each scenario:
     *  1. Log result
     *  2. Clean ThreadLocal token — prevents stale token leak to next scenario
     *  3. Clean ThreadLocal RequestSpec — prevents header bleed
     */
    @After(order = 1)
    public void afterScenario(Scenario scenario) {
        logger.info("=== SCENARIO END: {} | Status: {} | Thread: {} ===",
            scenario.getName(),
            scenario.getStatus(),
            Thread.currentThread().getName());

        // MUST clean ThreadLocal — otherwise state bleeds to next scenario
        // assigned to same thread from thread pool
        RequestSpecManager.resetRequestSpec();
        TokenManager.clearToken();
    }
}
```

### AuthSteps.java

```java
package com.enterprise.api.steps;

import com.enterprise.api.client.RequestSpecManager;
import com.enterprise.api.config.ConfigReader;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.Assert;

import java.util.HashMap;
import java.util.Map;

/**
 * AuthSteps — step definitions for auth scenarios.
 *
 * THREAD SAFETY:
 *  response stored in ThreadLocal — each parallel scenario tracks own response.
 *  requestBody stored in ThreadLocal — each thread builds own request body.
 *
 * WHY ThreadLocal for response:
 *  Step "Then the response status is 200" reads response stored by "When" step.
 *  With parallel, Thread-1's "Then" must read Thread-1's response — not Thread-2's.
 *  ThreadLocal guarantees this isolation.
 */
public class AuthSteps {

    private static final Logger logger = LogManager.getLogger(AuthSteps.class);
    private static final ConfigReader config = ConfigReader.getInstance();

    // ThreadLocal response — each thread stores its own last response
    private static final ThreadLocal<Response> responseThreadLocal =
        new ThreadLocal<Response>();

    // ThreadLocal request body — each thread builds own request
    private static final ThreadLocal<Map<String, String>> requestBodyThreadLocal =
        new ThreadLocal<Map<String, String>>();

    @Given("the auth request uses valid client credentials")
    public void theAuthRequestUsesValidCredentials() {
        Map<String, String> body = new HashMap<String, String>();
        body.put("client_id",     config.get("auth.client.id"));
        body.put("client_secret", config.get("auth.client.secret"));
        body.put("grant_type",    "client_credentials");
        requestBodyThreadLocal.set(body);
        logger.info("Valid credentials set | thread: {}",
            Thread.currentThread().getName());
    }

    @Given("the auth request uses invalid client credentials")
    public void theAuthRequestUsesInvalidCredentials() {
        Map<String, String> body = new HashMap<String, String>();
        body.put("client_id",     "invalid-client");
        body.put("client_secret", "invalid-secret");
        body.put("grant_type",    "client_credentials");
        requestBodyThreadLocal.set(body);
    }

    @Given("the auth request body is empty")
    public void theAuthRequestBodyIsEmpty() {
        requestBodyThreadLocal.set(new HashMap<String, String>());
    }

    @Given("the auth request uses grant type {string}")
    public void theAuthRequestUsesGrantType(String grantType) {
        Map<String, String> body = new HashMap<String, String>();
        body.put("client_id",     config.get("auth.client.id"));
        body.put("client_secret", config.get("auth.client.secret"));
        body.put("grant_type",    grantType);
        requestBodyThreadLocal.set(body);
    }

    @When("the client sends POST to {string}")
    public void theClientSendsPOST(String endpoint) {
        Map<String, String> body = requestBodyThreadLocal.get();
        logger.info("POST {} | thread: {}", endpoint,
            Thread.currentThread().getName());

        Response response = RestAssured
            .given()
                .spec(RequestSpecManager.getRequestSpec())
                .body(body)
            .when()
                .post(endpoint)
            .then()
                .extract()
                .response();

        // Store in ThreadLocal — THIS thread's response
        responseThreadLocal.set(response);
        logger.info("Response: {} | thread: {}",
            response.statusCode(), Thread.currentThread().getName());
    }

    @Then("the response status is {int}")
    public void theResponseStatusIs(int expectedStatus) {
        Response response = responseThreadLocal.get();
        Assert.assertNotNull(response,
            "Response is null for thread: " + Thread.currentThread().getName());
        Assert.assertEquals(response.statusCode(), expectedStatus,
            "Response status mismatch | thread: "
            + Thread.currentThread().getName());
    }

    @And("the response contains field {string}")
    public void theResponseContainsField(String fieldName) {
        Response response = responseThreadLocal.get();
        Object value = response.jsonPath().get(fieldName);
        Assert.assertNotNull(value,
            "Field '" + fieldName + "' not found in response | thread: "
            + Thread.currentThread().getName());
    }

    @And("the response field {string} equals {string}")
    public void theResponseFieldEquals(String fieldName, String expectedValue) {
        Response response = responseThreadLocal.get();
        String actual = response.jsonPath().getString(fieldName);
        Assert.assertEquals(actual, expectedValue,
            "Field '" + fieldName + "' value mismatch | thread: "
            + Thread.currentThread().getName());
    }
}
```

### UserSteps.java

```java
package com.enterprise.api.steps;

import com.enterprise.api.client.RequestSpecManager;
import com.enterprise.api.client.TokenManager;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.Assert;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class UserSteps {

    private static final Logger logger = LogManager.getLogger(UserSteps.class);

    private static final ThreadLocal<Response> responseThreadLocal =
        new ThreadLocal<Response>();
    private static final ThreadLocal<Map<String, Object>> payloadThreadLocal =
        new ThreadLocal<Map<String, Object>>();

    @Given("the admin user is authenticated")
    public void theAdminUserIsAuthenticated() {
        // TokenManager.getToken() called in @Before hook already.
        // RequestSpec already has Bearer token.
        // This step just confirms — no action needed.
        logger.info("Admin authenticated via @Before hook | thread: {}",
            Thread.currentThread().getName());
    }

    @Given("the client provides user payload:")
    public void theClientProvidesUserPayload(io.cucumber.datatable.DataTable dataTable) {
        Map<String, Object> payload = new HashMap<String, Object>();
        Map<String, String> rows = dataTable.asMap(String.class, String.class);
        payload.putAll(rows);
        payloadThreadLocal.set(payload);
        logger.debug("User payload set | thread: {}", Thread.currentThread().getName());
    }

    @Given("the client provides update payload:")
    public void theClientProvidesUpdatePayload(io.cucumber.datatable.DataTable dataTable) {
        Map<String, Object> payload = new HashMap<String, Object>();
        Map<String, String> rows = dataTable.asMap(String.class, String.class);
        payload.putAll(rows);
        payloadThreadLocal.set(payload);
    }

    @Given("user with ID {string} exists in the system")
    public void userWithIdExists(String userId) {
        // Verify user exists — GET request
        Response response = RestAssured
            .given()
                .spec(RequestSpecManager.getRequestSpec())
            .when()
                .get("/v1/users/" + userId)
            .then()
                .extract()
                .response();

        if (response.statusCode() == 404) {
            // Create user for test setup
            Map<String, Object> setupPayload = new HashMap<String, Object>();
            setupPayload.put("id",        userId);
            setupPayload.put("firstName", "Test");
            setupPayload.put("lastName",  "User-" + userId);
            setupPayload.put("email",     "user" + userId + "@enterprise.com");
            setupPayload.put("role",      "USER");

            RestAssured
                .given()
                    .spec(RequestSpecManager.getRequestSpec())
                    .body(setupPayload)
                .when()
                    .post("/v1/users")
                .then()
                    .statusCode(201);
        }
        logger.debug("User {} exists | thread: {}", userId,
            Thread.currentThread().getName());
    }

    @When("the client sends GET to {string}")
    public void theClientSendsGET(String endpoint) {
        logger.info("GET {} | thread: {}", endpoint,
            Thread.currentThread().getName());

        Response response = RestAssured
            .given()
                .spec(RequestSpecManager.getRequestSpec())
            .when()
                .get(endpoint)
            .then()
                .extract()
                .response();

        responseThreadLocal.set(response);
    }

    @When("the client sends POST to {string}")
    public void theClientSendsPOST(String endpoint) {
        Map<String, Object> payload = payloadThreadLocal.get();
        logger.info("POST {} | thread: {}", endpoint,
            Thread.currentThread().getName());

        Response response = RestAssured
            .given()
                .spec(RequestSpecManager.getRequestSpec())
                .body(payload != null ? payload : new HashMap<String, Object>())
            .when()
                .post(endpoint)
            .then()
                .extract()
                .response();

        responseThreadLocal.set(response);
    }

    @When("the client sends PUT to {string}")
    public void theClientSendsPUT(String endpoint) {
        Map<String, Object> payload = payloadThreadLocal.get();
        logger.info("PUT {} | thread: {}", endpoint,
            Thread.currentThread().getName());

        Response response = RestAssured
            .given()
                .spec(RequestSpecManager.getRequestSpec())
                .body(payload != null ? payload : new HashMap<String, Object>())
            .when()
                .put(endpoint)
            .then()
                .extract()
                .response();

        responseThreadLocal.set(response);
    }

    @When("the client sends DELETE to {string}")
    public void theClientSendsDELETE(String endpoint) {
        logger.info("DELETE {} | thread: {}", endpoint,
            Thread.currentThread().getName());

        Response response = RestAssured
            .given()
                .spec(RequestSpecManager.getRequestSpec())
            .when()
                .delete(endpoint)
            .then()
                .extract()
                .response();

        responseThreadLocal.set(response);
    }

    @Then("the response status is {int}")
    public void theResponseStatusIs(int expectedStatus) {
        Response response = responseThreadLocal.get();
        Assert.assertNotNull(response,
            "No response stored for thread: " + Thread.currentThread().getName());
        Assert.assertEquals(response.statusCode(), expectedStatus,
            "Status mismatch | thread: " + Thread.currentThread().getName());
    }

    @And("the response list is not empty")
    public void theResponseListIsNotEmpty() {
        Response response = responseThreadLocal.get();
        List<Object> list = response.jsonPath().getList("$");
        Assert.assertNotNull(list, "Response list is null");
        Assert.assertFalse(list.isEmpty(), "Response list is empty");
    }

    @And("the response contains field {string}")
    public void theResponseContainsField(String field) {
        Response response = responseThreadLocal.get();
        Object value = response.jsonPath().get(field);
        Assert.assertNotNull(value,
            "Field '" + field + "' not found | thread: "
            + Thread.currentThread().getName());
    }

    @And("the response field {string} equals {string}")
    public void theResponseFieldEquals(String field, String expected) {
        Response response = responseThreadLocal.get();
        String actual = response.jsonPath().getString(field);
        Assert.assertEquals(actual, expected,
            "Field '" + field + "' value mismatch | thread: "
            + Thread.currentThread().getName());
    }
}
```

---

## 11. Hooks

```java
package com.enterprise.api.hooks;

import com.enterprise.api.client.RequestSpecManager;
import com.enterprise.api.client.TokenManager;
import io.cucumber.java.After;
import io.cucumber.java.AfterAll;
import io.cucumber.java.Before;
import io.cucumber.java.BeforeAll;
import io.cucumber.java.Scenario;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * ApiHooks — Cucumber lifecycle hooks for parallel API tests.
 *
 * @BeforeAll: Suite-level setup (runs once, before all scenarios)
 * @Before: Scenario-level setup (runs per scenario, per thread)
 * @After: Scenario-level teardown (runs per scenario, per thread)
 * @AfterAll: Suite-level teardown (runs once, after all scenarios)
 *
 * PARALLEL NOTE:
 *  @BeforeAll and @AfterAll run in main thread — not parallel thread.
 *  @Before and @After run in each scenario's thread — full ThreadLocal access.
 */
public class ApiHooks {

    private static final Logger logger = LogManager.getLogger(ApiHooks.class);

    @BeforeAll
    public static void suiteSetup() {
        logger.info("=== API SUITE START ===");
        // Global setup: SSL config, proxy, RestAssured base settings
        // io.restassured.RestAssured.useRelaxedHTTPSValidation(); // if needed
    }

    @Before(order = 1)
    public void scenarioSetup(Scenario scenario) {
        logger.info("--- Scenario START: '{}' | Tags: {} | Thread: {} ---",
            scenario.getName(),
            scenario.getSourceTagNames(),
            Thread.currentThread().getName());

        // Step 1: Fetch token for this thread
        // TokenManager.getToken() is idempotent — safe to call multiple times
        String token = TokenManager.getToken();
        logger.debug("Token ready | thread: {} | prefix: {}",
            Thread.currentThread().getName(),
            token.substring(0, Math.min(10, token.length())));

        // Step 2: Build RequestSpec for this thread
        RequestSpecManager.getRequestSpec();
    }

    @After(order = 1)
    public void scenarioTeardown(Scenario scenario) {
        logger.info("--- Scenario END: '{}' | Status: {} | Thread: {} ---",
            scenario.getName(),
            scenario.getStatus(),
            Thread.currentThread().getName());

        if (scenario.isFailed()) {
            logger.error("SCENARIO FAILED: {} | Thread: {}",
                scenario.getName(), Thread.currentThread().getName());
        }

        // CRITICAL: Clean ThreadLocal state after each scenario
        // Without this: scenario-2 in same thread gets scenario-1's stale token
        RequestSpecManager.resetRequestSpec();
        TokenManager.clearToken();
    }

    @AfterAll
    public static void suiteTeardown() {
        logger.info("=== API SUITE END ===");
    }
}
```

---

## 12. Runner Classes

### ParallelScenarioRunner.java

```java
package com.enterprise.api.runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import org.testng.annotations.DataProvider;

/**
 * ParallelScenarioRunner — scenario-level parallel execution.
 *
 * HOW IT WORKS:
 *  AbstractTestNGCucumberTests.scenarios() returns DataProvider.
 *  Each row = one scenario.
 *  @DataProvider(parallel=true) → TestNG assigns each row to a thread.
 *  Result: every scenario runs in its own thread simultaneously.
 *
 * THREAD COUNT controlled by:
 *  data-provider-thread-count in testng-api-parallel.xml
 *
 * PLUGIN order matters:
 *  pretty: console output
 *  html: Cucumber native HTML report
 *  json: machine-readable results
 *  allure: Allure report integration
 */
@CucumberOptions(
    features   = "src/main/resources/features",
    glue       = {
        "com.enterprise.api.steps",
        "com.enterprise.api.hooks"
    },
    plugin     = {
        "pretty",
        "html:target/cucumber-reports/scenario-parallel.html",
        "json:target/cucumber-reports/scenario-parallel.json",
        "io.qameta.allure.cucumber7jvm.AllureCucumber7Jvm"
    },
    tags       = "@parallel",
    monochrome = true
)
public class ParallelScenarioRunner extends AbstractTestNGCucumberTests {

    /**
     * parallel=true → each scenario row = own thread.
     * Override required — parent method is sequential by default.
     */
    @Override
    @DataProvider(parallel = true)
    public Object[][] scenarios() {
        return super.scenarios();
    }
}
```

### ParallelFeatureRunner.java

```java
package com.enterprise.api.runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import org.testng.annotations.DataProvider;

/**
 * ParallelFeatureRunner — feature-level parallel execution.
 *
 * DIFFERENCE from ParallelScenarioRunner:
 *  Same @DataProvider(parallel=true) override.
 *  Difference is in features path — points to individual feature directories.
 *  Each feature file = multiple rows in DataProvider → scenarios within feature
 *  run sequentially (same thread), features run parallel.
 *
 * USE CASE: When scenarios within a feature share state (e.g., Background creates
 * data that later scenarios use). Feature boundary = isolation boundary.
 */
@CucumberOptions(
    features   = "src/main/resources/features",
    glue       = {
        "com.enterprise.api.steps",
        "com.enterprise.api.hooks"
    },
    plugin     = {
        "pretty",
        "html:target/cucumber-reports/feature-parallel.html",
        "json:target/cucumber-reports/feature-parallel.json",
        "io.qameta.allure.cucumber7jvm.AllureCucumber7Jvm"
    },
    tags       = "@parallel",
    monochrome = true
)
public class ParallelFeatureRunner extends AbstractTestNGCucumberTests {

    @Override
    @DataProvider(parallel = true)
    public Object[][] scenarios() {
        return super.scenarios();
    }
}
```

### TagSpecificRunner.java

```java
package com.enterprise.api.runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import org.testng.annotations.DataProvider;

/**
 * TagSpecificRunner — run specific tag subsets in parallel.
 * Tag overridable via -Dcucumber.filter.tags="@auth"
 */
@CucumberOptions(
    features   = "src/main/resources/features",
    glue       = {
        "com.enterprise.api.steps",
        "com.enterprise.api.hooks"
    },
    plugin     = {
        "pretty",
        "html:target/cucumber-reports/tag-specific.html",
        "json:target/cucumber-reports/tag-specific.json",
        "io.qameta.allure.cucumber7jvm.AllureCucumber7Jvm"
    },
    tags       = "@smoke",   // override: -Dcucumber.filter.tags="@regression"
    monochrome = true
)
public class TagSpecificRunner extends AbstractTestNGCucumberTests {

    @Override
    @DataProvider(parallel = true)
    public Object[][] scenarios() {
        return super.scenarios();
    }
}
```

---

## 13. TestNG Suite Files

### testng-api-parallel.xml — Scenario Parallel

```xml
<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE suite SYSTEM "http://testng.org/testng-1.0.dtd">
<!--
  parallel="methods": required for DataProvider(parallel=true) to work.
  data-provider-thread-count: controls how many scenarios run simultaneously.
  thread-count: parallel test method threads (set same as data-provider-thread-count).
-->
<suite name="API-Cucumber-Parallel-Scenarios"
       parallel="methods"
       thread-count="10"
       data-provider-thread-count="10"
       verbose="1">

    <parameter name="env" value="qa"/>

    <test name="Scenario-Level-Parallel">
        <classes>
            <class name="com.enterprise.api.runners.ParallelScenarioRunner"/>
        </classes>
    </test>

</suite>
```

### testng-api-feature-parallel.xml — Feature Parallel

```xml
<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE suite SYSTEM "http://testng.org/testng-1.0.dtd">
<!--
  parallel="tests": each <test> block = own thread = own feature file parallel group.
  Useful when features are independent modules (auth, users, orders).
-->
<suite name="API-Cucumber-Parallel-Features"
       parallel="tests"
       thread-count="3"
       verbose="1">

    <parameter name="env" value="qa"/>

    <!-- Auth scenarios — own thread -->
    <test name="Auth-Scenarios">
        <classes>
            <class name="com.enterprise.api.runners.ParallelFeatureRunner"/>
        </classes>
    </test>

    <!-- User scenarios — own thread -->
    <test name="User-Scenarios">
        <classes>
            <class name="com.enterprise.api.runners.ParallelFeatureRunner"/>
        </classes>
    </test>

    <!-- Order scenarios — own thread -->
    <test name="Order-Scenarios">
        <classes>
            <class name="com.enterprise.api.runners.ParallelFeatureRunner"/>
        </classes>
    </test>

</suite>
```

### testng-api-multi-env.xml — Multi-Environment Parallel

```xml
<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE suite SYSTEM "http://testng.org/testng-1.0.dtd">
<!--
  Run same test scenarios against QA and Staging simultaneously.
  Each <test> = own thread = own env = own token = own RequestSpec.
-->
<suite name="API-Multi-Env-Parallel"
       parallel="tests"
       thread-count="2"
       data-provider-thread-count="10"
       verbose="1">

    <test name="QA-Environment">
        <parameter name="env" value="qa"/>
        <classes>
            <class name="com.enterprise.api.runners.ParallelScenarioRunner"/>
        </classes>
    </test>

    <test name="Staging-Environment">
        <parameter name="env" value="staging"/>
        <classes>
            <class name="com.enterprise.api.runners.ParallelScenarioRunner"/>
        </classes>
    </test>

</suite>
```

---

## 14. DataProvider Parallel

**Use case:** Raw REST Assured tests without Cucumber. DataProvider feeds API endpoints or payloads; TestNG runs each in parallel.

```java
package com.enterprise.api.data;

import com.enterprise.api.client.RequestSpecManager;
import com.enterprise.api.config.ConfigReader;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.Assert;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import com.enterprise.api.client.TokenManager;

public class ApiDataProviderTest {

    private static final Logger logger =
        LogManager.getLogger(ApiDataProviderTest.class);
    private static final ConfigReader config = ConfigReader.getInstance();

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        // Initialize ThreadLocal token + spec per method per thread
        TokenManager.getToken();
        RequestSpecManager.getRequestSpec();
        logger.info("API test setup | thread: {}", Thread.currentThread().getName());
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        RequestSpecManager.resetRequestSpec();
        TokenManager.clearToken();
        logger.info("API test teardown | thread: {} | status: {}",
            Thread.currentThread().getName(),
            result.isSuccess() ? "PASS" : "FAIL");
    }

    /**
     * parallel=true → each row runs in own thread.
     * Each thread has own ThreadLocal token + RequestSpec from setUp().
     */
    @DataProvider(name = "userEndpoints", parallel = true)
    public Object[][] userEndpoints() {
        return new Object[][] {
            {"/v1/users",       "GET",    200},
            {"/v1/users/1001",  "GET",    200},
            {"/v1/users/9999",  "GET",    404},
            {"/v1/users/1002",  "GET",    200},
            {"/v1/users/abc",   "GET",    400}
        };
    }

    @Test(dataProvider = "userEndpoints",
          description  = "Parallel API endpoint validation")
    public void testUserEndpoints(String endpoint,
                                   String method,
                                   int expectedStatus) {
        logger.info("{} {} | expected: {} | thread: {}",
            method, endpoint, expectedStatus,
            Thread.currentThread().getName());

        Response response = RestAssured
            .given()
                .spec(RequestSpecManager.getRequestSpec())
            .when()
                .get(endpoint)
            .then()
                .extract()
                .response();

        Assert.assertEquals(response.statusCode(), expectedStatus,
            method + " " + endpoint + " status mismatch | thread: "
            + Thread.currentThread().getName());
    }

    @DataProvider(name = "createUserPayloads", parallel = true)
    public Object[][] createUserPayloads() {
        return new Object[][] {
            {"user1@enterprise.com", "User1", "Test",  "USER",    201},
            {"user2@enterprise.com", "User2", "Test",  "ADMIN",   201},
            {"",                     "User3", "Test",  "USER",    400},
            {"invalid-email",        "User4", "Test",  "USER",    400},
            {"user5@enterprise.com", "",      "Test",  "USER",    400}
        };
    }

    @Test(dataProvider = "createUserPayloads",
          description  = "Parallel user creation with various payloads")
    public void testCreateUsers(String email,
                                 String firstName,
                                 String lastName,
                                 String role,
                                 int expectedStatus) {
        logger.info("Create user: {} | thread: {}", email,
            Thread.currentThread().getName());

        java.util.Map<String, Object> payload =
            new java.util.HashMap<String, Object>();
        payload.put("email",     email);
        payload.put("firstName", firstName);
        payload.put("lastName",  lastName);
        payload.put("role",      role);

        Response response = RestAssured
            .given()
                .spec(RequestSpecManager.getRequestSpec())
                .body(payload)
            .when()
                .post("/v1/users")
            .then()
                .extract()
                .response();

        Assert.assertEquals(response.statusCode(), expectedStatus,
            "Create user status mismatch for: " + email);
    }
}
```

**testng-dataprovider-api.xml:**

```xml
<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE suite SYSTEM "http://testng.org/testng-1.0.dtd">
<suite name="API-DataProvider-Parallel"
       parallel="methods"
       thread-count="10"
       data-provider-thread-count="10"
       verbose="1">

    <parameter name="env" value="qa"/>

    <test name="API-DataProvider-Tests">
        <classes>
            <class name="com.enterprise.api.data.ApiDataProviderTest"/>
        </classes>
    </test>

</suite>
```

---

## 15. Maven Surefire/Failsafe Parallel

### Surefire — Unit / TestNG parallel

```xml
<!-- pom.xml — Surefire config -->
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-surefire-plugin</artifactId>
    <version>3.2.5</version>
    <configuration>
        <!-- Use TestNG XML suite — TestNG controls parallel via DataProvider -->
        <suiteXmlFiles>
            <suiteXmlFile>${testng.suite}</suiteXmlFile>
        </suiteXmlFiles>
        <!-- OR: Surefire-level parallel (when not using TestNG XML) -->
        <!-- <parallel>methods</parallel> -->
        <!-- <threadCount>10</threadCount> -->
        <systemPropertyVariables>
            <env>${env}</env>
            <thread.count>${thread.count}</thread.count>
        </systemPropertyVariables>
        <rerunFailingTestsCount>${retry.count}</rerunFailingTestsCount>
    </configuration>
</plugin>
```

### Failsafe — Integration test parallel

```xml
<!-- pom.xml — Failsafe config -->
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-failsafe-plugin</artifactId>
    <version>3.2.5</version>
    <configuration>
        <!-- Failsafe picks up *IT.java or *Runner.java -->
        <includes>
            <include>**/*Runner.java</include>
        </includes>
        <!-- Parallel at Failsafe level -->
        <parallel>classes</parallel>
        <threadCount>3</threadCount>
        <forkCount>1</forkCount>
        <systemPropertyVariables>
            <env>${env}</env>
        </systemPropertyVariables>
    </configuration>
    <executions>
        <execution>
            <goals>
                <goal>integration-test</goal>
                <goal>verify</goal>
            </goals>
        </execution>
    </executions>
</plugin>
```

---

## 16. Jenkins Parallel

```groovy
pipeline {
    agent any

    environment {
        CLIENT_ID     = credentials('api-client-id')
        CLIENT_SECRET = credentials('api-client-secret')
        MAVEN_OPTS    = '-Xmx2g'
    }

    parameters {
        string(name: 'ENV',     defaultValue: 'qa')
        string(name: 'THREADS', defaultValue: '10')
        string(name: 'TAGS',    defaultValue: '@parallel')
    }

    stages {
        stage('Checkout') {
            steps {
                git branch: 'main',
                    url: 'https://github.com/enterprise/api-parallel.git'
            }
        }

        stage('Parallel API Tests by Domain') {
            parallel {

                stage('Auth API Tests') {
                    steps {
                        sh """
                            mvn clean test \
                              -Dtestng.suite=testng-api-parallel.xml \
                              -Denv=${params.ENV} \
                              -Dthread.count=${params.THREADS} \
                              -Dcucumber.filter.tags=@auth \
                              -Dsurefire.reportsDirectory=target/auth-results
                        """
                    }
                    post {
                        always {
                            junit 'target/auth-results/*.xml'
                        }
                    }
                }

                stage('User API Tests') {
                    steps {
                        sh """
                            mvn clean test \
                              -Dtestng.suite=testng-api-parallel.xml \
                              -Denv=${params.ENV} \
                              -Dthread.count=${params.THREADS} \
                              -Dcucumber.filter.tags=@users \
                              -Dsurefire.reportsDirectory=target/user-results
                        """
                    }
                    post {
                        always {
                            junit 'target/user-results/*.xml'
                        }
                    }
                }

                stage('Order API Tests') {
                    steps {
                        sh """
                            mvn clean test \
                              -Dtestng.suite=testng-api-parallel.xml \
                              -Denv=${params.ENV} \
                              -Dthread.count=${params.THREADS} \
                              -Dcucumber.filter.tags=@orders \
                              -Dsurefire.reportsDirectory=target/order-results
                        """
                    }
                    post {
                        always {
                            junit 'target/order-results/*.xml'
                        }
                    }
                }

            }
        }

        stage('Multi-Env Parallel') {
            parallel {
                stage('QA Smoke') {
                    steps {
                        sh """
                            mvn clean test \
                              -Dtestng.suite=testng-api-parallel.xml \
                              -Denv=qa \
                              -Dcucumber.filter.tags=@smoke
                        """
                    }
                }
                stage('Staging Smoke') {
                    steps {
                        sh """
                            mvn clean test \
                              -Dtestng.suite=testng-api-parallel.xml \
                              -Denv=staging \
                              -Dcucumber.filter.tags=@smoke
                        """
                    }
                }
            }
        }
    }

    post {
        always {
            allure([
                includeProperties:   false,
                reportBuildPolicy:  'ALWAYS',
                results:             [[path: 'target/allure-results']]
            ])
            archiveArtifacts artifacts: 'target/cucumber-reports/**',
                             allowEmptyArchive: true
        }
    }
}
```

---

## 17. GitHub Actions Matrix

```yaml
name: API Parallel Tests

on:
  push:
    branches: [main, develop]
  pull_request:
    branches: [main]
  workflow_dispatch:
    inputs:
      env:
        description: Environment (qa/staging/prod)
        default: qa
      threads:
        description: Parallel thread count
        default: '10'
      tags:
        description: Cucumber tags
        default: '@parallel'

env:
  JAVA_VERSION: '11'
  MAVEN_OPTS: '-Xmx2g'

jobs:
  api-parallel-tests:
    runs-on: ubuntu-latest
    strategy:
      matrix:
        domain: [auth, users, orders]
        env:    [qa, staging]
      fail-fast: false
      max-parallel: 6

    name: "${{ matrix.domain }} | ${{ matrix.env }}"

    steps:
      - uses: actions/checkout@v4

      - uses: actions/setup-java@v4
        with:
          java-version: ${{ env.JAVA_VERSION }}
          distribution: temurin
          cache: maven

      - name: Run ${{ matrix.domain }} API Tests on ${{ matrix.env }}
        env:
          CLIENT_ID:     ${{ secrets.API_CLIENT_ID }}
          CLIENT_SECRET: ${{ secrets.API_CLIENT_SECRET }}
          BUILD_NUMBER:  ${{ github.run_number }}
        run: |
          mvn clean test \
            -Dtestng.suite=testng-api-parallel.xml \
            -Denv=${{ matrix.env }} \
            -Dthread.count=10 \
            -Dcucumber.filter.tags=@${{ matrix.domain }} \
            -Dsurefire.reportsDirectory=target/results-${{ matrix.domain }}-${{ matrix.env }}

      - name: Upload Test Results
        if: always()
        uses: actions/upload-artifact@v4
        with:
          name: api-results-${{ matrix.domain }}-${{ matrix.env }}
          path: |
            target/results-*/
            target/cucumber-reports/
            target/allure-results/
          retention-days: 14

      - name: Publish Test Report
        if: always()
        uses: dorny/test-reporter@v1
        with:
          name: "${{ matrix.domain }} API | ${{ matrix.env }}"
          path: target/results-*/*.xml
          reporter: java-junit

  # Integration test job using Failsafe
  integration-tests:
    runs-on: ubuntu-latest
    needs: api-parallel-tests
    if: github.ref == 'refs/heads/main'

    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with:
          java-version: ${{ env.JAVA_VERSION }}
          distribution: temurin
          cache: maven

      - name: Run Integration Tests
        env:
          CLIENT_ID:     ${{ secrets.API_CLIENT_ID }}
          CLIENT_SECRET: ${{ secrets.API_CLIENT_SECRET }}
        run: |
          mvn clean verify \
            -Denv=staging \
            -Dcucumber.filter.tags=@regression

      - uses: actions/upload-artifact@v4
        if: always()
        with:
          name: integration-test-results
          path: target/failsafe-reports/
```

---

## 18. Reporting Integration

### ApiReportManager.java (Thread-Safe ExtentReports)

```java
package com.enterprise.api.reporting;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Thread-safe ExtentReports for API parallel tests.
 * Same ThreadLocal pattern as Selenium framework.
 */
public class ApiReportManager {

    private static final Logger logger =
        LogManager.getLogger(ApiReportManager.class);

    private static volatile ExtentReports extentReports;
    private static final Object lock = new Object();

    private static final ThreadLocal<ExtentTest> testThreadLocal =
        new ThreadLocal<ExtentTest>();

    private ApiReportManager() {}

    public static ExtentReports getInstance() {
        if (extentReports == null) {
            synchronized (lock) {
                if (extentReports == null) {
                    init();
                }
            }
        }
        return extentReports;
    }

    private static void init() {
        String path = "target/reports/ApiExtentReport-"
                    + System.currentTimeMillis() + ".html";

        ExtentSparkReporter spark = new ExtentSparkReporter(path);
        spark.config().setTheme(Theme.DARK);
        spark.config().setDocumentTitle("API Parallel Test Report");
        spark.config().setReportName("REST Assured + Cucumber BDD Results");

        extentReports = new ExtentReports();
        extentReports.attachReporter(spark);
        extentReports.setSystemInfo("Framework",
            "REST Assured + Cucumber BDD + TestNG");
        extentReports.setSystemInfo("Environment",
            System.getProperty("env", "qa"));
        extentReports.setSystemInfo("Thread Count",
            System.getProperty("thread.count", "10"));

        logger.info("API ExtentReports initialized: {}", path);
    }

    public static void createTest(String name, String description) {
        ExtentTest test = getInstance().createTest(name, description);
        testThreadLocal.set(test);
    }

    public static void logPass(String msg) {
        if (testThreadLocal.get() != null) {
            testThreadLocal.get().log(Status.PASS, msg);
        }
    }

    public static void logFailure(String msg) {
        if (testThreadLocal.get() != null) {
            testThreadLocal.get().log(Status.FAIL, msg);
        }
    }

    public static void logInfo(String msg) {
        if (testThreadLocal.get() != null) {
            testThreadLocal.get().log(Status.INFO, msg);
        }
    }

    public static void removeTest() {
        testThreadLocal.remove();
    }

    public static synchronized void flush() {
        if (extentReports != null) {
            extentReports.flush();
            logger.info("API ExtentReports flushed");
        }
    }
}
```

---

## 19. Execution Commands

```bash
# ── LOCAL — SCENARIO PARALLEL ──────────────────────────────────────────────
# All @parallel scenarios, 10 threads, QA
mvn clean test \
  -Dtestng.suite=testng-api-parallel.xml \
  -Denv=qa \
  -Dthread.count=10

# Auth scenarios only
mvn clean test \
  -Dtestng.suite=testng-api-parallel.xml \
  -Denv=qa \
  -Dcucumber.filter.tags="@auth"

# Users + Orders scenarios
mvn clean test \
  -Dtestng.suite=testng-api-parallel.xml \
  -Denv=qa \
  -Dcucumber.filter.tags="@users or @orders"

# Staging environment
mvn clean test \
  -Dtestng.suite=testng-api-parallel.xml \
  -Denv=staging \
  -Dthread.count=10

# ── FEATURE PARALLEL ───────────────────────────────────────────────────────
mvn clean test \
  -Dtestng.suite=testng-api-feature-parallel.xml \
  -Denv=qa

# ── MULTI-ENVIRONMENT PARALLEL ─────────────────────────────────────────────
mvn clean test \
  -Dtestng.suite=testng-api-multi-env.xml

# ── DATAPROVIDER API TESTS ─────────────────────────────────────────────────
mvn clean test \
  -Dtestng.suite=testng-dataprovider-api.xml \
  -Denv=qa \
  -Dthread.count=10

# ── SPECIFIC RUNNER ────────────────────────────────────────────────────────
# Run specific runner class
mvn clean test \
  -Dtest=ParallelScenarioRunner \
  -Denv=qa

# ── FAILSAFE (INTEGRATION) ─────────────────────────────────────────────────
# Runs integration-test + verify lifecycle
mvn clean verify \
  -Denv=staging \
  -Dcucumber.filter.tags="@regression"

# Skip unit tests, run only IT
mvn clean verify \
  -DskipTests \
  -Denv=qa

# ── REPORTS ────────────────────────────────────────────────────────────────
# Allure interactive report
mvn allure:serve

# Allure static report
mvn allure:report
# Open: target/site/allure-maven-plugin/index.html

# Cucumber native HTML
open target/cucumber-reports/scenario-parallel.html

# ExtentReports
open target/reports/ApiExtentReport-*.html

# ── COMPILE ONLY (verify syntax) ───────────────────────────────────────────
mvn clean compile -DskipTests

# ── WITH CLIENT CREDENTIALS ────────────────────────────────────────────────
export CLIENT_ID="your_client_id"
export CLIENT_SECRET="your_client_secret"

mvn clean test \
  -Dtestng.suite=testng-api-parallel.xml \
  -Denv=qa \
  -Dauth.client.id=${CLIENT_ID} \
  -Dauth.client.secret=${CLIENT_SECRET}
```

---

## 20. Common Issues & Fixes

### Issue 1: Token Sharing (401 Mid-Test)

**Root cause:** Static `String token` shared across threads. Thread-A refreshes token; Thread-B's in-flight request uses invalidated old token → 401.

**Fix:** `ThreadLocal<String>` in `TokenManager`.

```java
// WRONG — shared static token
public class TokenManager {
    private static String token; // Thread-A refresh → Thread-B 401
    public static String getToken() {
        if (token == null) token = fetchToken(); // race condition
        return token;
    }
}

// CORRECT — ThreadLocal
private static final ThreadLocal<String> tokenTL = new ThreadLocal<String>();
public static String getToken() {
    String t = tokenTL.get();
    if (t == null) { t = fetchToken(); tokenTL.set(t); }
    return t;
}
```

---

### Issue 2: RequestSpecification Contamination

**Root cause:** Shared `RequestSpecification` mutated by one thread (add header, change base URI) affects all threads.

**Fix:** `ThreadLocal<RequestSpecification>`. Each thread builds own spec.

```java
// WRONG
private static RequestSpecification spec = buildSpec(); // shared mutable

// CORRECT
private static final ThreadLocal<RequestSpecification> specTL = new ThreadLocal<>();
public static RequestSpecification getRequestSpec() {
    if (specTL.get() == null) specTL.set(buildSpec());
    return specTL.get();
}
```

---

### Issue 3: Response Object Shared Between Steps

**Root cause:** Step "When" stores response in instance field. Parallel steps from different threads overwrite each other's response. "Then" step reads wrong response.

**Fix:** `ThreadLocal<Response>` — each thread stores own response.

```java
// WRONG — instance field (Cucumber may reuse step class instances)
private Response response; // Thread-1 "Then" reads Thread-2's response

// CORRECT
private static final ThreadLocal<Response> responseTL = new ThreadLocal<>();
// In When step:
responseTL.set(executeRequest());
// In Then step:
Response r = responseTL.get(); // always THIS thread's response
```

---

### Issue 4: ThreadLocal Memory Leak

**Root cause:** `@After` hook not cleaning ThreadLocal. Thread pool reuses threads. Scenario-2 in Thread-3 inherits Scenario-1's stale token/spec.

**Fix:** Always clean in `@After(order=1)`.

```java
@After(order = 1)
public void afterScenario(Scenario scenario) {
    // MUST remove — not just set to null
    RequestSpecManager.resetRequestSpec(); // calls threadLocal.remove()
    TokenManager.clearToken();             // calls threadLocal.remove()
    // .remove() vs .set(null):
    // .remove() truly removes entry from thread's ThreadLocalMap
    // .set(null) keeps entry, just sets value null — still leaks map entry
}
```

---

### Issue 5: Cucumber Background Re-Authentication

**Root cause:** `Background` step "Given the admin user is authenticated" calls `TokenManager.getToken()` which triggers a new HTTP request every scenario — even when token valid for 1 hour.

**Fix:** `TokenManager.getToken()` already caches in ThreadLocal. If `@Before` calls `getToken()`, Background step is a no-op.

```java
// ApiHooks.java @Before — caches token for this thread
TokenManager.getToken(); // fetches once, caches

// Background step — no re-fetch
@Given("the admin user is authenticated")
public void theAdminUserIsAuthenticated() {
    // Token already cached in ThreadLocal by @Before hook
    // No HTTP call — instant
    logger.info("Auth confirmed via cached token");
}
```

---

### Issue 6: Extent Report Mixed Scenario Logs

**Root cause:** `ExtentTest` node shared. Thread-1's step logs appear under Thread-2's scenario in HTML.

**Fix:** `ThreadLocal<ExtentTest>` — each thread has own node. (Same fix as Selenium guide.)

---

### Issue 7: Scenario Outline Parallel Conflict

**Root cause:** Scenario Outline generates multiple scenarios. With `@DataProvider(parallel=true)`, all examples run in parallel. If examples share test data (same user ID), parallel writes conflict.

**Fix:** Use unique test data per example row.

```gherkin
# WRONG — both examples modify same user
Examples:
  | userId |
  | 1001   |   # Thread-1 updates user 1001
  | 1001   |   # Thread-2 also updates user 1001 → conflict

# CORRECT — each example uses unique entity
Examples:
  | userId |
  | 1001   |   # Thread-1 — own user
  | 1002   |   # Thread-2 — own user
  | 1003   |   # Thread-3 — own user
```

---

### Issue 8: RestAssured Static Config Conflict

**Root cause:** `RestAssured.baseURI = "..."` is static global. Thread-1 sets QA URL; Thread-2 sets Staging → Thread-1 hits Staging.

**Fix:** Never set `RestAssured.baseURI` globally. Always use `RequestSpecification` with `setBaseUri()`.

```java
// WRONG — static global — conflicts in parallel
RestAssured.baseURI = "https://api-qa.enterprise.com";

// CORRECT — per-request spec — thread-safe
RequestSpecification spec = new RequestSpecBuilder()
    .setBaseUri("https://api-qa.enterprise.com")
    .build();

RestAssured.given().spec(spec).get("/v1/users");
```

---

### Quick Reference — Thread-Safety Checklist

| Component               | Wrong                              | Correct                                     |
|-------------------------|------------------------------------|---------------------------------------------|
| Auth token              | `static String token`              | `ThreadLocal<String>`                       |
| RequestSpecification    | `static RequestSpec spec`          | `ThreadLocal<RequestSpecification>`         |
| Response object (steps) | Instance field `Response response` | `ThreadLocal<Response>`                     |
| Request body (steps)    | Instance field `Map payload`       | `ThreadLocal<Map>`                          |
| ExtentTest node         | `static ExtentTest test`           | `ThreadLocal<ExtentTest>`                   |
| RestAssured base URI    | `RestAssured.baseURI = ...`        | `RequestSpecBuilder.setBaseUri()`           |
| ThreadLocal cleanup     | Skip in @After                     | `threadLocal.remove()` in `@After(order=1)` |
| Scenario Outline data   | Same entity in multiple rows       | Unique entity per row                       |

### Execution Flow Diagram

```
mvn clean test -Dtestng.suite=testng-api-parallel.xml -Dthread.count=10
         │
         ▼
TestNG Engine
         │
ParallelScenarioRunner.scenarios() → DataProvider(parallel=true)
         │
    Row-0        Row-1        Row-2    ...   Row-N
    │            │            │              │
  Thread-T1    Thread-T2    Thread-T3      Thread-TN
    │            │            │              │
  @Before       @Before      @Before       @Before
  getToken()    getToken()   getToken()    getToken()
  → tok-1       → tok-2      → tok-3       → tok-N
  [ThreadLocal] [ThreadLocal] [ThreadLocal] [ThreadLocal]
    │            │            │              │
  getReqSpec()  getReqSpec() getReqSpec()  getReqSpec()
  [TokenLocal]  [TokenLocal] [TokenLocal]  [TokenLocal]
    │            │            │              │
  Scenario-1   Scenario-2   Scenario-3    Scenario-N
  steps run    steps run    steps run     steps run
    │            │            │              │
  @After        @After       @After        @After
  reset spec    reset spec   reset spec    reset spec
  clear token   clear token  clear token   clear token
```

---

*REST Assured + Cucumber BDD + TestNG + Maven — Parallel Execution Guide v1.0*
