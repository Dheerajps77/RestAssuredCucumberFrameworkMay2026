# Employee Quick Start Guide

> **New Team Member? Start here!**
> Last Updated: May 3, 2026
> REST Assured Cucumber Framework

---

## 📸 Overview

This is a **REST API Automation Framework** built with:
- **REST Assured** - For API testing
- **TestNG** - For test execution
- **Cucumber** - For BDD (Behavior-Driven Development)
- **Java 17** - Programming language
- **Maven** - Build tool

**Framework Location:**
```
C:\Users\thrah\NewWorkSpace\RestAssuredCucumberFrameworkMay2026\
```

---

## 🛠️ Prerequisites

Before you start, ensure you have:

| Tool | Version | Why |
|------|---------|-----|
| **Java JDK** | 17+ | Framework requirement |
| **Maven** | 3.9+ | Build & dependency management |
| **Git** | 2.40+ | Version control |
| **IDE** | IntelliJ/Eclipse | Code editing |

### Verify Installation

```powershell
# Check Java version
java -version

# Check Maven version
mvn -version

# Check Git version
git --version
```

If you get command not found errors, [install the missing tools](./INSTALLATION_GUIDE.md).

---

## 🚀 Getting Started (5 Minutes)

### Step 1: Clone the Repository
```powershell
cd C:\Users\YourUsername\Projects
git clone https://github.com/Dheerajps77/RestAssuredCucumberFrameworkMay2026.git
cd RestAssuredCucumberFrameworkMay2026
```

### Step 2: Download Dependencies
```powershell
mvn clean install
```

> **⏱️ First time?** This will download all dependencies (~5-10 minutes)

### Step 3: Run Your First Test
```powershell
# Run all tests
mvn clean test

# OR run just smoke tests (faster)
mvn clean test -Dcucumber.filter.tags="@smoke"
```

### Step 4: View Reports
```powershell
# Open ExtentReport
start reports/extent-reports/ExtentReport_*.html

# OR open Allure report
mvn allure:report
```

---

## 📁 Project Structure

```
RestAssuredCucumberFrameworkMay2026/
│
├── src/
│   ├── main/java/com/automation/
│   │   ├── api/              # API classes (UserAPI, OrderAPI, AuthAPI)
│   │   ├── utils/            # Helper utilities
│   │   ├── config/           # Configuration readers
│   │   └── pojo/             # Data models (User, Order)
│   │
│   └── test/
│       ├── java/com/automation/
│       │   ├── tests/        # TestNG test classes
│       │   ├── stepdefinitions/  # Cucumber BDD steps
│       │   └── runners/      # Test runners
│       │
│       └── resources/
│           ├── features/     # Cucumber .feature files
│           ├── config/       # Environment configs (qa.properties, uat.properties)
│           └── testdata/     # Test data (JSON files)
│
├── pom.xml                    # Maven build configuration
├── testng.xml                 # TestNG test suite config
├── Dockerfile                 # Docker configuration
├── Jenkinsfile               # CI/CD pipeline (Jenkins)
├── docker-compose.yml        # Docker Compose for multiple test suites
│
├── reports/                  # Test reports (generated)
├── target/                   # Build output (generated)
└── README.md                 # Full documentation
```

---

## 🧪 Common Test Execution Scenarios

### 🚦 I Want to Run Smoke Tests
```powershell
mvn clean test -Dcucumber.filter.tags="@smoke" -DthreadCount=8
```

### 🔄 I Want to Run Regression Tests
```powershell
mvn clean test -Dcucumber.filter.tags="@regression"
```

### 👤 I Want to Run Only User API Tests
```powershell
mvn clean test -Dtest=UserAPITests
```

### 📦 I Want to Run Only Order API Tests
```powershell
mvn clean test -Dtest=OrderAPITests
```

### 🔐 I Want to Run Auth Tests
```powershell
mvn clean test -Dcucumber.filter.tags="@auth"
```

### 🌍 I Want to Run Against Different Environments
```powershell
# QA Environment
mvn clean test -Denv=QA

# UAT Environment
mvn clean test -Denv=UAT

# PROD Environment (be careful!)
mvn clean test -Denv=PROD
```

### ⚡ I Want Faster Test Execution
```powershell
# Run with 16 parallel threads
mvn clean test -DthreadCount=16
```

### 🐳 I Want to Run Tests in Docker
```powershell
docker build -t restassured-framework:latest .
docker run --rm -v ${PWD}/reports:/app/reports restassured-framework:latest
```

---

## 📝 Writing Your First Test

### Option 1: TestNG Test (Java)

Create a file: `src/test/java/com/automation/tests/MyFirstTest.java`

```java
package com.automation.tests;

import com.automation.api.UserAPI;
import com.automation.config.ConfigReader;
import com.automation.pojo.User;
import com.automation.utils.RandomDataGenerator;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class MyFirstTest {
    private UserAPI userAPI;
    
    @BeforeClass
    public void setUp() {
        ConfigReader configReader = ConfigReader.getInstance(Environment.QA);
        userAPI = new UserAPI(configReader.getBaseUri());
    }
    
    @Test
    public void testCreateUser() throws Exception {
        // Arrange
        User user = new User(
            "John",
            "Doe",
            RandomDataGenerator.generateRandomEmail(),
            RandomDataGenerator.generateRandomUsername()
        );
        
        // Act
        Response response = userAPI.createUser(user);
        
        // Assert
        Assert.assertEquals(response.getStatusCode(), 201);
        User created = response.as(User.class);
        Assert.assertNotNull(created.getId());
    }
}
```

