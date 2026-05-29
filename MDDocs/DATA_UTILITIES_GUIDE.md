# Enterprise-Grade Data Utilities Guide

## Overview

This guide covers the enterprise-level utilities added to the REST Assured Cucumber Framework for handling serialization, deserialization, complex JSON validation, and external data integration.

## Table of Contents

1. [Serialization Utility](#serialization-utility)
2. [Deserialization Utility](#deserialization-utility)
3. [External Data Provider](#external-data-provider)
4. [Complex JSON Validator](#complex-json-validator)
5. [JSON Schema Matcher](#json-schema-matcher)
6. [Data Validation Builder](#data-validation-builder)
7. [Best Practices](#best-practices)

---

## Serialization Utility

Converts Java objects to JSON format using Jackson or Gson.

### Features
- ✅ Jackson serialization (preferred)
- ✅ Gson serialization
- ✅ Pretty printing support
- ✅ Null value handling
- ✅ HTML escaping control

### Usage Examples

```java
// Using Jackson (recommended)
User user = new User("John", "Doe", "john@example.com");
String json = SerializationUtility.toJson(user);
String prettyJson = SerializationUtility.toJsonPretty(user);

// Using Gson
String gsonJson = SerializationUtility.toJsonUsingGson(user);
String gsonPrettyJson = SerializationUtility.toJsonPrettyUsingGson(user);

// Direct mapper access
ObjectMapper mapper = SerializationUtility.getJacksonMapper();
```

### Configuration

Serialization utilities handle:
- NULL values (included by default)
- Date formatting (not as timestamps)
- HTML escaping (disabled)
- Indentation (pretty printers)

---

## Deserialization Utility

Converts JSON to Java objects using Jackson or Gson.

### Features
- ✅ Direct class deserialization
- ✅ Generic type support (List, Map, etc.)
- ✅ Object type conversion
- ✅ Safe null-returning deserialization
- ✅ Object population

### Usage Examples

```java
// Simple deserialization
String json = "{\"name\": \"John\", \"email\": \"john@example.com\"}";
User user = DeserializationUtility.fromJson(json, User.class);

// Deserialize to List
List<User> users = DeserializationUtility.fromJsonToList(json, User.class);

// Deserialize to Map
Map<String, Object> data = DeserializationUtility.fromJsonToMap(json);

// Safe deserialization (returns null on failure)
User user = DeserializationUtility.fromJsonSafe(json, User.class);

// Type reference for complex generics
List<Map<String, Object>> complexData = DeserializationUtility.fromJson(
    json, 
    new TypeReference<List<Map<String, Object>>>() {}
);

// Convert between types
Map<String, Object> map = // ... some map
User user = DeserializationUtility.convertValue(map, User.class);
```

---

## External Data Provider

Loads test data from various file formats.

### Supported Formats

| Format | Extension | Description |
|--------|-----------|-------------|
| CSV | `.csv` | First row as headers |
| JSON | `.json` | Array or single object |
| Properties | `.properties` | Key-value pairs |

### File Location

Default location: `src/test/resources/testdata/`

### Usage Examples

#### CSV Files

```java
// Load entire CSV
List<Map<String, String>> records = ExternalDataProvider.loadFromCsv("users.csv");

// Get specific value
String email = ExternalDataProvider.getCsvValue("users.csv", 0, "email");

// Iterate records
for (Map<String, String> record : records) {
    String username = record.get("username");
    String password = record.get("password");
}
```

#### JSON Files

```java
// Load entire JSON (array)
List<Map<String, Object>> records = ExternalDataProvider.loadFromJson("users.json");

// Load single object
Map<String, Object> userData = ExternalDataProvider.loadSingleJsonObject("user.json");

// Get specific value
Object username = ExternalDataProvider.getJsonValue("users.json", 0, "username");
```

#### Properties Files

```java
// Load as standard Properties
Properties props = ExternalDataProvider.loadFromProperties("config.properties");

// Load as Map
Map<String, String> config = ExternalDataProvider.loadFromPropertiesAsMap("config.properties");

// Get specific value
String apiKey = ExternalDataProvider.getPropertyValue("config.properties", "api.key");
```

#### Auto-Detection

```java
// Loads based on file extension
List<Map<String, Object>> data = ExternalDataProvider.loadDataByExtension("data.csv");
// or
List<Map<String, Object>> data = ExternalDataProvider.loadDataByExtension("data.json");
```

### Sample CSV Format

```csv
username,password,email,role
user1,Pass@123,user1@example.com,admin
user2,Pass@456,user2@example.com,user
user3,Pass@789,user3@example.com,guest
```

### Sample JSON Format

```json
[
  {
    "username": "user1",
    "password": "Pass@123",
    "email": "user1@example.com",
    "role": "admin"
  },
  {
    "username": "user2",
    "password": "Pass@456",
    "email": "user2@example.com",
    "role": "user"
  }
]
```

---

## Complex JSON Validator

Validates complex JSON responses using fluent API with JSON Path.

### Features
- ✅ JSON path validation
- ✅ Value comparison
- ✅ Type checking
- ✅ Array operations
- ✅ External data validation
- ✅ Comprehensive error reporting
- ✅ Fluent/Builder pattern

### Usage Examples

```java
// Create validator
String jsonResponse = response.getBody().asString();
ComplexJsonValidator validator = new ComplexJsonValidator(jsonResponse);

// Fluent validation chain
validator
    .pathExists("$.user.id")
    .valueEquals("$.user.name", "John")
    .valueNotNull("$.user.email")
    .valueContains("$.user.bio", "developer")
    .arraySize("$.permissions", 3)
    .arrayNotEmpty("$.tags")
    .arrayContains("$.tags", "admin")
    .assertValid();

// Validate against external data
validator.validateAgainstExternalData("$.username", "users.json", "expectedUsername");

// Validate multiple paths
Map<String, Object> expectations = new HashMap<>();
expectations.put("$.user.name", "John");
expectations.put("$.user.email", "john@example.com");
expectations.put("$.user.active", true);
validator.validateMultiple(expectations);

// Get errors
if (!validator.isValid()) {
    List<String> errors = validator.getErrors();
    String errorReport = validator.getErrorsAsString();
    System.out.println(errorReport);
}

// Clear and reuse
validator.clearErrors();
```

### JSON Path Examples

```
$.user.id              → Direct property
$.user.name            → Nested property
$.permissions[0]       → Array element
$.permissions[*]       → All array elements
$.permissions.length() → Array length
$.items[?(@.price < 100)] → Filtered array
```

---

## JSON Schema Matcher

Validates JSON responses against JSON schemas.

### Features
- ✅ Multiple schema versions support (Draft 4, 6, 7, 2019-09)
- ✅ Response and string validation
- ✅ Detailed error reporting
- ✅ Schema validation result object

### Schema Versions

| Version | Use Case |
|---------|----------|
| Draft 4 | Legacy support |
| Draft 6 | Standard choice |
| Draft 7 | Recommended |
| 2019-09 | Latest features |

### Usage Examples

```java
// Simple validation
boolean isValid = JsonSchemaMatcherUtility.validateJsonAgainstSchema(
    jsonString, 
    "user-schema.json"
);

// Validate REST response
boolean isValid = JsonSchemaMatcherUtility.validateResponseAgainstSchema(
    response, 
    "user-schema.json"
);

// Detailed validation result
JsonSchemaMatcherUtility.SchemaValidationResult result = 
    JsonSchemaMatcherUtility.validateJsonWithDetails(jsonString, "user-schema.json");

if (result.isValid()) {
    System.out.println("Validation passed");
} else {
    System.out.println("Errors: " + result.getErrors());
    System.out.println("Error count: " + result.getErrorCount());
}

// Check schema file exists
if (JsonSchemaMatcherUtility.schemaFileExists("user-schema.json")) {
    // validate...
}
```

### Sample JSON Schema

```json
{
  "$schema": "http://json-schema.org/draft-07/schema#",
  "type": "object",
  "properties": {
    "id": {
      "type": "integer"
    },
    "name": {
      "type": "string",
      "minLength": 1
    },
    "email": {
      "type": "string",
      "format": "email"
    },
    "age": {
      "type": "integer",
      "minimum": 0,
      "maximum": 150
    },
    "active": {
      "type": "boolean"
    }
  },
  "required": ["id", "name", "email"]
}
```

---

## Data Validation Builder

Master utility combining all validation capabilities with fluent API.

### Features
- ✅ Status code validation
- ✅ Schema validation
- ✅ JSON path validation
- ✅ Array operations
- ✅ External data validation
- ✅ Object deserialization
- ✅ Comprehensive error reporting
- ✅ Builder/Fluent pattern

### Usage Examples

#### Basic Example

```java
Response response = given()
    .get("/api/users/1")
    .then()
    .extract()
    .response();

new DataValidationBuilder(response)
    .validateStatusCode(200)
    .validateJsonPath("$.id", 1)
    .validateJsonPath("$.name", "John")
    .assertIsValid();
```

#### Advanced Example

```java
new DataValidationBuilder(response)
    .validateStatusCode(200)
    .validateAgainstSchema("user-schema.json")
    .validateJsonPath("$.user.id", 123)
    .validateJsonPath("$.user.email", "john@example.com")
    .validateJsonPathNotNull("$.user.createdAt")
    .validateArraySize("$.permissions", 3)
    .validateArrayContains("$.roles", "admin")
    .validateAgainstExternalData("$.username", "users.json", "expectedUsername")
    .printValidationReport()
    .assertIsValid();
```

#### With Deserialization

```java
DataValidationBuilder builder = new DataValidationBuilder(response);
builder.validateStatusCode(200);

// Deserialize to object
User user = builder.deserializeTo(User.class);
System.out.println("User: " + user.getName());

builder.assertIsValid();
```

#### Error Handling

```java
DataValidationBuilder builder = new DataValidationBuilder(response);
builder.validateStatusCode(200)
       .validateJsonPath("$.user.id", 999); // Will fail

if (!builder.isValid()) {
    System.out.println("Errors: " + builder.getErrorsAsString());
} else {
    System.out.println("All validations passed");
}
```

#### JSON String Validation

```java
String jsonBody = "{\"name\": \"John\", \"email\": \"john@example.com\"}";

new DataValidationBuilder(jsonBody)
    .validateJsonPath("$.name", "John")
    .validateJsonPathType("$.email", String.class)
    .assertIsValid();
```

---

## Best Practices

### 1. Serialization/Deserialization

```java
// ✅ GOOD: Use utilities for consistent handling
String json = SerializationUtility.toJson(user);
User user = DeserializationUtility.fromJson(json, User.class);

// ❌ BAD: Manual ObjectMapper usage
ObjectMapper mapper = new ObjectMapper();
String json = mapper.writeValueAsString(user);
```

### 2. External Data Management

```java
// ✅ GOOD: Centralize test data
List<Map<String, String>> users = ExternalDataProvider.loadFromCsv("users.csv");
for (Map<String, String> userData : users) {
    testUserCreation(userData);
}

// ❌ BAD: Hardcoded test data
String username = "testuser";
String password = "Test@123";
```

### 3. JSON Validation

```java
// ✅ GOOD: Use ComplexJsonValidator for clarity
new ComplexJsonValidator(jsonBody)
    .valueEquals("$.status", "success")
    .valueNotNull("$.data")
    .assertValid();

// ❌ BAD: Manual JSON checking
JsonNode node = objectMapper.readTree(jsonBody);
Assert.assertEquals(node.get("status").asText(), "success");
```

### 4. Schema Validation

```java
// ✅ GOOD: Always validate against schema
new DataValidationBuilder(response)
    .validateStatusCode(200)
    .validateAgainstSchema("user-schema.json")
    .assertIsValid();

// ❌ BAD: Skip schema validation
Assert.assertEquals(response.statusCode(), 200);
```

### 5. Builder Pattern

```java
// ✅ GOOD: Fluent, readable validation
new DataValidationBuilder(response)
    .validateStatusCode(200)
    .validateJsonPath("$.user.id", 1)
    .validateJsonPath("$.user.name", "John")
    .validateArraySize("$.permissions", 3)
    .printValidationReport()
    .assertIsValid();

// ❌ BAD: Scattered validation code
Assert.assertEquals(response.statusCode(), 200);
int userId = response.jsonPath().getInt("$.user.id");
Assert.assertEquals(userId, 1);
```

### 6. Data Driven Testing

```java
// ✅ GOOD: Use external data for parameterized tests
@Test
public void testUserCreation() throws IOException {
    List<Map<String, String>> users = ExternalDataProvider.loadFromCsv("users.csv");
    for (Map<String, String> userData : users) {
        Response response = createUser(userData);
        new DataValidationBuilder(response)
            .validateStatusCode(201)
            .assertIsValid();
    }
}
```

### 7. Error Handling

```java
// ✅ GOOD: Capture and log errors
DataValidationBuilder builder = new DataValidationBuilder(response);
builder.validateStatusCode(200)
       .validateJsonPath("$.id", expectedId);

if (!builder.isValid()) {
    logger.error("Validation failed: " + builder.getErrorsAsString());
    builder.assertIsValid(); // Throw assertion error
}

// ✅ GOOD: Use printValidationReport()
builder.printValidationReport();
```

### 8. File Organization

```
src/test/resources/
├── testdata/
│   ├── users.csv
│   ├── users.json
│   ├── orders.csv
│   └── test-config.properties
├── schemas/
│   ├── user-schema.json
│   ├── order-schema.json
│   └── product-schema.json
└── features/
    └── *.feature
```

---

## Integration with Other Utilities

### With AssertionsUtility

```java
Response response = given().get("/api/users/1").then().extract().response();

// Combine validation approaches
AssertionsUtility.assertStatusCode(response, 200);
new DataValidationBuilder(response)
    .validateJsonPath("$.name", "John")
    .assertIsValid();
```

### With RetryUtil

```java
RetryUtil.executeWithRetry(new RetryUtil.RetryAction<Void>() {
    @Override
    public Void execute() throws Exception {
        Response response = given().get("/api/users/1").then().extract().response();
        new DataValidationBuilder(response)
            .validateStatusCode(200)
            .validateAgainstSchema("user-schema.json")
            .assertIsValid();
        return null;
    }
});
```

### With HamcrestAssertionUtility

```java
Response response = given().get("/api/users").then().extract().response();

HamcrestAssertionUtility.assertStatusCodeEquals(response, 200);
String jsonResponse = response.getBody().asString();
new DataValidationBuilder(jsonResponse)
    .validateArrayNotEmpty("$.users")
    .assertIsValid();
```

---

## Troubleshooting

### JSON Path Not Found

```java
// Issue: PathNotFoundException when JSON path doesn't exist
// Solution: Check path syntax
validator.pathExists("$.users[0].email"); // Use [0] for arrays
validator.pathExists("$.user"); // Not $.users
```

### Deserialization Errors

```java
// Issue: JSON-to-object conversion fails
// Solution: Ensure class has proper getters/setters or @JsonProperty annotations
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class User {
    @JsonProperty("user_id")
    private Long id;
}
```

### Schema Validation File Not Found

```java
// Issue: Schema file not found
// Solution: Check file location and extension
// Expected: src/test/resources/schemas/user-schema.json
JsonSchemaMatcherUtility.schemaFileExists("user-schema.json");
```

### CSV Parsing Issues

```java
// Issue: CSV headers not recognized
// Solution: Ensure first row contains headers
// Load with header handling
List<Map<String, String>> records = ExternalDataProvider.loadFromCsv("data.csv");
```

---

## Summary

These enterprise-grade utilities provide:

1. **Unified Serialization/Deserialization** - Consistent JSON handling
2. **Flexible Data Loading** - Multiple file format support
3. **Comprehensive Validation** - JSON paths, arrays, types, and schemas
4. **Fluent API** - Readable, chainable validation
5. **Centralized Configuration** - Messages and external data management
6. **Error Reporting** - Detailed, actionable error messages

Together, they enable enterprise-level API automation testing with maintainability, readability, and scalability.

