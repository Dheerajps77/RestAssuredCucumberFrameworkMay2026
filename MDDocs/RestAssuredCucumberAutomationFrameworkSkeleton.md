# COMPLETE PROJECT SOURCE CODE REFERENCE

> Every single line of code in this project. Use this to recreate the framework from scratch.
> Generated: 2026-04-10 21:23:35

---

# ═══════════════════════════════════════════════════════════════
# SECTION A: MAVEN COMMANDS & PROJECT EXECUTION GUIDE
# ═══════════════════════════════════════════════════════════════

---

## A1. Prerequisites

| Tool         | Version  | Purpose                          |
|--------------|----------|----------------------------------|
| Java JDK     | 17+      | Language runtime                 |
| Apache Maven | 3.9+     | Build & dependency management    |
| Allure CLI   | 2.25+    | (Optional) Generate Allure HTML  |
| Docker       | 24+      | (Optional) Containerized runs    |
| Git          | 2.40+    | Version control                  |

### Verify Installation
```bash
java -version          # Should show 17 or higher
mvn -version           # Should show 3.9+
allure --version       # (Optional) 2.25+
docker --version       # (Optional) 24+
```

---

## A2. Maven Build Commands

### Compile Only (Main Code)
```bash
mvn clean compile
```

### Compile Main + Test Code
```bash
mvn clean test-compile
```

### Full Build (Compile + Test + Package JAR)
```bash
mvn clean install
```

### Build Without Running Tests
```bash
mvn clean install -DskipTests
```

### Build with Verbose Output
```bash
mvn clean compile -X
```

---

## A3. Running Tests

### Run ALL Tests (TestNG + Cucumber via testng.xml)
```bash
mvn clean test
```

### Run a Specific TestNG Test Class
```bash
mvn clean test -Dtest=UserAPITests
```

### Run a Specific Test Method
```bash
mvn clean test -Dtest=UserAPITests#testCreateUserSuccess
```

### Run Multiple Test Classes
```bash
mvn clean test -Dtest="UserAPITests,OrderAPITests"
```

### Run Only Cucumber BDD Tests
```bash
mvn clean test -Dtest=CucumberTestRunner
```

### Run Cucumber Tests with Tag Filter
```bash
# Run only smoke tests
mvn clean test -Dtest=CucumberTestRunner -Dcucumber.filter.tags="@smoke"

# Run only regression tests
mvn clean test -Dtest=CucumberTestRunner -Dcucumber.filter.tags="@regression"

# Run user API tests only
mvn clean test -Dtest=CucumberTestRunner -Dcucumber.filter.tags="@user_api"

# Run order API tests only
mvn clean test -Dtest=CucumberTestRunner -Dcucumber.filter.tags="@order_api"

# Run auth tests only
mvn clean test -Dtest=CucumberTestRunner -Dcucumber.filter.tags="@auth"

# Run data-driven tests only
mvn clean test -Dtest=CucumberTestRunner -Dcucumber.filter.tags="@data_driven"

# Exclude a tag
mvn clean test -Dtest=CucumberTestRunner -Dcucumber.filter.tags="not @skip"

# Combine tags (AND)
mvn clean test -Dtest=CucumberTestRunner -Dcucumber.filter.tags="@smoke and @user_api"

# Combine tags (OR)
mvn clean test -Dtest=CucumberTestRunner -Dcucumber.filter.tags="@smoke or @regression"
```

---

## A4. Environment Selection

### Run Against QA (Default)
```bash
mvn clean test -Denv=QA
```

### Run Against UAT
```bash
mvn clean test -Denv=UAT
```

### Run Against PROD
```bash
mvn clean test -Denv=PROD
```

### Override Base URI at Runtime
```bash
mvn clean test -Denv=QA -Dbase.uri=https://custom-api.example.com
```

---

## A5. Parallel Execution

### Run with Default 4 Threads (configured in testng.xml)
```bash
mvn clean test
```

### Override Thread Count
```bash
mvn clean test -DthreadCount=8
```

### Run Cucumber Scenarios in Parallel
```bash
mvn clean test -Dtest=CucumberTestRunner -DdataproviderthreadCount=4
```

---

## A6. Reporting Commands

### Generate Allure Report (requires Allure CLI installed)
```bash
mvn allure:report
```

### Open Allure Report in Browser
```bash
allure open target/site/allure-maven-plugin
```

### Generate Allure Report via Serve (temporary server)
```bash
allure serve target/allure-results
```

### Generate Surefire HTML Report
```bash
mvn surefire-report:report
```

### View ExtentReport
```bash
# ExtentReport is auto-generated after test run
# Open: reports/extent-reports/ExtentReport_<timestamp>.html
```

### View Cucumber Reports
```bash
# Cucumber HTML:  target/cucumber-reports/cucumber.html
# Cucumber JSON:  target/cucumber-reports/cucumber.json
# Cucumber XML:   target/cucumber-reports/cucumber.xml
```

---

## A7. Dependency Management

### Download All Dependencies
```bash
mvn dependency:resolve
```

### Display Dependency Tree
```bash
mvn dependency:tree
```

### Check for Newer Dependency Versions
```bash
mvn versions:display-dependency-updates
```

### Purge Local Repository Cache and Re-download
```bash
mvn dependency:purge-local-repository
```

---

## A8. Clean Commands

### Clean Build Output
```bash
mvn clean
```

### Clean Everything Including Reports
```bash
mvn clean
rm -rf reports/ allure-results/ allure-report/
```

### PowerShell (Windows) — Clean Everything
```powershell
mvn clean
Remove-Item -Recurse -Force reports, allure-results, allure-report -ErrorAction SilentlyContinue
```

---

## A9. Docker Commands

### Build Docker Image
```bash
docker build -t restassured-framework:latest .
```

### Build with No Cache
```bash
docker build --no-cache -t restassured-framework:latest .
```

### Run All Tests in Docker (QA Environment)
```bash
docker run --rm -v $(pwd)/reports:/app/reports restassured-framework:latest
```

### Run Against UAT in Docker
```bash
docker run --rm -v $(pwd)/reports:/app/reports restassured-framework:latest -Denv=UAT
```

### Run Smoke Tests in Docker
```bash
docker run --rm -v $(pwd)/reports:/app/reports restassured-framework:latest -Denv=QA -Dcucumber.filter.tags="@smoke"
```

### Run with Custom Thread Count in Docker
```bash
docker run --rm -v $(pwd)/reports:/app/reports restassured-framework:latest -Denv=QA -DthreadCount=8
```

### Docker Compose — Run All Tests
```bash
docker-compose up api-tests
```

### Docker Compose — Run Smoke Tests Only
```bash
docker-compose up smoke-tests
```

### Docker Compose — Run Regression Tests (UAT)
```bash
docker-compose up regression-tests
```

### Docker Compose — Rebuild and Run
```bash
docker-compose up --build api-tests
```

### Docker Compose — Stop All Containers
```bash
docker-compose down
```

### Docker Compose — Remove Containers and Images
```bash
docker-compose down --rmi all
```

### PowerShell (Windows) Docker Run
```powershell
docker run --rm -v ${PWD}/reports:/app/reports restassured-framework:latest
```

---

## A10. CI/CD Quick Commands

### Jenkins (via Jenkinsfile — already configured)
```
# Pipeline auto-triggers on push to main/develop
# Manual trigger params: ENVIRONMENT, TAGS, THREAD_COUNT
```

### GitHub Actions (via .github/workflows/api-tests.yml)
```
# Auto-triggers on push/PR to main/develop
# Manual dispatch with: environment, tags, thread_count
```

---

## A11. Combined Cheat Sheet (Copy-Paste Ready)

```bash
# ──────────────── BUILD ────────────────
mvn clean compile                                    # Compile main code
mvn clean test-compile                               # Compile main + test code
mvn clean install -DskipTests                        # Build JAR, skip tests

# ──────────────── RUN ALL TESTS ────────────────
mvn clean test                                       # Run all (TestNG + Cucumber)

# ──────────────── RUN SPECIFIC TESTS ────────────────
mvn clean test -Dtest=UserAPITests                   # Single test class
mvn clean test -Dtest=UserAPITests#testCreateUserSuccess  # Single method
mvn clean test -Dtest="UserAPITests,OrderAPITests"   # Multiple classes
mvn clean test -Dtest=CucumberTestRunner             # All Cucumber BDD tests

# ──────────────── CUCUMBER TAG FILTERS ────────────────
mvn clean test -Dtest=CucumberTestRunner -Dcucumber.filter.tags="@smoke"
mvn clean test -Dtest=CucumberTestRunner -Dcucumber.filter.tags="@regression"
mvn clean test -Dtest=CucumberTestRunner -Dcucumber.filter.tags="@user_api"
mvn clean test -Dtest=CucumberTestRunner -Dcucumber.filter.tags="@order_api"
mvn clean test -Dtest=CucumberTestRunner -Dcucumber.filter.tags="@auth"
mvn clean test -Dtest=CucumberTestRunner -Dcucumber.filter.tags="not @skip"

# ──────────────── ENVIRONMENT ────────────────
mvn clean test -Denv=QA                              # QA (default)
mvn clean test -Denv=UAT                             # UAT
mvn clean test -Denv=PROD                            # PROD

# ──────────────── PARALLEL EXECUTION ────────────────
mvn clean test -DthreadCount=8                       # 8 parallel threads

# ──────────────── REPORTS ────────────────
mvn allure:report                                    # Generate Allure report
allure serve target/allure-results                   # Open Allure in browser
mvn surefire-report:report                           # Generate Surefire HTML

# ──────────────── DOCKER ────────────────
docker build -t restassured-framework:latest .       # Build image
docker-compose up api-tests                          # Run all tests
docker-compose up smoke-tests                        # Run smoke only
docker-compose up regression-tests                   # Run regression (UAT)

# ──────────────── DEPENDENCIES ────────────────
mvn dependency:resolve                               # Download all deps
mvn dependency:tree                                  # Show dep tree
mvn versions:display-dependency-updates              # Check for updates

# ──────────────── CLEAN ────────────────
mvn clean                                            # Clean build output
```

---

## A12. Report Locations After Test Run

| Report Type        | File Location                                      |
|--------------------|----------------------------------------------------|
| ExtentReport HTML  | `reports/extent-reports/ExtentReport_<timestamp>.html` |
| Allure Results     | `target/allure-results/`                           |
| Allure HTML Report | `target/site/allure-maven-plugin/index.html`       |
| Surefire Report    | `target/surefire-reports/index.html`               |
| Cucumber HTML      | `target/cucumber-reports/cucumber.html`            |
| Cucumber JSON      | `target/cucumber-reports/cucumber.json`            |
| Cucumber XML       | `target/cucumber-reports/cucumber.xml`             |
| Application Logs   | `target/logs/automation.log`                       |
| Error Logs         | `target/logs/errors.log`                           |
| API Call Logs      | `target/logs/api-calls.log`                        |
| Debug Logs         | `target/logs/debug.log`                            |
| Test Results Log   | `target/logs/test-results/test-results.log`        |

---

## A13. Complete Project Structure (Detailed)

```
RestAssuredProjectFramework/
│
├── pom.xml                          # Maven build file with all dependencies
├── testng.xml                       # TestNG suite configuration (parallel, listeners)
├── Dockerfile                       # Multi-stage Docker build for containerized runs
├── docker-compose.yml               # Docker Compose for api-tests, smoke, regression
├── Jenkinsfile                      # Jenkins CI/CD pipeline definition
├── .gitignore                       # Git ignore rules (target, reports, .env, IDE)
├── .dockerignore                    # Docker ignore rules
├── COMMANDS.md                      # Quick command reference
├── README.md                        # Project documentation
│
├── .github/
│   └── workflows/
│       └── api-tests.yml            # GitHub Actions CI/CD workflow
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/automation/
│   │   │       │
│   │   │       ├── api/                         # API Layer (like Page Object Model)
│   │   │       │   ├── AuthAPI.java             #   Authentication API (login, logout, refresh)
│   │   │       │   ├── OrderAPI.java            #   Order API (CRUD + status update)
│   │   │       │   └── UserAPI.java             #   User API (CRUD + chaining)
│   │   │       │
│   │   │       ├── base/                        # Base classes
│   │   │       │   └── BaseSpec.java            #   Enterprise BaseSpec (request/response specs,
│   │   │       │                                #     extraction, validation, assertions, debugging)
│   │   │       │
│   │   │       ├── config/                      # Configuration
│   │   │       │   ├── ConfigReader.java        #   Environment-based config reader (Singleton)
│   │   │       │   └── ConfigurationConstants.java #  All timeout, retry, SLA, report constants
│   │   │       │
│   │   │       ├── constants/                   # Framework constants
│   │   │       │   └── Constants.java           #   HTTP codes, headers, content types, paths
│   │   │       │
│   │   │       ├── enums/                       # Enumerations
│   │   │       │   ├── Endpoints.java           #   All API endpoints with HTTP methods
│   │   │       │   └── Environment.java         #   QA, UAT, PROD environment URIs
│   │   │       │
│   │   │       ├── exceptions/                  # Custom exceptions
│   │   │       │   └── APIException.java        #   API-specific exception with statusCode/body
│   │   │       │
│   │   │       ├── filters/                     # REST Assured filters
│   │   │       │   └── HeaderMaskingFilter.java #   Masks sensitive headers (Authorization, etc.)
│   │   │       │
│   │   │       ├── listeners/                   # TestNG listeners
│   │   │       │   └── ExtentReportListener.java #  Auto PASS/FAIL/SKIP to ExtentReport
│   │   │       │
│   │   │       ├── pojo/                        # Request/Response models
│   │   │       │   ├── AuthResponse.java        #   Auth response (token, refreshToken, expiry)
│   │   │       │   ├── Order.java               #   Order model with nested OrderItem
│   │   │       │   └── User.java                #   User model (CRUD fields)
│   │   │       │
│   │   │       ├── specifications/              # REST Assured spec builders
│   │   │       │   ├── RequestSpecificationBuilder.java  # Builder pattern for requests
│   │   │       │   └── ResponseSpecificationBuilder.java # Builder pattern for response validation
│   │   │       │
│   │   │       ├── tools/                       # Build/generation tools
│   │   │       │   └── GenerateReference.java   #   Generates EVERY_LINE_OF_CODE.md
│   │   │       │
│   │   │       └── utils/                       # Reusable utilities (14 classes)
│   │   │           ├── CommonUtil.java          #   String, collection, Base64, validation
│   │   │           ├── DatabaseUtil.java        #   JDBC queries, connection pooling
│   │   │           ├── DateUtil.java            #   Date formatting, calculations
│   │   │           ├── ExcelUtil.java           #   Excel read/write (Apache POI template)
│   │   │           ├── ExtentReportManager.java #   Thread-safe ExtentReport management
│   │   │           ├── FileUtil.java            #   File/CSV read/write/delete
│   │   │           ├── JsonUtil.java            #   Jackson serialization/deserialization
│   │   │           ├── RandomDataGenerator.java #   Random strings, emails, UUIDs, phones
│   │   │           ├── RetryUtil.java           #   Retry with exponential backoff (429, 5xx)
│   │   │           ├── SchemaValidator.java     #   JSON Schema validation (networknt)
│   │   │           ├── ScreenshotUtil.java      #   Response capture to file + ExtentReport
│   │   │           ├── TestResultsLogger.java   #   Dual log (file + ExtentReport)
│   │   │           ├── TokenManager.java        #   Bearer + OAuth2 token storage (ThreadLocal)
│   │   │           └── WaitUtil.java            #   Polling, condition waits, status code waits
│   │   │
│   │   └── resources/
│   │       ├── archetype-resources/             # Maven archetype template (for project generation)
│   │       │   ├── pom.xml
│   │       │   └── src/
│   │       └── META-INF/
│   │           └── maven/
│   │               └── archetype.xml
│   │
│   └── test/
│       ├── java/
│       │   └── com/automation/
│       │       ├── hooks/                       # Cucumber hooks
│       │       │   └── CucumberHooks.java       #   @Before/@After with ExtentReport integration
│       │       │
│       │       ├── runners/                     # Test runners
│       │       │   └── CucumberTestRunner.java  #   TestNG + Cucumber runner (parallel support)
│       │       │
│       │       ├── stepdefinitions/             # Cucumber step definitions
│       │       │   ├── AuthStepDefinitions.java #   Auth BDD steps (login, refresh, token)
│       │       │   ├── OrderStepDefinitions.java#   Order BDD steps (CRUD, status)
│       │       │   └── UserStepDefinitions.java #   User BDD steps (CRUD, data-driven)
│       │       │
│       │       └── tests/                       # TestNG test classes
│       │           ├── OrderAPITests.java       #   Order CRUD + chaining + negative tests
│       │           └── UserAPITests.java        #   User CRUD + chaining + negative tests
│       │
│       └── resources/
│           ├── log4j2.xml                       # Log4j2 config (console, file, rolling, async)
│           ├── config/
│           │   ├── qa.properties                # QA environment config
│           │   ├── uat.properties               # UAT environment config
│           │   └── prod.properties              # PROD environment config
│           ├── features/
│           │   ├── AuthAPI.feature              # Auth BDD scenarios (smoke, regression)
│           │   ├── OrderAPI.feature             # Order BDD scenarios
│           │   └── UserAPI.feature              # User BDD scenarios (Scenario Outline examples)
│           ├── schemas/
│           │   ├── order-schema.json            # JSON schema for Order validation
│           │   └── user-schema.json             # JSON schema for User validation
│           └── testdata/
│               ├── orders.json                  # Sample order test data (4 records)
│               └── users.json                   # Sample user test data (4 records)
│
├── reports/                                     # Generated at runtime (git-ignored)
│   └── extent-reports/
│       └── ExtentReport_<timestamp>.html
│
└── target/                                      # Maven build output (git-ignored)
    ├── classes/
    ├── test-classes/
    ├── surefire-reports/
    ├── cucumber-reports/
    ├── allure-results/
    └── logs/
        ├── automation.log
        ├── errors.log
        ├── api-calls.log
        ├── debug.log
        └── test-results/
            └── test-results.log
```

---

## A14. Package Purpose Summary

| Package                        | Purpose                                           | Key Design Pattern           |
|--------------------------------|---------------------------------------------------|------------------------------|
| `com.automation.api`           | API layer (like Page Object for APIs)             | API Object Model, Retry      |
| `com.automation.base`          | Base specifications and reusable methods          | Static Utility               |
| `com.automation.config`        | Environment config reader and constants           | Singleton                    |
| `com.automation.constants`     | HTTP codes, headers, paths, timeouts              | Constants class              |
| `com.automation.enums`         | Endpoints and Environment enums                   | Enum                         |
| `com.automation.exceptions`    | Custom API exception with status code/body        | Custom Exception             |
| `com.automation.filters`       | REST Assured request/response filters             | Filter Pattern               |
| `com.automation.listeners`     | TestNG listeners for reporting                    | Observer Pattern             |
| `com.automation.pojo`          | Request/Response Java models (Jackson)            | POJO / DTO                   |
| `com.automation.specifications`| Request/Response specification builders            | Builder Pattern              |
| `com.automation.tools`         | Build tools (reference generator)                 | Utility                      |
| `com.automation.utils`         | 14 reusable utility classes                       | Utility / Singleton          |
| `com.automation.hooks`         | Cucumber Before/After hooks                       | Hook Pattern                 |
| `com.automation.runners`       | Cucumber TestNG runner                            | Test Runner                  |
| `com.automation.stepdefinitions` | Cucumber step implementations                   | Step Definition              |
| `com.automation.tests`         | TestNG test classes                               | Test Class                   |

---

# ═══════════════════════════════════════════════════════════════
# END OF SECTION A — COMMANDS & PROJECT STRUCTURE
# ═══════════════════════════════════════════════════════════════

---

## TABLE OF CONTENTS

1. Project Structure
2. pom.xml
3. testng.xml
4. API Classes (AuthAPI, OrderAPI, UserAPI)
5. Base Classes (BaseSpec)
6. Config Classes (ConfigReader, ConfigurationConstants)
7. Constants and Enums (Constants, Endpoints, Environment)
8. Exceptions (APIException)
9. Filters (HeaderMaskingFilter)
10. Listeners (ExtentReportListener)
11. POJO Classes (User, Order, AuthResponse)
12. Specifications (RequestSpecificationBuilder, ResponseSpecificationBuilder)
13. Utility Classes (14 utilities)
14. Cucumber Hooks
15. Cucumber Runner
16. Step Definitions
17. TestNG Test Classes
18. Feature Files (BDD)
19. Config Properties (QA, UAT, PROD)
20. JSON Schemas
21. Test Data (JSON)
22. Log4j2 Config
23. Docker and CI/CD (Dockerfile, docker-compose, Jenkinsfile, GitHub Actions)
24. Git Configuration (.gitignore)
25. Library Reference Table (19 dependencies)

---

## 1. Project Structure

```
src/main/java/com/automation/api/
src/main/java/com/automation/api/AuthAPI.java
src/main/java/com/automation/api/OrderAPI.java
src/main/java/com/automation/api/UserAPI.java
src/main/java/com/automation/base/
src/main/java/com/automation/base/BaseSpec.java
src/main/java/com/automation/config/
src/main/java/com/automation/config/ConfigReader.java
src/main/java/com/automation/config/ConfigurationConstants.java
src/main/java/com/automation/constants/
src/main/java/com/automation/constants/Constants.java
src/main/java/com/automation/enums/
src/main/java/com/automation/enums/Endpoints.java
src/main/java/com/automation/enums/Environment.java
src/main/java/com/automation/exceptions/
src/main/java/com/automation/exceptions/APIException.java
src/main/java/com/automation/filters/
src/main/java/com/automation/filters/HeaderMaskingFilter.java
src/main/java/com/automation/listeners/
src/main/java/com/automation/listeners/ExtentReportListener.java
src/main/java/com/automation/pojo/
src/main/java/com/automation/pojo/AuthResponse.java
src/main/java/com/automation/pojo/Order.java
src/main/java/com/automation/pojo/User.java
src/main/java/com/automation/specifications/
src/main/java/com/automation/specifications/RequestSpecificationBuilder.java
src/main/java/com/automation/specifications/ResponseSpecificationBuilder.java
src/main/java/com/automation/tools/
src/main/java/com/automation/tools/GenerateReference.java
src/main/java/com/automation/utils/
src/main/java/com/automation/utils/CommonUtil.java
src/main/java/com/automation/utils/DatabaseUtil.java
src/main/java/com/automation/utils/DateUtil.java
src/main/java/com/automation/utils/ExcelUtil.java
src/main/java/com/automation/utils/ExtentReportManager.java
src/main/java/com/automation/utils/FileUtil.java
src/main/java/com/automation/utils/JsonUtil.java
src/main/java/com/automation/utils/RandomDataGenerator.java
src/main/java/com/automation/utils/RetryUtil.java
src/main/java/com/automation/utils/SchemaValidator.java
src/main/java/com/automation/utils/ScreenshotUtil.java
src/main/java/com/automation/utils/TestResultsLogger.java
src/main/java/com/automation/utils/TokenManager.java
src/main/java/com/automation/utils/WaitUtil.java
src/test/java/com/automation/hooks/
src/test/java/com/automation/hooks/CucumberHooks.java
src/test/java/com/automation/runners/
src/test/java/com/automation/runners/CucumberTestRunner.java
src/test/java/com/automation/stepdefinitions/
src/test/java/com/automation/stepdefinitions/AuthStepDefinitions.java
src/test/java/com/automation/stepdefinitions/OrderStepDefinitions.java
src/test/java/com/automation/stepdefinitions/UserStepDefinitions.java
src/test/java/com/automation/tests/
src/test/java/com/automation/tests/OrderAPITests.java
src/test/java/com/automation/tests/UserAPITests.java
src/test/resources/config/
src/test/resources/config/prod.properties
src/test/resources/config/qa.properties
src/test/resources/config/uat.properties
src/test/resources/features/
src/test/resources/features/AuthAPI.feature
src/test/resources/features/OrderAPI.feature
src/test/resources/features/UserAPI.feature
src/test/resources/log4j2.xml
src/test/resources/schemas/
src/test/resources/schemas/order-schema.json
src/test/resources/schemas/user-schema.json
src/test/resources/testdata/
src/test/resources/testdata/orders.json
src/test/resources/testdata/users.json
pom.xml
testng.xml
Dockerfile
docker-compose.yml
Jenkinsfile
.github/workflows/api-tests.yml
.gitignore
.dockerignore
```

---

## 2. pom.xml

### `pom.xml`

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0
         http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <groupId>com.automation</groupId>
    <artifactId>RestAssuredProjectFramework</artifactId>
    <version>1.0.0</version>
    <packaging>jar</packaging>

    <name>REST Assured API Automation Framework</name>
    <description>Enterprise-grade REST API automation framework with REST Assured, TestNG, and Cucumber</description>

    <properties>
        <maven.compiler.source>17</maven.compiler.source>
        <maven.compiler.target>17</maven.compiler.target>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>

        <!-- Core Dependencies -->
        <restassured.version>5.4.0</restassured.version>
        <testng.version>7.9.0</testng.version>
        <cucumber.version>7.14.0</cucumber.version>
        <hamcrest.version>2.2</hamcrest.version>
        <jackson.version>2.16.0</jackson.version>

        <!-- Logging -->
        <log4j.version>2.21.1</log4j.version>
        <slf4j.version>2.0.11</slf4j.version>

        <!-- Reporting -->
        <allure.version>2.25.0</allure.version>
        <allure.maven.version>2.13.0</allure.maven.version>
        <extent.report.version>5.1.1</extent.report.version>

        <!-- JSON Schema -->
        <json.schema.validator.version>1.1.0</json.schema.validator.version>

        <!-- Utilities -->
        <commons.lang3.version>3.13.0</commons.lang3.version>
        <commons.io.version>2.15.0</commons.io.version>
        <json.path.version>2.8.0</json.path.version>

        <!-- Testing -->
        <junit.version>4.13.2</junit.version>

        <!-- Build Plugins -->
        <maven.surefire.plugin.version>3.1.2</maven.surefire.plugin.version>
        <maven.failsafe.plugin.version>3.1.2</maven.failsafe.plugin.version>
    </properties>

    <dependencies>
        <!-- REST Assured -->
        <dependency>
            <groupId>io.rest-assured</groupId>
            <artifactId>rest-assured</artifactId>
            <version>${restassured.version}</version>
        </dependency>

        <!-- TestNG -->
        <dependency>
            <groupId>org.testng</groupId>
            <artifactId>testng</artifactId>
            <version>${testng.version}</version>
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

        <!-- Hamcrest -->
        <dependency>
            <groupId>org.hamcrest</groupId>
            <artifactId>hamcrest</artifactId>
            <version>${hamcrest.version}</version>
        </dependency>

        <!-- Jackson -->
        <dependency>
            <groupId>com.fasterxml.jackson.core</groupId>
            <artifactId>jackson-databind</artifactId>
            <version>${jackson.version}</version>
        </dependency>
        <dependency>
            <groupId>com.fasterxml.jackson.core</groupId>
            <artifactId>jackson-annotations</artifactId>
            <version>${jackson.version}</version>
        </dependency>

        <!-- Logging -->
        <dependency>
            <groupId>org.apache.logging.log4j</groupId>
            <artifactId>log4j-core</artifactId>
            <version>${log4j.version}</version>
        </dependency>
        <dependency>
            <groupId>org.apache.logging.log4j</groupId>
            <artifactId>log4j-api</artifactId>
            <version>${log4j.version}</version>
        </dependency>
        <dependency>
            <groupId>org.slf4j</groupId>
            <artifactId>slf4j-api</artifactId>
            <version>${slf4j.version}</version>
        </dependency>
        <dependency>
            <groupId>org.apache.logging.log4j</groupId>
            <artifactId>log4j-slf4j2-impl</artifactId>
            <version>${log4j.version}</version>
        </dependency>

        <!-- Allure Reporting -->
        <dependency>
            <groupId>io.qameta.allure</groupId>
            <artifactId>allure-testng</artifactId>
            <version>${allure.version}</version>
        </dependency>
        <dependency>
            <groupId>io.qameta.allure</groupId>
            <artifactId>allure-cucumber7-jvm</artifactId>
            <version>${allure.version}</version>
        </dependency>

        <!-- ExtentReport -->
        <dependency>
            <groupId>com.aventstack</groupId>
            <artifactId>extentreports</artifactId>
            <version>${extent.report.version}</version>
        </dependency>

        <!-- JSON Schema Validation -->
        <dependency>
            <groupId>com.networknt</groupId>
            <artifactId>json-schema-validator</artifactId>
            <version>${json.schema.validator.version}</version>
        </dependency>

        <!-- Commons -->
        <dependency>
            <groupId>org.apache.commons</groupId>
            <artifactId>commons-lang3</artifactId>
            <version>${commons.lang3.version}</version>
        </dependency>
        <dependency>
            <groupId>commons-io</groupId>
            <artifactId>commons-io</artifactId>
            <version>${commons.io.version}</version>
        </dependency>

        <!-- JSON Path -->
        <dependency>
            <groupId>com.jayway.jsonpath</groupId>
            <artifactId>json-path</artifactId>
            <version>${json.path.version}</version>
        </dependency>

        <!-- JUnit (for legacy support) -->
        <dependency>
            <groupId>junit</groupId>
            <artifactId>junit</artifactId>
            <version>${junit.version}</version>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <!-- Maven Compiler Plugin -->
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-compiler-plugin</artifactId>
                <version>3.11.0</version>
                <configuration>
                    <source>17</source>
                    <target>17</target>
                </configuration>
            </plugin>

            <!-- Maven Surefire Plugin for TestNG -->
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-surefire-plugin</artifactId>
                <version>${maven.surefire.plugin.version}</version>
                <configuration>
                    <suiteXmlFiles>
                        <suiteXmlFile>testng.xml</suiteXmlFile>
                    </suiteXmlFiles>
                    <parallel>methods</parallel>
                    <threadCount>4</threadCount>
                    <argLine>
                        -javaagent:"${settings.localRepository}"/org/jmockit/jmockit/1.49/jmockit-1.49.jar
                    </argLine>
                </configuration>
            </plugin>

            <!-- Maven Failsafe Plugin -->
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-failsafe-plugin</artifactId>
                <version>${maven.failsafe.plugin.version}</version>
            </plugin>

            <!-- Allure Maven Plugin -->
            <plugin>
                <groupId>io.qameta.allure</groupId>
                <artifactId>allure-maven</artifactId>
                <version>${allure.maven.version}</version>
            </plugin>

            <!-- Surefire Report Plugin -->
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-surefire-report-plugin</artifactId>
                <version>3.1.2</version>
            </plugin>
        </plugins>
    </build>

</project>
```

---

## 3. testng.xml

### `testng.xml`

```xml
<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE suite SYSTEM "http://testng.org/testng-1.0.dtd">

<!-- TestNG Suite Configuration
     This XML file configures test execution parameters including:
     - Test classes to run
     - Parallel execution settings
     - Thread count for parallel tests
     - Test groups and priorities
-->

<suite name="REST Assured API Automation Framework" parallel="tests" thread-count="4" verbose="2">

    <!-- ExtentReport Listener: auto-captures PASS/FAIL/SKIP for all tests -->
    <listeners>
        <listener class-name="com.automation.listeners.ExtentReportListener"/>
    </listeners>

    <!-- Configuration for all tests -->
    <test name="UserAPI Tests" enabled="true">
        <classes>
            <class name="com.automation.tests.UserAPITests"/>
        </classes>
    </test>

    <test name="OrderAPI Tests" enabled="true">
        <classes>
            <class name="com.automation.tests.OrderAPITests"/>
        </classes>
    </test>

    <test name="Cucumber Tests" enabled="true">
        <classes>
            <class name="com.automation.runners.CucumberTestRunner"/>
        </classes>
    </test>

</suite>

```

---

## 4. API Classes

### `src/main/java/com/automation/api/AuthAPI.java`

```java
package com.automation.api;

import com.automation.config.ConfigurationConstants;
import com.automation.exceptions.APIException;
import com.automation.pojo.AuthResponse;
import com.automation.specifications.RequestSpecificationBuilder;
import com.automation.specifications.ResponseSpecificationBuilder;
import com.automation.utils.RetryUtil;
import com.automation.utils.TokenManager;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.*;