### Option 2: Cucumber Test (BDD)

Create a file: `src/test/resources/features/MyFirst.feature`

```gherkin
Feature: My First Test
  As a tester
  I want to test the User API

  @smoke @mytest
  Scenario: Create a new user
    Given I have a valid user with email "john@example.com"
    When I create the user
    Then I should get HTTP 201
    And the user ID should not be empty
```

Then run:
```powershell
mvn clean test -Dtest=CucumberTestRunner -Dcucumber.filter.tags="@mytest"
```

---

## 📊 Viewing Test Reports

### After Test Execution, Report Files Are Located At:

| Report | Location | How to Open |
|--------|----------|------------|
| **ExtentReport** (Beautiful HTML) | `reports/extent-reports/ExtentReport_*.html` | Double-click file |
| **Allure Report** | `target/site/allure-maven-plugin/index.html` | `mvn allure:report` then open |
| **Surefire Report** | `target/surefire-reports/index.html` | Double-click file |
| **Application Logs** | `target/logs/automation.log` | Open in text editor |
| **Error Logs** | `target/logs/errors.log` | Open in text editor |

### View Allure Report in Browser
```powershell
mvn allure:report
allure serve target/allure-results
```

---

## 🔧 Configuration & Environments

### Files Location
```
src/test/resources/config/
├── qa.properties      # QA environment config
├── uat.properties     # UAT environment config
└── prod.properties    # PROD environment config
```

### Switching Environments
```powershell
# Run tests against QA (default)
mvn clean test -Denv=QA

# Run tests against UAT
mvn clean test -Denv=UAT

# Run tests against PROD
mvn clean test -Denv=PROD
```

### Viewing Configuration
Edit the config file to see API endpoints and timeouts:
- QA: Base URI = `https://qa-api.example.com`
- UAT: Base URI = `https://uat-api.example.com`
- PROD: Base URI = `https://api.example.com`

---

## 🆘 Troubleshooting

### ❌ Error: "mvn: command not found"
**Solution:** Install Maven from https://maven.apache.org/download.cgi

### ❌ Error: "Java 17 not found"
**Solution:** Install JDK 17 from https://www.oracle.com/java/technologies/downloads/

### ❌ Tests are failing with 404 errors
**Solution:** Check if the API server is running and the base URI in config file is correct

### ❌ "Port already in use" error
**Solution:** Another service is using that port. Kill the process or wait for it to stop

### ❌ Tests run but no reports generated
**Solution:** Run: `mvn clean test` (ensure clean is included)

---

## 📚 Learning Resources

### 📖 Read These First:
1. **[Maven Commands Guide](./MAVEN_COMMANDS_GUIDE.md)** - All Maven commands
2. **[REST Assured Documentation](MDDocs/RestAssuredCucumberAutomationFrameworkSkeleton.md)** - Full API reference
3. **[Data Utilities Guide](MDDocs/DATA_UTILITIES_GUIDE.md)** - Helper utilities

### 🎓 Useful Links:
- REST Assured: https://rest-assured.io/
- Cucumber: https://cucumber.io/
- TestNG: https://testng.org/
- Maven: https://maven.apache.org/

---

## 👥 Getting Help

| Question | Who to Ask |
|----------|-----------|
| "How do I run tests?" | Check [MAVEN_COMMANDS_GUIDE.md](./MAVEN_COMMANDS_GUIDE.md) |
| "How do I write a test?" | Check [RestAssuredCucumberAutomationFrameworkSkeleton.md](MDDocs/RestAssuredCucumberAutomationFrameworkSkeleton.md) |
| "My test is failing" | Check logs in `target/logs/automation.log` |
| "How do I use utilities?" | Check [DATA_UTILITIES_GUIDE.md](MDDocs/DATA_UTILITIES_GUIDE.md) |
| "Technical questions" | Ask Dheeraj or check the README.md |

---

## ✅ Checklist: First Day Setup

- [ ] Install Java 17
- [ ] Install Maven 3.9+
- [ ] Clone repository
- [ ] Run `mvn clean install`
- [ ] Run `mvn clean test -Dcucumber.filter.tags="@smoke"`
- [ ] Check reports in `reports/extent-reports/`
- [ ] Read [MAVEN_COMMANDS_GUIDE.md](./MAVEN_COMMANDS_GUIDE.md)
- [ ] Read [DATA_UTILITIES_GUIDE.md](MDDocs/DATA_UTILITIES_GUIDE.md)
- [ ] Ask questions if stuck!

---

## 🎯 Your First Week

**Day 1:** Setup + Run existing tests  
**Day 2:** Understand project structure + Read documentation  
**Day 3:** Write your first TestNG test  
**Day 4:** Write your first Cucumber BDD test  
**Day 5:** Contribute a test to the project!

---

## 📞 Need Help?

```powershell
# View logs
cat target/logs/automation.log

# View error logs
cat target/logs/errors.log

# Run single test with debug output
mvn clean test -Dtest=UserAPITests -X

# Generate updated documentation
mvn clean test
```

---

**Welcome to the team! 🎉**

Questions? Ask Dheeraj or your team lead.

Happy testing! 🚀


