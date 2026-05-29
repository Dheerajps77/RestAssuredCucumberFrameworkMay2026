# Maven Commands Quick Reference Guide

> **For Team Members & Employees**
> Created: May 3, 2026
> Project: REST Assured Cucumber Framework

---

## 📋 Quick Command Summary

| Task | Command |
|------|---------|
| **Build JAR** | `mvn clean install -DskipTests` |
| **Run All Tests** | `mvn clean test` |
| **Run Smoke Tests** | `mvn clean test -Dcucumber.filter.tags="@smoke"` |
| **Run Specific Test** | `mvn clean test -Dtest=UserAPITests` |
| **Run QA Environment** | `mvn clean test -Denv=QA` |
| **Run UAT Environment** | `mvn clean test -Denv=UAT` |
| **Generate Report** | `mvn allure:report` |

---

## 🔨 Build Commands

### Clean Build (Remove all generated files)
```bash
mvn clean
```

### Compile Only
```bash
mvn clean compile
```

### Compile Test Files
```bash
mvn clean test-compile
```

### Build JAR (Skip Tests)
```bash
mvn clean install -DskipTests
```

### Build with Verbose Output (Debugging)
```bash
mvn clean compile -X
```

---

## 🧪 Test Execution Commands

### Run All Tests (TestNG + Cucumber)
```bash
mvn clean test
```

### Run TestNG Tests Only
```bash
mvn clean test -Dtest="com.automation.tests.*"
```

### Run Specific Test Class
```bash
mvn clean test -Dtest=UserAPITests
```

### Run Specific Test Method
```bash
mvn clean test -Dtest=UserAPITests#testCreateUserSuccess
```

### Run Multiple Test Classes
```bash
mvn clean test -Dtest="UserAPITests,OrderAPITests"
```

### Run Cucumber Tests Only
```bash
mvn clean test -Dtest=CucumberTestRunner
```

---

## 🏷️ Cucumber Tag Filters

### Run Smoke Tests
```bash
mvn clean test -Dtest=CucumberTestRunner -Dcucumber.filter.tags="@smoke"
```

### Run Regression Tests
```bash
mvn clean test -Dtest=CucumberTestRunner -Dcucumber.filter.tags="@regression"
```

### Run User API Tests
```bash
mvn clean test -Dtest=CucumberTestRunner -Dcucumber.filter.tags="@user_api"
```

### Run Order API Tests
```bash
mvn clean test -Dtest=CucumberTestRunner -Dcucumber.filter.tags="@order_api"
```

### Run Auth Tests
```bash
mvn clean test -Dtest=CucumberTestRunner -Dcucumber.filter.tags="@auth"
```

### Exclude Specific Tag
```bash
mvn clean test -Dtest=CucumberTestRunner -Dcucumber.filter.tags="not @skip"
```

### Combine Tags (AND)
```bash
mvn clean test -Dtest=CucumberTestRunner -Dcucumber.filter.tags="@smoke and @user_api"
```

### Combine Tags (OR)
```bash
mvn clean test -Dtest=CucumberTestRunner -Dcucumber.filter.tags="@smoke or @regression"
```

---

## 🌍 Environment Selection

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

## ⚙️ Parallel Execution

### Run with 4 Threads (Default)
```bash
mvn clean test
```

### Run with 8 Threads
```bash
mvn clean test -DthreadCount=8
```

### Run with 16 Threads
```bash
mvn clean test -DthreadCount=16
```

---

## 📊 Reporting Commands

### Generate Allure Report
```bash
mvn allure:report
```

### Serve Allure Report (Open in Browser)
```bash
allure serve target/allure-results
```

### Generate Surefire HTML Report
```bash
mvn surefire-report:report
```

### View Reports Location
- **ExtentReport:** `reports/extent-reports/ExtentReport_<timestamp>.html`
- **Allure:** `target/site/allure-maven-plugin/index.html`
- **Surefire:** `target/surefire-reports/index.html`
- **Logs:** `target/logs/`

---

## 📦 Dependency Management

### Download All Dependencies
```bash
mvn dependency:resolve
```

### Display Dependency Tree
```bash
mvn dependency:tree
```

### Check for Newer Versions
```bash
mvn versions:display-dependency-updates
```

### Clear Local Repository Cache
```bash
mvn dependency:purge-local-repository
```

---

## 🐳 Docker Commands

### Build Docker Image
```bash
docker build -t restassured-framework:latest .
```

### Run Tests in Docker
```bash
docker run --rm -v $(pwd)/reports:/app/reports restassured-framework:latest
```

### Run Smoke Tests in Docker
```bash
docker run --rm -v $(pwd)/reports:/app/reports restassured-framework:latest -Denv=QA -Dcucumber.filter.tags="@smoke"
```

### Docker Compose - Run All Tests
```bash
docker-compose up api-tests
```

### Docker Compose - Run Smoke Tests
```bash
docker-compose up smoke-tests
```

### Docker Compose - Cleanup
```bash
docker-compose down
```

---

## 🔗 Combined Command Examples

### Run Smoke Tests in QA with 8 Threads
```bash
mvn clean test -Denv=QA -Dcucumber.filter.tags="@smoke" -DthreadCount=8
```

### Run User API Tests in UAT with Verbose Output
```bash
mvn clean test -Denv=UAT -Dtest=CucumberTestRunner -Dcucumber.filter.tags="@user_api" -X
```

### Run Specific Test Class Against Custom URI
```bash
mvn clean test -Dtest=UserAPITests -Denv=QA -Dbase.uri=https://custom-server.com/api
```

### Build and Run All Tests
```bash
mvn clean install -Denv=QA -DthreadCount=4
```

---

## 💥 Troubleshooting

### Clear Local Repository
```bash
mvn clean dependency:purge-local-repository
```

### Show Full Error Trace
```bash
mvn clean test -e
```

### Skip All Tests
```bash
mvn clean install -DskipTests
```

### Skip Checksum Validation
```bash
mvn clean test -o (offline mode)
```

### Force Update Dependencies
```bash
mvn clean install -U
```

---

## 📝 Common Workflows

### 👨‍💼 Developer: Quick Test Run
```bash
mvn clean test -Denv=QA -DthreadCount=4
```

### 🚀 CI/CD: Full Test Suite
```bash
mvn clean install && \
mvn clean test -Denv=QA && \
mvn allure:report
```

### 🧪 Tester: Smoke Tests
```bash
mvn clean test -Denv=QA -Dcucumber.filter.tags="@smoke" -DthreadCount=8
```

### 📊 Analyst: Generate Reports
```bash
mvn clean test -Denv=QA && \
mvn allure:report && \
allure serve target/allure-results
```

---

## 💡 Best Practices

✅ **DO:**
- Use `-DskipTests` to speed up builds when you only need to compile
- Specify `-Denv` to target specific environments
- Use tags for targeted test execution
- Increase `threadCount` for faster execution in CI/CD

❌ **DON'T:**
- Run full test suite on every build
- Change credentials in properties files (use environment variables)
- Skip security SSL checks in production
- Leave logs in IDE output (configure logging properly)

---

## 🔗 Related Documentation

- [Framework Setup Guide](MDDocs/SETUP_GUIDE.md)
- [Employee Quick Start](./EMPLOYEE_QUICKSTART.md)
- [API Documentation](MDDocs/RestAssuredCucumberAutomationFrameworkSkeleton.md)