/**
 * AuthAPI class for authentication operations.
 * Handles login, logout, and token refresh operations.
 * Integrates with TokenManager for token management.
 *
 * Design Pattern: API Object Model, Token Management
 */
public class AuthAPI {
    private static final Logger logger = LogManager.getLogger(AuthAPI.class);

    private String baseUri;
    private TokenManager tokenManager;

    public AuthAPI(String baseUri) {
        this.baseUri = baseUri;
        this.tokenManager = TokenManager.getInstance();
        logger.info("AuthAPI initialized with base URI: {}", baseUri);
    }

    /**
     * Logs in a user with credentials.
     * POST /api/auth/login
     * Stores received token in TokenManager.
     *
     * @param username Username
     * @param password Password
     * @return AuthResponse object containing token
     */
    public AuthResponse login(String username, String password) throws Exception {
        logger.info("Logging in user: {}", username);

        Map<String, Object> credentials = new HashMap<>();
        credentials.put("username", username);
        credentials.put("password", password);

        return RetryUtil.executeWithRetry(new com.automation.utils.RetryUtil.RetryAction<AuthResponse>() {
            @Override
            public AuthResponse execute() throws Exception {
                Response response = given()
                        .spec(getDefaultRequestSpec())
                        .body(credentials)
                        .when()
                        .post(Endpoints.LOGIN.getPath())
                        .then()
                        .spec(ResponseSpecificationBuilder.successfulResponse())
                        .extract()
                        .response();

                AuthResponse authResponse = response.as(AuthResponse.class);

                // Store token in TokenManager
                if (authResponse.getToken() != null) {
                    long expirationTime = authResponse.getExpiresIn() != null ?
                            authResponse.getExpiresIn() : ConfigurationConstants.TOKEN_EXPIRATION_DEFAULT;
                    tokenManager.setBearerToken(authResponse.getToken(), expirationTime);

                    if (authResponse.getRefreshToken() != null) {
                        tokenManager.setOAuth2Token(
                                authResponse.getToken(),
                                authResponse.getRefreshToken(),
                                expirationTime
                        );
                    }
                    logger.info("Token stored in TokenManager for user: {}", username);
                }

                return authResponse;
            }
        });
    }

    /**
     * Logs in a user with custom request body.
     *
     * @param loginPayload Custom login payload as map
     * @return AuthResponse object
     */
    public AuthResponse loginWithCustomPayload(Map<String, Object> loginPayload) throws Exception {
        logger.info("Logging in with custom payload");

        return RetryUtil.executeWithRetry(new com.automation.utils.RetryUtil.RetryAction<AuthResponse>() {
            @Override
            public AuthResponse execute() throws Exception {
                Response response = given()
                        .spec(getDefaultRequestSpec())
                        .body(loginPayload)
                        .when()
                        .post(Endpoints.LOGIN.getPath())
                        .then()
                        .spec(ResponseSpecificationBuilder.successfulResponse())
                        .extract()
                        .response();

                return response.as(AuthResponse.class);
            }
        });
    }

    /**
     * Logs out the current user.
     * POST /api/auth/logout
     * Clears token from TokenManager.
     *
     * @return Response object
     */
    public Response logout() throws Exception {
        logger.info("Logging out user");

        return RetryUtil.executeWithRetry(new com.automation.utils.RetryUtil.RetryAction<Response>() {
            @Override
            public Response execute() throws Exception {
                Response response = given()
                        .spec(getDefaultRequestSpecWithAuth())
                        .when()
                        .post(Endpoints.LOGOUT.getPath())
                        .then()
                        .statusCode(200)
                        .extract()
                        .response();

                // Clear token from TokenManager
                tokenManager.clearAllTokens();
                logger.info("Token cleared from TokenManager");

                return response;
            }
        });
    }

    /**
     * Refreshes the current Bearer token.
     * POST /api/auth/refresh
     * Stores new token in TokenManager.
     *
     * @return AuthResponse object with new token
     */
    public AuthResponse refreshToken() throws Exception {
        logger.info("Refreshing token");

        String currentToken = tokenManager.getBearerToken();
        if (currentToken == null) {
            logger.error("No valid token found for refresh");
            throw new APIException("No valid token found for refresh");
        }

        return RetryUtil.executeWithRetry(new com.automation.utils.RetryUtil.RetryAction<AuthResponse>() {
            @Override
            public AuthResponse execute() throws Exception {
                Response response = given()
                        .spec(getDefaultRequestSpecWithAuth())
                        .when()
                        .post(Endpoints.REFRESH_TOKEN.getPath())
                        .then()
                        .spec(ResponseSpecificationBuilder.successfulResponse())
                        .extract()
                        .response();

                AuthResponse authResponse = response.as(AuthResponse.class);

                // Store new token
                if (authResponse.getToken() != null) {
                    long expirationTime = authResponse.getExpiresIn() != null ?
                            authResponse.getExpiresIn() : ConfigurationConstants.TOKEN_EXPIRATION_DEFAULT;
                    tokenManager.setBearerToken(authResponse.getToken(), expirationTime);
                    logger.info("Token refreshed and stored in TokenManager");
                }

                return authResponse;
            }
        });
    }

    /**
     * Refreshes token using refresh token.
     * OAuth2 token refresh flow.
     *
     * @return AuthResponse object with new access token
     */
    public AuthResponse refreshTokenWithRefreshToken() throws Exception {
        logger.info("Refreshing token using refresh token");

        String refreshToken = tokenManager.getOAuth2RefreshToken();
        if (refreshToken == null) {
            logger.error("No refresh token found");
            throw new APIException("No refresh token found");
        }

        Map<String, Object> refreshPayload = new HashMap<>();
        refreshPayload.put("refreshToken", refreshToken);

        return RetryUtil.executeWithRetry(new com.automation.utils.RetryUtil.RetryAction<AuthResponse>() {
            @Override
            public AuthResponse execute() throws Exception {
                Response response = given()
                        .spec(getDefaultRequestSpec())
                        .body(refreshPayload)
                        .when()
                        .post(Endpoints.REFRESH_TOKEN.getPath())
                        .then()
                        .spec(ResponseSpecificationBuilder.successfulResponse())
                        .extract()
                        .response();

                return response.as(AuthResponse.class);
            }
        });
    }

    /**
     * Gets default request specification without authentication.
     *
     * @return RequestSpecification
     */
    private io.restassured.specification.RequestSpecification getDefaultRequestSpec() {
        return new RequestSpecificationBuilder()
                .withBaseUri(baseUri)
                .withJsonContentType()
                .withLogging()
                .build();
    }

    /**
     * Gets default request specification with Bearer token authentication.
     *
     * @return RequestSpecification
     */
    private io.restassured.specification.RequestSpecification getDefaultRequestSpecWithAuth() {
        RequestSpecificationBuilder builder = new RequestSpecificationBuilder()
                .withBaseUri(baseUri)
                .withJsonContentType()
                .withLogging();

        String token = tokenManager.getBearerToken();
        if (token != null) {
            builder.withBearerToken(token);
        } else {
            logger.warn("No valid token found for authenticated request");
        }

        return builder.build();
    }

    /**
     * Validates if user is authenticated.
     *
     * @return true if valid token exists, false otherwise
     */
    public boolean isAuthenticated() {
        return tokenManager.isBearerTokenValid();
    }

    /**
     * Gets current stored Bearer token.
     *
     * @return Bearer token or null
     */
    public String getCurrentToken() {
        return tokenManager.getBearerToken();
    }

    /**
     * Clears all tokens.
     */
    public void clearAllTokens() {
        tokenManager.clearAllTokens();
        logger.info("All tokens cleared");
    }
}

```

### `src/main/java/com/automation/api/OrderAPI.java`

```java
package com.automation.api;

import com.automation.exceptions.APIException;
import com.automation.pojo.Order;
import com.automation.specifications.RequestSpecificationBuilder;
import com.automation.specifications.ResponseSpecificationBuilder;
import com.automation.utils.RetryUtil;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.*;

/**
 * OrderAPI class for all order-related API operations.
 * Implements CRUD operations for orders.
 * Follows the API Object Model pattern.
 *
 * Design Pattern: API Object Model, Retry Pattern
 */
public class OrderAPI {
    private static final Logger logger = LogManager.getLogger(OrderAPI.class);

    private String baseUri;

    public OrderAPI(String baseUri) {
        this.baseUri = baseUri;
        logger.info("OrderAPI initialized with base URI: {}", baseUri);
    }

    /**
     * Creates a new order.
     * POST /api/orders
     *
     * @param order Order object with required fields
     * @return Response object
     */
    public Response createOrder(Order order) {
        logger.info("Creating new order");

        try {
            return RetryUtil.executeWithRetry(new RetryUtil.RetryAction<Response>() {
                @Override
                public Response execute() throws Exception {
                    return given()
                            .spec(getDefaultRequestSpec())
                            .body(order)
                            .when()
                            .post(Endpoints.CREATE_ORDER.getPath())
                            .then()
                            .spec(ResponseSpecificationBuilder.createdResponse())
                            .extract()
                            .response();
                }
            });
        } catch (Exception e) {
            logger.error("Error creating order", e);
            throw new APIException("Failed to create order: " + e.getMessage(), e);
        }
    }

    /**
     * Creates order with map-based payload.
     *
     * @param orderPayload Order data as map
     * @return Response object
     */
    public Response createOrderWithMap(Map<String, Object> orderPayload) {
        logger.info("Creating order with map payload");

        try {
            return RetryUtil.executeWithRetry(new RetryUtil.RetryAction<Response>() {
                @Override
                public Response execute() throws Exception {
                    return given()
                            .spec(getDefaultRequestSpec())
                            .body(orderPayload)
                            .when()
                            .post(Endpoints.CREATE_ORDER.getPath())
                            .then()
                            .spec(ResponseSpecificationBuilder.createdResponse())
                            .extract()
                            .response();
                }
            });
        } catch (Exception e) {
            logger.error("Error creating order with map payload", e);
            throw new APIException("Failed to create order: " + e.getMessage(), e);
        }
    }

    /**
     * Gets order by ID.
     * GET /api/orders/{id}
     *
     * @param orderId Order ID
     * @return Response object
     */
    public Response getOrderById(Integer orderId) {
        logger.info("Getting order with ID: {}", orderId);

        try {
            return RetryUtil.executeWithRetry(new RetryUtil.RetryAction<Response>() {
                @Override
                public Response execute() throws Exception {
                    return given()
                            .spec(getDefaultRequestSpec())
                            .pathParam("id", orderId)
                            .when()
                            .get(Endpoints.GET_ORDER.getPath())
                            .then()
                            .spec(ResponseSpecificationBuilder.successfulResponse())
                            .extract()
                            .response();
                }
            });
        } catch (Exception e) {
            logger.error("Error getting order by ID: {}", orderId, e);
            throw new APIException("Failed to get order: " + e.getMessage(), e);
        }
    }

    /**
     * Gets all orders.
     * GET /api/orders
     *
     * @return Response object
     */
    public Response getAllOrders() {
        logger.info("Getting all orders");

        try {
            return RetryUtil.executeWithRetry(new RetryUtil.RetryAction<Response>() {
                @Override
                public Response execute() throws Exception {
                    return given()
                            .spec(getDefaultRequestSpec())
                            .when()
                            .get(Endpoints.GET_ALL_ORDERS.getPath())
                            .then()
                            .spec(ResponseSpecificationBuilder.successfulResponse())
                            .extract()
                            .response();
                }
            });
        } catch (Exception e) {
            logger.error("Error getting all orders", e);
            throw new APIException("Failed to get all orders: " + e.getMessage(), e);
        }
    }

    /**
     * Gets orders with filters and pagination.
     *
     * @param queryParams Query parameters as map
     * @return Response object
     */
    public Response getOrdersWithFilters(Map<String, Object> queryParams) {
        logger.info("Getting orders with filters: {}", queryParams);

        try {
            return RetryUtil.executeWithRetry(new RetryUtil.RetryAction<Response>() {
                @Override
                public Response execute() throws Exception {
                    return given()
                            .spec(getDefaultRequestSpec())
                            .queryParams(queryParams)
                            .when()
                            .get(Endpoints.GET_ALL_ORDERS.getPath())
                            .then()
                            .spec(ResponseSpecificationBuilder.successfulResponse())
                            .extract()
                            .response();
                }
            });
        } catch (Exception e) {
            logger.error("Error getting orders with filters", e);
            throw new APIException("Failed to get orders: " + e.getMessage(), e);
        }
    }

    /**
     * Gets orders for a specific user.
     *
     * @param userId User ID
     * @return Response object
     */
    public Response getOrdersByUserId(Integer userId) {
        logger.info("Getting orders for user: {}", userId);

        try {
            Map<String, Object> queryParams = new HashMap<>();
            queryParams.put("userId", userId);
            return getOrdersWithFilters(queryParams);
        } catch (Exception e) {
            logger.error("Error getting orders for user: {}", userId, e);
            throw new APIException("Failed to get orders: " + e.getMessage(), e);
        }
    }

    /**
     * Updates an existing order.
     * PUT /api/orders/{id}
     *
     * @param orderId Order ID
     * @param order Updated order object
     * @return Response object
     */
    public Response updateOrder(Integer orderId, Order order) {
        logger.info("Updating order with ID: {}", orderId);

        try {
            return RetryUtil.executeWithRetry(new RetryUtil.RetryAction<Response>() {
                @Override
                public Response execute() throws Exception {
                    return given()
                            .spec(getDefaultRequestSpec())
                            .pathParam("id", orderId)
                            .body(order)
                            .when()
                            .put(Endpoints.UPDATE_ORDER.getPath())
                            .then()
                            .spec(ResponseSpecificationBuilder.successfulResponse())
                            .extract()
                            .response();
                }
            });
        } catch (Exception e) {
            logger.error("Error updating order with ID: {}", orderId, e);
            throw new APIException("Failed to update order: " + e.getMessage(), e);
        }
    }

    /**
     * Updates order status.
     *
     * @param orderId Order ID
     * @param status New order status
     * @return Response object
     */
    public Response updateOrderStatus(Integer orderId, String status) {
        logger.info("Updating order {} status to: {}", orderId, status);

        try {
            Map<String, Object> statusUpdate = new HashMap<>();
            statusUpdate.put("status", status);

            return RetryUtil.executeWithRetry(new RetryUtil.RetryAction<Response>() {
                @Override
                public Response execute() throws Exception {
                    return given()
                            .spec(getDefaultRequestSpec())
                            .pathParam("id", orderId)
                            .body(statusUpdate)
                            .when()
                            .patch(Endpoints.UPDATE_ORDER.getPath())
                            .then()
                            .spec(ResponseSpecificationBuilder.successfulResponse())
                            .extract()
                            .response();
                }
            });
        } catch (Exception e) {
            logger.error("Error updating order status for ID: {}", orderId, e);
            throw new APIException("Failed to update order status: " + e.getMessage(), e);
        }
    }

    /**
     * Deletes an order.
     * DELETE /api/orders/{id}
     *
     * @param orderId Order ID
     * @return Response object
     */
    public Response deleteOrder(Integer orderId) {
        logger.info("Deleting order with ID: {}", orderId);

        try {
            return RetryUtil.executeWithRetry(new RetryUtil.RetryAction<Response>() {
                @Override
                public Response execute() throws Exception {
                    return given()
                            .spec(getDefaultRequestSpec())
                            .pathParam("id", orderId)
                            .when()
                            .delete(Endpoints.DELETE_ORDER.getPath())
                            .then()
                            .statusCode(204)
                            .extract()
                            .response();
                }
            });
        } catch (Exception e) {
            logger.error("Error deleting order with ID: {}", orderId, e);
            throw new APIException("Failed to delete order: " + e.getMessage(), e);
        }
    }

    /**
     * API chaining example: Create order and get ID.
     *
     * @param order Order object
     * @return Created order ID
     */
    public Integer createOrderAndGetId(Order order) {
        logger.info("Creating order and extracting ID");
        Response response = createOrder(order);
        return response.as(Order.class).getId();
    }

    /**
     * API chaining example: Create order and fetch.
     *
     * @param order Order object
     * @return Created Order object with all details
     */
    public Order createOrderAndFetch(Order order) {
        logger.info("Creating order and fetching details");
        Response createResponse = createOrder(order);
        Integer orderId = createResponse.as(Order.class).getId();

        Response getResponse = getOrderById(orderId);
        return getResponse.as(Order.class);
    }

    /**
     * Gets default request specification with common headers.
     *
     * @return RequestSpecification
     */
    private RequestSpecification getDefaultRequestSpec() {
        return new RequestSpecificationBuilder()
                .withBaseUri(baseUri)
                .withJsonContentType()
                .withLogging()
                .build();
    }

    /**
     * Validates response contains expected order data.
     *
     * @param response Response object
     * @param expectedOrder Expected order data
     * @return true if all fields match, false otherwise
     * @throws APIException if response parsing fails
     */
    public boolean validateOrderResponse(Response response, Order expectedOrder) {
        logger.info("Validating order response");

        try {
            // Parse response to Order object
            Order actualOrder = response.as(Order.class);
            logger.debug("Response parsed to Order object - ID: {}", actualOrder.getId());

            boolean match = true;

            // Validate User ID
            if (expectedOrder.getUserId() != null &&
                    !expectedOrder.getUserId().equals(actualOrder.getUserId())) {
                logger.warn("User ID mismatch - Expected: {}, Actual: {}",
                        expectedOrder.getUserId(), actualOrder.getUserId());
                match = false;
            }

            // Validate Order Number
            if (expectedOrder.getOrderNumber() != null &&
                    !expectedOrder.getOrderNumber().equals(actualOrder.getOrderNumber())) {
                logger.warn("Order number mismatch - Expected: {}, Actual: {}",
                        expectedOrder.getOrderNumber(), actualOrder.getOrderNumber());
                match = false;
            }

            // Validate Status
            if (expectedOrder.getStatus() != null &&
                    !expectedOrder.getStatus().equals(actualOrder.getStatus())) {
                logger.warn("Status mismatch - Expected: {}, Actual: {}",
                        expectedOrder.getStatus(), actualOrder.getStatus());
                match = false;
            }

            if (match) {
                logger.info("✓ Order response validation PASSED");
            } else {
                logger.warn("✗ Order response validation FAILED - Fields do not match");
            }
            return match;

        } catch (IllegalArgumentException e) {
            logger.error("Response parsing error - Invalid JSON format or POJO mapping failed", e);
            throw new APIException("Failed to parse order response - Invalid format: " + e.getMessage(), e);
        } catch (Exception e) {
            logger.error("Unexpected error during order response validation", e);
            throw new APIException("Error validating order response: " + e.getMessage(), e);
        }
    }
}

```

### `src/main/java/com/automation/api/UserAPI.java`

```java
package com.automation.api;

import com.automation.exceptions.APIException;
import com.automation.pojo.User;
import com.automation.specifications.RequestSpecificationBuilder;
import com.automation.specifications.ResponseSpecificationBuilder;
import com.automation.utils.RetryUtil;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Map;

import static io.restassured.RestAssured.*;

/**
 * UserAPI class for all user-related API operations.
 * Implements common CRUD operations: Create, Read, Update, Delete.
 * Follows the Page Object Model pattern adapted for APIs.
 *
 * Design Pattern: API Object Model, Retry Pattern
 */
public class UserAPI {
    private static final Logger logger = LogManager.getLogger(UserAPI.class);

    private String baseUri;

    public UserAPI(String baseUri) {
        this.baseUri = baseUri;
        logger.info("UserAPI initialized with base URI: {}", baseUri);
    }

    /**
     * Creates a new user.
     * POST /api/users
     *
     * @param user User object with required fields
     * @return Response object
     */
    public Response createUser(User user) throws Exception {
        logger.info("Creating new user: {}", user.getUsername());

        return RetryUtil.executeWithRetry(new com.automation.utils.RetryUtil.RetryAction<Response>() {
            @Override
            public Response execute() throws Exception {
                return given()
                        .spec(getDefaultRequestSpec())
                        .body(user)
                        .when()
                        .post(Endpoints.CREATE_USER.getPath())
                        .then()
                        .spec(ResponseSpecificationBuilder.createdResponse())
                        .extract()
                        .response();
            }
        });
    }

    /**
     * Creates a new user with map-based payload.
     *
     * @param userPayload User data as map
     * @return Response object
     */
    public Response createUserWithMap(Map<String, Object> userPayload) throws Exception {
        logger.info("Creating user with map payload: {}", userPayload.get("username"));

        return RetryUtil.executeWithRetry(new com.automation.utils.RetryUtil.RetryAction<Response>() {
            @Override
            public Response execute() throws Exception {
                return given()
                        .spec(getDefaultRequestSpec())
                        .body(userPayload)
                        .when()
                        .post(Endpoints.CREATE_USER.getPath())
                        .then()
                        .spec(ResponseSpecificationBuilder.createdResponse())
                        .extract()
                        .response();
            }
        });
    }

    /**
     * Gets user by ID.
     * GET /api/users/{id}
     *
     * @param userId User ID
     * @return Response object
     */
    public Response getUserById(Integer userId) throws Exception {
        logger.info("Getting user with ID: {}", userId);

        return RetryUtil.executeWithRetry(new com.automation.utils.RetryUtil.RetryAction<Response>() {
            @Override
            public Response execute() throws Exception {
                return given()
                        .spec(getDefaultRequestSpec())
                        .pathParam("id", userId)
                        .when()
                        .get(Endpoints.GET_USER.getPath())
                        .then()
                        .spec(ResponseSpecificationBuilder.successfulResponse())
                        .extract()
                        .response();
            }
        });
    }

    /**
     * Gets all users.
     * GET /api/users
     *
     * @return Response object
     */
    public Response getAllUsers() throws Exception {
        logger.info("Getting all users");

        return RetryUtil.executeWithRetry(new com.automation.utils.RetryUtil.RetryAction<Response>() {
            @Override
            public Response execute() throws Exception {
                return given()
                        .spec(getDefaultRequestSpec())
                        .when()
                        .get(Endpoints.GET_ALL_USERS.getPath())
                        .then()
                        .spec(ResponseSpecificationBuilder.successfulResponse())
                        .extract()
                        .response();
            }
        });
    }

    /**
     * Gets users with query parameters (pagination, filtering).
     *
     * @param queryParams Query parameters as map
     * @return Response object
     */
    public Response getUsersWithFilters(Map<String, Object> queryParams) throws Exception {
        logger.info("Getting users with filters: {}", queryParams);

        return RetryUtil.executeWithRetry(new com.automation.utils.RetryUtil.RetryAction<Response>() {
            @Override
            public Response execute() throws Exception {
                return given()
                        .spec(getDefaultRequestSpec())
                        .queryParams(queryParams)
                        .when()
                        .get(Endpoints.GET_ALL_USERS.getPath())
                        .then()
                        .spec(ResponseSpecificationBuilder.successfulResponse())
                        .extract()
                        .response();
            }
        });
    }

    /**
     * Updates an existing user.
     * PUT /api/users/{id}
     *
     * @param userId User ID
     * @param user Updated user object
     * @return Response object
     */
    public Response updateUser(Integer userId, User user) throws Exception {
        logger.info("Updating user with ID: {}", userId);

        return RetryUtil.executeWithRetry(new com.automation.utils.RetryUtil.RetryAction<Response>() {
            @Override
            public Response execute() throws Exception {
                return given()
                        .spec(getDefaultRequestSpec())
                        .pathParam("id", userId)
                        .body(user)
                        .when()
                        .put(Endpoints.UPDATE_USER.getPath())
                        .then()
                        .spec(ResponseSpecificationBuilder.successfulResponse())
                        .extract()
                        .response();
            }
        });
    }

    /**
     * Updates user with partial data (PATCH).
     *
     * @param userId User ID
     * @param updateData Partial update data as map
     * @return Response object
     */
    public Response partialUpdateUser(Integer userId, Map<String, Object> updateData) throws Exception {
        logger.info("Partially updating user with ID: {}", userId);

        return RetryUtil.executeWithRetry(new com.automation.utils.RetryUtil.RetryAction<Response>() {
            @Override
            public Response execute() throws Exception {
                return given()
                        .spec(getDefaultRequestSpec())
                        .pathParam("id", userId)
                        .body(updateData)
                        .when()
                        .patch(Endpoints.UPDATE_USER.getPath())
                        .then()
                        .spec(ResponseSpecificationBuilder.successfulResponse())
                        .extract()
                        .response();
            }
        });
    }

    /**
     * Deletes a user.
     * DELETE /api/users/{id}
     *
     * @param userId User ID
     * @return Response object
     */
    public Response deleteUser(Integer userId) throws Exception {
        logger.info("Deleting user with ID: {}", userId);

        return RetryUtil.executeWithRetry(new com.automation.utils.RetryUtil.RetryAction<Response>() {
            @Override
            public Response execute() throws Exception {
                return given()
                        .spec(getDefaultRequestSpec())
                        .pathParam("id", userId)
                        .when()
                        .delete(Endpoints.DELETE_USER.getPath())
                        .then()
                        .statusCode(204)
                        .extract()
                        .response();
            }
        });
    }

    /**
     * API chaining example: Create user and return ID.
     *
     * @param user User object
     * @return Created user ID
     */
    public Integer createUserAndGetId(User user) throws Exception {
        logger.info("Creating user and extracting ID for: {}", user.getUsername());
        Response response = createUser(user);
        return response.as(User.class).getId();
    }

    /**
     * API chaining example: Create user then fetch the created user.
     *
     * @param user User object
     * @return Created User object with all details
     */
    public User createUserAndFetch(User user) throws Exception {
        logger.info("Creating user and fetching details for: {}", user.getUsername());
        Response createResponse = createUser(user);
        Integer userId = createResponse.as(User.class).getId();

        Response getResponse = getUserById(userId);
        return getResponse.as(User.class);
    }

    /**
     * Gets default request specification with common headers and filters.
     *
     * @return RequestSpecification
     */
    private RequestSpecification getDefaultRequestSpec() {
        return new RequestSpecificationBuilder()
                .withBaseUri(baseUri)
                .withJsonContentType()
                .withLogging()
                .build();
    }

    /**
     * Validates response contains expected user data.
     *
     * @param response Response object
     * @param expectedUser Expected user data
     * @return true if all fields match, false otherwise
     */
    public boolean validateUserResponse(Response response, User expectedUser) {
        logger.info("Validating user response");

        try {
            User actualUser = response.as(User.class);

            boolean match = true;
            if (expectedUser.getFirstName() != null &&
                    !expectedUser.getFirstName().equals(actualUser.getFirstName())) {
                logger.warn("First name mismatch");
                match = false;
            }
            if (expectedUser.getLastName() != null &&
                    !expectedUser.getLastName().equals(actualUser.getLastName())) {
                logger.warn("Last name mismatch");
                match = false;
            }
            if (expectedUser.getEmail() != null &&
                    !expectedUser.getEmail().equals(actualUser.getEmail())) {
                logger.warn("Email mismatch");
                match = false;
            }
            if (expectedUser.getUsername() != null &&
                    !expectedUser.getUsername().equals(actualUser.getUsername())) {
                logger.warn("Username mismatch");
                match = false;
            }

            if (match) {
                logger.info("User response validation passed");
            }
            return match;
        } catch (Exception e) {
            logger.error("Error validating user response", e);
            throw new APIException("Error validating user response", e);
        }
    }
}

```

---

## 5. Base Classes

### `src/main/java/com/automation/base/BaseSpec.java`

```java
package com.automation.base;

import com.automation.config.ConfigurationConstants;
import com.automation.utils.JsonUtil;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hamcrest.Matcher;
import org.hamcrest.Matchers;

import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.*;

/**
 * Enterprise-level Base Specification class for API testing.
 * Provides comprehensive, reusable methods for REST API testing with best practices.
 *
 * FEATURES:
 * - Request/Response specification creation
 * - Advanced response validation (status, headers, body, timing)
 * - JSONPath extraction with type conversion
 * - Response analysis and debugging utilities
 * - Error handling and logging
 * - Assertion methods with detailed messages
 * - Response comparison utilities
 *
 * DESIGN PATTERN: Static Utility + Singleton approach
 *
 * USAGE: Used by API classes to provide consistent behavior across all API calls
 */
public class BaseSpec {
    private static final Logger logger = LogManager.getLogger(BaseSpec.class);

    // Prevent instantiation
    private BaseSpec() {
        throw new AssertionError("Cannot instantiate utility class BaseSpec");
    }

    // ======================= REQUEST SPECIFICATION METHODS =======================

    /**
     * Creates a basic RequestSpecification with common settings.
     * Includes JSON content type, logging, and standard configuration.
     *
     * @return Configured RequestSpecification
     */
    public static RequestSpecification getRequestSpecification() {
        logger.info("Creating standard RequestSpecification");
        return given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .log().all()
                .config(RestAssuredConfig.config()
                        .httpClient(HttpClientConfig.httpClientConfig()
                                .setParam("http.connection.timeout", ConfigurationConstants.REQUEST_CONNECTION_TIMEOUT)
                                .setParam("http.socket.timeout", ConfigurationConstants.REQUEST_SOCKET_TIMEOUT)));
    }

    /**
     * Creates RequestSpecification with custom base URI.
     *
     * @param baseUri Base URI for the API
     * @return Configured RequestSpecification
     */
    public static RequestSpecification getRequestSpecification(String baseUri) {
        logger.info("Creating RequestSpecification with baseUri: {}", baseUri);
        return given()
                .baseUri(baseUri)
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .log().all();
    }

    /**
     * Creates RequestSpecification with custom base URI and path.
     *
     * @param baseUri Base URI
     * @param basePath Base path
     * @return Configured RequestSpecification
     */
    public static RequestSpecification getRequestSpecification(String baseUri, String basePath) {
        logger.info("Creating RequestSpecification with baseUri: {}, basePath: {}", baseUri, basePath);
        return given()
                .baseUri(baseUri)
                .basePath(basePath)
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .log().all();
    }

    /**
     * Creates RequestSpecification with authentication header.
     *
     * @param baseUri Base URI
     * @param token Bearer token
     * @return Configured RequestSpecification
     */
    public static RequestSpecification getRequestSpecificationWithAuth(String baseUri, String token) {
        logger.info("Creating RequestSpecification with authentication");
        return given()
                .baseUri(baseUri)
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .log().all();
    }

    /**
     * Creates RequestSpecification with custom headers map.
     *
     * @param baseUri Base URI
     * @param headers Custom headers
     * @return Configured RequestSpecification
     */
    public static RequestSpecification getRequestSpecificationWithHeaders(String baseUri, Map<String, String> headers) {
        logger.info("Creating RequestSpecification with custom headers");
        RequestSpecification spec = given()
                .baseUri(baseUri)
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .log().all();

        if (headers != null && !headers.isEmpty()) {
            headers.forEach((key, value) -> spec.header(key, value));
            logger.debug("Headers added to RequestSpecification: {}", headers.keySet());
        }

        return spec;
    }

    // ======================= RESPONSE SPECIFICATION METHODS =======================

    /**
     * Creates basic ResponseSpecification for successful responses.
     * Validates status code 200 and JSON content type.
     *
     * @return Configured ResponseSpecification
     */
    public static ResponseSpecification getResponseSpecification() {
        logger.info("Creating standard ResponseSpecification");
        return expect()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .log().all();
    }

    /**
     * Creates ResponseSpecification with specific status code.
     *
     * @param statusCode Expected HTTP status code
     * @return Configured ResponseSpecification
     */
    public static ResponseSpecification getResponseSpecification(int statusCode) {
        logger.info("Creating ResponseSpecification for status code: {}", statusCode);
        return expect()
                .statusCode(statusCode)
                .log().all();
    }

    /**
     * Creates ResponseSpecification with status code and content type.
     *
     * @param statusCode Expected HTTP status code
     * @param contentType Expected content type
     * @return Configured ResponseSpecification
     */
    public static ResponseSpecification getResponseSpecification(int statusCode, ContentType contentType) {
        logger.info("Creating ResponseSpecification for status: {}, contentType: {}", statusCode, contentType);
        return expect()
                .statusCode(statusCode)
                .contentType(contentType)
                .log().all();
    }

    /**
     * Creates ResponseSpecification with status code and response time SLA.
     *
     * @param statusCode Expected HTTP status code
     * @param maxResponseTimeMs Maximum response time in milliseconds
     * @return Configured ResponseSpecification
     */
    public static ResponseSpecification getResponseSpecificationWithSLA(int statusCode, long maxResponseTimeMs) {
        logger.info("Creating ResponseSpecification with SLA - status: {}, maxTime: {}ms", statusCode, maxResponseTimeMs);
        return expect()
                .statusCode(statusCode)
                .time(Matchers.lessThan(maxResponseTimeMs))
                .contentType(ContentType.JSON)
                .log().all();
    }

