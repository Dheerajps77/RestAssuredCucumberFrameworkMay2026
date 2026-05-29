# Data Utilities Demo - Quick Guide

## Overview

The `DataUtilitiesDemoTest` class demonstrates how to use the enterprise-grade data utilities for API testing. It shows real-world examples of reading test data and validating API responses.

## Sample Files Used

### 1. **CSV File** (`users.csv`)
```csv
username,firstName,lastName,email,password
john.doe,John,Doe,john.doe@example.com,Pass@123
jane.smith,Jane,Smith,jane.smith@example.com,Pass@456
```

**Location:** `src/test/resources/testdata/users.csv`

### 2. **JSON File** (`users.json`)
```json
[
  {
    "firstName": "John",
    "lastName": "Doe",
    "email": "john.doe@example.com",
    "username": "john.doe"
  }
]
```

**Location:** `src/test/resources/testdata/users.json`

### 3. **Properties File** (`test-data.properties`)
```properties
user.firstName=John
user.lastName=Doe
user.email=john.doe@example.com
user.username=john.doe
```

**Location:** `src/test/resources/testdata/test-data.properties`

---

## Demo Examples

### Demo 1: Load from CSV and Validate
**What it does:**
- Loads user data from CSV file
- Creates User object from CSV data
- Serializes to JSON
- Creates user via API
- Validates response using DataValidationBuilder

**Key Methods:**
```java
ExternalDataProvider.loadFromCsv("users.csv")
SerializationUtility.toJsonPretty(user)
new DataValidationBuilder(response)
    .validateStatusCode(201)
    .validateJsonPath("$.username", expectedValue)
    .assertIsValid()
```

### Demo 2: Load from JSON and Validate
**What it does:**
- Loads user data from JSON file
- Deserializes JSON to User object
- Creates user via API
- Validates response using ComplexJsonValidator

**Key Methods:**
```java
ExternalDataProvider.loadFromJson("users.json")
DeserializationUtility.fromJson(json, User.class)
new ComplexJsonValidator(responseJson)
    .valueEquals("$.username", expectedValue)
    .assertValid()
```

### Demo 3: Validate Against Properties
**What it does:**
- Loads configuration from properties file
- Creates user with properties data
- Validates response against external properties

**Key Methods:**
```java
ExternalDataProvider.loadFromProperties("test-data.properties")
new DataValidationBuilder(response)
    .validateAgainstExternalData("$.firstName", "test-data.properties", "user.firstName")
    .assertIsValid()
```

### Demo 4: Complete End-to-End Validation
**What it does:**
- Loads from multiple data sources (CSV, JSON, Properties)
- Creates complex user object
- Performs comprehensive validation
- Includes schema validation
- Deserializes response

**Key Workflow:**
```
Load Data → Serialize → Create User → Call API → Validate → Deserialize
```

### Demo 5: Fetch and Complex Validation
**What it does:**
- Fetches user from API
- Validates with chained matchers
- Type checking
- Null checking

**Key Methods:**
```java
new ComplexJsonValidator(jsonBody)
    .pathExists("$.id")
    .valueNotNull("$.username")
    .valueIsType("$.id", Integer.class)
    .assertValid()
```

### Demo 6: Batch Validation
**What it does:**
- Loads multiple records from CSV
- Processes each record
- Creates and validates all users
- Demonstrates iteration pattern

---

## Running the Demo Tests

### Run All Demos
```bash
mvn test -Dtest=DataUtilitiesDemoTest
```

### Run Specific Demo
```bash
mvn test -Dtest=DataUtilitiesDemoTest#demo1_CreateUserFromCsv
mvn test -Dtest=DataUtilitiesDemoTest#demo2_CreateUserFromJson
mvn test -Dtest=DataUtilitiesDemoTest#demo3_ValidateAgainstProperties
mvn test -Dtest=DataUtilitiesDemoTest#demo4_CompleteEndToEndValidation
mvn test -Dtest=DataUtilitiesDemoTest#demo5_FetchAndValidate
mvn test -Dtest=DataUtilitiesDemoTest#demo6_BatchValidation
```

---

## Output Examples

### Console Output for Demo 1:
```
========== DEMO 1: CSV Data Loading ==========
Step 1: Loading user data from CSV file (users.csv)
CSV Data loaded: {username=john.doe, firstName=John, ...}

Step 2: Creating user object from CSV data
User object created: John Doe

Step 3: Serializing user to JSON
Serialized JSON:
{
  "id" : null,
  "firstName" : "John",
  "lastName" : "Doe",
  ...
}

Step 4: Creating user via API
Step 5: Validating response with DataValidationBuilder

========== VALIDATION REPORT ==========
Valid: true
Expected Status Code: 201
Actual Status Code: 201
JSON Validation Errors: 0
=========================================

✓ DEMO 1 PASSED: CSV data successfully loaded and validated
```

---

## Key Utilities Overview

| Utility | Purpose | Use Case |
|---------|---------|----------|
| **SerializationUtility** | Object → JSON | Convert objects for logging/sending |
| **DeserializationUtility** | JSON → Object | Parse API responses |
| **ExternalDataProvider** | Load data files | Read CSV, JSON, Properties |
| **ComplexJsonValidator** | Validate JSON paths | Custom path validation |
| **JsonSchemaMatcherUtility** | Schema validation | Validate against schemas |
| **DataValidationBuilder** | Master validator | Comprehensive validation |

---

## Best Practices from Demo

1. **Load data first** - Always load external data before creating objects
2. **Serialize for logging** - Use SerializationUtility to log objects
3. **Use builders** - Chain validators for readable code
4. **Multiple validations** - Validate status, paths, types, and schema
5. **Error handling** - Check validation results and print reports
6. **Batch operations** - Iterate and validate multiple records

---

## Modifying the Demo

### Add More Test Data
Edit the CSV, JSON, or Properties files in `src/test/resources/testdata/`

### Add Schema Validation
Place your schema file in `src/test/resources/schemas/` and uncomment the schema validation code in Demo 4

### Adjust Endpoints
Modify the `baseUri` in setup or update your configuration files

### Add More Demos
Create new test methods following the same pattern

---

## Troubleshooting

### File Not Found Error
- Check file location: `src/test/resources/testdata/`
- Verify file names match exactly (case-sensitive)

### Deserialization Errors
- Ensure JSON structure matches POJO
- Check for null values
- Use `@JsonProperty` annotations for name mismatches

### Validation Failures
- Review the validation report output
- Check expected vs actual values
- Verify API is returning correct format

### Schema Validation Errors
- Verify schema file exists: `src/test/resources/schemas/`
- Check schema is valid JSON
- Ensure response matches schema format

---

## Next Steps

After running these demos, you can:

1. **Create your own tests** using the same patterns
2. **Customize data files** with your actual test data
3. **Add schema files** for your API responses
4. **Build complex validations** combining multiple approaches
5. **Integrate with CI/CD** using Maven profiles

---

## Summary

These demos show practical examples of:
- ✅ Reading test data from multiple sources
- ✅ Creating objects from external data
- ✅ Making API calls
- ✅ Validating responses comprehensively
- ✅ Using fluent, readable assertions
- ✅ Handling errors professionally

All following enterprise-level best practices for test automation!