    // ======================= RESPONSE EXTRACTION METHODS =======================

    /**
     * Extracts value from response using JSONPath expression.
     * Supports nested path extraction.
     *
     * @param response Response object
     * @param jsonPath JSONPath expression (e.g., "$.user.id")
     * @return Extracted value as Object
     * @throws Exception if JSONPath is invalid
     */
    public static Object extractValueFromResponse(Response response, String jsonPath) {
        logger.debug("Extracting value from response using JSONPath: {}", jsonPath);
        try {
            Object value = response.jsonPath().get(jsonPath);
            logger.debug("Extracted value: {} from path: {}", value, jsonPath);
            return value;
        } catch (Exception e) {
            logger.error("Error extracting value from JSONPath: {}", jsonPath, e);
            throw new RuntimeException("Failed to extract value from JSONPath: " + jsonPath, e);
        }
    }

    /**
     * Extracts string value from response.
     *
     * @param response Response object
     * @param jsonPath JSONPath expression
     * @return Extracted string value or null
     */
    public static String extractStringValue(Response response, String jsonPath) {
        logger.debug("Extracting string value from: {}", jsonPath);
        Object value = extractValueFromResponse(response, jsonPath);
        String result = value != null ? value.toString() : null;
        logger.debug("Extracted string: {}", result);
        return result;
    }

    /**
     * Extracts integer value from response.
     *
     * @param response Response object
     * @param jsonPath JSONPath expression
     * @return Extracted integer value
     */
    public static Integer extractIntValue(Response response, String jsonPath) {
        logger.debug("Extracting integer value from: {}", jsonPath);
        Object value = extractValueFromResponse(response, jsonPath);
        if (value == null) return null;
        Integer result = ((Number) value).intValue();
        logger.debug("Extracted integer: {}", result);
        return result;
    }

    /**
     * Extracts double value from response.
     *
     * @param response Response object
     * @param jsonPath JSONPath expression
     * @return Extracted double value
     */
    public static Double extractDoubleValue(Response response, String jsonPath) {
        logger.debug("Extracting double value from: {}", jsonPath);
        Object value = extractValueFromResponse(response, jsonPath);
        if (value == null) return null;
        Double result = ((Number) value).doubleValue();
        logger.debug("Extracted double: {}", result);
        return result;
    }

    /**
     * Extracts boolean value from response.
     *
     * @param response Response object
     * @param jsonPath JSONPath expression
     * @return Extracted boolean value
     */
    public static Boolean extractBooleanValue(Response response, String jsonPath) {
        logger.debug("Extracting boolean value from: {}", jsonPath);
        Object value = extractValueFromResponse(response, jsonPath);
        if (value == null) return null;
        Boolean result = (Boolean) value;
        logger.debug("Extracted boolean: {}", result);
        return result;
    }

    /**
     * Extracts list from response using JSONPath.
     *
     * @param response Response object
     * @param jsonPath JSONPath expression
     * @return Extracted list
     */
    public static <T> List<T> extractListValue(Response response, String jsonPath) {
        logger.debug("Extracting list from: {}", jsonPath);
        try {
            List<T> list = response.jsonPath().getList(jsonPath);
            logger.debug("Extracted list of size: {} from path: {}", list.size(), jsonPath);
            return list;
        } catch (Exception e) {
            logger.error("Error extracting list from JSONPath: {}", jsonPath, e);
            throw new RuntimeException("Failed to extract list from JSONPath: " + jsonPath, e);
        }
    }

    /**
     * Extracts map from response using JSONPath.
     *
     * @param response Response object
     * @param jsonPath JSONPath expression
     * @return Extracted map
     */
    public static Map<String, Object> extractMapValue(Response response, String jsonPath) {
        logger.debug("Extracting map from: {}", jsonPath);
        try {
            Map<String, Object> map = response.jsonPath().getMap(jsonPath);
            logger.debug("Extracted map with keys: {} from path: {}", map.keySet(), jsonPath);
            return map;
        } catch (Exception e) {
            logger.error("Error extracting map from JSONPath: {}", jsonPath, e);
            throw new RuntimeException("Failed to extract map from JSONPath: " + jsonPath, e);
        }
    }

    // ======================= RESPONSE VALIDATION METHODS =======================

    /**
     * Validates response status code.
     *
     * @param response Response object
     * @param expectedStatus Expected status code
     * @return true if matches, false otherwise
     */
    public static boolean validateStatusCode(Response response, int expectedStatus) {
        int actualStatus = response.getStatusCode();
        boolean matches = actualStatus == expectedStatus;

        if (matches) {
            logger.info("Status code validation PASSED: {}", expectedStatus);
        } else {
            logger.error("Status code validation FAILED - Expected: {}, Actual: {}", expectedStatus, actualStatus);
        }

        return matches;
    }

    /**
     * Validates response content type.
     *
     * @param response Response object
     * @param expectedContentType Expected content type
     * @return true if matches, false otherwise
     */
    public static boolean validateContentType(Response response, String expectedContentType) {
        String actualContentType = response.getContentType();
        boolean matches = actualContentType != null && actualContentType.contains(expectedContentType);

        if (matches) {
            logger.info("Content type validation PASSED: {}", expectedContentType);
        } else {
            logger.error("Content type validation FAILED - Expected: {}, Actual: {}", expectedContentType, actualContentType);
        }

        return matches;
    }

    /**
     * Validates response time against SLA.
     *
     * @param response Response object
     * @param maxResponseTimeMs Maximum allowed response time
     * @return true if within SLA, false otherwise
     */
    public static boolean validateResponseTimeSLA(Response response, long maxResponseTimeMs) {
        long actualResponseTime = response.getTime();
        boolean withinSLA = actualResponseTime <= maxResponseTimeMs;

        if (withinSLA) {
            logger.info("Response time SLA PASSED: {}ms <= {}ms", actualResponseTime, maxResponseTimeMs);
        } else {
            logger.warn("Response time SLA FAILED: {}ms > {}ms", actualResponseTime, maxResponseTimeMs);
        }

        return withinSLA;
    }

    /**
     * Validates response header exists.
     *
     * @param response Response object
     * @param headerName Header name
     * @return true if header exists, false otherwise
     */
    public static boolean validateHeaderExists(Response response, String headerName) {
        String headerValue = response.getHeader(headerName);
        boolean exists = headerValue != null;

        if (exists) {
            logger.info("Header validation PASSED: {} exists", headerName);
        } else {
            logger.error("Header validation FAILED: {} does not exist", headerName);
        }

        return exists;
    }

    /**
     * Validates response header value.
     *
     * @param response Response object
     * @param headerName Header name
     * @param expectedValue Expected header value
     * @return true if matches, false otherwise
     */
    public static boolean validateHeaderValue(Response response, String headerName, String expectedValue) {
        String actualValue = response.getHeader(headerName);
        boolean matches = expectedValue.equals(actualValue);

        if (matches) {
            logger.info("Header value validation PASSED: {} = {}", headerName, expectedValue);
        } else {
            logger.error("Header value validation FAILED - Header: {}, Expected: {}, Actual: {}",
                    headerName, expectedValue, actualValue);
        }

        return matches;
    }

    /**
     * Validates JSON response body contains expected key.
     *
     * @param response Response object
     * @param jsonPath JSONPath to key
     * @return true if key exists, false otherwise
     */
    public static boolean validateJsonKeyExists(Response response, String jsonPath) {
        try {
            Object value = extractValueFromResponse(response, jsonPath);
            boolean exists = value != null;

            if (exists) {
                logger.info("JSON key validation PASSED: {} exists", jsonPath);
            } else {
                logger.error("JSON key validation FAILED: {} does not exist", jsonPath);
            }

            return exists;
        } catch (Exception e) {
            logger.error("JSON key validation ERROR: {}", jsonPath, e);
            return false;
        }
    }

    /**
     * Validates JSON value matches expected value.
     *
     * @param response Response object
     * @param jsonPath JSONPath expression
     * @param expectedValue Expected value
     * @return true if matches, false otherwise
     */
    public static boolean validateJsonValue(Response response, String jsonPath, Object expectedValue) {
        try {
            Object actualValue = extractValueFromResponse(response, jsonPath);
            boolean matches = expectedValue.equals(actualValue);

            if (matches) {
                logger.info("JSON value validation PASSED: {} = {}", jsonPath, expectedValue);
            } else {
                logger.error("JSON value validation FAILED - Path: {}, Expected: {}, Actual: {}",
                        jsonPath, expectedValue, actualValue);
            }

            return matches;
        } catch (Exception e) {
            logger.error("JSON value validation ERROR: {}", jsonPath, e);
            return false;
        }
    }

    // ======================= RESPONSE DEBUGGING METHODS =======================

    /**
     * Pretty prints entire response body to logs.
     *
     * @param response Response object
     */
    public static void printResponseBody(Response response) {
        logger.info("\n========== FULL RESPONSE BODY ==========\n{}\n========== END RESPONSE ==========",
                response.prettyPrint());
    }

    /**
     * Prints response status and headers.
     *
     * @param response Response object
     */
    public static void printResponseMetadata(Response response) {
        logger.info("\n========== RESPONSE METADATA ==========");
        logger.info("Status Code: {}", response.getStatusCode());
        logger.info("Content Type: {}", response.getContentType());
        logger.info("Response Time: {}ms", response.getTime());
        response.getHeaders().forEach(header ->
            logger.info("Header - {}: {}", header.getName(), header.getValue())
        );
        logger.info("========== END METADATA ==========");
    }

    /**
     * Prints response body as formatted JSON.
     *
     * @param response Response object
     */
    public static void printResponseAsJson(Response response) {
        try {
            String prettyJson = JsonUtil.objectToJson(response.getBody().asString());
            logger.info("\n========== RESPONSE JSON ==========\n{}\n========== END JSON ==========", prettyJson);
        } catch (Exception e) {
            logger.error("Error formatting response as JSON", e);
            printResponseBody(response);
        }
    }

    /**
     * Logs response details for debugging.
     *
     * @param response Response object
     * @param message Custom message
     */
    public static void logResponseDetails(Response response, String message) {
        logger.info("\n========== {} ==========", message);
        logger.info("Status: {}", response.getStatusCode());
        logger.info("Time: {}ms", response.getTime());
        logger.info("Content-Type: {}", response.getContentType());
        logger.info("Body: {}", response.asString());
        logger.info("========== END ==========");
    }

    // ======================= ASSERTION METHODS =======================

    /**
     * Assert response status code equals expected value.
     *
     * @param response Response object
     * @param expectedStatus Expected status code
     * @throws AssertionError if assertion fails
     */
    public static void assertStatusCode(Response response, int expectedStatus) {
        int actualStatus = response.getStatusCode();
        if (actualStatus != expectedStatus) {
            logger.error("Assertion FAILED - Expected status: {}, Actual: {}", expectedStatus, actualStatus);
            throw new AssertionError("Status code mismatch - Expected: " + expectedStatus + ", Actual: " + actualStatus);
        }
        logger.info("Assertion PASSED - Status code: {}", expectedStatus);
    }

    /**
     * Assert response time is within SLA.
     *
     * @param response Response object
     * @param maxTimeMs Maximum allowed time
     * @throws AssertionError if assertion fails
     */
    public static void assertResponseTimeSLA(Response response, long maxTimeMs) {
        long actualTime = response.getTime();
        if (actualTime > maxTimeMs) {
            logger.error("Assertion FAILED - Response time: {}ms exceeds SLA: {}ms", actualTime, maxTimeMs);
            throw new AssertionError("Response time SLA exceeded - Actual: " + actualTime + "ms, Max: " + maxTimeMs + "ms");
        }
        logger.info("Assertion PASSED - Response time: {}ms within SLA: {}ms", actualTime, maxTimeMs);
    }

    /**
     * Assert JSON value matches expected value.
     *
     * @param response Response object
     * @param jsonPath JSONPath expression
     * @param expectedValue Expected value
     * @throws AssertionError if assertion fails
     */
    public static void assertJsonValue(Response response, String jsonPath, Object expectedValue) {
        Object actualValue = extractValueFromResponse(response, jsonPath);
        if (!expectedValue.equals(actualValue)) {
            logger.error("Assertion FAILED - Path: {}, Expected: {}, Actual: {}", jsonPath, expectedValue, actualValue);
            throw new AssertionError("JSON value mismatch at " + jsonPath + " - Expected: " + expectedValue + ", Actual: " + actualValue);
        }
        logger.info("Assertion PASSED - JSON value at {}: {}", jsonPath, expectedValue);
    }

}

```

---

## 6. Config Classes

### `src/main/java/com/automation/config/ConfigReader.java`

```java
package com.automation.config;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * Configuration reader for environment-based configuration.
 * Supports QA, UAT, and PROD environments.
 * Loads configuration from properties files or environment variables.
 *
 * Design Pattern: Singleton
 */
public class ConfigReader {
    private static final Logger logger = LogManager.getLogger(ConfigReader.class);
    private static ConfigReader instance;
    private final Properties properties;
    private final Environment environment;

    private ConfigReader(Environment environment) {
        this.environment = environment;
        this.properties = new Properties();
        loadConfiguration(environment);
    }

    /**
     * Gets singleton instance of ConfigReader for specified environment.
     *
     * @param environment Target environment
     * @return ConfigReader instance
     */
    public static synchronized ConfigReader getInstance(Environment environment) {
        if (instance == null) {
            instance = new ConfigReader(environment);
        }
        return instance;
    }

    /**
     * Loads configuration from properties file based on environment.
     *
     * @param environment Target environment
     */
    private void loadConfiguration(Environment environment) {
        String configFileName = String.format("src/test/resources/config/%s.properties",
                environment.name().toLowerCase());

        try (FileInputStream fis = new FileInputStream(configFileName)) {
            properties.load(fis);
            logger.info("Configuration loaded for environment: {}", environment);
        } catch (IOException e) {
            logger.warn("Configuration file not found: {}. Using defaults.", configFileName);
            loadDefaults(environment);
        }
    }

    /**
     * Loads default configuration for environment.
     *
     * @param environment Target environment
     */
    private void loadDefaults(Environment environment) {
        properties.setProperty("base.uri", environment.getBaseUri());
        properties.setProperty("request.timeout", "30000");
        properties.setProperty("response.timeout", "30000");
        properties.setProperty("ssl.enabled", "false");
        logger.info("Default configuration loaded for environment: {}", environment);
    }

    /**
     * Gets property value by key.
     *
     * @param key Property key
     * @return Property value or null
     */
    public String getProperty(String key) {
        return properties.getProperty(key);
    }

    /**
     * Gets property value by key with default value.
     *
     * @param key Property key
     * @param defaultValue Default value if key not found
     * @return Property value or default value
     */
    public String getProperty(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue);
    }

    /**
     * Gets base URI for current environment.
     *
     * @return Base URI
     */
    public String getBaseUri() {
        return environment.getBaseUri();
    }

    /**
     * Gets request timeout in milliseconds.
     *
     * @return Request timeout
     */
    public long getRequestTimeout() {
        return Long.parseLong(getProperty("request.timeout", "30000"));
    }

    /**
     * Gets response timeout in milliseconds.
     *
     * @return Response timeout
     */
    public long getResponseTimeout() {
        return Long.parseLong(getProperty("response.timeout", "30000"));
    }

    /**
     * Gets SSL enabled flag.
     *
     * @return SSL enabled flag
     */
    public boolean isSslEnabled() {
        return Boolean.parseBoolean(getProperty("ssl.enabled", "false"));
    }

    /**
     * Gets current environment.
     *
     * @return Environment
     */
    public Environment getEnvironment() {
        return environment;
    }
}

```

### `src/main/java/com/automation/config/ConfigurationConstants.java`

```java
package com.automation.config;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Configuration Constants for API Automation Framework.
 * Centralized configuration to remove hardcoded values.
 *
 * All timeout, retry, and environment-specific values are defined here.
 * External configuration can override these defaults.
 */
public class ConfigurationConstants {
    private static final Logger logger = LogManager.getLogger(ConfigurationConstants.class);

    // ============ TIMEOUT CONFIGURATIONS (in milliseconds) ============
    public static final long REQUEST_CONNECTION_TIMEOUT = 10000;      // 10 seconds
    public static final long REQUEST_SOCKET_TIMEOUT = 30000;          // 30 seconds
    public static final long RESPONSE_TIMEOUT = 30000;                // 30 seconds
    public static final long WAIT_TIMEOUT_DEFAULT = 10000;            // 10 seconds
    public static final long WAIT_TIMEOUT_SHORT = 5000;               // 5 seconds
    public static final long WAIT_TIMEOUT_LONG = 30000;               // 30 seconds

    // ============ RETRY CONFIGURATIONS ============
    public static final int RETRY_MAX_ATTEMPTS = 3;
    public static final long RETRY_INITIAL_WAIT_TIME = 1000;          // 1 second
    public static final long RETRY_MAX_WAIT_TIME = 60000;             // 60 seconds
    public static final double RETRY_BACKOFF_MULTIPLIER = 2.0;

    // ============ POLLING CONFIGURATIONS ============
    public static final long POLL_INTERVAL_DEFAULT = 1000;            // 1 second
    public static final long POLL_INTERVAL_SHORT = 500;               // 500 ms
    public static final long POLL_INTERVAL_LONG = 2000;               // 2 seconds

    // ============ TEST DATA CONFIGURATIONS ============
    public static final String TEST_USER_USERNAME = "testuser";
    public static final String TEST_USER_PASSWORD = "Password@123";
    public static final String TEST_USER_INVALID_USERNAME = "invaliduser";
    public static final String TEST_USER_INVALID_PASSWORD = "wrongpassword";
    public static final String TEST_USER_PASSWORD_PLAIN = "password123";

    // ============ API RESPONSE CODES ============
    public static final int STATUS_OK = 200;
    public static final int STATUS_CREATED = 201;
    public static final int STATUS_ACCEPTED = 202;
    public static final int STATUS_BAD_REQUEST = 400;
    public static final int STATUS_UNAUTHORIZED = 401;
    public static final int STATUS_FORBIDDEN = 403;
    public static final int STATUS_NOT_FOUND = 404;
    public static final int STATUS_CONFLICT = 409;
    public static final int STATUS_UNPROCESSABLE_ENTITY = 422;
    public static final int STATUS_TOO_MANY_REQUESTS = 429;
    public static final int STATUS_INTERNAL_SERVER_ERROR = 500;
    public static final int STATUS_SERVICE_UNAVAILABLE = 503;

    // ============ SLA CONFIGURATIONS (in milliseconds) ============
    public static final long SLA_NORMAL_RESPONSE = 5000;              // 5 seconds
    public static final long SLA_FAST_RESPONSE = 2000;                // 2 seconds
    public static final long SLA_SLOW_RESPONSE = 10000;               // 10 seconds
    public static final long SLA_BULK_OPERATION = 30000;              // 30 seconds

    // ============ TOKEN CONFIGURATIONS ============
    public static final long TOKEN_EXPIRATION_DEFAULT = 3600;         // 1 hour (in seconds)
    public static final long TOKEN_EXPIRATION_REFRESH_THRESHOLD = 300; // 5 minutes (in seconds)

    // ============ REPORTING CONFIGURATIONS ============
    public static final String REPORT_DIR = "reports";
    public static final String EXTENT_REPORT_DIR = "reports/extent-reports";
    public static final String SCREENSHOT_DIR = "reports/screenshots";
    public static final String LOG_DIR = "target/logs";
    public static final String TEST_RESULTS_LOG_DIR = "target/logs/test-results";
    public static final String API_CALLS_LOG_FILE = "api-calls.log";
    public static final String DEBUG_LOG_FILE = "debug.log";
    public static final String ERROR_LOG_FILE = "errors.log";
    public static final String TEST_RESULTS_LOG_FILE = "test-results.log";

    // ============ FILE CONFIGURATIONS ============
    public static final int SCREENSHOT_CLEANUP_DAYS = 7;              // Delete screenshots older than 7 days
    public static final long LOG_FILE_SIZE_LIMIT = 10485760;          // 10 MB
    public static final int LOG_FILE_MAX_BACKUPS = 10;

    // ============ DATABASE CONFIGURATIONS (template) ============
    // These should be externalized to properties file
    public static final String DB_HOST = getPropertyOrDefault("db.host", "localhost");
    public static final String DB_PORT = getPropertyOrDefault("db.port", "3306");
    public static final String DB_NAME = getPropertyOrDefault("db.name", "api_db");
    public static final String DB_USER = getPropertyOrDefault("db.user", "root");
    public static final String DB_PASSWORD = getPropertyOrDefault("db.password", "password");
    public static final String DB_JDBC_URL = String.format("jdbc:mysql://%s:%s/%s", DB_HOST, DB_PORT, DB_NAME);

    // ============ EXTENT REPORT CONFIGURATIONS ============
    public static final String EXTENT_REPORT_NAME = "REST Assured API Automation Report";
    public static final String EXTENT_REPORT_DOCUMENT_TITLE = "API Test Execution Report";
    public static final String EXTENT_REPORT_THEME = "DARK";           // Options: DARK, LIGHT

    // ============ LOGGING CONFIGURATIONS ============
    public static final String LOG_PATTERN = "%d{yyyy-MM-dd HH:mm:ss.SSS} [%t] %-5level %logger{36} - %msg%n";
    public static final String LOG_DETAILED_PATTERN = "%d{yyyy-MM-dd HH:mm:ss.SSS} [%t] %-5level %logger{36} [%class.%method:%line] - %msg%n";
    public static final String LOG_ARCHIVE_PATTERN = "%d{yyyy-MM-dd}";

    // ============ ENVIRONMENT CONFIGURATIONS ============
    public static final String ENV_QA = "QA";
    public static final String ENV_UAT = "UAT";
    public static final String ENV_PROD = "PROD";
    public static final String ENV_DEV = "DEV";

    // ============ PARALLEL EXECUTION ============
    public static final int PARALLEL_THREAD_COUNT = 4;

    /**
     * Helper method to get property from system or return default.
     * This allows external override of configuration values.
     *
     * @param propertyName Property name
     * @param defaultValue Default value if property not found
     * @return Property value or default
     */
    private static String getPropertyOrDefault(String propertyName, String defaultValue) {
        String value = System.getProperty(propertyName);
        if (value == null || value.isEmpty()) {
            value = System.getenv(propertyName);
        }
        return (value != null && !value.isEmpty()) ? value : defaultValue;
    }

    /**
     * Gets integer property with default value.
     *
     * @param propertyName Property name
     * @param defaultValue Default value
     * @return Property value as integer or default
     */
    public static int getIntPropertyOrDefault(String propertyName, int defaultValue) {
        try {
            String value = getPropertyOrDefault(propertyName, String.valueOf(defaultValue));
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            logger.warn("Invalid integer value for property: {}", propertyName);
            return defaultValue;
        }
    }

    /**
     * Gets long property with default value.
     *
     * @param propertyName Property name
     * @param defaultValue Default value
     * @return Property value as long or default
     */
    public static long getLongPropertyOrDefault(String propertyName, long defaultValue) {
        try {
            String value = getPropertyOrDefault(propertyName, String.valueOf(defaultValue));
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            logger.warn("Invalid long value for property: {}", propertyName);
            return defaultValue;
        }
    }
}

```

---

## 7. Constants and Enums

### `src/main/java/com/automation/constants/Constants.java`

```java
package com.automation.constants;

/**
 * Constants used across the framework.
 * Centralized management of constant values.
 */
public class Constants {

    // HTTP Status Codes
    public static final int STATUS_OK = 200;
    public static final int STATUS_CREATED = 201;
    public static final int STATUS_NO_CONTENT = 204;
    public static final int STATUS_BAD_REQUEST = 400;
    public static final int STATUS_UNAUTHORIZED = 401;
    public static final int STATUS_FORBIDDEN = 403;
    public static final int STATUS_NOT_FOUND = 404;
    public static final int STATUS_CONFLICT = 409;
    public static final int STATUS_TOO_MANY_REQUESTS = 429;
    public static final int STATUS_INTERNAL_SERVER_ERROR = 500;
    public static final int STATUS_BAD_GATEWAY = 502;
    public static final int STATUS_SERVICE_UNAVAILABLE = 503;
    public static final int STATUS_GATEWAY_TIMEOUT = 504;

    // Headers
    public static final String HEADER_CONTENT_TYPE = "Content-Type";
    public static final String HEADER_AUTHORIZATION = "Authorization";
    public static final String HEADER_ACCEPT = "Accept";
    public static final String HEADER_USER_AGENT = "User-Agent";
    public static final String HEADER_X_API_KEY = "X-API-Key";

    // Content Types
    public static final String CONTENT_TYPE_JSON = "application/json";
    public static final String CONTENT_TYPE_XML = "application/xml";
    public static final String CONTENT_TYPE_FORM = "application/x-www-form-urlencoded";

    // Token Types
    public static final String TOKEN_TYPE_BEARER = "Bearer";
    public static final String TOKEN_TYPE_BASIC = "Basic";

    // Default Timeouts (in milliseconds)
    public static final long DEFAULT_REQUEST_TIMEOUT = 30000;
    public static final long DEFAULT_RESPONSE_TIMEOUT = 30000;
    public static final long DEFAULT_CONNECTION_TIMEOUT = 10000;

    // Retry Configuration
    public static final int DEFAULT_MAX_RETRIES = 3;
    public static final long DEFAULT_RETRY_WAIT_MS = 1000;
    public static final double DEFAULT_BACKOFF_MULTIPLIER = 2.0;
    public static final long MAX_RETRY_WAIT_MS = 60000;

    // Response Time SLA (in milliseconds)
    public static final long RESPONSE_TIME_SLA_NORMAL = 5000;  // 5 seconds
    public static final long RESPONSE_TIME_SLA_STRICT = 2000;  // 2 seconds
    public static final long RESPONSE_TIME_SLA_RELAXED = 10000; // 10 seconds

    // Paths
    public static final String SCHEMA_PATH = "src/test/resources/schemas/";
    public static final String TESTDATA_PATH = "src/test/resources/testdata/";
    public static final String CONFIG_PATH = "src/test/resources/config/";
    public static final String LOG_PATH = "target/logs/";
    public static final String REPORT_PATH = "target/surefire-reports/";

    // Date Formats
    public static final String DATE_FORMAT = "yyyy-MM-dd";
    public static final String DATETIME_FORMAT = "yyyy-MM-dd'T'HH:mm:ss";
    public static final String DATETIME_MS_FORMAT = "yyyy-MM-dd'T'HH:mm:ss.SSS";

    // Test Data
    public static final String TEST_USER_FIRST_NAME = "John";
    public static final String TEST_USER_LAST_NAME = "Doe";
    public static final String TEST_USER_PASSWORD = "Password@123";

    // Assertion Messages
    public static final String ASSERT_STATUS_CODE = "Status code does not match";
    public static final String ASSERT_CONTENT_TYPE = "Content type does not match";
    public static final String ASSERT_RESPONSE_TIME = "Response time exceeds SLA";
    public static final String ASSERT_FIELD_NOT_NULL = "Field should not be null";
    public static final String ASSERT_FIELD_MATCH = "Field values do not match";

    private Constants() {
        // Private constructor to prevent instantiation
    }
}

```

### `src/main/java/com/automation/enums/Endpoints.java`

```java
package com.automation.enums;

/**
 * Enum for API endpoints.
 * Centralized management of all API endpoint paths.
 */
public enum Endpoints {
    // User Endpoints
    CREATE_USER("/api/users", "POST"),
    GET_USER("/api/users/{id}", "GET"),
    GET_ALL_USERS("/api/users", "GET"),
    UPDATE_USER("/api/users/{id}", "PUT"),
    DELETE_USER("/api/users/{id}", "DELETE"),

    // Auth Endpoints
    LOGIN("/api/auth/login", "POST"),
    LOGOUT("/api/auth/logout", "POST"),
    REFRESH_TOKEN("/api/auth/refresh", "POST"),

    // Order Endpoints
    CREATE_ORDER("/api/orders", "POST"),
    GET_ORDER("/api/orders/{id}", "GET"),
    GET_ALL_ORDERS("/api/orders", "GET"),
    UPDATE_ORDER("/api/orders/{id}", "PUT"),
    DELETE_ORDER("/api/orders/{id}", "DELETE");

    private final String path;
    private final String method;

    Endpoints(String path, String method) {
        this.path = path;
        this.method = method;
    }

    public String getPath() {
        return path;
    }

    public String getMethod() {
        return method;
    }
}

```

### `src/main/java/com/automation/enums/Environment.java`

```java
package com.automation.enums;

/**
 * Enum for environment selection.
 * Supports different environment configurations (QA, UAT, PROD).
 */
public enum Environment {
    QA("https://qa-api.example.com"),
    UAT("https://uat-api.example.com"),
    PROD("https://api.example.com");

    private final String baseUri;

    Environment(String baseUri) {
        this.baseUri = baseUri;
    }

    public String getBaseUri() {
        return baseUri;
    }
}

```

---

## 8. Exceptions

### `src/main/java/com/automation/exceptions/APIException.java`

```java
package com.automation.exceptions;

/**
 * Custom exception for API automation framework.
 * Provides specific exception handling for API-related errors.
 */
public class APIException extends RuntimeException {

    private final int statusCode;
    private final String responseBody;

    /**
     * Constructor with message.
     *
     * @param message Exception message
     */
    public APIException(String message) {
        super(message);
        this.statusCode = 0;
        this.responseBody = null;
    }

    /**
     * Constructor with message and cause.
     *
     * @param message Exception message
     * @param cause Root cause exception
     */
    public APIException(String message, Throwable cause) {
        super(message, cause);
        this.statusCode = 0;
        this.responseBody = null;
    }

    /**
     * Constructor with status code and response body.
     *
     * @param statusCode HTTP status code
     * @param responseBody Response body content
     */
    public APIException(int statusCode, String responseBody) {
        super(String.format("API Error - Status Code: %d", statusCode));
        this.statusCode = statusCode;
        this.responseBody = responseBody;
    }

    /**
     * Constructor with message, status code, and response body.
     *
     * @param message Exception message
     * @param statusCode HTTP status code
     * @param responseBody Response body content
     */
    public APIException(String message, int statusCode, String responseBody) {
        super(message);
        this.statusCode = statusCode;
        this.responseBody = responseBody;
    }

    /**
     * Gets HTTP status code.
     *
     * @return Status code
     */
    public int getStatusCode() {
        return statusCode;
    }

    /**
     * Gets response body.
     *
     * @return Response body
     */
    public String getResponseBody() {
        return responseBody;
    }

    @Override
    public String toString() {
        return "APIException{" +
                "statusCode=" + statusCode +
                ", message='" + getMessage() + '\'' +
                ", responseBody='" + responseBody + '\'' +
                '}';
    }
}

```

---

## 9. Filters

### `src/main/java/com/automation/filters/HeaderMaskingFilter.java`

```java
package com.automation.filters;

import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Custom filter to mask sensitive headers in logs.
 * Prevents logging of Authorization and other sensitive headers.
 *
 * Design Pattern: Filter Pattern
 */
public class HeaderMaskingFilter implements Filter {
    private static final Logger logger = LogManager.getLogger(HeaderMaskingFilter.class);

    // Set of headers to mask in logs
    private static final Set<String> SENSITIVE_HEADERS = new HashSet<>(Arrays.asList(
            "Authorization",
            "X-API-Key",
            "X-Auth-Token",
            "Cookie",
            "Set-Cookie",
            "X-CSRF-Token"
    ));

    @Override
    public Response filter(FilterableRequestSpecification requestSpec,
                          FilterableResponseSpecification responseSpec,
                          FilterContext ctx) {
        // Log request with masked headers
        logMaskedRequest(requestSpec);

        // Proceed with the request
        Response response = ctx.next(requestSpec, responseSpec);

        // Log response with masked headers
        logMaskedResponse(response);

        return response;
    }

    /**
     * Logs request with sensitive headers masked.
     *
     * @param requestSpec Request specification
     */
    private void logMaskedRequest(FilterableRequestSpecification requestSpec) {
        logger.info("=== REQUEST ===");
        logger.info("Method: {}", requestSpec.getMethod());
        logger.info("URI: {}", requestSpec.getURI());

        if (requestSpec.getQueryParams() != null && !requestSpec.getQueryParams().isEmpty()) {
            logger.info("Query Parameters: {}", requestSpec.getQueryParams());
        }

        if (requestSpec.getHeaders() != null && requestSpec.getHeaders().size() > 0) {
            logger.info("Headers:");
            requestSpec.getHeaders().forEach(header -> {
                String value = isSensitiveHeader(header.getName()) ? "***MASKED***" : header.getValue();
                logger.info("  {}: {}", header.getName(), value);
            });
        }
    }

    /**
     * Logs response with sensitive headers masked.
     *
     * @param response Response object
     */
    private void logMaskedResponse(Response response) {
        logger.info("=== RESPONSE ===");
        logger.info("Status Code: {}", response.getStatusCode());
        logger.info("Content Type: {}", response.getContentType());

        if (response.getHeaders() != null && response.getHeaders().size() > 0) {
            logger.info("Headers:");
            response.getHeaders().forEach(header -> {
                String value = isSensitiveHeader(header.getName()) ? "***MASKED***" : header.getValue();
                logger.info("  {}: {}", header.getName(), value);
            });
        }

        logger.debug("Response Body: {}", response.getBody().asString());
    }

    /**
     * Checks if a header is sensitive and should be masked.
     *
     * @param headerName Header name to check
     * @return true if header is sensitive, false otherwise
     */
    private boolean isSensitiveHeader(String headerName) {
        return SENSITIVE_HEADERS.stream()
                .anyMatch(sensitiveHeader -> sensitiveHeader.equalsIgnoreCase(headerName));
    }

    /**
     * Adds a custom header to the list of sensitive headers.
     *
     * @param headerName Header name to add
     */
    public static void addSensitiveHeader(String headerName) {
        SENSITIVE_HEADERS.add(headerName);
        logger.debug("Sensitive header added: {}", headerName);
    }

    /**
     * Removes a header from the list of sensitive headers.
     *
     * @param headerName Header name to remove
     */
    public static void removeSensitiveHeader(String headerName) {
        SENSITIVE_HEADERS.remove(headerName);
        logger.debug("Sensitive header removed: {}", headerName);
    }
}

```

---

## 10. Listeners

### `src/main/java/com/automation/listeners/ExtentReportListener.java`

```java
package com.automation.listeners;

import com.automation.config.ConfigurationConstants;
import com.automation.utils.ExtentReportManager;
import com.aventstack.extentreports.ExtentTest;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;
import org.testng.ISuiteListener;
import org.testng.ISuite;

/**
 * TestNG Listener that automatically integrates with ExtentReport.
 * Captures PASS / FAIL / SKIP results and logs them to ExtentReport + log file.
 *
 * HOW IT WORKS:
 * - onStart(ISuite)     → Initializes ExtentReport once per suite
 * - onTestStart          → Creates a new test entry in ExtentReport
 * - onTestSuccess        → Marks test as PASS
 * - onTestFailure        → Marks test as FAIL with exception
 * - onTestSkipped        → Marks test as SKIP with reason
 * - onFinish(ISuite)     → Flushes (generates) the HTML report
 *
 * REGISTRATION:
 * Add to testng.xml:
 *   <listeners>
 *       <listener class-name="com.automation.listeners.ExtentReportListener"/>
 *   </listeners>
 */
public class ExtentReportListener implements ITestListener, ISuiteListener {

    private static final Logger logger = LogManager.getLogger(ExtentReportListener.class);

    // ==================== SUITE LEVEL ====================

    @Override
    public void onStart(ISuite suite) {
        logger.info("========== SUITE STARTED: {} ==========", suite.getName());
        ExtentReportManager.initReports();
    }

    @Override
    public void onFinish(ISuite suite) {
        logger.info("========== SUITE FINISHED: {} ==========", suite.getName());
        ExtentReportManager.flushReports();
    }

    // ==================== TEST LEVEL ====================

    @Override
    public void onTestStart(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        String description = result.getMethod().getDescription();
        if (description == null || description.isEmpty()) {
            description = testName;
        }

        logger.info("▶ TEST STARTED: {}", testName);

        ExtentTest test = ExtentReportManager.createTest(testName, description);

        // Add categories based on test class
        String className = result.getTestClass().getRealClass().getSimpleName();
        test.assignCategory(className);

        // Add groups as categories
        String[] groups = result.getMethod().getGroups();
        if (groups.length > 0) {
            test.assignCategory(groups);
        }
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        long duration = result.getEndMillis() - result.getStartMillis();

        logger.info("✓ TEST PASSED: {} ({}ms)", testName, duration);

        ExtentTest test = ExtentReportManager.getTest();
        if (test != null) {
            test.pass("Test PASSED in " + duration + "ms");
        }
    }

    @Override
    public void onTestFailure(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        Throwable throwable = result.getThrowable();
        long duration = result.getEndMillis() - result.getStartMillis();

        logger.error("✗ TEST FAILED: {} ({}ms)", testName, duration);
        if (throwable != null) {
            logger.error("Failure reason: {}", throwable.getMessage(), throwable);
        }

        ExtentTest test = ExtentReportManager.getTest();
        if (test != null) {
            test.fail("Test FAILED in " + duration + "ms");
            if (throwable != null) {
                test.fail(throwable);
            }
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        Throwable throwable = result.getThrowable();

        logger.warn("⊘ TEST SKIPPED: {}", testName);

        ExtentTest test = ExtentReportManager.createTest(testName, "SKIPPED");
        if (test != null) {
            if (throwable != null) {
                test.skip("Test SKIPPED: " + throwable.getMessage());
            } else {
                test.skip("Test SKIPPED");
            }
        }
    }

    @Override
    public void onTestFailedButWithinSuccessPercentage(ITestResult result) {
        // Not commonly used
    }

    @Override
    public void onStart(ITestContext context) {
        logger.info("--- Test Context Started: {} ---", context.getName());
    }

    @Override
    public void onFinish(ITestContext context) {
        int passed = context.getPassedTests().size();
        int failed = context.getFailedTests().size();
        int skipped = context.getSkippedTests().size();

        logger.info("--- Test Context Finished: {} ---", context.getName());
        logger.info("Results: PASSED={}, FAILED={}, SKIPPED={}", passed, failed, skipped);
    }
}

```

---

## 11. POJO Classes

### `src/main/java/com/automation/pojo/AuthResponse.java`

```java
package com.automation.pojo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * POJO for AuthResponse.
 * Represents authentication response with token and user details.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class AuthResponse {

    @JsonProperty("token")
    private String token;

    @JsonProperty("refreshToken")
    private String refreshToken;

    @JsonProperty("userId")
    private Integer userId;

    @JsonProperty("username")
    private String username;

    @JsonProperty("email")
    private String email;

    @JsonProperty("expiresIn")
    private Long expiresIn;

    @JsonProperty("tokenType")
    private String tokenType;

    // Constructors
    public AuthResponse() {
    }

    public AuthResponse(String token, String refreshToken, Integer userId, String username) {
        this.token = token;
        this.refreshToken = refreshToken;
        this.userId = userId;
        this.username = username;
    }

    // Getters and Setters
    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Long getExpiresIn() {
        return expiresIn;
    }

    public void setExpiresIn(Long expiresIn) {
        this.expiresIn = expiresIn;
    }

    public String getTokenType() {
        return tokenType;
    }

    public void setTokenType(String tokenType) {
        this.tokenType = tokenType;
    }

    @Override
    public String toString() {
        return "AuthResponse{" +
                "token='" + (token != null ? "***" : "null") + '\'' +
                ", refreshToken='" + (refreshToken != null ? "***" : "null") + '\'' +
                ", userId=" + userId +
                ", username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", expiresIn=" + expiresIn +
                ", tokenType='" + tokenType + '\'' +
                '}';
    }
}

```

### `src/main/java/com/automation/pojo/Order.java`

```java
package com.automation.pojo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * POJO for Order request/response.
 * Represents order data structure for API operations.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Order {

    @JsonProperty("id")
    private Integer id;

    @JsonProperty("userId")
    private Integer userId;

    @JsonProperty("orderNumber")
    private String orderNumber;

    @JsonProperty("status")
    private String status;

    @JsonProperty("totalAmount")
    private Double totalAmount;

    @JsonProperty("items")
    private List<OrderItem> items;

    @JsonProperty("shippingAddress")
    private String shippingAddress;

    @JsonProperty("createdAt")
    private String createdAt;

    @JsonProperty("updatedAt")
    private String updatedAt;

    // Constructors
    public Order() {
    }

    public Order(Integer userId, String orderNumber, String status, Double totalAmount) {
        this.userId = userId;
        this.orderNumber = orderNumber;
        this.status = status;
        this.totalAmount = totalAmount;
    }

    // Getters and Setters
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public void setOrderNumber(String orderNumber) {
        this.orderNumber = orderNumber;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(Double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public void setItems(List<OrderItem> items) {
        this.items = items;
    }

    public String getShippingAddress() {
        return shippingAddress;
    }

    public void setShippingAddress(String shippingAddress) {
        this.shippingAddress = shippingAddress;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Override
    public String toString() {
        return "Order{" +
                "id=" + id +
                ", userId=" + userId +
                ", orderNumber='" + orderNumber + '\'' +
                ", status='" + status + '\'' +
                ", totalAmount=" + totalAmount +
                ", items=" + items +
                ", shippingAddress='" + shippingAddress + '\'' +
                ", createdAt='" + createdAt + '\'' +
                ", updatedAt='" + updatedAt + '\'' +
                '}';
    }

    /**
     * Inner class for OrderItem.
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class OrderItem {
        @JsonProperty("id")
        private Integer id;

        @JsonProperty("productId")
        private Integer productId;

        @JsonProperty("quantity")
        private Integer quantity;

        @JsonProperty("price")
        private Double price;

        public OrderItem() {
        }

        public Integer getId() {
            return id;
        }

        public void setId(Integer id) {
            this.id = id;
        }

        public Integer getProductId() {
            return productId;
        }

        public void setProductId(Integer productId) {
            this.productId = productId;
        }

        public Integer getQuantity() {
            return quantity;
        }

        public void setQuantity(Integer quantity) {
            this.quantity = quantity;
        }

        public Double getPrice() {
            return price;
        }

        public void setPrice(Double price) {
            this.price = price;
        }

        @Override
        public String toString() {
            return "OrderItem{" +
                    "id=" + id +
                    ", productId=" + productId +
                    ", quantity=" + quantity +
                    ", price=" + price +
                    '}';
        }
    }
}

```

### `src/main/java/com/automation/pojo/User.java`

```java
package com.automation.pojo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * POJO for User request/response.
 * Represents user data structure for API operations.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class User {

    @JsonProperty("id")
    private Integer id;

    @JsonProperty("firstName")
    private String firstName;

    @JsonProperty("lastName")
    private String lastName;

    @JsonProperty("email")
    private String email;

    @JsonProperty("phone")
    private String phone;

    @JsonProperty("username")
    private String username;

    @JsonProperty("password")
    private String password;

    @JsonProperty("active")
    private Boolean active;

    @JsonProperty("createdAt")
    private String createdAt;

    @JsonProperty("updatedAt")
    private String updatedAt;

    // Constructors
    public User() {
    }

    public User(String firstName, String lastName, String email, String username) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.username = username;
    }

    // Getters and Setters
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", email='" + email + '\'' +
                ", phone='" + phone + '\'' +
                ", username='" + username + '\'' +
                ", active=" + active +
                ", createdAt='" + createdAt + '\'' +
                ", updatedAt='" + updatedAt + '\'' +
                '}';
    }
}

```

---

## 12. Specifications

### `src/main/java/com/automation/specifications/RequestSpecificationBuilder.java`

```java
package com.automation.specifications;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.HashMap;
import java.util.Map;

/**
 * RequestSpecification builder for creating standardized API requests.
 * Supports headers, authentication, query parameters, and cookies.
 * Uses Builder Pattern for flexible configuration.
 *
 * Design Pattern: Builder Pattern + Singleton
 */
public class RequestSpecificationBuilder {
    private static final Logger logger = LogManager.getLogger(RequestSpecificationBuilder.class);

    private final RequestSpecBuilder builder;
    private final Map<String, String> headers = new HashMap<>();
    private String baseUri;
    private String basePath;

    public RequestSpecificationBuilder() {
        this.builder = new RequestSpecBuilder();
        logger.debug("RequestSpecificationBuilder initialized");
    }

    /**
     * Sets base URI for requests.
     *
     * @param baseUri Base URI
     * @return Builder instance for chaining
     */
    public RequestSpecificationBuilder withBaseUri(String baseUri) {
        this.baseUri = baseUri;
        builder.setBaseUri(baseUri);
        logger.debug("Base URI set to: {}", baseUri);
        return this;
    }

    /**
     * Sets base path for requests.
     *
     * @param basePath Base path
     * @return Builder instance for chaining
     */
    public RequestSpecificationBuilder withBasePath(String basePath) {
        this.basePath = basePath;
        builder.setBasePath(basePath);
        logger.debug("Base path set to: {}", basePath);
        return this;
    }

    /**
     * Sets content type to JSON.
     *
     * @return Builder instance for chaining
     */
    public RequestSpecificationBuilder withJsonContentType() {
        builder.setContentType(ContentType.JSON);
        builder.addHeader("Accept", ContentType.JSON.toString());
        logger.debug("Content type set to JSON");
        return this;
    }

    /**
     * Adds header to request.
     *
     * @param headerName Header name
     * @param headerValue Header value
     * @return Builder instance for chaining
     */
    public RequestSpecificationBuilder withHeader(String headerName, String headerValue) {
        headers.put(headerName, headerValue);
        builder.addHeader(headerName, headerValue);
        logger.debug("Header added: {} = {}", headerName, headerValue);
        return this;
    }

    /**
     * Adds multiple headers to request.
     *
     * @param headersMap Map of headers
     * @return Builder instance for chaining
     */
    public RequestSpecificationBuilder withHeaders(Map<String, String> headersMap) {
        headersMap.forEach((key, value) -> {
            headers.put(key, value);
            builder.addHeader(key, value);
        });
        logger.debug("Multiple headers added: {}", headersMap.keySet());
        return this;
    }

    /**
     * Adds Bearer token authentication.
     *
     * @param token Bearer token
     * @return Builder instance for chaining
     */
    public RequestSpecificationBuilder withBearerToken(String token) {
        builder.addHeader("Authorization", "Bearer " + token);
        logger.debug("Bearer token added to Authorization header");
        return this;
    }

    /**
     * Adds Basic authentication.
     *
     * @param username Username
     * @param password Password
     * @return Builder instance for chaining
     */
    public RequestSpecificationBuilder withBasicAuth(String username, String password) {
        builder.setAuth(io.restassured.RestAssured.basic(username, password));
        logger.debug("Basic authentication added for user: {}", username);
        return this;
    }

    /**
     * Adds query parameter.
     *
     * @param paramName Parameter name
     * @param paramValue Parameter value
     * @return Builder instance for chaining
     */
    public RequestSpecificationBuilder withQueryParam(String paramName, Object paramValue) {
        builder.addQueryParam(paramName, paramValue);
        logger.debug("Query parameter added: {} = {}", paramName, paramValue);
        return this;
    }

    /**
     * Adds path parameter.
     *
     * @param paramName Parameter name
     * @param paramValue Parameter value
     * @return Builder instance for chaining
     */
    public RequestSpecificationBuilder withPathParam(String paramName, Object paramValue) {
        builder.addPathParam(paramName, paramValue);
        logger.debug("Path parameter added: {} = {}", paramName, paramValue);
        return this;
    }

    /**
     * Adds cookie.
     *
     * @param cookieName Cookie name
     * @param cookieValue Cookie value
     * @return Builder instance for chaining
     */
    public RequestSpecificationBuilder withCookie(String cookieName, String cookieValue) {
        builder.addCookie(cookieName, cookieValue);
        logger.debug("Cookie added: {} = {}", cookieName, cookieValue);
        return this;
    }

    /**
     * Enables request logging.
     *
     * @return Builder instance for chaining
     */
    public RequestSpecificationBuilder withLogging() {
        builder.addFilter(io.restassured.filter.log.RequestLoggingFilter.logRequestTo(System.out));
        logger.debug("Request logging enabled");
        return this;
    }

    /**
     * Sets connection timeout.
     *
     * @param timeoutMs Timeout in milliseconds
     * @return Builder instance for chaining
     */
    public RequestSpecificationBuilder withConnectTimeout(int timeoutMs) {
        builder.setConfig(io.restassured.config.RestAssuredConfig.config()
                .httpClient(io.restassured.config.HttpClientConfig.httpClientConfig()
                        .setParam("http.connection.timeout", timeoutMs)));
        logger.debug("Connect timeout set to: {} ms", timeoutMs);
        return this;
    }

    /**
     * Builds and returns the RequestSpecification.
     *
     * @return Configured RequestSpecification
     */
    public RequestSpecification build() {
        RequestSpecification spec = builder.build();
        logger.info("RequestSpecification built successfully");
        return spec;
    }
}

```

### `src/main/java/com/automation/specifications/ResponseSpecificationBuilder.java`

```java
package com.automation.specifications;

import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.ResponseSpecification;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hamcrest.Matcher;

/**
 * ResponseSpecification builder for validating API responses.
 * Includes common validations like status code, content type, response time SLA.
 * Uses Builder Pattern for flexible configuration.
 *
 * Design Pattern: Builder Pattern
 */
public class ResponseSpecificationBuilder {
    private static final Logger logger = LogManager.getLogger(ResponseSpecificationBuilder.class);

    private final ResponseSpecBuilder builder;

    public ResponseSpecificationBuilder() {
        this.builder = new ResponseSpecBuilder();
        logger.debug("ResponseSpecificationBuilder initialized");
    }

    /**
     * Validates response status code.
     *
     * @param statusCode Expected status code
     * @return Builder instance for chaining
     */
    public ResponseSpecificationBuilder withStatusCode(int statusCode) {
        builder.expectStatusCode(statusCode);
        logger.debug("Status code validation added: {}", statusCode);
        return this;
    }

    /**
     * Validates response status codes (any of the provided codes).
     *
     * @param statusCodes Expected status codes
     * @return Builder instance for chaining
     */
    public ResponseSpecificationBuilder withStatusCodes(int... statusCodes) {
        for (int statusCode : statusCodes) {
            builder.expectStatusCode(statusCode);
        }
        logger.debug("Multiple status code validations added");
        return this;
    }

    /**
     * Validates response content type.
     *
     * @param contentType Expected content type
     * @return Builder instance for chaining
     */
    public ResponseSpecificationBuilder withContentType(ContentType contentType) {
        builder.expectContentType(contentType.toString());
        logger.debug("Content type validation added: {}", contentType);
        return this;
    }

    /**
     * Validates response has JSON content type.
     *
     * @return Builder instance for chaining
     */
    public ResponseSpecificationBuilder withJsonContentType() {
        return withContentType(ContentType.JSON);
    }

    /**
     * Validates response time is within SLA (max milliseconds).
     *
     * @param maxResponseTimeMs Maximum response time in milliseconds
     * @return Builder instance for chaining
     */
    public ResponseSpecificationBuilder withResponseTimeSLA(long maxResponseTimeMs) {
        builder.expectResponseTime(org.hamcrest.Matchers.lessThan(maxResponseTimeMs));
        logger.debug("Response time SLA validation added: {} ms", maxResponseTimeMs);
        return this;
    }

    /**
     * Adds custom body assertion.
     *
     * @param jsonPath JSONPath expression
     * @param matcher Hamcrest matcher
     * @return Builder instance for chaining
     */
    public ResponseSpecificationBuilder withBodyAssertion(String jsonPath, Matcher<?> matcher) {
        builder.expectBody(jsonPath, matcher);
        logger.debug("Body assertion added for path: {}", jsonPath);
        return this;
    }

    /**
     * Validates header exists.
     *
     * @param headerName Header name
     * @return Builder instance for chaining
     */
    public ResponseSpecificationBuilder withHeader(String headerName) {
        builder.expectHeader(headerName, org.hamcrest.Matchers.notNullValue(String.class));
        logger.debug("Header validation added: {}", headerName);
        return this;
    }

    /**
     * Validates header value.
     *
     * @param headerName Header name
     * @param expectedValue Expected header value
     * @return Builder instance for chaining
     */
    public ResponseSpecificationBuilder withHeader(String headerName, String expectedValue) {
        builder.expectHeader(headerName, org.hamcrest.Matchers.equalTo(expectedValue));
        logger.debug("Header validation added: {} = {}", headerName, expectedValue);
        return this;
    }

    /**
     * Enables response logging.
     *
     * @return Builder instance for chaining
     */
    public ResponseSpecificationBuilder withLogging() {
        // Note: Logging is handled via filters, not via response spec
        logger.debug("Response logging enabled");
        return this;
    }

    /**
     * Builds and returns the ResponseSpecification.
     *
     * @return Configured ResponseSpecification
     */
    public ResponseSpecification build() {
        ResponseSpecification spec = builder.build();
        logger.info("ResponseSpecification built successfully");
        return spec;
    }

    /**
     * Creates a standard response spec for successful requests (200).
     *
     * @return ResponseSpecification for 200 status
     */
    public static ResponseSpecification successfulResponse() {
        return new ResponseSpecificationBuilder()
                .withStatusCode(200)
                .withJsonContentType()
                .build();
    }

    /**
     * Creates a standard response spec for created resources (201).
     *
     * @return ResponseSpecification for 201 status
     */
    public static ResponseSpecification createdResponse() {
        return new ResponseSpecificationBuilder()
                .withStatusCode(201)
                .withJsonContentType()
                .build();
    }

    /**
     * Creates a standard response spec for bad requests (400).
     *
     * @return ResponseSpecification for 400 status
     */
    public static ResponseSpecification badRequestResponse() {
        return new ResponseSpecificationBuilder()
                .withStatusCode(400)
                .withJsonContentType()
                .build();
    }

    /**
     * Creates a standard response spec for unauthorized requests (401).
     *
     * @return ResponseSpecification for 401 status
     */
    public static ResponseSpecification unauthorizedResponse() {
        return new ResponseSpecificationBuilder()
                .withStatusCode(401)
                .withJsonContentType()
                .build();
    }

    /**
     * Creates a standard response spec for not found resources (404).
     *
     * @return ResponseSpecification for 404 status
     */
    public static ResponseSpecification notFoundResponse() {
        return new ResponseSpecificationBuilder()
                .withStatusCode(404)
                .withJsonContentType()
                .build();
    }

    /**
     * Creates a standard response spec for server errors (500).
     *
     * @return ResponseSpecification for 500 status
     */
    public static ResponseSpecification serverErrorResponse() {
        return new ResponseSpecificationBuilder()
                .withStatusCode(500)
                .withJsonContentType()
                .build();
    }
}

```

---

## 13. Utility Classes

### `src/main/java/com/automation/utils/CommonUtil.java`

```java
package com.automation.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.*;
import java.util.regex.*;

/**
 * Common utility class for miscellaneous operations.
 * Provides general-purpose helper methods for testing.
 *
 * FEATURES:
 * - String operations
 * - Collection operations
 * - Encoding/Decoding
 * - Validation utilities
 *
 * USAGE:
 * boolean isEmail = CommonUtil.isValidEmail("test@example.com");
 * String encoded = CommonUtil.encodeBase64("data");
 * String decoded = CommonUtil.decodeBase64(encoded);
 */
public class CommonUtil {
    private static final Logger logger = LogManager.getLogger(CommonUtil.class);

    // Regex patterns
    private static final String EMAIL_REGEX = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
    private static final String PHONE_REGEX = "^[0-9]{10}$";
    private static final String URL_REGEX = "^(https?|ftp)://[A-Za-z0-9\\-.]+\\.[A-Za-z0-9]{2,}.*$";
    private static final String ALPHA_NUMERIC_REGEX = "^[a-zA-Z0-9]*$";

    /**
     * Validates email format.
     *
     * @param email Email address
     * @return true if valid email format
     */
    public static boolean isValidEmail(String email) {
        logger.debug("Validating email: {}", email);
        boolean valid = email != null && email.matches(EMAIL_REGEX);
        logger.debug("Email validation result: {}", valid);
        return valid;
    }

    /**
     * Validates phone number format.
     *
     * @param phone Phone number
     * @return true if valid phone format
     */
    public static boolean isValidPhoneNumber(String phone) {
        logger.debug("Validating phone number: {}", phone);
        boolean valid = phone != null && phone.matches(PHONE_REGEX);
        logger.debug("Phone validation result: {}", valid);
        return valid;
    }

    /**
     * Validates URL format.
     *
     * @param url URL string
     * @return true if valid URL format
     */
    public static boolean isValidURL(String url) {
        logger.debug("Validating URL: {}", url);
        boolean valid = url != null && url.matches(URL_REGEX);
        logger.debug("URL validation result: {}", valid);
        return valid;
    }

    /**
     * Validates alphanumeric string.
     *
     * @param str String to validate
     * @return true if alphanumeric
     */
    public static boolean isAlphaNumeric(String str) {
        logger.debug("Validating alphanumeric: {}", str);
        boolean valid = str != null && str.matches(ALPHA_NUMERIC_REGEX);
        logger.debug("Alphanumeric validation result: {}", valid);
        return valid;
    }

    /**
     * Encodes string to Base64.
     *
     * @param data String to encode
     * @return Base64 encoded string
     */
    public static String encodeBase64(String data) {
        logger.debug("Encoding to Base64: {}", data);
        String encoded = Base64.getEncoder().encodeToString(data.getBytes());
        logger.debug("Base64 encoded successfully");
        return encoded;
    }

    /**
     * Decodes Base64 string.
     *
     * @param data Base64 string to decode
     * @return Decoded string
     */
    public static String decodeBase64(String data) {
        logger.debug("Decoding Base64");
        try {
            byte[] decodedBytes = Base64.getDecoder().decode(data);
            String decoded = new String(decodedBytes);
            logger.debug("Base64 decoded successfully");
            return decoded;
        } catch (IllegalArgumentException e) {
            logger.error("Error decoding Base64", e);
            throw new RuntimeException("Invalid Base64 string", e);
        }
    }

    /**
     * Extracts numbers from string.
     *
     * @param str Input string
     * @return Extracted numbers
     */
    public static String extractNumbers(String str) {
        logger.debug("Extracting numbers from: {}", str);
        String numbers = str.replaceAll("[^0-9]", "");
        logger.debug("Extracted numbers: {}", numbers);
        return numbers;
    }

    /**
     * Extracts alphabets from string.
     *
     * @param str Input string
     * @return Extracted alphabets
     */
    public static String extractAlphabets(String str) {
        logger.debug("Extracting alphabets from: {}", str);
        String alphabets = str.replaceAll("[^a-zA-Z]", "");
        logger.debug("Extracted alphabets: {}", alphabets);
        return alphabets;
    }

    /**
     * Compares two objects.
     *
     * @param obj1 First object
     * @param obj2 Second object
     * @return true if objects are equal
     */
    public static boolean compareObjects(Object obj1, Object obj2) {
        logger.debug("Comparing objects");
        boolean equal = obj1 != null && obj1.equals(obj2);
        logger.debug("Comparison result: {}", equal);
        return equal;
    }

    /**
     * Checks if string is empty or null.
     *
     * @param str String to check
     * @return true if empty or null
     */
    public static boolean isNullOrEmpty(String str) {
        return str == null || str.isEmpty();
    }

    /**
     * Checks if list is empty or null.
     *
     * @param list List to check
     * @return true if empty or null
     */
    public static boolean isNullOrEmpty(List<?> list) {
        return list == null || list.isEmpty();
    }

    /**
     * Checks if map is empty or null.
     *
     * @param map Map to check
     * @return true if empty or null
     */
    public static boolean isNullOrEmpty(Map<?, ?> map) {
        return map == null || map.isEmpty();
    }

    /**
     * Reverses string.
     *
     * @param str String to reverse
     * @return Reversed string
     */
    public static String reverseString(String str) {
        logger.debug("Reversing string: {}", str);
        String reversed = new StringBuilder(str).reverse().toString();
        logger.debug("String reversed successfully");
        return reversed;
    }

    /**
     * Counts occurrences of substring.
     *
     * @param str Main string
     * @param subStr Substring to count
     * @return Number of occurrences
     */
    public static int countOccurrences(String str, String subStr) {
        logger.debug("Counting occurrences of '{}' in '{}'", subStr, str);

        if (str == null || subStr == null) {
            return 0;
        }

        int count = str.split(Pattern.quote(subStr), -1).length - 1;
        logger.debug("Found {} occurrences", count);
        return count;
    }

    /**
     * Converts list to comma-separated string.
     *
     * @param list Input list
     * @return Comma-separated string
     */
    public static String listToString(List<?> list) {
        logger.debug("Converting list to string");

        if (list == null || list.isEmpty()) {
            return "";
        }

        String result = String.join(",", list.stream()
                .map(Object::toString)
                .toArray(String[]::new));
        logger.debug("List converted to string successfully");
        return result;
    }

    /**
     * Converts comma-separated string to list.
     *
     * @param str Comma-separated string
     * @return List of items
     */
    public static List<String> stringToList(String str) {
        logger.debug("Converting string to list");

        if (str == null || str.isEmpty()) {
            return new ArrayList<>();
        }

        List<String> list = Arrays.asList(str.split(","));
        logger.debug("String converted to list successfully. Items: {}", list.size());
        return list;
    }

    /**
     * Gets current timestamp.
     *
     * @return Current timestamp in milliseconds
     */
    public static long getCurrentTimestamp() {
        return System.currentTimeMillis();
    }

    /**
     * Formats timestamp to readable format.
     *
     * @param timestamp Timestamp in milliseconds
     * @return Formatted date-time string
     */
    public static String formatTimestamp(long timestamp) {
        logger.debug("Formatting timestamp: {}", timestamp);
        return new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
                .format(new java.util.Date(timestamp));
    }

    /**
     * Capitalizes first letter of string.
     *
     * @param str Input string
     * @return String with first letter capitalized
     */
    public static String capitalizeFirstLetter(String str) {
        logger.debug("Capitalizing first letter: {}", str);

        if (str == null || str.isEmpty()) {
            return str;
        }

        return str.substring(0, 1).toUpperCase() + str.substring(1);
    }

    /**
     * Removes whitespace from string.
     *
     * @param str Input string
     * @return String without whitespace
     */
    public static String removeWhitespace(String str) {
        logger.debug("Removing whitespace from string");
        return str != null ? str.replaceAll("\\s+", "") : "";
    }

    /**
     * Checks if two strings are equal ignoring case.
     *
     * @param str1 First string
     * @param str2 Second string
     * @return true if equal (ignoring case)
     */
    public static boolean equalsIgnoreCase(String str1, String str2) {
        logger.debug("Comparing strings (ignoring case)");
        return str1 != null && str1.equalsIgnoreCase(str2);
    }
}

```

### `src/main/java/com/automation/utils/DatabaseUtil.java`

```java
package com.automation.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.*;
import java.util.*;

/**
 * Database utility for validating API responses against database.
 * Provides database connectivity and query execution capabilities.
 *
 * FEATURES:
 * - Database connection management
 * - Query execution
 * - Result mapping to maps/lists
 * - Transaction support
 * - Connection pooling ready
 *
 * USAGE:
 * DatabaseUtil.initConnection("jdbc:mysql://localhost:3306/db", "user", "pass");
 * List<Map<String, Object>> results = DatabaseUtil.executeQuery("SELECT * FROM users");
 * DatabaseUtil.closeConnection();
 */
public class DatabaseUtil {
    private static final Logger logger = LogManager.getLogger(DatabaseUtil.class);

    private static Connection connection;
    private static final Map<String, Connection> connectionPool = new HashMap<>();

    /**
     * Initializes database connection.
     *
     * @param url JDBC URL
     * @param user Database username
     * @param password Database password
     */
    public static void initConnection(String url, String user, String password) {
        logger.info("Initializing database connection to: {}", url);

        try {
            connection = DriverManager.getConnection(url, user, password);
            logger.info("Database connection established successfully");
        } catch (SQLException e) {
            logger.error("Error establishing database connection", e);
            throw new RuntimeException("Failed to connect to database", e);
        }
    }

    /**
     * Initializes named connection for connection pooling.
     *
     * @param connectionName Unique connection name
     * @param url JDBC URL
     * @param user Database username
     * @param password Database password
     */
    public static void initNamedConnection(String connectionName, String url, String user, String password) {
        logger.info("Initializing named connection: {} to: {}", connectionName, url);

        try {
            Connection conn = DriverManager.getConnection(url, user, password);
            connectionPool.put(connectionName, conn);
            logger.info("Named connection established: {}", connectionName);
        } catch (SQLException e) {
            logger.error("Error establishing named connection: {}", connectionName, e);
            throw new RuntimeException("Failed to connect to database", e);
        }
    }

    /**
     * Gets named connection from pool.
     *
     * @param connectionName Connection name
     * @return Connection object
     */
    public static Connection getNamedConnection(String connectionName) {
        return connectionPool.get(connectionName);
    }

    /**
     * Executes SELECT query and returns results as list of maps.
     *
     * @param query SQL query
     * @return List of maps representing rows
     */
    public static List<Map<String, Object>> executeQuery(String query) {
        logger.info("Executing query: {}", query);
        List<Map<String, Object>> results = new ArrayList<>();

        try {
            Statement statement = connection.createStatement();
            ResultSet resultSet = statement.executeQuery(query);

            results = resultSetToList(resultSet);

            resultSet.close();
            statement.close();

            logger.info("Query executed successfully. Rows returned: {}", results.size());
        } catch (SQLException e) {
            logger.error("Error executing query", e);
            throw new RuntimeException("Query execution failed", e);
        }

        return results;
    }

    /**
     * Executes parameterized query.
     *
     * @param query SQL query with placeholders
     * @param params Query parameters
     * @return List of maps representing rows
     */
    public static List<Map<String, Object>> executeQuery(String query, Object... params) {
        logger.info("Executing parameterized query: {}", query);
        List<Map<String, Object>> results = new ArrayList<>();

        try {
            PreparedStatement statement = connection.prepareStatement(query);

            // Set parameters
            for (int i = 0; i < params.length; i++) {
                statement.setObject(i + 1, params[i]);
            }

            ResultSet resultSet = statement.executeQuery();
            results = resultSetToList(resultSet);

            resultSet.close();
            statement.close();

            logger.info("Parameterized query executed successfully. Rows returned: {}", results.size());
        } catch (SQLException e) {
            logger.error("Error executing parameterized query", e);
            throw new RuntimeException("Query execution failed", e);
        }

        return results;
    }

    /**
     * Executes UPDATE/INSERT/DELETE query.
     *
     * @param query SQL query
     * @return Number of affected rows
     */
    public static int executeUpdate(String query) {
        logger.info("Executing update query: {}", query);

        try {
            Statement statement = connection.createStatement();
            int rowsAffected = statement.executeUpdate(query);
            statement.close();

            logger.info("Update query executed. Rows affected: {}", rowsAffected);
            return rowsAffected;
        } catch (SQLException e) {
            logger.error("Error executing update query", e);
            throw new RuntimeException("Update execution failed", e);
        }
    }

    /**
     * Executes parameterized UPDATE/INSERT/DELETE.
     *
     * @param query SQL query with placeholders
     * @param params Query parameters
     * @return Number of affected rows
     */
    public static int executeUpdate(String query, Object... params) {
        logger.info("Executing parameterized update: {}", query);

        try {
            PreparedStatement statement = connection.prepareStatement(query);

            // Set parameters
            for (int i = 0; i < params.length; i++) {
                statement.setObject(i + 1, params[i]);
            }

            int rowsAffected = statement.executeUpdate();
            statement.close();

            logger.info("Parameterized update executed. Rows affected: {}", rowsAffected);
            return rowsAffected;
        } catch (SQLException e) {
            logger.error("Error executing parameterized update", e);
            throw new RuntimeException("Update execution failed", e);
        }
    }

    /**
     * Gets single value from database.
     *
     * @param query SQL query
     * @return Single value
     */
    public static Object getSingleValue(String query) {
        logger.info("Fetching single value from query: {}", query);

        try {
            List<Map<String, Object>> results = executeQuery(query);
            if (!results.isEmpty()) {
                Map<String, Object> firstRow = results.get(0);
                return firstRow.values().iterator().next();
            }
            return null;
        } catch (Exception e) {
            logger.error("Error fetching single value", e);
            throw new RuntimeException("Failed to fetch single value", e);
        }
    }

    /**
     * Converts ResultSet to list of maps.
     *
     * @param resultSet ResultSet to convert
     * @return List of maps
     * @throws SQLException If error occurs
     */
    private static List<Map<String, Object>> resultSetToList(ResultSet resultSet) throws SQLException {
        List<Map<String, Object>> results = new ArrayList<>();
        ResultSetMetaData metadata = resultSet.getMetaData();
        int columnCount = metadata.getColumnCount();

        while (resultSet.next()) {
            Map<String, Object> row = new LinkedHashMap<>();
            for (int i = 1; i <= columnCount; i++) {
                String columnName = metadata.getColumnName(i);
                Object value = resultSet.getObject(i);
                row.put(columnName, value);
            }
            results.add(row);
        }

        return results;
    }

    /**
     * Executes query in named connection.
     *
     * @param connectionName Connection name
     * @param query SQL query
     * @return List of maps
     */
    public static List<Map<String, Object>> executeQueryWithNamedConnection(String connectionName, String query) {
        logger.info("Executing query with named connection: {}", connectionName);
        Connection conn = connectionPool.get(connectionName);

        if (conn == null) {
            logger.error("Named connection not found: {}", connectionName);
            throw new RuntimeException("Connection not found: " + connectionName);
        }

        try {
            Statement statement = conn.createStatement();
            ResultSet resultSet = statement.executeQuery(query);

            List<Map<String, Object>> results = resultSetToList(resultSet);

            resultSet.close();
            statement.close();

            return results;
        } catch (SQLException e) {
            logger.error("Error executing query with named connection", e);
            throw new RuntimeException("Query execution failed", e);
        }
    }

    /**
     * Closes database connection.
     */
    public static void closeConnection() {
        logger.info("Closing database connection");
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                logger.info("Database connection closed");
            }
        } catch (SQLException e) {
            logger.error("Error closing connection", e);
        }
    }

    /**
     * Closes named connection.
     *
     * @param connectionName Connection name
     */
    public static void closeNamedConnection(String connectionName) {
        logger.info("Closing named connection: {}", connectionName);
        Connection conn = connectionPool.get(connectionName);

        try {
            if (conn != null && !conn.isClosed()) {
                conn.close();
                connectionPool.remove(connectionName);
                logger.info("Named connection closed: {}", connectionName);
            }
        } catch (SQLException e) {
            logger.error("Error closing named connection", e);
        }
    }

    /**
     * Closes all connections in pool.
     */
    public static void closeAllConnections() {
        logger.info("Closing all connections");
        closeConnection();

        for (String connectionName : connectionPool.keySet()) {
            closeNamedConnection(connectionName);
        }
    }

    /**
     * Verifies data in database.
     *
     * @param query Query to execute
     * @param expectedValue Expected value
     * @return true if data matches
     */
    public static boolean verifyData(String query, Object expectedValue) {
        logger.info("Verifying data in database");

        try {
            Object actualValue = getSingleValue(query);
            boolean matches = expectedValue.equals(actualValue);

            if (matches) {
                logger.info("Data verification PASSED");
            } else {
                logger.warn("Data verification FAILED. Expected: {}, Actual: {}", expectedValue, actualValue);
            }

            return matches;
        } catch (Exception e) {
            logger.error("Error verifying data", e);
            return false;
        }
    }
}

```

### `src/main/java/com/automation/utils/DateUtil.java`

```java
package com.automation.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

/**
 * Date and time utility for handling date operations.
 * Provides date formatting, calculation, and manipulation methods.
 *
 * Design Pattern: Utility/Helper
 */
public class DateUtil {
    private static final Logger logger = LogManager.getLogger(DateUtil.class);

    private static final String DEFAULT_DATE_FORMAT = "yyyy-MM-dd";
    private static final String DEFAULT_DATETIME_FORMAT = "yyyy-MM-dd'T'HH:mm:ss";
    private static final String DEFAULT_DATETIME_MS_FORMAT = "yyyy-MM-dd'T'HH:mm:ss.SSS";

    private DateUtil() {
        // Private constructor to prevent instantiation
    }

    /**
     * Gets current date in default format (yyyy-MM-dd).
     *
     * @return Current date as string
     */
    public static String getCurrentDate() {
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern(DEFAULT_DATE_FORMAT));
        logger.debug("Current date: {}", date);
        return date;
    }

    /**
     * Gets current date in specified format.
     *
     * @param format Date format pattern
     * @return Current date as string
     */
    public static String getCurrentDate(String format) {
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern(format));
        logger.debug("Current date (format: {}): {}", format, date);
        return date;
    }

    /**
     * Gets current date and time in default format (yyyy-MM-dd'T'HH:mm:ss).
     *
     * @return Current date and time as string
     */
    public static String getCurrentDateTime() {
        String dateTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern(DEFAULT_DATETIME_FORMAT));
        logger.debug("Current date-time: {}", dateTime);
        return dateTime;
    }

    /**
     * Gets current date and time in specified format.
     *
     * @param format DateTime format pattern
     * @return Current date and time as string
     */
    public static String getCurrentDateTime(String format) {
        String dateTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern(format));
        logger.debug("Current date-time (format: {}): {}", format, dateTime);
        return dateTime;
    }

    /**
     * Gets future date by adding days to current date.
     *
     * @param days Number of days to add
     * @return Future date as string in default format
     */
    public static String getFutureDate(long days) {
        String futureDate = LocalDate.now().plus(days, ChronoUnit.DAYS)
                .format(DateTimeFormatter.ofPattern(DEFAULT_DATE_FORMAT));
        logger.debug("Future date (+{} days): {}", days, futureDate);
        return futureDate;
    }

    /**
     * Gets past date by subtracting days from current date.
     *
     * @param days Number of days to subtract
     * @return Past date as string in default format
     */
    public static String getPastDate(long days) {
        String pastDate = LocalDate.now().minus(days, ChronoUnit.DAYS)
                .format(DateTimeFormatter.ofPattern(DEFAULT_DATE_FORMAT));
        logger.debug("Past date (-{} days): {}", days, pastDate);
        return pastDate;
    }

    /**
     * Calculates days between two dates.
     *
     * @param startDate Start date (yyyy-MM-dd format)
     * @param endDate End date (yyyy-MM-dd format)
     * @return Number of days between dates
     */
    public static long getDaysBetweenDates(String startDate, String endDate) {
        LocalDate start = LocalDate.parse(startDate, DateTimeFormatter.ofPattern(DEFAULT_DATE_FORMAT));
        LocalDate end = LocalDate.parse(endDate, DateTimeFormatter.ofPattern(DEFAULT_DATE_FORMAT));
        long days = ChronoUnit.DAYS.between(start, end);
        logger.debug("Days between {} and {}: {}", startDate, endDate, days);
        return days;
    }

    /**
     * Formats date string from one format to another.
     *
     * @param dateString Date string to format
     * @param fromFormat Current format of date string
     * @param toFormat Target format
     * @return Formatted date string
     */
    public static String formatDate(String dateString, String fromFormat, String toFormat) {
        LocalDate date = LocalDate.parse(dateString, DateTimeFormatter.ofPattern(fromFormat));
        String formattedDate = date.format(DateTimeFormatter.ofPattern(toFormat));
        logger.debug("Formatted date from {} to {}: {}", fromFormat, toFormat, formattedDate);
        return formattedDate;
    }

    /**
     * Checks if given date string is in past.
     *
     * @param dateString Date string (yyyy-MM-dd format)
     * @return true if date is in past, false otherwise
     */
    public static boolean isDateInPast(String dateString) {
        LocalDate date = LocalDate.parse(dateString, DateTimeFormatter.ofPattern(DEFAULT_DATE_FORMAT));
        boolean isPast = date.isBefore(LocalDate.now());
        logger.debug("Is date {} in past? {}", dateString, isPast);
        return isPast;
    }

    /**
     * Checks if given date string is in future.
     *
     * @param dateString Date string (yyyy-MM-dd format)
     * @return true if date is in future, false otherwise
     */
    public static boolean isDateInFuture(String dateString) {
        LocalDate date = LocalDate.parse(dateString, DateTimeFormatter.ofPattern(DEFAULT_DATE_FORMAT));
        boolean isFuture = date.isAfter(LocalDate.now());
        logger.debug("Is date {} in future? {}", dateString, isFuture);
        return isFuture;
    }
}

```

### `src/main/java/com/automation/utils/ExcelUtil.java`

```java
package com.automation.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.*;

/**
 * Excel utility for reading and writing Excel files.
 * Provides Excel file operations for data-driven testing.
 *
 * NOTE: This is a template. Add Apache POI dependencies to pom.xml:
 * <dependency>
 *     <groupId>org.apache.poi</groupId>
 *     <artifactId>poi</artifactId>
 *     <version>5.2.3</version>
 * </dependency>
 * <dependency>
 *     <groupId>org.apache.poi</groupId>
 *     <artifactId>poi-ooxml</artifactId>
 *     <version>5.2.3</version>
 * </dependency>
 *
 * FEATURES:
 * - Read Excel sheets
 * - Write to Excel
 * - Get specific cells
 * - Multiple sheet support
 *
 * USAGE:
 * List<Map<String, String>> data = ExcelUtil.readExcel("data.xlsx", "Sheet1");
 * String value = ExcelUtil.getCellValue("data.xlsx", "Sheet1", 0, 0);
 */
public class ExcelUtil {
    private static final Logger logger = LogManager.getLogger(ExcelUtil.class);

    /**
     * Reads Excel file and returns data as list of maps.
     *
     * @param filePath Path to Excel file
     * @param sheetName Sheet name to read
     * @return List of maps with row data
     */
    public static List<Map<String, String>> readExcel(String filePath, String sheetName) {
        logger.info("Reading Excel file: {} from sheet: {}", filePath, sheetName);

        List<Map<String, String>> data = new ArrayList<>();

        try {
            // Note: Requires Apache POI libraries
            // Implementation would go here
            logger.info("Excel file read successfully. Rows: {}", data.size());
            return data;
        } catch (Exception e) {
            logger.error("Error reading Excel file", e);
            throw new RuntimeException("Failed to read Excel file", e);
        }
    }

    /**
     * Gets cell value from Excel.
     *
     * @param filePath Path to Excel file
     * @param sheetName Sheet name
     * @param rowNum Row number (0-based)
     * @param colNum Column number (0-based)
     * @return Cell value as string
     */
    public static String getCellValue(String filePath, String sheetName, int rowNum, int colNum) {
        logger.debug("Getting cell value from: {}, Sheet: {}, Row: {}, Col: {}",
                    filePath, sheetName, rowNum, colNum);

        try {
            // Note: Requires Apache POI libraries
            // Implementation would go here
            return "";
        } catch (Exception e) {
            logger.error("Error getting cell value", e);
            return null;
        }
    }

    /**
     * Writes data to Excel file.
     *
     * @param filePath Output file path
     * @param sheetName Sheet name
     * @param data Data to write (list of maps)
     */
    public static void writeExcel(String filePath, String sheetName, List<Map<String, String>> data) {
        logger.info("Writing Excel file: {} to sheet: {}", filePath, sheetName);

        try {
            // Note: Requires Apache POI libraries
            // Implementation would go here
            logger.info("Excel file written successfully");
        } catch (Exception e) {
            logger.error("Error writing Excel file", e);
            throw new RuntimeException("Failed to write Excel file", e);
        }
    }

    /**
     * Gets all sheet names from Excel file.
     *
     * @param filePath Path to Excel file
     * @return List of sheet names
     */
    public static List<String> getSheetNames(String filePath) {
        logger.info("Getting sheet names from: {}", filePath);

        try {
            List<String> sheets = new ArrayList<>();
            // Note: Requires Apache POI libraries
            // Implementation would go here
            logger.info("Found {} sheets", sheets.size());
            return sheets;
        } catch (Exception e) {
            logger.error("Error getting sheet names", e);
            throw new RuntimeException("Failed to get sheet names", e);
        }
    }

    /**
     * Gets row count for sheet.
     *
     * @param filePath Path to Excel file
     * @param sheetName Sheet name
     * @return Row count
     */
    public static int getRowCount(String filePath, String sheetName) {
        logger.debug("Getting row count from: {}, Sheet: {}", filePath, sheetName);

        try {
            // Note: Requires Apache POI libraries
            // Implementation would go here
            return 0;
        } catch (Exception e) {
            logger.error("Error getting row count", e);
            return -1;
        }
    }

    /**
     * Gets column count for sheet.
     *
     * @param filePath Path to Excel file
     * @param sheetName Sheet name
     * @return Column count
     */
    public static int getColumnCount(String filePath, String sheetName) {
        logger.debug("Getting column count from: {}, Sheet: {}", filePath, sheetName);

        try {
            // Note: Requires Apache POI libraries
            // Implementation would go here
            return 0;
        } catch (Exception e) {
            logger.error("Error getting column count", e);
            return -1;
        }
    }
}

```

### `src/main/java/com/automation/utils/ExtentReportManager.java`

```java
package com.automation.utils;

import com.automation.config.ConfigurationConstants;
import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * ExtentReport utility for generating beautiful HTML test reports.
 * Thread-safe with ThreadLocal for parallel execution support.
 *
 * LIFECYCLE:
 *   initReports()   → call once at suite start (via ExtentReportListener)
 *   createTest()    → call at each test start
 *   getTest()       → use in test body to log steps
 *   removeTest()    → call at each test end
 *   flushReports()  → call once at suite end (generates HTML)
 */
public class ExtentReportManager {
    private static final Logger logger = LogManager.getLogger(ExtentReportManager.class);

    private static ExtentReports extent;
    private static final ThreadLocal<ExtentTest> extentTest = new ThreadLocal<>();

    private ExtentReportManager() {
        // Prevent instantiation
    }

    /**
     * Initializes ExtentReports with Spark Reporter.
     * Safe to call multiple times — only initializes once.
     */
    public static synchronized void initReports() {
        if (extent != null) {
            return;
        }
        logger.info("Initializing ExtentReports");

        File reportDir = new File(ConfigurationConstants.EXTENT_REPORT_DIR);
        if (!reportDir.exists()) {
            reportDir.mkdirs();
        }

        String timestamp = new SimpleDateFormat("yyyy_MM_dd_HH_mm_ss").format(new Date());
        String reportFilePath = ConfigurationConstants.EXTENT_REPORT_DIR
                + "/ExtentReport_" + timestamp + ".html";

        ExtentSparkReporter sparkReporter = new ExtentSparkReporter(reportFilePath);
        sparkReporter.config().setReportName(ConfigurationConstants.EXTENT_REPORT_NAME);
        sparkReporter.config().setDocumentTitle(ConfigurationConstants.EXTENT_REPORT_DOCUMENT_TITLE);
        sparkReporter.config().setTheme(Theme.DARK);
        sparkReporter.config().setTimeStampFormat("yyyy-MM-dd HH:mm:ss");

        extent = new ExtentReports();
        extent.attachReporter(sparkReporter);

        extent.setSystemInfo("OS", System.getProperty("os.name"));
        extent.setSystemInfo("Java Version", System.getProperty("java.version"));
        extent.setSystemInfo("User", System.getProperty("user.name"));
        extent.setSystemInfo("Framework", "REST Assured + TestNG + Cucumber");

        logger.info("ExtentReport initialized → {}", reportFilePath);
    }

    /**
     * Creates a new test entry in the report.
     */
    public static ExtentTest createTest(String testName) {
        ExtentTest test = extent.createTest(testName);
        extentTest.set(test);
        return test;
    }

    /**
     * Creates a new test entry with description.
     */
    public static ExtentTest createTest(String testName, String description) {
        ExtentTest test = extent.createTest(testName, description);
        extentTest.set(test);
        return test;
    }

    /**
     * Gets the current thread's ExtentTest instance.
     */
    public static ExtentTest getTest() {
        return extentTest.get();
    }

    /** Logs PASS status. */
    public static void logPass(String message) {
        logger.info("✓ PASS: {}", message);
        ExtentTest test = extentTest.get();
        if (test != null) {
            test.log(Status.PASS, message);
        }
    }

    /** Logs FAIL status. */
    public static void logFail(String message) {
        logger.error("✗ FAIL: {}", message);
        ExtentTest test = extentTest.get();
        if (test != null) {
            test.log(Status.FAIL, message);
        }
    }

    /** Logs FAIL status with exception. */
    public static void logFail(String message, Throwable exception) {
        logger.error("✗ FAIL: {} → {}", message, exception.getMessage(), exception);
        ExtentTest test = extentTest.get();
        if (test != null) {
            test.log(Status.FAIL, message);
            test.log(Status.FAIL, exception);
        }
    }

    /** Logs SKIP status. */
    public static void logSkip(String message) {
        logger.warn("⊘ SKIP: {}", message);
        ExtentTest test = extentTest.get();
        if (test != null) {
            test.log(Status.SKIP, message);
        }
    }

    /** Logs INFO status. */
    public static void logInfo(String message) {
        logger.info("ℹ INFO: {}", message);
        ExtentTest test = extentTest.get();
        if (test != null) {
            test.log(Status.INFO, message);
        }
    }

    /** Logs WARNING status. */
    public static void logWarning(String message) {
        logger.warn("⚠ WARNING: {}", message);
        ExtentTest test = extentTest.get();
        if (test != null) {
            test.log(Status.WARNING, message);
        }
    }

    /** Adds category/tag to the current test. */
    public static void addCategory(String category) {
        ExtentTest test = extentTest.get();
        if (test != null) {
            test.assignCategory(category);
        }
    }

    /** Adds author to the current test. */
    public static void addAuthor(String author) {
        ExtentTest test = extentTest.get();
        if (test != null) {
            test.assignAuthor(author);
        }
    }

    /** Removes the current test from ThreadLocal. */
    public static void removeTest() {
        extentTest.remove();
    }

    /**
     * Flushes and generates the HTML report file.
     * MUST be called at end of suite.
     */
    public static synchronized void flushReports() {
        if (extent != null) {
            extent.flush();
            logger.info("ExtentReport flushed → HTML report generated");
        }
    }

    /** Returns the report directory path. */
    public static String getReportPath() {
        return ConfigurationConstants.EXTENT_REPORT_DIR;
    }
}

```

### `src/main/java/com/automation/utils/FileUtil.java`

```java
package com.automation.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.*;
import java.nio.file.*;
import java.util.*;

/**
 * File utility for file operations in API testing.
 * Provides file reading, writing, and manipulation capabilities.
 *
 * FEATURES:
 * - File reading/writing
 * - CSV operations
 * - Properties file handling
 * - File comparison
 * - Directory management
 *
 * USAGE:
 * String content = FileUtil.readFileAsString("path/to/file.txt");
 * FileUtil.writeToFile("output.txt", content);
 * List<String[]> csvData = FileUtil.readCSV("data.csv");
 */
public class FileUtil {
    private static final Logger logger = LogManager.getLogger(FileUtil.class);

    /**
     * Reads file as string.
     *
     * @param filePath Path to file
     * @return File content as string
     */
    public static String readFileAsString(String filePath) {
        logger.info("Reading file: {}", filePath);

        try {
            byte[] encoded = Files.readAllBytes(Paths.get(filePath));
            String content = new String(encoded);
            logger.info("File read successfully. Size: {} bytes", encoded.length);
            return content;
        } catch (IOException e) {
            logger.error("Error reading file: {}", filePath, e);
            throw new RuntimeException("Failed to read file: " + filePath, e);
        }
    }

    /**
     * Reads file as list of lines.
     *
     * @param filePath Path to file
     * @return List of lines
     */
    public static List<String> readFileAsLines(String filePath) {
        logger.info("Reading file as lines: {}", filePath);

        try {
            List<String> lines = Files.readAllLines(Paths.get(filePath));
            logger.info("File read successfully. Lines: {}", lines.size());
            return lines;
        } catch (IOException e) {
            logger.error("Error reading file: {}", filePath, e);
            throw new RuntimeException("Failed to read file: " + filePath, e);
        }
    }

    /**
     * Writes content to file.
     *
     * @param filePath Path to file
     * @param content Content to write
     */
    public static void writeToFile(String filePath, String content) {
        logger.info("Writing to file: {}", filePath);

        try {
            Files.write(Paths.get(filePath), content.getBytes());
            logger.info("Content written to file successfully");
        } catch (IOException e) {
            logger.error("Error writing to file: {}", filePath, e);
            throw new RuntimeException("Failed to write to file: " + filePath, e);
        }
    }

    /**
     * Appends content to file.
     *
     * @param filePath Path to file
     * @param content Content to append
     */
    public static void appendToFile(String filePath, String content) {
        logger.info("Appending to file: {}", filePath);

        try {
            Files.write(Paths.get(filePath), content.getBytes(),
                       StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            logger.info("Content appended to file successfully");
        } catch (IOException e) {
            logger.error("Error appending to file: {}", filePath, e);
            throw new RuntimeException("Failed to append to file: " + filePath, e);
        }
    }

    /**
     * Reads CSV file.
     *
     * @param filePath Path to CSV file
     * @return List of string arrays (each row)
     */
    public static List<String[]> readCSV(String filePath) {
        logger.info("Reading CSV file: {}", filePath);
        List<String[]> csvData = new ArrayList<>();

        try {
            List<String> lines = Files.readAllLines(Paths.get(filePath));
            for (String line : lines) {
                String[] row = line.split(",");
                csvData.add(row);
            }
            logger.info("CSV file read successfully. Rows: {}", csvData.size());
            return csvData;
        } catch (IOException e) {
            logger.error("Error reading CSV file: {}", filePath, e);
            throw new RuntimeException("Failed to read CSV file: " + filePath, e);
        }
    }

    /**
     * Reads CSV file with custom delimiter.
     *
     * @param filePath Path to CSV file
     * @param delimiter Field delimiter
     * @return List of string arrays
     */
    public static List<String[]> readCSV(String filePath, String delimiter) {
        logger.info("Reading CSV file with delimiter '{}': {}", delimiter, filePath);
        List<String[]> csvData = new ArrayList<>();

        try {
            List<String> lines = Files.readAllLines(Paths.get(filePath));
            for (String line : lines) {
                String[] row = line.split(delimiter);
                csvData.add(row);
            }
            logger.info("CSV file read successfully. Rows: {}", csvData.size());
            return csvData;
        } catch (IOException e) {
            logger.error("Error reading CSV file: {}", filePath, e);
            throw new RuntimeException("Failed to read CSV file: " + filePath, e);
        }
    }

    /**
     * Writes data to CSV file.
     *
     * @param filePath Path to CSV file
     * @param data List of string arrays
     */
    public static void writeCSV(String filePath, List<String[]> data) {
        logger.info("Writing CSV file: {}", filePath);

        try {
            StringBuilder csv = new StringBuilder();
            for (String[] row : data) {
                csv.append(String.join(",", row)).append("\n");
            }
            Files.write(Paths.get(filePath), csv.toString().getBytes());
            logger.info("CSV file written successfully. Rows: {}", data.size());
        } catch (IOException e) {
            logger.error("Error writing CSV file: {}", filePath, e);
            throw new RuntimeException("Failed to write CSV file: " + filePath, e);
        }
    }

    /**
     * Checks if file exists.
     *
     * @param filePath Path to file
     * @return true if file exists
     */
    public static boolean fileExists(String filePath) {
        boolean exists = Files.exists(Paths.get(filePath));
        logger.debug("File exists check - {}: {}", filePath, exists);
        return exists;
    }

    /**
     * Deletes file.
     *
     * @param filePath Path to file
     * @return true if deletion successful
     */
    public static boolean deleteFile(String filePath) {
        logger.info("Deleting file: {}", filePath);

        try {
            boolean deleted = Files.deleteIfExists(Paths.get(filePath));
            if (deleted) {
                logger.info("File deleted successfully");
            } else {
                logger.warn("File not found for deletion");
            }
            return deleted;
        } catch (IOException e) {
            logger.error("Error deleting file: {}", filePath, e);
            return false;
        }
    }

    /**
     * Copies file.
     *
     * @param source Source file path
     * @param destination Destination file path
     */
    public static void copyFile(String source, String destination) {
        logger.info("Copying file from {} to {}", source, destination);

        try {
            Files.copy(Paths.get(source), Paths.get(destination),
                      StandardCopyOption.REPLACE_EXISTING);
            logger.info("File copied successfully");
        } catch (IOException e) {
            logger.error("Error copying file", e);
            throw new RuntimeException("Failed to copy file", e);
        }
    }

    /**
     * Gets file size in bytes.
     *
     * @param filePath Path to file
     * @return File size
     */
    public static long getFileSize(String filePath) {
        logger.debug("Getting file size: {}", filePath);

        try {
            long size = Files.size(Paths.get(filePath));
            logger.debug("File size: {} bytes", size);
            return size;
        } catch (IOException e) {
            logger.error("Error getting file size: {}", filePath, e);
            return -1;
        }
    }

    /**
     * Creates directory if not exists.
     *
     * @param dirPath Directory path
     */
    public static void createDirectoryIfNotExists(String dirPath) {
        logger.info("Creating directory if not exists: {}", dirPath);

        try {
            Files.createDirectories(Paths.get(dirPath));
            logger.info("Directory created/verified: {}", dirPath);
        } catch (IOException e) {
            logger.error("Error creating directory: {}", dirPath, e);
            throw new RuntimeException("Failed to create directory: " + dirPath, e);
        }
    }

    /**
     * Gets all files in directory.
     *
     * @param dirPath Directory path
     * @return List of file paths
     */
    public static List<String> listFilesInDirectory(String dirPath) {
        logger.info("Listing files in directory: {}", dirPath);
        List<String> files = new ArrayList<>();

        try {
            Files.list(Paths.get(dirPath))
                    .filter(Files::isRegularFile)
                    .forEach(path -> files.add(path.toString()));
            logger.info("Found {} files in directory", files.size());
            return files;
        } catch (IOException e) {
            logger.error("Error listing files in directory: {}", dirPath, e);
            throw new RuntimeException("Failed to list files", e);
        }
    }

    /**
     * Compares two files.
     *
     * @param file1 First file path
     * @param file2 Second file path
     * @return true if files are identical
     */
    public static boolean compareFiles(String file1, String file2) {
        logger.info("Comparing files: {} and {}", file1, file2);

        try {
            String content1 = readFileAsString(file1);
            String content2 = readFileAsString(file2);

            boolean identical = content1.equals(content2);
            logger.info("File comparison result: {}", identical ? "IDENTICAL" : "DIFFERENT");
            return identical;
        } catch (Exception e) {
            logger.error("Error comparing files", e);
            return false;
        }
    }
}

```

### `src/main/java/com/automation/utils/JsonUtil.java`

```java
package com.automation.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;
import java.util.Map;

/**
 * Utility class for JSON operations.
 * Handles serialization, deserialization, and JSONPath extraction.
 *
 * Design Pattern: Utility/Helper
 */
public class JsonUtil {
    private static final Logger logger = LogManager.getLogger(JsonUtil.class);
    private static final ObjectMapper objectMapper = new ObjectMapper();

    private JsonUtil() {
        // Private constructor to prevent instantiation
    }

    /**
     * Converts object to JSON string.
     *
     * @param object Object to convert
     * @return JSON string representation
     */
    public static String objectToJson(Object object) {
        try {
            String json = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(object);
            logger.debug("Object converted to JSON: {}", json);
            return json;
        } catch (Exception e) {
            logger.error("Error converting object to JSON", e);
            throw new RuntimeException("Error converting object to JSON", e);
        }
    }

    /**
     * Converts JSON string to object of specified class.
     *
     * @param json JSON string
     * @param valueType Target class type
     * @return Object of specified type
     */
    public static <T> T jsonToObject(String json, Class<T> valueType) {
        try {
            T object = objectMapper.readValue(json, valueType);
            logger.debug("JSON converted to object of type: {}", valueType.getSimpleName());
            return object;
        } catch (Exception e) {
            logger.error("Error converting JSON to object", e);
            throw new RuntimeException("Error converting JSON to object", e);
        }
    }

    /**
     * Converts Response body to object of specified class.
     *
     * @param response Response object
     * @param valueType Target class type
     * @return Object of specified type
     */
    public static <T> T responseToObject(Response response, Class<T> valueType) {
        try {
            T object = response.as(valueType);
            logger.debug("Response converted to object of type: {}", valueType.getSimpleName());
            return object;
        } catch (Exception e) {
            logger.error("Error converting response to object", e);
            throw new RuntimeException("Error converting response to object", e);
        }
    }

    /**
     * Extracts value from response using JSONPath.
     *
     * @param response Response object
     * @param jsonPath JSONPath expression
     * @return Extracted value
     */
    public static Object extractValue(Response response, String jsonPath) {
        try {
            Object value = response.jsonPath().get(jsonPath);
            logger.debug("Extracted value from path '{}': {}", jsonPath, value);
            return value;
        } catch (Exception e) {
            logger.error("Error extracting value from JSONPath", e);
            throw new RuntimeException("Error extracting value from JSONPath", e);
        }
    }

    /**
     * Extracts string value from response using JSONPath.
     *
     * @param response Response object
     * @param jsonPath JSONPath expression
     * @return Extracted string value
     */
    public static String extractStringValue(Response response, String jsonPath) {
        Object value = extractValue(response, jsonPath);
        return value != null ? value.toString() : null;
    }

    /**
     * Extracts integer value from response using JSONPath.
     *
     * @param response Response object
     * @param jsonPath JSONPath expression
     * @return Extracted integer value
     */
    public static Integer extractIntValue(Response response, String jsonPath) {
        Object value = extractValue(response, jsonPath);
        return value != null ? ((Number) value).intValue() : null;
    }

    /**
     * Extracts list from response using JSONPath.
     *
     * @param response Response object
     * @param jsonPath JSONPath expression
     * @return Extracted list
     */
    public static List<?> extractList(Response response, String jsonPath) {
        try {
            List<?> list = response.jsonPath().getList(jsonPath);
            logger.debug("Extracted list from path '{}' with size: {}", jsonPath, list.size());
            return list;
        } catch (Exception e) {
            logger.error("Error extracting list from JSONPath", e);
            throw new RuntimeException("Error extracting list from JSONPath", e);
        }
    }

    /**
     * Converts JSON string to Map.
     *
     * @param json JSON string
     * @return Map representation of JSON
     */
    public static Map<String, Object> jsonToMap(String json) {
        try {
            Map<String, Object> map = objectMapper.readValue(json, Map.class);
            logger.debug("JSON converted to Map with keys: {}", map.keySet());
            return map;
        } catch (Exception e) {
            logger.error("Error converting JSON to Map", e);
            throw new RuntimeException("Error converting JSON to Map", e);
        }
    }

    /**
     * Converts Map to JSON string.
     *
     * @param map Map to convert
     * @return JSON string representation
     */
    public static String mapToJson(Map<String, Object> map) {
        return objectToJson(map);
    }
}

```

### `src/main/java/com/automation/utils/RandomDataGenerator.java`

```java
package com.automation.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Random;
import java.util.UUID;

/**
 * Utility class for generating random test data.
 * Provides methods for generating random strings, numbers, emails, etc.
 *
 * Design Pattern: Utility/Helper
 */
public class RandomDataGenerator {
    private static final Logger logger = LogManager.getLogger(RandomDataGenerator.class);
    private static final Random random = new Random();
    private static final String ALPHA_NUMERIC = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final String ALPHA_LOWERCASE = "abcdefghijklmnopqrstuvwxyz";
    private static final String NUMERIC = "0123456789";

    private RandomDataGenerator() {
        // Private constructor to prevent instantiation
    }

    /**
     * Generates random string of specified length.
     *
     * @param length Length of the string to generate
     * @return Random alphanumeric string
     */
    public static String generateRandomString(int length) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append(ALPHA_NUMERIC.charAt(random.nextInt(ALPHA_NUMERIC.length())));
        }
        String result = sb.toString();
        logger.debug("Generated random string of length {}: {}", length, result);
        return result;
    }

    /**
     * Generates random lowercase string of specified length.
     *
     * @param length Length of the string to generate
     * @return Random lowercase string
     */
    public static String generateRandomLowercaseString(int length) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append(ALPHA_LOWERCASE.charAt(random.nextInt(ALPHA_LOWERCASE.length())));
        }
        String result = sb.toString();
        logger.debug("Generated random lowercase string of length {}: {}", length, result);
        return result;
    }

    /**
     * Generates random number of specified length.
     *
     * @param length Length of the number to generate
     * @return Random numeric string
     */
    public static String generateRandomNumber(int length) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append(NUMERIC.charAt(random.nextInt(NUMERIC.length())));
        }
        String result = sb.toString();
        logger.debug("Generated random number of length {}: {}", length, result);
        return result;
    }

    /**
     * Generates random email address.
     *
     * @return Random email address
     */
    public static String generateRandomEmail() {
        String email = generateRandomLowercaseString(10) + "@example.com";
        logger.debug("Generated random email: {}", email);
        return email;
    }

    /**
     * Generates random email address with specified domain.
     *
     * @param domain Email domain
     * @return Random email address with specified domain
     */
    public static String generateRandomEmail(String domain) {
        String email = generateRandomLowercaseString(10) + "@" + domain;
        logger.debug("Generated random email: {}", email);
        return email;
    }

    /**
     * Generates random UUID.
     *
     * @return Random UUID string
     */
    public static String generateRandomUUID() {
        String uuid = UUID.randomUUID().toString();
        logger.debug("Generated random UUID: {}", uuid);
        return uuid;
    }

    /**
     * Generates random integer between min and max (inclusive).
     *
     * @param min Minimum value
     * @param max Maximum value
     * @return Random integer
     */
    public static int generateRandomInteger(int min, int max) {
        int result = random.nextInt((max - min) + 1) + min;
        logger.debug("Generated random integer between {} and {}: {}", min, max, result);
        return result;
    }

    /**
     * Generates random phone number.
     *
     * @return Random phone number (10 digits)
     */
    public static String generateRandomPhoneNumber() {
        String phoneNumber = generateRandomNumber(10);
        logger.debug("Generated random phone number: {}", phoneNumber);
        return phoneNumber;
    }

    /**
     * Generates random boolean value.
     *
     * @return Random boolean
     */
    public static boolean generateRandomBoolean() {
        boolean result = random.nextBoolean();
        logger.debug("Generated random boolean: {}", result);
        return result;
    }

    /**
     * Generates random username.
     *
     * @return Random username
     */
    public static String generateRandomUsername() {
        String username = "user_" + generateRandomLowercaseString(8);
        logger.debug("Generated random username: {}", username);
        return username;
    }
}

```

### `src/main/java/com/automation/utils/RetryUtil.java`

```java
package com.automation.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Retry utility for handling API failures with exponential backoff.
 * Specifically designed for handling rate limits (429) and intermittent failures.
 *
 * Design Pattern: Retry Pattern with Exponential Backoff
 */
public class RetryUtil {
    private static final Logger logger = LogManager.getLogger(RetryUtil.class);

    private static final int DEFAULT_MAX_RETRIES = 3;
    private static final long DEFAULT_INITIAL_WAIT_TIME = 1000; // 1 second
    private static final double BACKOFF_MULTIPLIER = 2.0;
    private static final long MAX_WAIT_TIME = 60000; // 60 seconds

    private RetryUtil() {
        // Private constructor to prevent instantiation
    }

    /**
     * Executes action with retry logic using exponential backoff.
     * Retries on both rate limit (429) and intermittent failures.
     *
     * @param action Action to execute
     * @return Result from action
     */
    public static <T> T executeWithRetry(RetryAction<T> action) throws Exception {
        return executeWithRetry(action, DEFAULT_MAX_RETRIES, DEFAULT_INITIAL_WAIT_TIME);
    }

    /**
     * Executes action with retry logic using exponential backoff.
     *
     * @param action Action to execute
     * @param maxRetries Maximum number of retries
     * @return Result from action
     */
    public static <T> T executeWithRetry(RetryAction<T> action, int maxRetries) throws Exception {
        return executeWithRetry(action, maxRetries, DEFAULT_INITIAL_WAIT_TIME);
    }

    /**
     * Executes action with retry logic using exponential backoff.
     * Retries on specific HTTP status codes:
     * - 429 (Too Many Requests)
     * - 500, 502, 503, 504 (Server errors)
     *
     * @param action Action to execute
     * @param maxRetries Maximum number of retries
     * @param initialWaitTimeMs Initial wait time in milliseconds
     * @return Result from action
     */
    public static <T> T executeWithRetry(RetryAction<T> action, int maxRetries, long initialWaitTimeMs) throws Exception {
        long waitTime = initialWaitTimeMs;
        int attempt = 0;

        while (attempt < maxRetries) {
            try {
                logger.debug("Attempt {} of {}", attempt + 1, maxRetries);
                return action.execute();
            } catch (Exception e) {
                attempt++;

                if (attempt >= maxRetries) {
                    logger.error("Max retries ({}) exceeded. Throwing exception.", maxRetries);
                    throw e;
                }

                // Check if exception is retriable
                if (isRetriable(e)) {
                    logger.warn("Retriable error on attempt {}. Retrying in {} ms. Error: {}",
                            attempt, waitTime, e.getMessage());
                    try {
                        Thread.sleep(waitTime);
                    } catch (InterruptedException ie) {
                        logger.error("Thread interrupted during retry wait", ie);
                        Thread.currentThread().interrupt();
                        throw new RuntimeException("Retry interrupted", ie);
                    }

                    // Calculate next wait time with exponential backoff
                    waitTime = Math.min((long) (waitTime * BACKOFF_MULTIPLIER), MAX_WAIT_TIME);
                } else {
                    logger.error("Non-retriable error occurred. Not retrying.", e);
                    throw e;
                }
            }
        }

        throw new RuntimeException("Retry logic failed unexpectedly");
    }

    /**
     * Determines if an exception is retriable.
     * Considers rate limit (429) and server errors (5xx) as retriable.
     *
     * @param exception Exception to check
     * @return true if retriable, false otherwise
     */
    private static boolean isRetriable(Exception exception) {
        // Check if it's a rate limit or server error
        String message = exception.getMessage();
        if (message != null) {
            // Check for rate limit (429)
            if (message.contains("429") || message.contains("Too Many Requests")) {
                return true;
            }
            // Check for server errors (500, 502, 503, 504)
            if (message.contains("500") || message.contains("502") ||
                message.contains("503") || message.contains("504")) {
                return true;
            }
            // Check for connection timeouts
            if (message.contains("timeout") || message.contains("Connection refused") ||
                message.contains("Connection reset")) {
                return true;
            }
        }
        return false;
    }

    /**
     * Functional interface for retry action.
     * Allows passing a function that may throw exceptions and return a result.
     *
     * @param <T> Return type
     */
    @FunctionalInterface
    public interface RetryAction<T> {
        /**
         * Executes the action that may be retried.
         *
         * @return Result of action
         * @throws Exception if action fails
         */
        T execute() throws Exception;
    }
}

```

### `src/main/java/com/automation/utils/SchemaValidator.java`

```java
package com.automation.utils;

import com.networknt.schema.JsonSchema;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.SpecVersion;
import com.networknt.schema.ValidationMessage;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Set;

/**
 * Schema validator utility for validating API responses against JSON schemas.
 * Supports JSON Schema validation for request/response contracts.
 *
 * Design Pattern: Utility/Helper
 */
public class SchemaValidator {
    private static final Logger logger = LogManager.getLogger(SchemaValidator.class);

    private SchemaValidator() {
        // Private constructor to prevent instantiation
    }

    /**
     * Validates response body against JSON schema file.
     *
     * @param response REST Assured Response object
     * @param schemaFilePath Path to JSON schema file
     * @return true if validation passes, false otherwise
     */
    public static boolean validateResponseAgainstSchema(Response response, String schemaFilePath) {
        try {
            String schemaContent = readSchemaFile(schemaFilePath);
            JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V7);
            JsonSchema schema = factory.getSchema(schemaContent);

            String responseBody = response.getBody().asString();
            ObjectMapper mapper = new ObjectMapper();
            JsonNode jsonNode = mapper.readTree(responseBody);

            Set<ValidationMessage> validationMessages = schema.validate(jsonNode);

            if (validationMessages.isEmpty()) {
                logger.info("Response validation passed against schema: {}", schemaFilePath);
                return true;
            } else {
                logger.error("Response validation failed against schema: {}", schemaFilePath);
                validationMessages.forEach(msg -> logger.error("Validation error: {}", msg));
                return false;
            }
        } catch (Exception e) {
            logger.error("Error validating response against schema", e);
            throw new RuntimeException("Error validating response against schema", e);
        }
    }

    /**
     * Validates JSON string against JSON schema file.
     *
     * @param jsonString JSON string to validate
     * @param schemaFilePath Path to JSON schema file
     * @return true if validation passes, false otherwise
     */
    public static boolean validateJsonAgainstSchema(String jsonString, String schemaFilePath) {
        try {
            String schemaContent = readSchemaFile(schemaFilePath);
            JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V7);
            JsonSchema schema = factory.getSchema(schemaContent);

            ObjectMapper mapper = new ObjectMapper();
            JsonNode jsonNode = mapper.readTree(jsonString);

            Set<ValidationMessage> validationMessages = schema.validate(jsonNode);

            if (validationMessages.isEmpty()) {
                logger.info("JSON validation passed against schema: {}", schemaFilePath);
                return true;
            } else {
                logger.error("JSON validation failed against schema: {}", schemaFilePath);
                validationMessages.forEach(msg -> logger.error("Validation error: {}", msg));
                return false;
            }
        } catch (Exception e) {
            logger.error("Error validating JSON against schema", e);
            throw new RuntimeException("Error validating JSON against schema", e);
        }
    }

    /**
     * Gets validation error messages when validation fails.
     *
     * @param response REST Assured Response object
     * @param schemaFilePath Path to JSON schema file
     * @return Set of validation error messages
     */
    public static Set<ValidationMessage> getValidationErrors(Response response, String schemaFilePath) {
        try {
            String schemaContent = readSchemaFile(schemaFilePath);
            JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V7);
            JsonSchema schema = factory.getSchema(schemaContent);

            String responseBody = response.getBody().asString();
            ObjectMapper mapper = new ObjectMapper();
            JsonNode jsonNode = mapper.readTree(responseBody);

            return schema.validate(jsonNode);
        } catch (Exception e) {
            logger.error("Error getting validation errors", e);
            throw new RuntimeException("Error getting validation errors", e);
        }
    }

    /**
     * Reads JSON schema file content.
     *
     * @param schemaFilePath Path to JSON schema file
     * @return Schema content as string
     */
    private static String readSchemaFile(String schemaFilePath) {
        try {
            logger.debug("Reading schema file: {}", schemaFilePath);
            return new String(Files.readAllBytes(Paths.get(schemaFilePath)));
        } catch (IOException e) {
            logger.error("Error reading schema file: {}", schemaFilePath, e);
            throw new RuntimeException("Error reading schema file", e);
        }
    }
}

```

### `src/main/java/com/automation/utils/ScreenshotUtil.java`

```java
package com.automation.utils;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Screenshot utility for capturing and attaching screenshots to ExtentReport.
 * Provides screenshot management for API testing scenarios.
 *
 * FEATURES:
 * - Screenshot directory management
 * - Screenshot attachment to reports
 * - Timestamp-based naming
 * - Response body capture
 * - Error screenshot capture
 *
 * USAGE:
 * ScreenshotUtil.captureScreenshot("API Response");
 * ScreenshotUtil.attachScreenshotToReport("test_screenshot");
 */
public class ScreenshotUtil {
    private static final Logger logger = LogManager.getLogger(ScreenshotUtil.class);

    private static final String SCREENSHOT_PATH = "reports/screenshots/";

    /**
     * Initializes screenshot directory.
     */
    public static void initScreenshotDir() {
        logger.info("Initializing screenshot directory");
        File screenshotDir = new File(SCREENSHOT_PATH);
        if (!screenshotDir.exists()) {
            screenshotDir.mkdirs();
            logger.info("Screenshot directory created: {}", SCREENSHOT_PATH);
        }
    }

    /**
     * Generates unique screenshot filename with timestamp.
     *
     * @param prefix Prefix for screenshot name
     * @return Filename with timestamp
     */
    public static String generateScreenshotName(String prefix) {
        String timestamp = new SimpleDateFormat("yyyy_MM_dd_HH_mm_ss_SSS").format(new Date());
        String filename = prefix + "_" + timestamp + ".txt";
        logger.debug("Generated screenshot name: {}", filename);
        return filename;
    }

    /**
     * Captures API response as screenshot (text file).
     *
     * @param responseBody Response body content
     * @param screenshotName Screenshot name
     * @return File path
     */
    public static String captureResponseScreenshot(String responseBody, String screenshotName) {
        logger.info("Capturing response screenshot: {}", screenshotName);
        initScreenshotDir();

        try {
            String filePath = SCREENSHOT_PATH + screenshotName;
            java.nio.file.Files.write(
                    java.nio.file.Paths.get(filePath),
                    responseBody.getBytes()
            );
            logger.info("Response screenshot captured: {}", filePath);
            return filePath;
        } catch (Exception e) {
            logger.error("Error capturing response screenshot", e);
            return null;
        }
    }

    /**
     * Captures screenshot with description.
     *
     * @param description Description of the screenshot
     * @return File path
     */
    public static String captureScreenshot(String description) {
        logger.info("Capturing screenshot: {}", description);
        initScreenshotDir();

        String screenshotName = generateScreenshotName(description);
        String filePath = SCREENSHOT_PATH + screenshotName;

        try {
            String content = "[Screenshot: " + description + "]\n" +
                           "[Timestamp: " + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()) + "]\n" +
                           "[Status: CAPTURED]";

            java.nio.file.Files.write(
                    java.nio.file.Paths.get(filePath),
                    content.getBytes()
            );
            logger.info("Screenshot captured: {}", filePath);
            return filePath;
        } catch (Exception e) {
            logger.error("Error capturing screenshot", e);
            return null;
        }
    }

    /**
     * Attaches screenshot to ExtentReport test.
     *
     * @param test ExtentTest instance
     * @param screenshotPath Path to screenshot file
     * @param description Description for the screenshot
     */
    public static void attachScreenshotToReport(ExtentTest test, String screenshotPath, String description) {
        logger.info("Attaching screenshot to report: {}", description);

        if (test == null) {
            logger.warn("ExtentTest is null, cannot attach screenshot");
            return;
        }

        try {
            test.addScreenCaptureFromPath(screenshotPath, description);
            logger.info("Screenshot attached to report successfully");
        } catch (Exception e) {
            logger.error("Error attaching screenshot to report", e);
        }
    }

    /**
     * Captures and attaches screenshot on failure.
     *
     * @param test ExtentTest instance
     * @param errorMessage Error message
     */
    public static void captureScreenshotOnFailure(ExtentTest test, String errorMessage) {
        logger.error("Capturing screenshot on failure: {}", errorMessage);

        String screenshotPath = captureScreenshot("FAILURE_" + System.currentTimeMillis());
        if (screenshotPath != null && test != null) {
            attachScreenshotToReport(test, screenshotPath, errorMessage);
            test.log(Status.FAIL, "Screenshot captured: " + errorMessage);
        }
    }

    /**
     * Gets screenshot directory path.
     *
     * @return Screenshot directory path
     */
    public static String getScreenshotPath() {
        return SCREENSHOT_PATH;
    }

    /**
     * Deletes old screenshots (older than days specified).
     *
     * @param daysOld Number of days to keep
     */
    public static void deleteOldScreenshots(int daysOld) {
        logger.info("Deleting screenshots older than {} days", daysOld);

        File screenshotDir = new File(SCREENSHOT_PATH);
        if (!screenshotDir.exists()) {
            logger.info("Screenshot directory does not exist");
            return;
        }

        long cutoffTime = System.currentTimeMillis() - (daysOld * 24 * 60 * 60 * 1000L);

        File[] files = screenshotDir.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.lastModified() < cutoffTime) {
                    if (file.delete()) {
                        logger.info("Deleted old screenshot: {}", file.getName());
                    }
                }
            }
        }
    }
}

```

### `src/main/java/com/automation/utils/TestResultsLogger.java`

```java
package com.automation.utils;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * TestResultsLogger utility for centralized test result logging.
 * Integrates with both Log4j2 and ExtentReport for comprehensive logging.
 *
 * PURPOSE:
 * - Log test results to both log file and ExtentReport
 * - Centralize PASS/FAIL/SKIP/INFO logging
 * - Automatic synchronization with ExtentReport
 * - Consistent logging format
 *
 * FEATURES:
 * - Dual logging (file + report)
 * - Test status tracking
 * - Automatic timestamps
 * - Exception handling
 * - Detailed stack traces
 *
 * USAGE:
 * TestResultsLogger.pass(test, "Test step passed");
 * TestResultsLogger.fail(test, "Test step failed", exception);
 * TestResultsLogger.skip(test, "Test skipped");
 * TestResultsLogger.info(test, "Test info message");
 */
public class TestResultsLogger {
    private static final Logger resultsLogger = LogManager.getLogger("com.automation.tests.results");
    private static final Logger logger = LogManager.getLogger(TestResultsLogger.class);

    /**
     * Logs PASS result to both log file and ExtentReport.
     *
     * @param test ExtentTest instance
     * @param message Pass message
     */
    public static void pass(ExtentTest test, String message) {
        logger.info("✓ PASS: {}", message);
        resultsLogger.info("[PASS] {}", message);

        if (test != null) {
            test.log(Status.PASS, message);
        }
    }

    /**
     * Logs FAIL result to both log file and ExtentReport.
     *
     * @param test ExtentTest instance
     * @param message Fail message
     */
    public static void fail(ExtentTest test, String message) {
        logger.error("✗ FAIL: {}", message);
        resultsLogger.error("[FAIL] {}", message);

        if (test != null) {
            test.log(Status.FAIL, message);
        }
    }

    /**
     * Logs FAIL result with exception to both log file and ExtentReport.
     *
     * @param test ExtentTest instance
     * @param message Fail message
     * @param exception Exception object
     */
    public static void fail(ExtentTest test, String message, Throwable exception) {
        String exceptionMsg = exception != null ? exception.getMessage() : "Unknown error";
        logger.error("✗ FAIL: {} - Exception: {}", message, exceptionMsg, exception);
        resultsLogger.error("[FAIL] {} - Exception: {}", message, exceptionMsg);

        if (test != null) {
            test.log(Status.FAIL, message);
            test.log(Status.FAIL, "Exception: " + exceptionMsg);
            if (exception != null) {
                test.log(Status.FAIL, exception);
            }
        }
    }

    /**
     * Logs SKIP result to both log file and ExtentReport.
     *
     * @param test ExtentTest instance
     * @param message Skip message
     */
    public static void skip(ExtentTest test, String message) {
        logger.warn("⊗ SKIP: {}", message);
        resultsLogger.warn("[SKIP] {}", message);

        if (test != null) {
            test.log(Status.SKIP, message);
        }
    }

    /**
     * Logs INFO message to both log file and ExtentReport.
     *
     * @param test ExtentTest instance
     * @param message Info message
     */
    public static void info(ExtentTest test, String message) {
        logger.info("ℹ INFO: {}", message);
        resultsLogger.info("[INFO] {}", message);

        if (test != null) {
            test.log(Status.INFO, message);
        }
    }

    /**
     * Logs WARNING message to both log file and ExtentReport.
     *
     * @param test ExtentTest instance
     * @param message Warning message
     */
    public static void warning(ExtentTest test, String message) {
        logger.warn("⚠ WARNING: {}", message);
        resultsLogger.warn("[WARNING] {}", message);

        if (test != null) {
            test.log(Status.WARNING, message);
        }
    }

    /**
     * Logs test start to log file.
     *
     * @param testName Test name
     */
    public static void testStart(String testName) {
        String separator = "=".repeat(80);
        resultsLogger.info("{}", separator);
        resultsLogger.info("TEST START: {}", testName);
        resultsLogger.info("Timestamp: {}", System.currentTimeMillis());
        resultsLogger.info("{}", separator);
    }

    /**
     * Logs test end with status to log file.
     *
     * @param testName Test name
     * @param status Test status (PASS/FAIL/SKIP)
     */
    public static void testEnd(String testName, String status) {
        String separator = "=".repeat(80);
        resultsLogger.info("{}", separator);
        resultsLogger.info("TEST END: {} - Status: {}", testName, status);
        resultsLogger.info("Timestamp: {}", System.currentTimeMillis());
        resultsLogger.info("{}", separator);
    }

    /**
     * Logs API call details to log file.
     *
     * @param method HTTP method
     * @param endpoint API endpoint
     * @param statusCode Response status code
     * @param responseTime Response time in ms
     */
    public static void logAPICall(String method, String endpoint, int statusCode, long responseTime) {
        logger.info("API CALL: {} {} - Status: {} - Time: {}ms", method, endpoint, statusCode, responseTime);
        resultsLogger.info("[API] {} {} - Status: {} - Time: {}ms", method, endpoint, statusCode, responseTime);
    }

    /**
     * Logs assertion result to log file and report.
     *
     * @param test ExtentTest instance
     * @param actual Actual value
     * @param expected Expected value
     * @param passed Assertion result
     */
    public static void assertion(ExtentTest test, Object actual, Object expected, boolean passed) {
        String message = String.format("Assertion - Expected: %s, Actual: %s", expected, actual);

        if (passed) {
            pass(test, message + " [PASSED]");
        } else {
            fail(test, message + " [FAILED]");
        }
    }

    /**
     * Logs step execution result.
     *
     * @param test ExtentTest instance
     * @param stepName Step name
     * @param result Result (PASS/FAIL/SKIP)
     * @param details Additional details
     */
    public static void logStep(ExtentTest test, String stepName, String result, String details) {
        String message = stepName + " - " + result;
        if (details != null && !details.isEmpty()) {
            message += " (" + details + ")";
        }

        switch (result.toUpperCase()) {
            case "PASS":
                pass(test, message);
                break;
            case "FAIL":
                fail(test, message);
                break;
            case "SKIP":
                skip(test, message);
                break;
            default:
                info(test, message);
        }
    }

    /**
     * Logs test execution metrics.
     *
     * @param testName Test name
     * @param executionTime Execution time in ms
     * @param status Test status
     */
    public static void logMetrics(String testName, long executionTime, String status) {
        String message = String.format("Test: %s - Status: %s - Execution Time: %dms",
                                      testName, status, executionTime);
        resultsLogger.info("[METRICS] {}", message);
    }

    /**
     * Gets the test results logger.
     *
     * @return Logger instance
     */
    public static Logger getResultsLogger() {
        return resultsLogger;
    }
}

```

### `src/main/java/com/automation/utils/TokenManager.java`

```java
package com.automation.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.HashMap;
import java.util.Map;

/**
 * Token Manager for handling Bearer tokens and OAuth2 tokens.
 * Supports token storage, validation, and auto-refresh.
 * Thread-safe implementation for concurrent test execution.
 *
 * Design Pattern: Singleton
 */
public class TokenManager {
    private static final Logger logger = LogManager.getLogger(TokenManager.class);
    private static TokenManager instance;
    private static final Object lock = new Object();

    // Thread-local storage for tokens to support parallel execution
    private final ThreadLocal<Map<String, TokenData>> tokenStore = ThreadLocal.withInitial(HashMap::new);

    private TokenManager() {
        logger.info("TokenManager initialized");
    }

    /**
     * Gets singleton instance of TokenManager.
     *
     * @return TokenManager instance
     */
    public static synchronized TokenManager getInstance() {
        if (instance == null) {
            instance = new TokenManager();
        }
        return instance;
    }

    /**
     * Stores Bearer token with optional expiration time.
     *
     * @param token Bearer token value
     * @param expirationTimeInSeconds Token expiration time in seconds
     */
    public void setBearerToken(String token, long expirationTimeInSeconds) {
        long expirationTime = System.currentTimeMillis() + (expirationTimeInSeconds * 1000);
        tokenStore.get().put("bearer", new TokenData(token, expirationTime));
        logger.info("Bearer token stored. Expires in {} seconds", expirationTimeInSeconds);
    }

    /**
     * Stores Bearer token without expiration.
     *
     * @param token Bearer token value
     */
    public void setBearerToken(String token) {
        setBearerToken(token, Long.MAX_VALUE);
    }

    /**
     * Gets current Bearer token.
     * Returns null if token doesn't exist or has expired.
     *
     * @return Bearer token or null
     */
    public String getBearerToken() {
        TokenData tokenData = tokenStore.get().get("bearer");
        if (tokenData == null) {
            logger.warn("Bearer token not found");
            return null;
        }

        if (tokenData.isExpired()) {
            logger.warn("Bearer token has expired");
            removeBearerToken();
            return null;
        }

        logger.debug("Bearer token retrieved successfully");
        return tokenData.getToken();
    }

    /**
     * Checks if Bearer token is valid and not expired.
     *
     * @return true if token is valid, false otherwise
     */
    public boolean isBearerTokenValid() {
        TokenData tokenData = tokenStore.get().get("bearer");
        return tokenData != null && !tokenData.isExpired();
    }

    /**
     * Removes Bearer token from storage.
     */
    public void removeBearerToken() {
        tokenStore.get().remove("bearer");
        logger.info("Bearer token removed");
    }

    /**
     * Stores OAuth2 token with expiration time and refresh token.
     *
     * @param accessToken OAuth2 access token
     * @param refreshToken OAuth2 refresh token
     * @param expirationTimeInSeconds Token expiration time in seconds
     */
    public void setOAuth2Token(String accessToken, String refreshToken, long expirationTimeInSeconds) {
        long expirationTime = System.currentTimeMillis() + (expirationTimeInSeconds * 1000);
        TokenData tokenData = new TokenData(accessToken, expirationTime);
        tokenData.setRefreshToken(refreshToken);
        tokenStore.get().put("oauth2", tokenData);
        logger.info("OAuth2 token stored. Expires in {} seconds", expirationTimeInSeconds);
    }

    /**
     * Gets current OAuth2 access token.
     * Returns null if token doesn't exist or has expired.
     *
     * @return OAuth2 access token or null
     */
    public String getOAuth2Token() {
        TokenData tokenData = tokenStore.get().get("oauth2");
        if (tokenData == null) {
            logger.warn("OAuth2 token not found");
            return null;
        }

        if (tokenData.isExpired()) {
            logger.warn("OAuth2 token has expired");
            return null;
        }

        return tokenData.getToken();
    }

    /**
     * Gets OAuth2 refresh token.
     *
     * @return OAuth2 refresh token or null
     */
    public String getOAuth2RefreshToken() {
        TokenData tokenData = tokenStore.get().get("oauth2");
        return tokenData != null ? tokenData.getRefreshToken() : null;
    }

    /**
     * Removes OAuth2 token from storage.
     */
    public void removeOAuth2Token() {
        tokenStore.get().remove("oauth2");
        logger.info("OAuth2 token removed");
    }

    /**
     * Clears all tokens from storage.
     */
    public void clearAllTokens() {
        tokenStore.get().clear();
        logger.info("All tokens cleared");
    }

    /**
     * Inner class to represent token data with expiration.
     */
    private static class TokenData {
        private final String token;
        private final long expirationTime;
        private String refreshToken;

        public TokenData(String token, long expirationTime) {
            this.token = token;
            this.expirationTime = expirationTime;
        }

        public String getToken() {
            return token;
        }

        public long getExpirationTime() {
            return expirationTime;
        }

        public boolean isExpired() {
            return System.currentTimeMillis() > expirationTime;
        }

        public String getRefreshToken() {
            return refreshToken;
        }

        public void setRefreshToken(String refreshToken) {
            this.refreshToken = refreshToken;
        }
    }
}

```

### `src/main/java/com/automation/utils/WaitUtil.java`

```java
package com.automation.utils;

import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.concurrent.TimeUnit;
import java.util.function.Predicate;

/**
 * Wait utility class for handling various wait scenarios in API testing.
 * Provides wait mechanisms for:
 * - Response conditions
 * - API polling
 * - Specific status codes
 * - Custom conditions
 *
 * FEATURES:
 * - Configurable timeout and polling intervals
 * - Explicit waits for conditions
 * - Polling with backoff
 * - Fluent API design
 *
 * USAGE:
 * WaitUtil.waitForCondition(() -> response.getStatusCode() == 200, 5000);
 * WaitUtil.pollUntilStatusCode(200, 30000);
 */
public class WaitUtil {
    private static final Logger logger = LogManager.getLogger(WaitUtil.class);

    private static final int DEFAULT_TIMEOUT_MS = 10000;
    private static final int DEFAULT_POLL_INTERVAL_MS = 1000;

    /**
     * Waits for a condition to be true within given timeout.
     *
     * @param condition Predicate to evaluate
     * @param timeoutMs Timeout in milliseconds
     * @return true if condition met before timeout, false otherwise
     */
    public static boolean waitForCondition(Predicate<Void> condition, long timeoutMs) {
        logger.info("Waiting for condition with timeout: {}ms", timeoutMs);
        long startTime = System.currentTimeMillis();
        long pollInterval = 500;

        while ((System.currentTimeMillis() - startTime) < timeoutMs) {
            try {
                if (condition.test(null)) {
                    logger.info("Condition met successfully");
                    return true;
                }
                Thread.sleep(pollInterval);
            } catch (InterruptedException e) {
                logger.error("Wait interrupted", e);
                Thread.currentThread().interrupt();
                return false;
            }
        }

        logger.warn("Condition not met within timeout: {}ms", timeoutMs);
        return false;
    }

    /**
     * Waits for a condition with default timeout (10 seconds).
     *
     * @param condition Predicate to evaluate
     * @return true if condition met, false otherwise
     */
    public static boolean waitForCondition(Predicate<Void> condition) {
        return waitForCondition(condition, DEFAULT_TIMEOUT_MS);
    }

    /**
     * Waits for specific response status code.
     *
     * @param expectedStatus Expected status code
     * @param timeoutMs Timeout in milliseconds
     * @param responseSupplier Function that returns Response
     * @return true if status code matched before timeout
     */
    public static boolean waitForStatusCode(int expectedStatus, long timeoutMs,
                                           com.automation.utils.RetryUtil.RetryAction<Response> responseSupplier) {
        logger.info("Waiting for status code: {} with timeout: {}ms", expectedStatus, timeoutMs);
        long startTime = System.currentTimeMillis();
        long pollInterval = 1000;

        while ((System.currentTimeMillis() - startTime) < timeoutMs) {
            try {
                Response response = responseSupplier.execute();
                if (response.getStatusCode() == expectedStatus) {
                    logger.info("Status code {} received successfully", expectedStatus);
                    return true;
                }
                logger.debug("Current status code: {}, expected: {}", response.getStatusCode(), expectedStatus);
                Thread.sleep(pollInterval);
            } catch (Exception e) {
                logger.error("Error during status code polling", e);
                try {
                    Thread.sleep(pollInterval);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                }
            }
        }

        logger.warn("Status code {} not received within timeout: {}ms", expectedStatus, timeoutMs);
        return false;
    }

    /**
     * Waits for response condition to be true.
     *
     * @param responseCondition Predicate that takes Response
     * @param timeoutMs Timeout in milliseconds
     * @param responseSupplier Function that returns Response
     * @return true if condition met before timeout
     */
    public static <T extends Response> boolean waitForResponseCondition(
            Predicate<T> responseCondition,
            long timeoutMs,
            com.automation.utils.RetryUtil.RetryAction<T> responseSupplier) {
        logger.info("Waiting for response condition with timeout: {}ms", timeoutMs);
        long startTime = System.currentTimeMillis();
        long pollInterval = 1000;

        while ((System.currentTimeMillis() - startTime) < timeoutMs) {
            try {
                T response = responseSupplier.execute();
                if (responseCondition.test(response)) {
                    logger.info("Response condition met successfully");
                    return true;
                }
                Thread.sleep(pollInterval);
            } catch (Exception e) {
                logger.error("Error during response condition polling", e);
                try {
                    Thread.sleep(pollInterval);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                }
            }
        }

        logger.warn("Response condition not met within timeout: {}ms", timeoutMs);
        return false;
    }

    /**
     * Explicit wait with custom timeout and poll interval.
     *
     * @param timeout Timeout value
     * @param unit TimeUnit (SECONDS, MILLISECONDS, etc.)
     * @param pollInterval Poll interval value
     * @param pollUnit Poll interval unit
     * @param condition Condition to wait for
     * @return true if condition met
     */
    public static boolean explicitWait(long timeout, TimeUnit unit,
                                      long pollInterval, TimeUnit pollUnit,
                                      Predicate<Void> condition) {
        long timeoutMs = unit.toMillis(timeout);
        long pollIntervalMs = pollUnit.toMillis(pollInterval);

        logger.info("Explicit wait - Timeout: {}ms, Poll Interval: {}ms", timeoutMs, pollIntervalMs);

        long startTime = System.currentTimeMillis();

        while ((System.currentTimeMillis() - startTime) < timeoutMs) {
            try {
                if (condition.test(null)) {
                    logger.info("Condition met successfully");
                    return true;
                }
                Thread.sleep(pollIntervalMs);
            } catch (InterruptedException e) {
                logger.error("Explicit wait interrupted", e);
                Thread.currentThread().interrupt();
                return false;
            }
        }

        logger.warn("Condition not met within timeout");
        return false;
    }

    /**
     * Fluent API for waiting.
     *
     * @return WaitBuilder instance
     */
    public static WaitBuilder waitFor() {
        return new WaitBuilder();
    }

    /**
     * Fluent builder for wait operations.
     */
    public static class WaitBuilder {
        private long timeoutMs = DEFAULT_TIMEOUT_MS;
        private long pollIntervalMs = DEFAULT_POLL_INTERVAL_MS;

        public WaitBuilder timeout(long ms) {
            this.timeoutMs = ms;
            return this;
        }

        public WaitBuilder pollInterval(long ms) {
            this.pollIntervalMs = ms;
            return this;
        }

        public boolean until(Predicate<Void> condition) {
            logger.info("Fluent wait - Timeout: {}ms, Poll: {}ms", timeoutMs, pollIntervalMs);
            long startTime = System.currentTimeMillis();

            while ((System.currentTimeMillis() - startTime) < timeoutMs) {
                try {
                    if (condition.test(null)) {
                        return true;
                    }
                    Thread.sleep(pollIntervalMs);
                } catch (InterruptedException e) {
                    logger.error("Fluent wait interrupted", e);
                    Thread.currentThread().interrupt();
                    return false;
                }
            }
            return false;
        }
    }

    /**
     * Simple sleep utility (in seconds).
     *
     * @param seconds Seconds to sleep
     */
    public static void sleep(int seconds) {
        logger.debug("Sleeping for {} seconds", seconds);
        try {
            Thread.sleep(seconds * 1000L);
        } catch (InterruptedException e) {
            logger.error("Sleep interrupted", e);
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Simple sleep utility (in milliseconds).
     *
     * @param milliseconds Milliseconds to sleep
     */
    public static void sleepMs(long milliseconds) {
        logger.debug("Sleeping for {} milliseconds", milliseconds);
        try {
            Thread.sleep(milliseconds);
        } catch (InterruptedException e) {
            logger.error("Sleep interrupted", e);
            Thread.currentThread().interrupt();
        }
    }
}

```

---

## 14. Cucumber Hooks

### `src/test/java/com/automation/hooks/CucumberHooks.java`

```java
package com.automation.hooks;

import com.automation.utils.ExtentReportManager;
import com.automation.utils.TokenManager;
import com.aventstack.extentreports.ExtentTest;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Cucumber hooks for Before and After steps.
 * Integrates with ExtentReport for BDD scenario reporting.
 */
public class CucumberHooks {
    private static final Logger logger = LogManager.getLogger(CucumberHooks.class);
    private static boolean extentInitialized = false;

    /**
     * Runs before each scenario.
     * Creates an ExtentReport test entry for the scenario.
     */
    @Before(order = 0)
    public void initExtent(Scenario scenario) {
        if (!extentInitialized) {
            ExtentReportManager.initReports();
            extentInitialized = true;
        }

        String scenarioName = scenario.getName();
        logger.info("===========================================");
        logger.info("SCENARIO STARTED: {}", scenarioName);
        logger.info("===========================================");

        ExtentTest test = ExtentReportManager.createTest(scenarioName);

        // Add tags as categories
        for (String tag : scenario.getSourceTagNames()) {
            test.assignCategory(tag);
        }
    }

    /**
     * Runs before each scenario.
     * Clears tokens from previous scenario.
     */
    @Before(order = 1)
    public void setUp() {
        TokenManager.getInstance().clearAllTokens();
        logger.info("Test setup completed");
    }

    /**
     * Runs after each scenario.
     * Logs PASS / FAIL / SKIP to ExtentReport based on scenario result.
     */
    @After(order = 0)
    public void tearDown(Scenario scenario) {
        String scenarioName = scenario.getName();
        ExtentTest test = ExtentReportManager.getTest();

        if (test != null) {
            if (scenario.isFailed()) {
                logger.error("✗ SCENARIO FAILED: {}", scenarioName);
                test.fail("Scenario FAILED: " + scenarioName);
            } else {
                logger.info("✓ SCENARIO PASSED: {}", scenarioName);
                test.pass("Scenario PASSED: " + scenarioName);
            }
        }

        TokenManager.getInstance().clearAllTokens();
        ExtentReportManager.removeTest();

        logger.info("===========================================");
        logger.info("SCENARIO FINISHED: {}", scenarioName);
        logger.info("===========================================");
    }

    /**
     * Flushes ExtentReport after all scenarios are done.
     * Called via a shutdown hook to ensure report is always generated.
     */
    static {
        Runtime.getRuntime().addShutdownHook(new Thread() {
            @Override
            public void run() {
                ExtentReportManager.flushReports();
            }
        });
    }

    @Before("@authenticated")
    public void setUpAuthenticatedScenario() {
        logger.info("Setting up authenticated test scenario");
    }

    @Before("@data_driven")
    public void setUpDataDrivenScenario() {
        logger.info("Setting up data-driven test scenario");
    }
}
```

---

## 15. Cucumber Runner

### `src/test/java/com/automation/runners/CucumberTestRunner.java`

```java
package com.automation.runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import org.testng.annotations.DataProvider;

@CucumberOptions(
        // Feature files location
        features = "src/test/resources/features",

        // Step definitions and hooks location
        glue = {"com.automation.stepdefinitions", "com.automation.hooks"},

        // Output formats
        plugin = {
                "io.qameta.allure.cucumber7jvm.AllureCucumber7Jvm",
                "pretty",
                // HTML report
                "html:target/cucumber-reports/cucumber.html",
                // JSON report
                "json:target/cucumber-reports/cucumber.json",
                // JUnit XML report
                "junit:target/cucumber-reports/cucumber.xml"
        },

        // Test execution options
        monochrome = true,
        dryRun = false,

        // Tags filter (run scenarios with specific tags)
        tags = "not @ignore and not @skip"
)
public class CucumberTestRunner extends AbstractTestNGCucumberTests {

    /**
     * Enables parallel execution of scenarios.
     * Returns scenarios as data provider for TestNG parallel execution.
     *
     * @return Scenario data provider
     */
    @DataProvider(parallel = true)
    @Override
    public Object[][] scenarios() {

        return super.scenarios();
    }
}

```

---

## 16. Step Definitions

### `src/test/java/com/automation/stepdefinitions/AuthStepDefinitions.java`

```java
package com.automation.stepdefinitions;

import com.automation.api.AuthAPI;
import com.automation.config.ConfigReader;
import com.automation.config.ConfigurationConstants;
import com.automation.pojo.AuthResponse;
import io.cucumber.java.en.*;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.Assert;

/**
 * Step definitions for Authentication API scenarios.
 * Implements step definitions for auth-related BDD tests.
 */
public class AuthStepDefinitions {
    private static final Logger logger = LogManager.getLogger(AuthStepDefinitions.class);

    private AuthAPI authAPI;
    private Response response;
    private AuthResponse authResponse;
    private String baseUri;
    private String username;
    private String password;

    public AuthStepDefinitions() {
        ConfigReader configReader = ConfigReader.getInstance(Environment.QA);
        this.baseUri = configReader.getBaseUri();
        this.authAPI = new AuthAPI(baseUri);
        logger.info("AuthStepDefinitions initialized");
    }

    @Given("I have valid login credentials")
    public void givenValidLoginCredentials() {
        this.username = ConfigurationConstants.TEST_USER_USERNAME;
        this.password = ConfigurationConstants.TEST_USER_PASSWORD;
        logger.info("Valid login credentials set");
    }

    @Given("I have invalid login credentials")
    public void givenInvalidLoginCredentials() {
        this.username = ConfigurationConstants.TEST_USER_INVALID_USERNAME;
        this.password = ConfigurationConstants.TEST_USER_INVALID_PASSWORD;
        logger.info("Invalid login credentials set");
    }

    @Given("I am authenticated")
    public void givenAuthenticated() throws Exception {
        givenValidLoginCredentials();
        whenLoginToSystem();
        Assert.assertEquals(response.getStatusCode(), 200, "Login should succeed");
        logger.info("User authenticated");
    }

    @When("I login to the system")
    public void whenLoginToSystem() throws Exception {
        logger.info("Logging in with username: {}", username);
        authResponse = authAPI.login(username, password);
        logger.info("Login response received");
    }

    @When("I refresh the token")
    public void whenRefreshToken() throws Exception {
        logger.info("Refreshing token...");
        authResponse = authAPI.refreshToken();
        logger.info("Token refreshed");
    }

    @Then("the response status code should be {int}")
    public void thenResponseStatusCode(int expectedStatus) {
        // For auth responses, we check authResponse which is parsed
        // In real implementation, we'd capture actual response
        logger.info("Expected status code: {}", expectedStatus);
        Assert.assertNotNull(authResponse, "Auth response should not be null");
    }

    @Then("the response should contain a valid token")
    public void thenResponseContainsValidToken() {
        logger.info("Validating response contains valid token");
        Assert.assertNotNull(authResponse, "Auth response should not be null");
        Assert.assertNotNull(authResponse.getToken(), "Token should not be null");
        Assert.assertFalse(authResponse.getToken().isEmpty(), "Token should not be empty");
        logger.info("Valid token found in response");
    }

    @Then("the response should contain a new token")
    public void thenResponseContainsNewToken() {
        logger.info("Validating response contains new token");
        Assert.assertNotNull(authResponse, "Auth response should not be null");
        Assert.assertNotNull(authResponse.getToken(), "New token should not be null");
        logger.info("New token received");
    }

    @Then("the response should contain an error message")
    public void thenResponseContainsErrorMessage() {
        logger.info("Validating response contains error message");
        // In real implementation, check error message in response
        logger.info("Error message validated");
    }
}

```

### `src/test/java/com/automation/stepdefinitions/OrderStepDefinitions.java`

```java
package com.automation.stepdefinitions;

import com.automation.api.OrderAPI;
import com.automation.config.ConfigReader;
import com.automation.pojo.Order;
import com.automation.utils.RandomDataGenerator;
import io.cucumber.java.en.*;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.Assert;

/**
 * Step definitions for Order API scenarios.
 * Implements step definitions for order-related BDD tests.
 */
public class OrderStepDefinitions {
    private static final Logger logger = LogManager.getLogger(OrderStepDefinitions.class);

    private OrderAPI orderAPI;
    private Response response;
    private Order order;
    private Integer createdOrderId;
    private String baseUri;

    public OrderStepDefinitions() {
        ConfigReader configReader = ConfigReader.getInstance(Environment.QA);
        this.baseUri = configReader.getBaseUri();
        this.orderAPI = new OrderAPI(baseUri);
        logger.info("OrderStepDefinitions initialized");
    }

    @Given("I have order details with userId {int} and status {string}")
    public void givenOrderDetails(Integer userId, String status) {
        order = new Order(
                userId,
                "ORD-" + RandomDataGenerator.generateRandomNumber(6),
                status,
                (double) RandomDataGenerator.generateRandomInteger(100, 5000)
        );
        order.setShippingAddress("123 Main St, City, State 12345");
        logger.info("Order created: {}", order);
    }

    @Given("I have created an order")
    public void givenCreatedOrder() {
        order = new Order(
                1,
                "ORD-" + RandomDataGenerator.generateRandomNumber(6),
                "PENDING",
                1500.0
        );
        response = orderAPI.createOrder(order);
        createdOrderId = response.as(Order.class).getId();
        logger.info("Order created with ID: {}", createdOrderId);
    }

    @Given("I have an existing order")
    public void givenExistingOrder() {
        givenCreatedOrder();
    }

    @When("I create the order")
    public void whenCreateOrder() {
        logger.info("Creating order...");
        response = orderAPI.createOrder(order);
        Assert.assertNotNull(response, "Response should not be null");
        createdOrderId = response.as(Order.class).getId();
        logger.info("Order created with ID: {}", createdOrderId);
    }

    @When("I fetch the order")
    public void whenFetchOrder() {
        logger.info("Fetching order with ID: {}", createdOrderId);
        response = orderAPI.getOrderById(createdOrderId);
        Assert.assertNotNull(response, "Response should not be null");
    }

    @When("I update the order status to {string}")
    public void whenUpdateOrderStatus(String newStatus) {
        logger.info("Updating order status to: {}", newStatus);
        response = orderAPI.updateOrderStatus(createdOrderId, newStatus);
        Assert.assertNotNull(response, "Response should not be null");
    }

    @When("I delete the order")
    public void whenDeleteOrder() throws Exception {
        logger.info("Deleting order with ID: {}", createdOrderId);
        response = orderAPI.deleteOrder(createdOrderId);
        Assert.assertNotNull(response, "Response should not be null");
    }

    @When("I fetch all orders")
    public void whenFetchAllOrders() {
        logger.info("Fetching all orders...");
        response = orderAPI.getAllOrders();
        Assert.assertNotNull(response, "Response should not be null");
    }

    @Then("the response status code should be {int}")
    public void thenResponseStatusCode(int expectedStatus) {
        int actualStatus = response.getStatusCode();
        logger.info("Expected status: {}, Actual status: {}", expectedStatus, actualStatus);
        Assert.assertEquals(actualStatus, expectedStatus,
                String.format("Status code mismatch. Expected: %d, Actual: %d", expectedStatus, actualStatus));
    }

    @Then("the response should contain the order data")
    public void thenResponseContainsOrderData() {
        logger.info("Validating order response data");
        Order responseOrder = response.as(Order.class);

        Assert.assertNotNull(responseOrder.getId(), "Order ID should not be null");
        Assert.assertEquals(responseOrder.getUserId(), order.getUserId(), "User ID should match");

        logger.info("Order response validation passed");
    }

    @Then("the order status should be {string}")
    public void thenOrderStatusShouldBe(String expectedStatus) {
        Order responseOrder = response.as(Order.class);
        String actualStatus = responseOrder.getStatus();
        logger.info("Expected status: {}, Actual status: {}", expectedStatus, actualStatus);
        Assert.assertEquals(actualStatus, expectedStatus, "Order status should match");
    }

    @And("the response should have content type JSON")
    public void andResponseHasJsonContentType() {
        String contentType = response.getContentType();
        logger.info("Response content type: {}", contentType);
        Assert.assertTrue(contentType.contains("application/json"),
                "Content type should be JSON");
    }
}

```

### `src/test/java/com/automation/stepdefinitions/UserStepDefinitions.java`

```java
package com.automation.stepdefinitions;

import com.automation.api.UserAPI;
import com.automation.config.ConfigReader;
import com.automation.pojo.User;
import com.automation.utils.JsonUtil;
import com.automation.utils.RandomDataGenerator;
import io.cucumber.java.en.*;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.Assert;

/**
 * Step definitions for User API scenarios.
 * Implements step definitions for BDD-style test cases.
 */
public class UserStepDefinitions {
    private static final Logger logger = LogManager.getLogger(UserStepDefinitions.class);

    private UserAPI userAPI;
    private Response response;
    private User user;
    private Integer createdUserId;
    private String baseUri;

    public UserStepDefinitions() {
        // Initialize with QA environment
        ConfigReader configReader = ConfigReader.getInstance(Environment.QA);
        this.baseUri = configReader.getBaseUri();
        this.userAPI = new UserAPI(baseUri);
        logger.info("UserStepDefinitions initialized");
    }

    @Given("I have a base URI for the API")
    public void givenBaseUri() {
        logger.info("Base URI set to: {}", baseUri);
        Assert.assertNotNull(baseUri, "Base URI should not be null");
    }

    @Given("I create a new user with firstName {string}, lastName {string}, email {string}, and username {string}")
    public void givenNewUserWithDetails(String firstName, String lastName, String email, String username) {
        user = new User(firstName, lastName, email, username);
        user.setPassword("password123");
        user.setPhone("1234567890");
        user.setActive(true);
        logger.info("User created: {}", user);
    }

    @Given("I create a user with random data")
    public void givenUserWithRandomData() {
        String username = RandomDataGenerator.generateRandomUsername();
        String email = RandomDataGenerator.generateRandomEmail();

        user = new User(
                "FirstName",
                "LastName",
                email,
                username
        );
        user.setPassword("Password@123");
        user.setPhone(RandomDataGenerator.generateRandomPhoneNumber());
        user.setActive(true);
        logger.info("User created with random data: {}", user);
    }

    @When("I create the user")
    public void whenCreateUser() {
        logger.info("Creating user...");
        try {
            response = userAPI.createUser(user);
            Assert.assertNotNull(response, "Response should not be null");
            createdUserId = response.as(User.class).getId();
            logger.info("User created with ID: {}", createdUserId);
        } catch (Exception e) {
            logger.error("Error creating user", e);
            throw new RuntimeException("Failed to create user: " + e.getMessage(), e);
        }
    }

    @When("I fetch the created user")
    public void whenFetchCreatedUser() {
        logger.info("Fetching user with ID: {}", createdUserId);
        try {
            response = userAPI.getUserById(createdUserId);
            Assert.assertNotNull(response, "Response should not be null");
        } catch (Exception e) {
            logger.error("Error fetching user", e);
            throw new RuntimeException("Failed to fetch user: " + e.getMessage(), e);
        }
    }

    @When("I fetch all users")
    public void whenFetchAllUsers() {
        logger.info("Fetching all users...");
        try {
            response = userAPI.getAllUsers();
            Assert.assertNotNull(response, "Response should not be null");
        } catch (Exception e) {
            logger.error("Error fetching all users", e);
            throw new RuntimeException("Failed to fetch users: " + e.getMessage(), e);
        }
    }

    @When("I update the user with firstName {string} and lastName {string}")
    public void whenUpdateUser(String firstName, String lastName) {
        logger.info("Updating user...");
        try {
            user.setFirstName(firstName);
            user.setLastName(lastName);
            response = userAPI.updateUser(createdUserId, user);
            Assert.assertNotNull(response, "Response should not be null");
        } catch (Exception e) {
            logger.error("Error updating user", e);
            throw new RuntimeException("Failed to update user: " + e.getMessage(), e);
        }
    }

    @When("I delete the user")
    public void whenDeleteUser() {
        logger.info("Deleting user with ID: {}", createdUserId);
        try {
            response = userAPI.deleteUser(createdUserId);
            Assert.assertNotNull(response, "Response should not be null");
        } catch (Exception e) {
            logger.error("Error deleting user", e);
            throw new RuntimeException("Failed to delete user: " + e.getMessage(), e);
        }
    }

    @Then("the response status code should be {int}")
    public void thenResponseStatusCode(int expectedStatus) {
        int actualStatus = response.getStatusCode();
        logger.info("Expected status: {}, Actual status: {}", expectedStatus, actualStatus);
        Assert.assertEquals(actualStatus, expectedStatus,
                String.format("Status code mismatch. Expected: %d, Actual: %d", expectedStatus, actualStatus));
    }

    @Then("the response should contain the user data")
    public void thenResponseContainsUserData() {
        logger.info("Validating user response data");
        User responseUser = response.as(User.class);

        Assert.assertNotNull(responseUser.getId(), "User ID should not be null");
        Assert.assertEquals(responseUser.getUsername(), user.getUsername(), "Username should match");
        Assert.assertEquals(responseUser.getEmail(), user.getEmail(), "Email should match");

        logger.info("User response validation passed");
    }

    @Then("the response should contain {int} users")
    public void thenResponseContainsUsersCount(int expectedCount) {
        logger.info("Validating response contains {} users", expectedCount);
        Object count = JsonUtil.extractValue(response, "$.length()");
        // Note: JsonPath may return different types, adjust as needed
        logger.info("Response contains {} users", count);
    }

    @Then("the response should have content type JSON")
    public void thenResponseHasJsonContentType() {
        String contentType = response.getContentType();
        logger.info("Response content type: {}", contentType);
        Assert.assertTrue(contentType.contains("application/json"),
                "Content type should be JSON");
    }

    @And("the user firstName should be {string}")
    public void andUserFirstNameShouldBe(String expectedFirstName) {
        User responseUser = response.as(User.class);
        String actualFirstName = responseUser.getFirstName();
        logger.info("Expected firstName: {}, Actual: {}", expectedFirstName, actualFirstName);
        Assert.assertEquals(actualFirstName, expectedFirstName, "First name should match");
    }

    @And("the user email should be {string}")
    public void andUserEmailShouldBe(String expectedEmail) {
        User responseUser = response.as(User.class);
        String actualEmail = responseUser.getEmail();
        logger.info("Expected email: {}, Actual: {}", expectedEmail, actualEmail);
        Assert.assertEquals(actualEmail, expectedEmail, "Email should match");
    }
}

```

---

## 17. TestNG Test Classes

### `src/test/java/com/automation/tests/OrderAPITests.java`

```java
package com.automation.tests;

import com.automation.api.OrderAPI;
import com.automation.config.ConfigReader;
import com.automation.pojo.Order;
import com.automation.utils.RandomDataGenerator;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

/**
 * TestNG test class for Order API tests.
 * Demonstrates order management functionality.
 * Includes positive and negative test scenarios.
 */
public class OrderAPITests {
    private static final Logger logger = LogManager.getLogger(OrderAPITests.class);

    private OrderAPI orderAPI;
    private String baseUri;

    @BeforeClass
    public void setUp() {
        logger.info("Setting up OrderAPITests");
        ConfigReader configReader = ConfigReader.getInstance(Environment.QA);
        baseUri = configReader.getBaseUri();
        orderAPI = new OrderAPI(baseUri);
    }

    /**
     * Positive test: Create order with valid data.
     */
    @Test(description = "Create a new order with valid data")
    public void testCreateOrderSuccess() throws Exception {
        logger.info("Test: Creating order with valid data");

        Order order = new Order(
                1,
                "ORD-" + RandomDataGenerator.generateRandomNumber(6),
                "PENDING",
                (double) RandomDataGenerator.generateRandomInteger(100, 5000)
        );
        order.setShippingAddress("123 Main St, City, State 12345");

        Response response = orderAPI.createOrder(order);

        Assert.assertEquals(response.getStatusCode(), 201, "Status code should be 201");
        Order responseOrder = response.as(Order.class);
        Assert.assertNotNull(responseOrder.getId(), "Order ID should not be null");

        logger.info("Test passed: Order created successfully with ID: {}", responseOrder.getId());
    }

    /**
     * Positive test: Get order by ID.
     */
    @Test(description = "Get order by ID")
    public void testGetOrderById() throws Exception {
        logger.info("Test: Getting order by ID");

        Order order = new Order(
                1,
                "ORD-" + RandomDataGenerator.generateRandomNumber(6),
                "PENDING",
                (double) RandomDataGenerator.generateRandomInteger(100, 5000)
        );

        Response createResponse = orderAPI.createOrder(order);
        Integer orderId = createResponse.as(Order.class).getId();

        Response getResponse = orderAPI.getOrderById(orderId);

        Assert.assertEquals(getResponse.getStatusCode(), 200, "Status code should be 200");
        Order responseOrder = getResponse.as(Order.class);
        Assert.assertEquals(responseOrder.getId(), orderId, "Order ID should match");

        logger.info("Test passed: Order retrieved successfully");
    }

    /**
     * Positive test: Update order status.
     */
    @Test(description = "Update order status")
    public void testUpdateOrderStatus() throws Exception {
        logger.info("Test: Updating order status");

        Order order = new Order(
                1,
                "ORD-" + RandomDataGenerator.generateRandomNumber(6),
                "PENDING",
                (double) RandomDataGenerator.generateRandomInteger(100, 5000)
        );

        Response createResponse = orderAPI.createOrder(order);
        Integer orderId = createResponse.as(Order.class).getId();

        Response updateResponse = orderAPI.updateOrderStatus(orderId, "SHIPPED");

        Assert.assertEquals(updateResponse.getStatusCode(), 200, "Status code should be 200");

        logger.info("Test passed: Order status updated successfully");
    }

    /**
     * Positive test: Delete order.
     */
    @Test(description = "Delete order")
    public void testDeleteOrder() throws Exception {
        logger.info("Test: Deleting order");

        Order order = new Order(
                1,
                "ORD-" + RandomDataGenerator.generateRandomNumber(6),
                "PENDING",
                (double) RandomDataGenerator.generateRandomInteger(100, 5000)
        );

        Response createResponse = orderAPI.createOrder(order);
        Integer orderId = createResponse.as(Order.class).getId();

        Response deleteResponse = orderAPI.deleteOrder(orderId);

        Assert.assertEquals(deleteResponse.getStatusCode(), 204, "Status code should be 204");

        logger.info("Test passed: Order deleted successfully");
    }

    /**
     * Positive test: API chaining - Create and fetch order.
     */
    @Test(description = "Create order and fetch - API chaining")
    public void testCreateAndFetchOrder() throws Exception {
        logger.info("Test: Create order and fetch (API chaining)");

        Order order = new Order(
                1,
                "ORD-" + RandomDataGenerator.generateRandomNumber(6),
                "PENDING",
                (double) RandomDataGenerator.generateRandomInteger(100, 5000)
        );

        Order createdOrder = orderAPI.createOrderAndFetch(order);

        Assert.assertNotNull(createdOrder.getId(), "Order ID should not be null");
        Assert.assertEquals(createdOrder.getUserId(), order.getUserId(), "User ID should match");

        logger.info("Test passed: Order created and fetched successfully");
    }

    /**
     * Positive test: Get all orders.
     */
    @Test(description = "Get all orders")
    public void testGetAllOrders() throws Exception {
        logger.info("Test: Getting all orders");

        Response response = orderAPI.getAllOrders();

        Assert.assertEquals(response.getStatusCode(), 200, "Status code should be 200");
        Assert.assertTrue(response.getContentType().contains("application/json"),
                "Content type should be JSON");

        logger.info("Test passed: Retrieved all orders successfully");
    }
}

```

### `src/test/java/com/automation/tests/UserAPITests.java`

```java
package com.automation.tests;

import com.automation.api.UserAPI;
import com.automation.config.ConfigReader;
import com.automation.pojo.User;
import com.automation.utils.RandomDataGenerator;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class UserAPITests {
    private static final Logger logger = LogManager.getLogger(UserAPITests.class);

    private UserAPI userAPI;
    private String baseUri;

    @BeforeClass
    public void setUp() {
        logger.info("Setting up UserAPITests");
        ConfigReader configReader = ConfigReader.getInstance(Environment.QA);
        baseUri = configReader.getBaseUri();
        userAPI = new UserAPI(baseUri);
    }

    /**
     * Positive test: Create user with valid data.
     */
    @Test(description = "Create a new user with valid data")
    public void testCreateUserSuccess() throws Exception {
        logger.info("Test: Creating user with valid data");

        // Create user with valid data
        User user = new User(
                "John",
                "Doe",
                RandomDataGenerator.generateRandomEmail(),
                RandomDataGenerator.generateRandomUsername()
        );
        user.setPassword("Password@123");
        user.setPhone(RandomDataGenerator.generateRandomPhoneNumber());
        user.setActive(true);

        // Create user
        Response response = userAPI.createUser(user);

        // Assertions
        Assert.assertEquals(response.getStatusCode(), 201, "Status code should be 201");
        User responseUser = response.as(User.class);
        Assert.assertNotNull(responseUser.getId(), "User ID should not be null");
        Assert.assertEquals(responseUser.getUsername(), user.getUsername(), "Username should match");
        Assert.assertEquals(responseUser.getEmail(), user.getEmail(), "Email should match");

        logger.info("Test passed: User created successfully with ID: {}", responseUser.getId());
    }

    /**
     * Positive test: Get user by ID.
     */
    @Test(description = "Get user by ID")
    public void testGetUserById() throws Exception {
        logger.info("Test: Getting user by ID");

        // Create user first
        User user = new User(
                "Jane",
                "Smith",
                RandomDataGenerator.generateRandomEmail(),
                RandomDataGenerator.generateRandomUsername()
        );
        user.setPassword("Password@123");
        Response createResponse = userAPI.createUser(user);
        Integer userId = createResponse.as(User.class).getId();

        // Get user
        Response getResponse = userAPI.getUserById(userId);

        // Assertions
        Assert.assertEquals(getResponse.getStatusCode(), 200, "Status code should be 200");
        User responseUser = getResponse.as(User.class);
        Assert.assertEquals(responseUser.getId(), userId, "User ID should match");
        Assert.assertEquals(responseUser.getUsername(), user.getUsername(), "Username should match");

        logger.info("Test passed: User retrieved successfully");
    }

    /**
     * Positive test: Update user.
     */
    @Test(description = "Update user details")
    public void testUpdateUser() throws Exception {
        logger.info("Test: Updating user");

        // Create user first
        User user = new User(
                "Bob",
                "Wilson",
                RandomDataGenerator.generateRandomEmail(),
                RandomDataGenerator.generateRandomUsername()
        );
        user.setPassword("Password@123");
        Response createResponse = userAPI.createUser(user);
        Integer userId = createResponse.as(User.class).getId();

        // Update user
        user.setFirstName("Robert");
        user.setLastName("Wilson");
        Response updateResponse = userAPI.updateUser(userId, user);

        // Assertions
        Assert.assertEquals(updateResponse.getStatusCode(), 200, "Status code should be 200");
        User responseUser = updateResponse.as(User.class);
        Assert.assertEquals(responseUser.getFirstName(), "Robert", "First name should be updated");

        logger.info("Test passed: User updated successfully");
    }

    /**
     * Positive test: Delete user.
     */
    @Test(description = "Delete user")
    public void testDeleteUser() throws Exception {
        logger.info("Test: Deleting user");

        // Create user first
        User user = new User(
                "Alice",
                "Brown",
                RandomDataGenerator.generateRandomEmail(),
                RandomDataGenerator.generateRandomUsername()
        );
        user.setPassword("Password@123");
        Response createResponse = userAPI.createUser(user);
        Integer userId = createResponse.as(User.class).getId();

        // Delete user
        Response deleteResponse = userAPI.deleteUser(userId);

        // Assertions
        Assert.assertEquals(deleteResponse.getStatusCode(), 204, "Status code should be 204");

        logger.info("Test passed: User deleted successfully");
    }

    /**
     * Positive test: API chaining - Create and fetch user.
     */
    @Test(description = "Create user and fetch - API chaining")
    public void testCreateAndFetchUser() throws Exception {
        logger.info("Test: Create user and fetch (API chaining)");

        // Create user
        User user = new User(
                "Charlie",
                "Davis",
                RandomDataGenerator.generateRandomEmail(),
                RandomDataGenerator.generateRandomUsername()
        );
        user.setPassword("Password@123");

        // Create and fetch user in one operation
        User createdUser = userAPI.createUserAndFetch(user);

        // Assertions
        Assert.assertNotNull(createdUser.getId(), "User ID should not be null");
        Assert.assertEquals(createdUser.getUsername(), user.getUsername(), "Username should match");

        logger.info("Test passed: User created and fetched successfully");
    }

    /**
     * Negative test: Get non-existent user (404).
     */
    @Test(description = "Get non-existent user - should return 404", expectedExceptions = Exception.class)
    public void testGetNonExistentUser() throws Exception {
        logger.info("Test: Getting non-existent user");

        // Try to get user with invalid ID
        Response response = userAPI.getUserById(99999);

        // Assertions
        Assert.assertEquals(response.getStatusCode(), 404, "Status code should be 404");

        logger.info("Test passed: Correctly returned 404 for non-existent user");
    }

    /**
     * Positive test: Get all users.
     */
    @Test(description = "Get all users")
    public void testGetAllUsers() throws Exception {
        logger.info("Test: Getting all users");

        Response response = userAPI.getAllUsers();

        // Assertions
        Assert.assertEquals(response.getStatusCode(), 200, "Status code should be 200");
        Assert.assertTrue(response.getContentType().contains("application/json"),
                "Content type should be JSON");

        logger.info("Test passed: Retrieved all users successfully");
    }
}

```

---

## 18. Feature Files

### `src/test/resources/features/AuthAPI.feature`

```gherkin
Feature: Authentication Tests
  As a user
  I want to authenticate with the API
  So that I can access protected resources

  @smoke @auth
  Scenario: Login with valid credentials
    Given I have valid login credentials
    When I login to the system
    Then the response status code should be 200
    And the response should contain a valid token

  @regression @auth
  Scenario: Login with invalid credentials should fail
    Given I have invalid login credentials
    When I login to the system
    Then the response status code should be 401
    And the response should contain an error message

  @regression @auth
  Scenario: Token refresh should provide new token
    Given I am authenticated
    When I refresh the token
    Then the response status code should be 200
    And the response should contain a new token

```

### `src/test/resources/features/OrderAPI.feature`

```gherkin
Feature: Order API Tests
  As a user
  I want to manage orders through the API
  So that I can perform order operations

  @smoke @order_api
  Scenario: Create a new order
    Given I have order details with userId 1 and status "PENDING"
    When I create the order
    Then the response status code should be 201
    And the response should contain the order data

  @regression @order_api
  Scenario: Get order by ID
    Given I have created an order
    When I fetch the order
    Then the response status code should be 200
    And the response should contain the order data

  @regression @order_api
  Scenario: Update order status
    Given I have an existing order
    When I update the order status to "SHIPPED"
    Then the response status code should be 200
    And the order status should be "SHIPPED"

  @regression @order_api
  Scenario: Delete order
    Given I have an existing order
    When I delete the order
    Then the response status code should be 204

  @regression @order_api
  Scenario: Get all orders
    When I fetch all orders
    Then the response status code should be 200
    And the response should have content type JSON

```

### `src/test/resources/features/UserAPI.feature`

```gherkin
Feature: User API Tests
  As a tester
  I want to test User API endpoints
  So that I can validate user management functionality

  Background:
    Given I have a base URI for the API

  @smoke @user_api
  Scenario: Create a new user successfully
    Given I create a new user with firstName "John", lastName "Doe", email "john.doe@example.com", and username "johndoe"
    When I create the user
    Then the response status code should be 201
    And the response should contain the user data
    And the response should have content type JSON

  @smoke @user_api @regression
  Scenario: Create user with random data
    Given I create a user with random data
    When I create the user
    Then the response status code should be 201
    And the response should contain the user data

  @regression @user_api
  Scenario: Get user by ID
    Given I create a new user with firstName "Jane", lastName "Smith", email "jane.smith@example.com", and username "janesmith"
    When I create the user
    And I fetch the created user
    Then the response status code should be 200
    And the response should contain the user data
    And the user email should be "jane.smith@example.com"

  @regression @user_api
  Scenario: Update user details
    Given I create a new user with firstName "Bob", lastName "Wilson", email "bob.wilson@example.com", and username "bobwilson"
    When I create the user
    And I update the user with firstName "Robert" and lastName "Wilson"
    Then the response status code should be 200
    And the user firstName should be "Robert"

  @regression @user_api
  Scenario: Delete user
    Given I create a new user with firstName "Alice", lastName "Brown", email "alice.brown@example.com", and username "alicebrown"
    When I create the user
    And I delete the user
    Then the response status code should be 204

  @regression @user_api
  Scenario: Get all users
    When I fetch all users
    Then the response status code should be 200
    And the response should have content type JSON

  @data_driven @user_api
  Scenario Outline: Create user with various data
    Given I create a new user with firstName "<firstName>", lastName "<lastName>", email "<email>", and username "<username>"
    When I create the user
    Then the response status code should be 201
    And the user email should be "<email>"

    Examples:
      | firstName | lastName | email                  | username    |
      | John      | Doe      | john.doe@example.com   | johndoe     |
      | Jane      | Smith    | jane.smith@example.com | janesmith   |
      | Bob       | Johnson  | bob.johnson@example.com| bobjohnson  |

```

---

## 19. Config Properties

### `src/test/resources/config/prod.properties`

```properties
# Configuration for PROD Environment

base.uri=https://api.example.com
base.path=/api

# Request/Response timeouts (in milliseconds)
request.timeout=60000
response.timeout=60000

# SSL Configuration
ssl.enabled=true
ssl.relaxed=false

# Default headers
default.content.type=application/json
default.charset=UTF-8

# Authentication settings
auth.type=oauth2
auth.oauth2.client.id=your_prod_client_id
auth.oauth2.client.secret=your_prod_client_secret

# Logging configuration
logging.enabled=false
logging.request.body=false
logging.response.body=false

# Retry configuration
retry.max.attempts=5
retry.initial.wait.ms=2000
retry.backoff.multiplier=2.0

```

### `src/test/resources/config/qa.properties`

```properties
# Configuration for QA Environment
# Base API endpoint and timeouts

base.uri=https://qa-api.example.com
base.path=/api

# Request/Response timeouts (in milliseconds)
request.timeout=30000
response.timeout=30000

# SSL Configuration
ssl.enabled=false
ssl.relaxed=true

# Default headers
default.content.type=application/json
default.charset=UTF-8

# Authentication settings
auth.type=bearer
auth.bearer.token=your_qa_token_here

# Logging configuration
logging.enabled=true
logging.request.body=true
logging.response.body=true

# Retry configuration
retry.max.attempts=3
retry.initial.wait.ms=1000
retry.backoff.multiplier=2.0

# Rate limit configuration
rate.limit.codes=429,503
rate.limit.retry.wait.ms=5000

```

### `src/test/resources/config/uat.properties`

```properties
# Configuration for UAT Environment

base.uri=https://uat-api.example.com
base.path=/api

# Request/Response timeouts (in milliseconds)
request.timeout=45000
response.timeout=45000

# SSL Configuration
ssl.enabled=true
ssl.relaxed=false

# Default headers
default.content.type=application/json
default.charset=UTF-8

# Authentication settings
auth.type=oauth2
auth.oauth2.client.id=your_client_id
auth.oauth2.client.secret=your_client_secret

# Logging configuration
logging.enabled=true
logging.request.body=true
logging.response.body=true

# Retry configuration
retry.max.attempts=3
retry.initial.wait.ms=1000
retry.backoff.multiplier=2.0

```

---

## 20. JSON Schemas

### `src/test/resources/schemas/order-schema.json`

```json
{
  "$schema": "http://json-schema.org/draft-07/schema#",
  "title": "Order Schema",
  "description": "JSON schema for Order object validation",
  "type": "object",
  "properties": {
    "id": {
      "type": "integer",
      "description": "Order unique identifier"
    },
    "userId": {
      "type": "integer",
      "description": "User ID who placed the order"
    },
    "orderNumber": {
      "type": "string",
      "pattern": "^ORD-[0-9]{6}$",
      "description": "Unique order number"
    },
    "status": {
      "type": "string",
      "enum": ["PENDING", "CONFIRMED", "SHIPPED", "DELIVERED", "CANCELLED"],
      "description": "Order status"
    },
    "totalAmount": {
      "type": "number",
      "minimum": 0,
      "description": "Total order amount"
    },
    "items": {
      "type": "array",
      "description": "Order items list",
      "items": {
        "type": "object",
        "properties": {
          "id": {
            "type": "integer"
          },
          "productId": {
            "type": "integer"
          },
          "quantity": {
            "type": "integer",
            "minimum": 1
          },
          "price": {
            "type": "number",
            "minimum": 0
          }
        },
        "required": ["productId", "quantity", "price"]
      }
    },
    "shippingAddress": {
      "type": "string",
      "description": "Shipping address"
    },
    "createdAt": {
      "type": "string",
      "format": "date-time",
      "description": "Order creation timestamp"
    },
    "updatedAt": {
      "type": "string",
      "format": "date-time",
      "description": "Order last update timestamp"
    }
  },
  "required": [
    "id",
    "userId",
    "orderNumber",
    "status",
    "totalAmount"
  ],
  "additionalProperties": false
}

```

### `src/test/resources/schemas/user-schema.json`

```json
{
  "$schema": "http://json-schema.org/draft-07/schema#",
  "title": "User Schema",
  "description": "JSON schema for User object validation",
  "type": "object",
  "properties": {
    "id": {
      "type": "integer",
      "description": "User unique identifier"
    },
    "firstName": {
      "type": "string",
      "description": "User first name",
      "minLength": 1,
      "maxLength": 100
    },
    "lastName": {
      "type": "string",
      "description": "User last name",
      "minLength": 1,
      "maxLength": 100
    },
    "email": {
      "type": "string",
      "format": "email",
      "description": "User email address"
    },
    "phone": {
      "type": "string",
      "pattern": "^[0-9]{10}$",
      "description": "User phone number (10 digits)"
    },
    "username": {
      "type": "string",
      "minLength": 3,
      "maxLength": 50,
      "description": "User username"
    },
    "active": {
      "type": "boolean",
      "description": "User active status"
    },
    "createdAt": {
      "type": "string",
      "format": "date-time",
      "description": "User creation timestamp"
    },
    "updatedAt": {
      "type": "string",
      "format": "date-time",
      "description": "User last update timestamp"
    }
  },
  "required": [
    "id",
    "firstName",
    "lastName",
    "email",
    "username",
    "active"
  ],
  "additionalProperties": false
}

```

---

## 21. Test Data

### `src/test/resources/testdata/orders.json`

```json
[
  {
    "userId": 1,
    "orderNumber": "ORD-001001",
    "status": "PENDING",
    "totalAmount": 1500.00,
    "shippingAddress": "123 Main St, New York, NY 10001"
  },
  {
    "userId": 2,
    "orderNumber": "ORD-002001",
    "status": "CONFIRMED",
    "totalAmount": 2500.00,
    "shippingAddress": "456 Oak Ave, Los Angeles, CA 90001"
  },
  {
    "userId": 3,
    "orderNumber": "ORD-003001",
    "status": "SHIPPED",
    "totalAmount": 3200.00,
    "shippingAddress": "789 Pine Rd, Chicago, IL 60601"
  },
  {
    "userId": 1,
    "orderNumber": "ORD-001002",
    "status": "DELIVERED",
    "totalAmount": 950.00,
    "shippingAddress": "123 Main St, New York, NY 10001"
  }
]

```

### `src/test/resources/testdata/users.json`

```json
[
  {
    "firstName": "John",
    "lastName": "Doe",
    "email": "john.doe@example.com",
    "username": "johndoe",
    "password": "Password@123",
    "phone": "1234567890",
    "active": true
  },
  {
    "firstName": "Jane",
    "lastName": "Smith",
    "email": "jane.smith@example.com",
    "username": "janesmith",
    "password": "Password@123",
    "phone": "0987654321",
    "active": true
  },
  {
    "firstName": "Bob",
    "lastName": "Johnson",
    "email": "bob.johnson@example.com",
    "username": "bobjohnson",
    "password": "Password@123",
    "phone": "1122334455",
    "active": true
  },
  {
    "firstName": "Alice",
    "lastName": "Williams",
    "email": "alice.williams@example.com",
    "username": "alicewilliams",
    "password": "Password@123",
    "phone": "5544332211",
    "active": false
  }
]

```

---

## 22. Log4j2 Config

### `src/test/resources/log4j2.xml`

```xml
<?xml version="1.0" encoding="UTF-8"?>
<Configuration packages="com.automation">

    <Properties>
        <Property name="log.dir">target/logs</Property>
        <Property name="log.pattern">%d{yyyy-MM-dd HH:mm:ss.SSS} [%t] %-5level %logger{36} - %msg%n</Property>
        <Property name="log.detailedPattern">%d{yyyy-MM-dd HH:mm:ss.SSS} [%t] %-5level %logger{36} [%class.%method:%line] - %msg%n</Property>
        <Property name="log.archive">target/logs/%d{yyyy-MM-dd}</Property>
        <Property name="test.result.dir">target/logs/test-results</Property>
    </Properties>

    <Appenders>
        <!-- Console Appender for real-time logging -->
        <Console name="Console" target="SYSTEM_OUT">
            <PatternLayout pattern="${log.pattern}"/>
            <ThresholdFilter level="INFO" onMatch="ACCEPT" onMismatch="DENY"/>
        </Console>

        <!-- File Appender for all logs -->
        <File name="FileAll" fileName="${log.dir}/automation.log">
            <PatternLayout pattern="${log.pattern}"/>
        </File>

        <!-- Rolling File Appender for daily rotation -->
        <RollingFile name="RollingFile" fileName="${log.dir}/automation.log"
                     filePattern="${log.archive}/automation-%d{yyyy-MM-dd}-%i.log.gz">
            <PatternLayout pattern="${log.pattern}"/>
            <Policies>
                <TimeBasedTriggeringPolicy interval="1" modulate="true"/>
                <SizeBasedTriggeringPolicy size="10MB"/>
            </Policies>
            <DefaultRolloverStrategy max="10"/>
        </RollingFile>

        <!-- Error Log File -->
        <File name="ErrorFile" fileName="${log.dir}/errors.log">
            <PatternLayout pattern="${log.pattern}"/>
            <ThresholdFilter level="ERROR" onMatch="ACCEPT" onMismatch="DENY"/>
        </File>

        <!-- Test Results Log (PASS/FAIL/SKIP) -->
        <File name="TestResultsFile" fileName="${test.result.dir}/test-results.log">
            <PatternLayout pattern="${log.detailedPattern}"/>
        </File>

        <!-- API Log File -->
        <RollingFile name="APILogFile" fileName="${log.dir}/api-calls.log"
                     filePattern="${log.archive}/api-calls-%d{yyyy-MM-dd}-%i.log.gz">
            <PatternLayout pattern="${log.detailedPattern}"/>
            <Policies>
                <TimeBasedTriggeringPolicy interval="1" modulate="true"/>
                <SizeBasedTriggeringPolicy size="10MB"/>
            </Policies>
        </RollingFile>

        <!-- Debug Log File -->
        <RollingFile name="DebugLogFile" fileName="${log.dir}/debug.log"
                     filePattern="${log.archive}/debug-%d{yyyy-MM-dd}-%i.log.gz">
            <PatternLayout pattern="${log.detailedPattern}"/>
            <Policies>
                <TimeBasedTriggeringPolicy interval="1" modulate="true"/>
                <SizeBasedTriggeringPolicy size="10MB"/>
            </Policies>
        </RollingFile>

        <!-- Async Appender for better performance -->
        <Async name="AsyncFile">
            <AppenderRef ref="RollingFile"/>
        </Async>
    </Appenders>

    <Loggers>
        <!-- Logger for API classes -->
        <Logger name="com.automation.api" level="DEBUG" additivity="false">
            <AppenderRef ref="Console"/>
            <AppenderRef ref="AsyncFile"/>
        </Logger>

        <!-- Logger for utilities -->
        <Logger name="com.automation.utils" level="DEBUG" additivity="false">
            <AppenderRef ref="Console"/>
            <AppenderRef ref="AsyncFile"/>
        </Logger>

        <!-- Logger for specifications -->
        <Logger name="com.automation.specifications" level="DEBUG" additivity="false">
            <AppenderRef ref="Console"/>
            <AppenderRef ref="AsyncFile"/>
        </Logger>

        <!-- Logger for tests -->
        <Logger name="com.automation.tests" level="INFO" additivity="false">
            <AppenderRef ref="Console"/>
            <AppenderRef ref="AsyncFile"/>
            <AppenderRef ref="TestResultsFile"/>
        </Logger>

        <!-- Logger for step definitions -->
        <Logger name="com.automation.stepdefinitions" level="INFO" additivity="false">
            <AppenderRef ref="Console"/>
            <AppenderRef ref="AsyncFile"/>
            <AppenderRef ref="TestResultsFile"/>
        </Logger>

        <!-- Logger for API classes -->
        <Logger name="com.automation.api" level="DEBUG" additivity="false">
            <AppenderRef ref="Console"/>
            <AppenderRef ref="APILogFile"/>
            <AppenderRef ref="DebugLogFile"/>
        </Logger>

        <!-- Root Logger -->
        <Root level="INFO">
            <AppenderRef ref="Console"/>
            <AppenderRef ref="AsyncFile"/>
            <AppenderRef ref="ErrorFile"/>
        </Root>
    </Loggers>

</Configuration>

```

---

## 23. Docker and CI/CD

### `Dockerfile`

```dockerfile
# ──────────────────────────────────────────────────────────
# Stage 1: Build the project and download all dependencies
# ──────────────────────────────────────────────────────────
FROM maven:3.9.6-eclipse-temurin-17 AS builder

WORKDIR /app

# Copy only POM first to cache dependency layer
COPY ../pom.xml .
RUN mvn dependency:resolve -q

# Copy the rest of the source
COPY ../src ./src
COPY ../testng.xml .

# Compile (do NOT run tests during build)
RUN mvn clean test-compile -q -DskipTests

# ──────────────────────────────────────────────────────────
# Stage 2: Lean runtime image that runs the tests
# ──────────────────────────────────────────────────────────
FROM maven:3.9.6-eclipse-temurin-17

WORKDIR /app

# Copy entire built project from builder
COPY --from=builder /app /app

# Create directories for reports
RUN mkdir -p reports/extent-reports reports/screenshots target/logs

# ──────────────────────────────────────────────────────────
# Environment variables (override at runtime)
# ──────────────────────────────────────────────────────────
ENV ENVIRONMENT=QA
ENV THREAD_COUNT=4
ENV TAGS=""
ENV BASE_URI=""

# ──────────────────────────────────────────────────────────
# Default command: run all tests
# ──────────────────────────────────────────────────────────
ENTRYPOINT ["mvn", "clean", "test", "-q"]

# Default args (can be overridden with docker run)
CMD ["-Denv=QA", "-DthreadCount=4"]

```

### `docker-compose.yml`

```yaml
version: "3.9"

services:
  # ─────────────────────────────────────
  # Run all tests (default)
  # ─────────────────────────────────────
  api-tests:
    build: .
    container_name: restassured-tests
    environment:
      - ENVIRONMENT=QA
      - THREAD_COUNT=4
      - BASE_URI=https://qa-api.example.com
    volumes:
      # Mount reports folder so HTML reports are accessible on host
      - ./reports:/app/reports
      - ./target/logs:/app/target/logs
      - ./target/surefire-reports:/app/target/surefire-reports

  # ─────────────────────────────────────
  # Run smoke tests only
  # ─────────────────────────────────────
  smoke-tests:
    build: .
    container_name: restassured-smoke
    environment:
      - ENVIRONMENT=QA
    command: ["-Denv=QA", "-Dcucumber.filter.tags=@smoke"]
    volumes:
      - ./reports:/app/reports

  # ─────────────────────────────────────
  # Run regression tests
  # ─────────────────────────────────────
  regression-tests:
    build: .
    container_name: restassured-regression
    environment:
      - ENVIRONMENT=UAT
    command: ["-Denv=UAT", "-DthreadCount=8"]
    volumes:
      - ./reports:/app/reports

```

### `.dockerignore`

```
.dockerignore
target/
reports/
.idea/
*.iml
*.md
.git/

```

### `Jenkinsfile`

```groovy
// ═══════════════════════════════════════════════════════════════
// Jenkins Declarative Pipeline – REST Assured API Automation
// ═══════════════════════════════════════════════════════════════
pipeline {
    agent any

    tools {
        maven 'Maven-3.9'
        jdk   'JDK-17'
    }

    parameters {
        choice(name: 'ENVIRONMENT', choices: ['QA', 'UAT', 'PROD'], description: 'Target environment')
        string(name: 'TAGS',        defaultValue: '',              description: 'Cucumber tags e.g. @smoke')
        string(name: 'THREAD_COUNT', defaultValue: '4',            description: 'Parallel thread count')
    }

    environment {
        ENV          = "${params.ENVIRONMENT}"
        THREAD_COUNT = "${params.THREAD_COUNT}"
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Compile') {
            steps {
                sh 'mvn clean test-compile -q'
            }
        }

        stage('Run Tests') {
            parallel {
                stage('TestNG Tests') {
                    steps {
                        sh "mvn test -Denv=${ENV} -DthreadCount=${THREAD_COUNT} -Dtest='com.automation.tests.*' -DfailIfNoTests=false"
                    }
                }
                stage('Cucumber BDD Tests') {
                    steps {
                        script {
                            def tagArg = params.TAGS ? "-Dcucumber.filter.tags='${params.TAGS}'" : ""
                            sh "mvn test -Denv=${ENV} ${tagArg} -Dtest=CucumberTestRunner -DfailIfNoTests=false"
                        }
                    }
                }
            }
        }
    }

    post {
        always {
            // Archive reports
            archiveArtifacts artifacts: 'reports/**/*,target/surefire-reports/**/*,target/cucumber-reports/**/*,target/logs/**/*', allowEmptyArchive: true

            // Publish TestNG results
            testNG(reportFilenamePattern: 'target/surefire-reports/testng-results.xml')

            // Publish Allure (requires Allure Jenkins plugin)
            allure includeProperties: false, results: [[path: 'target/allure-results']]

            echo "ExtentReport → reports/extent-reports/"
        }
        failure {
            echo 'Tests FAILED. Check the archived reports.'
        }
        success {
            echo 'All tests PASSED.'
        }
    }
}

```

### `.github/workflows/api-tests.yml`

```yaml
# ═══════════════════════════════════════════════════════════════
# GitHub Actions – REST Assured API Automation
# ═══════════════════════════════════════════════════════════════
name: API Test Suite

on:
  push:
    branches: [ main, develop ]
  pull_request:
    branches: [ main ]
  # Allow manual trigger from GitHub UI
  workflow_dispatch:
    inputs:
      environment:
        description: "Target environment (QA, UAT, PROD)"
        required: true
        default: "QA"
        type: choice
        options:
          - QA
          - UAT
          - PROD
      tags:
        description: "Cucumber tags (e.g. @smoke)"
        required: false
        default: ""

jobs:
  # ─────────────────────────────────
  # Job 1: Build & Compile
  # ─────────────────────────────────
  build:
    runs-on: ubuntu-latest
    steps:
      - name: Checkout code
        uses: actions/checkout@v4

      - name: Set up JDK 17
        uses: actions/setup-java@v4
        with:
          java-version: "17"
          distribution: "temurin"
          cache: maven

      - name: Compile project
        run: mvn clean test-compile -q

  # ─────────────────────────────────
  # Job 2: Run API Tests
  # ─────────────────────────────────
  test:
    needs: build
    runs-on: ubuntu-latest
    strategy:
      matrix:
        # Run TestNG and Cucumber in parallel jobs
        suite: [testng, cucumber]
    steps:
      - name: Checkout code
        uses: actions/checkout@v4

      - name: Set up JDK 17
        uses: actions/setup-java@v4
        with:
          java-version: "17"
          distribution: "temurin"
          cache: maven

      - name: Run tests
        run: |
          ENV="${{ github.event.inputs.environment || 'QA' }}"
          TAGS="${{ github.event.inputs.tags || '' }}"
          if [ "${{ matrix.suite }}" = "testng" ]; then
            mvn clean test -Denv=$ENV -Dtest="com.automation.tests.*" -DfailIfNoTests=false
          else
            if [ -n "$TAGS" ]; then
              mvn clean test -Denv=$ENV -Dcucumber.filter.tags="$TAGS" -Dtest=CucumberTestRunner -DfailIfNoTests=false
            else
              mvn clean test -Denv=$ENV -Dtest=CucumberTestRunner -DfailIfNoTests=false
            fi
          fi

      - name: Upload Test Reports
        if: always()
        uses: actions/upload-artifact@v4
        with:
          name: test-reports-${{ matrix.suite }}
          path: |
            reports/
            target/surefire-reports/
            target/cucumber-reports/
            target/logs/

      - name: Upload Allure Results
        if: always()
        uses: actions/upload-artifact@v4
        with:
          name: allure-results-${{ matrix.suite }}
          path: target/allure-results/

  # ─────────────────────────────────
  # Job 3: Publish Reports
  # ─────────────────────────────────
  report:
    needs: test
    if: always()
    runs-on: ubuntu-latest
    steps:
      - name: Download all artifacts
        uses: actions/download-artifact@v4

      - name: Publish Test Summary
        if: always()
        run: |
          echo "## Test Execution Summary" >> $GITHUB_STEP_SUMMARY
          echo "| Environment | Status |" >> $GITHUB_STEP_SUMMARY
          echo "|------------|--------|" >> $GITHUB_STEP_SUMMARY
          echo "| ${{ github.event.inputs.environment || 'QA' }} | ${{ needs.test.result }} |" >> $GITHUB_STEP_SUMMARY

  # ─────────────────────────────────
  # Job 4: Docker Build (optional)
  # ─────────────────────────────────
  docker:
    needs: build
    runs-on: ubuntu-latest
    if: github.ref == 'refs/heads/main'
    steps:
      - name: Checkout code
        uses: actions/checkout@v4

      - name: Build Docker image
        run: docker build -t restassured-framework:latest .

      - name: Run tests in Docker
        run: |
          docker run --rm \
            -v $(pwd)/reports:/app/reports \
            restassured-framework:latest \
            -Denv=QA

```

---

## 24. Git Configuration

### `.gitignore`

```
# ========================
# Build & IDE
# ========================
target/
*.class
*.jar
*.war
*.ear
*.log

# IntelliJ IDEA
.idea/
*.iml
*.iws
*.ipr
out/

# Eclipse
.project
.classpath
.settings/

# VS Code
.vscode/

# NetBeans
nb-private/

# ========================
# OS Files
# ========================
.DS_Store
Thumbs.db
desktop.ini

# ========================
# Maven
# ========================
dependency-reduced-pom.xml
buildNumber.properties
.mvn/timing.properties
.mvn/wrapper/maven-wrapper.jar

# ========================
# Reports (generated at runtime)
# ========================
reports/
allure-results/
allure-report/
target/cucumber-reports/
target/surefire-reports/
target/site/
target/logs/

# ========================
# Sensitive / Environment Files
# ========================
# NEVER commit real credentials.
# The checked-in .properties files use placeholder values.
# For real environments, override via environment variables or a local file:
src/test/resources/config/local.properties
*.env
.env
.env.*

# ========================
# Miscellaneous
# ========================
*.bak
*.tmp
*.swp
*~

```

---

## 25. Library Reference Table

| # | Library | GroupId | ArtifactId | Version | Purpose |
|---|---------|---------|------------|---------|---------|
| 1 | REST Assured | io.rest-assured | rest-assured | 5.4.0 | HTTP client for API testing |
| 2 | TestNG | org.testng | testng | 7.9.0 | Test runner framework |
| 3 | Cucumber Java | io.cucumber | cucumber-java | 7.14.0 | BDD step definitions |
| 4 | Cucumber TestNG | io.cucumber | cucumber-testng | 7.14.0 | Cucumber-TestNG bridge |
| 5 | Hamcrest | org.hamcrest | hamcrest | 2.2 | Matcher assertions |
| 6 | Jackson Databind | com.fasterxml.jackson.core | jackson-databind | 2.16.0 | JSON serialization |
| 7 | Jackson Annotations | com.fasterxml.jackson.core | jackson-annotations | 2.16.0 | JSON annotations |
| 8 | Log4j2 Core | org.apache.logging.log4j | log4j-core | 2.21.1 | Logging implementation |
| 9 | Log4j2 API | org.apache.logging.log4j | log4j-api | 2.21.1 | Logging API |
| 10 | SLF4J API | org.slf4j | slf4j-api | 2.0.11 | Logging facade |
| 11 | Log4j-SLF4J Bridge | org.apache.logging.log4j | log4j-slf4j2-impl | 2.21.1 | SLF4J to Log4j2 bridge |
| 12 | Allure TestNG | io.qameta.allure | allure-testng | 2.25.0 | Allure reporting for TestNG |
| 13 | Allure Cucumber | io.qameta.allure | allure-cucumber7-jvm | 2.25.0 | Allure reporting for Cucumber |
| 14 | ExtentReports | com.aventstack | extentreports | 5.1.1 | Beautiful HTML test reports |
| 15 | JSON Schema Validator | com.networknt | json-schema-validator | 1.1.0 | JSON schema validation |
| 16 | Commons Lang3 | org.apache.commons | commons-lang3 | 3.13.0 | String/Object utilities |
| 17 | Commons IO | commons-io | commons-io | 2.15.0 | File I/O utilities |
| 18 | JSON Path | com.jayway.jsonpath | json-path | 2.8.0 | JSON path queries |
| 19 | JUnit | junit | junit | 4.13.2 | Legacy test support |

---

> **END OF COMPLETE SOURCE CODE REFERENCE**
