# Assertion Utilities Guide - Complete Reference

## Table of Contents
1. [Hard Assertions](#hard-assertions)
2. [Soft Assertions](#soft-assertions)
3. [Hamcrest Assertions](#hamcrest-assertions)
4. [Complex JSON Assertions](#complex-json-assertions)
5. [Comparison Table](#comparison-table)
6. [Examples](#examples)

---

## Hard Assertions

### Overview
- **What**: Traditional assertions that stop execution immediately on failure
- **When to use**: When one failure should stop the entire test
- **Error handling**: Throws AssertionError immediately
- **Best for**: Critical checks where subsequent assertions shouldn't run

### Class: `HardAssertions`

### String Assertions

```java
// Assert strings are equal (case-sensitive)
HardAssertions.assertEquals("john@example.com", "john@example.com", "Email should match");
// ✓ Pass: Values match
// ✗ Fail: Test stops immediately

// Assert string contains substring
HardAssertions.assertContains("john@example.com", "@example.com", "Email should contain domain");
// ✓ Pass: Substring found
// ✗ Fail: Test stops

// Assert strings are not equal
HardAssertions.assertNotEquals("john@example.com", "jane@example.com", "Emails should not match");
// ✓ Pass: Values differ
// ✗ Fail: Test stops

// Assert string is empty
HardAssertions.assertEmpty("", "String should be empty");
// ✓ Pass: String is empty
// ✗ Fail: Test stops

// Assert string is not empty
HardAssertions.assertNotEmpty("john", "Name should not be empty");
// ✓ Pass: String has content
// ✗ Fail: Test stops
```

### Numeric Assertions

```java
// Assert integers equal
HardAssertions.assertEquals(200, 200, "Status code should be 200");
// ✓ Pass: 200 == 200
// ✗ Fail: Test stops

// Assert long values equal
HardAssertions.assertEquals(1234567890L, 1234567890L, "ID should match");
// ✓ Pass: Values match
// ✗ Fail: Test stops

// Assert double with delta (tolerance)
HardAssertions.assertEquals(10.5, 10.50, 0.01, "Price should be 10.5 (±0.01)");
// ✓ Pass: Difference within delta
// ✗ Fail: Test stops

// Assert greater than
HardAssertions.assertGreaterThan(25, 18, "Age should be greater than 18");
// ✓ Pass: 25 > 18
// ✗ Fail: Test stops

// Assert less than
HardAssertions.assertLessThan(15, 18, "Age should be less than 18");
// ✓ Pass: 15 < 18
// ✗ Fail: Test stops

// Assert greater than or equal
HardAssertions.assertGreaterThanOrEqual(20, 18, "Age should be >= 18");
// ✓ Pass: 20 >= 18
// ✗ Fail: Test stops

// Assert less than or equal
HardAssertions.assertLessThanOrEqual(18, 21, "Age should be <= 21");
// ✓ Pass: 18 <= 21
// ✗ Fail: Test stops
```

### Boolean Assertions

```java
// Assert true
HardAssertions.assertTrue(user.isActive(), "User should be active");
// ✓ Pass: Condition is true
// ✗ Fail: Test stops

// Assert false
HardAssertions.assertFalse(user.isDeleted(), "User should not be deleted");
// ✓ Pass: Condition is false
// ✗ Fail: Test stops
```

### Object Assertions

```java
// Assert not null
HardAssertions.assertNotNull(user, "User object should not be null");
// ✓ Pass: Object exists
// ✗ Fail: Test stops

// Assert null
HardAssertions.assertNull(errorMessage, "No error message should exist");
// ✓ Pass: Object is null
// ✗ Fail: Test stops

// Assert objects equal
HardAssertions.assertEquals(actualUser, expectedUser, "Users should match");
// ✓ Pass: Objects equal
// ✗ Fail: Test stops

// Assert objects not equal
HardAssertions.assertNotEquals(user1, user2, "Users should be different");
// ✓ Pass: Objects differ
// ✗ Fail: Test stops
```

### Array Assertions

```java
// Assert array contains element
HardAssertions.assertArrayContains(skills, "Java", "Skills should include Java");
// ✓ Pass: Element found
// ✗ Fail: Test stops

// Assert array length
HardAssertions.assertArrayLength(users, 5, "Array should have 5 users");
// ✓ Pass: Length matches
// ✗ Fail: Test stops
```

### HTTP Response Assertions

```java
// Assert specific status code
HardAssertions.assertStatusCode(200, 200, "Should return 200 OK");
HardAssertions.assertStatusCode(201, 201, "Should return 201 Created");

// Assert status codes with convenience methods
HardAssertions.assertStatusOk(response.statusCode(), "API should return OK");
HardAssertions.assertStatusCreated(response.statusCode(), "Resource should be created");
HardAssertions.assertStatusBadRequest(response.statusCode(), "Should return bad request");
HardAssertions.assertStatusUnauthorized(response.statusCode(), "Should be unauthorized");
HardAssertions.assertStatusForbidden(response.statusCode(), "Should be forbidden");
HardAssertions.assertStatusNotFound(response.statusCode(), "Should not find resource");
HardAssertions.assertStatusServerError(response.statusCode(), "Server error occurred");

// Assert success range (200-299)
HardAssertions.assertStatusSuccess(response.statusCode(), "Should be successful response");
```

---

## Soft Assertions

### Overview
- **What**: Assertions that continue execution even if they fail
- **When to use**: When you want to collect multiple failures and report them all
- **Error handling**: Collects failures and throws at `assertAll()`
- **Best for**: Testing multiple related conditions in one test

### Class: `SoftAssertions`

### Creating Instance

```java
SoftAssertions softAssert = new SoftAssertions();

// All assertion methods are same as HardAssertions
// But test continues even if assertion fails!
```

### String Assertions (Soft)

```java
SoftAssertions softAssert = new SoftAssertions();

softAssert.assertEquals("john@example.com", "john@example.com", "Email 1 should match");
softAssert.assertEquals("jane@example.com", "john@example.com", "Email 2 should match");
// ⚠ Soft: Second assertion failed but test continues
softAssert.assertContains("domain.com", ".com", "Should contain domain");

// At end of test - Report all failures
softAssert.assertAll();
// ✗ Now throws AssertionError with all failures
```

### Complete Soft Assertion Methods

```java
SoftAssertions softAssert = new SoftAssertions();

// Strings
softAssert.assertEquals("actual", "expected", "Message");
softAssert.assertContains("string", "substring", "Message");
softAssert.assertNotEquals("a", "b", "Message");
softAssert.assertEmpty("", "Message");
softAssert.assertNotEmpty("text", "Message");

// Numbers
softAssert.assertEquals(10, 10, "Message");
softAssert.assertEquals(10L, 10L, "Message");
softAssert.assertEquals(10.5, 10.51, 0.05, "Message");
softAssert.assertGreaterThan(20, 18, "Message");
softAssert.assertLessThan(10, 20, "Message");
softAssert.assertGreaterThanOrEqual(20, 18, "Message");
softAssert.assertLessThanOrEqual(10, 20, "Message");

// Booleans
softAssert.assertTrue(condition, "Message");
softAssert.assertFalse(condition, "Message");

// Objects
softAssert.assertNotNull(obj, "Message");
softAssert.assertNull(obj, "Message");
softAssert.assertEquals(obj1, obj2, "Message");
softAssert.assertNotEquals(obj1, obj2, "Message");

// Arrays
softAssert.assertArrayContains(array, element, "Message");
softAssert.assertArrayLength(array, 5, "Message");

// HTTP
softAssert.assertStatusCode(200, 200, "Message");
softAssert.assertStatusSuccess(200, "Message");
```

### Assertion Information Methods

```java
SoftAssertions softAssert = new SoftAssertions();

// Run multiple assertions
softAssert.assertEquals(1, 1, "First");
softAssert.assertEquals(2, 3, "Second");  // Fails
softAssert.assertEquals(3, 3, "Third");

// Get information
int total = softAssert.getTotalAssertions();        // 3
int passed = softAssert.getPassedCount();           // 2
int failed = softAssert.getFailureCount();          // 1
boolean hasFailures = softAssert.hasFailures();    // true

// Get all failure messages
List<String> failures = softAssert.getFailureMessages();
for (String failure : failures) {
    System.out.println(failure);
}

// Print summary
softAssert.printFailures();
// Output:
// ═══════════════════════════════════════════════════════
// ✗ Soft Assertions Failed!
// Total Assertions: 3
// Passed: 2
// Failed: 1
// ───────────────────────────────────────────────────────
// [#2] Second | Expected: 3 but got: 2
// ═══════════════════════════════════════════════════════

// Reset for reuse
softAssert.reset();  // Clear failures and count
```

### Usage Pattern

```java
@Test
public void testUserProfile() {
    SoftAssertions softAssert = new SoftAssertions();
    
    User user = getUserData();
    
    // Multiple checks - continue even if some fail
    softAssert.assertNotNull(user, "User should not be null");
    softAssert.assertEquals(user.getName(), "John", "Name should be John");
    softAssert.assertEquals(user.getEmail(), "john@example.com", "Email should match");
    softAssert.assertGreaterThan(user.getAge(), 18, "Should be adult");
    softAssert.assertTrue(user.isActive(), "User should be active");
    
    // Report all failures at once
    softAssert.assertAll();
    // ✓ If all pass - test passes
    // ✗ If any fail - throws AssertionError with all failures
}
```

---

## Hamcrest Assertions

### Overview
- **What**: Fluent, readable assertion syntax using Hamcrest matchers
- **When to use**: When you want expressive, readable assertions with better error messages
- **Error handling**: Better error messages and more flexibility
- **Best for**: Professional test code with excellent readability

### Class: `HamcrestAssertions`

### String Assertions (Hamcrest)

```java
// Assert equals
HamcrestAssertions.assertStringEquals("Email matches", "john@example.com", "john@example.com");

// Assert contains
HamcrestAssertions.assertStringContains("Contains domain", "john@example.com", "@example.com");

// Assert starts with
HamcrestAssertions.assertStringStartsWith("Has prefix", "john_123", "john");

// Assert ends with
HamcrestAssertions.assertStringEndsWith("Has suffix", "john_123", "_123");

// Assert empty
HamcrestAssertions.assertStringEmpty("Should be empty", "");

// Assert not empty
HamcrestAssertions.assertStringNotEmpty("Should have value", "john");

// Assert matches regex
HamcrestAssertions.assertStringMatches("Valid email", "john@example.com", ".*@.*\\..*");
```

### Numeric Assertions (Hamcrest)

```java
// Assert equals
HamcrestAssertions.assertNumberEquals("Status code", 200, 200);

// Assert with delta (floating point)
HamcrestAssertions.assertNumberEquals("Price close to", 10.5, 10.49, 0.05);

// Assert greater than
HamcrestAssertions.assertGreaterThan("Age check", 25, 18);

// Assert greater than or equal
HamcrestAssertions.assertGreaterThanOrEqual("Age check", 20, 18);

// Assert less than
HamcrestAssertions.assertLessThan("Age check", 15, 18);

// Assert less than or equal
HamcrestAssertions.assertLessThanOrEqual("Age check", 18, 21);
```

### Boolean Assertions (Hamcrest)

```java
// Assert true
HamcrestAssertions.assertTrue("User active", user.isActive());

// Assert false
HamcrestAssertions.assertFalse("Not deleted", user.isDeleted());
```

### Object Assertions (Hamcrest)

```java
// Assert not null
HamcrestAssertions.assertNotNull("User exists", user);

// Assert null
HamcrestAssertions.assertNull("No error", error);

// Assert equal
HamcrestAssertions.assertEquals("Objects match", actualUser, expectedUser);

// Assert not equal
HamcrestAssertions.assertNotEquals("Different objects", user1, user2);

// Assert instance of
HamcrestAssertions.assertInstanceOf("Is Map", response, Map.class);
```

### Collection Assertions (Hamcrest)

```java
// Assert contains item
HamcrestAssertions.assertCollectionContains("Has Java", skills, "Java");

// Assert collection size
HamcrestAssertions.assertCollectionSize("Has 5 items", users, 5);

// Assert empty
HamcrestAssertions.assertCollectionEmpty("Empty list", emptyList);

// Assert contains all items
HamcrestAssertions.assertCollectionContainsAll("Has all skills", 
    skills, "Java", "Python", "Selenium");
```

### Array Assertions (Hamcrest)

```java
// Assert array contains
HamcrestAssertions.assertArrayContains("Has Java", skills, "Java");

// Assert array length
HamcrestAssertions.assertArrayLength("5 items", skills, 5);
```

### HTTP Assertions (Hamcrest)

```java
// Assert status code
HamcrestAssertions.assertStatusCode("Response status", 200, 200);

// Assert success status (200-299)
HamcrestAssertions.assertStatusSuccess("Successful response", 200);
```

### Custom Matchers (Hamcrest)

```java
// Using single matcher
HamcrestAssertions.assertWithMatcher("Custom check", value, 
    is(greaterThan(18)));

// Using all matchers (AND logic)
HamcrestAssertions.assertWithAllMatchers("All must match", value,
    greaterThan(0),
    lessThan(100),
    notNullValue());

// Using any matcher (OR logic)
HamcrestAssertions.assertWithAnyMatcher("Any must match", value,
    equalTo("active"),
    equalTo("pending"),
    equalTo("completed"));
```

### Complex Hamcrest Examples

```java
// Example: Hamcrest matchers from import
import static org.hamcrest.Matchers.*;

// Combine multiple conditions
assertThat("Status should be success", 
    200, allOf(
        greaterThan(199),
        lessThan(300),
        equalTo(200)
    ));

// Match any condition
assertThat("Status should be error",
    500, anyOf(
        equalTo(500),
        equalTo(501),
        equalTo(502)
    ));

// Use not
assertThat("Should not be null", user, not(nullValue()));

// Use is (syntactic sugar)
assertThat("Should be empty", list, is(empty()));
```

---

## Complex JSON Assertions

### Overview
- **Class**: `ComplexJsonAssertionUtility`
- **Purpose**: Simple utility for asserting values from complex JSON structures
- **Features**: 
  - No lambda functions (simple, readable code)
  - JSONPath support for nested structures
  - Easy extraction and assertion
  - Clear error messages
- **Best for**: Testing API responses with complex nested JSON

### Simple Value Assertions

```java
Response response = given().get("/api/users/123").then().extract().response();

// Assert string value from JSON
ComplexJsonAssertionUtility.assertJsonStringValue(
    response, 
    "user.name",                    // JSONPath
    "John Doe",                     // Expected value
    "User name should be John"      // Message
);

// Assert integer value
ComplexJsonAssertionUtility.assertJsonIntValue(
    response,
    "user.id",
    123,
    "User ID should be 123"
);

// Assert double value (with tolerance)
ComplexJsonAssertionUtility.assertJsonDoubleValue(
    response,
    "user.salary",
    50000.00,
    0.01,  // delta
    "Salary should be 50000"
);

// Assert boolean value
ComplexJsonAssertionUtility.assertJsonBooleanValue(
    response,
    "user.isActive",
    true,
    "User should be active"
);
```

### Array/List Assertions

```java
// Assert array size
ComplexJsonAssertionUtility.assertJsonArraySize(
    response,
    "user.skills",      // JSONPath to array
    3,                  // Expected size
    "User should have 3 skills"
);

// Assert array contains value
ComplexJsonAssertionUtility.assertJsonArrayContains(
    response,
    "user.skills",      // Array path
    "Java",             // Value to find
    "Skills should include Java"
);

// Assert array is empty
ComplexJsonAssertionUtility.assertJsonArrayEmpty(
    response,
    "user.addresses",
    "No addresses registered"
);

// Assert array is not empty
ComplexJsonAssertionUtility.assertJsonArrayNotEmpty(
    response,
    "user.skills",
    "User should have skills"
);
```

### Nested Object Assertions

```java
// Assert nested property
ComplexJsonAssertionUtility.assertNestedObjectProperty(
    response,
    "user.address.city",    // Deeply nested path
    "New York",
    "City should be New York"
);

// Assert nested object exists
ComplexJsonAssertionUtility.assertNestedObjectExists(
    response,
    "user.address",
    "Address should exist"
);
```

### Nested Array Assertions

```java
// Assert value in nested array
ComplexJsonAssertionUtility.assertNestedArrayValue(
    response,
    "users[0].skills[0]",   // Nested array path
    "Java",
    "First skill of first user should be Java"
);

// Assert size of nested array
ComplexJsonAssertionUtility.assertNestedArraySize(
    response,
    "users[0].skills",
    5,
    "First user should have 5 skills"
);
```

### Helper Extraction Methods

```java
// Extract any value
Object value = ComplexJsonAssertionUtility.extractValue(response, "user.name");

// Extract string
String name = ComplexJsonAssertionUtility.extractStringValue(response, "user.name");

// Extract integer
Integer age = ComplexJsonAssertionUtility.extractIntValue(response, "user.age");

// Extract double
Double salary = ComplexJsonAssertionUtility.extractDoubleValue(response, "user.salary");

// Extract boolean
Boolean isActive = ComplexJsonAssertionUtility.extractBooleanValue(response, "user.isActive");

// Extract array/list
List<?> skills = ComplexJsonAssertionUtility.extractArrayValues(response, "user.skills");

// Extract object as Map
Map<String, Object> address = ComplexJsonAssertionUtility.extractObjectAsMap(response, "user.address");

// Get entire response as Map
Map<String, Object> responseMap = ComplexJsonAssertionUtility.getResponseAsMap(response);

// Get entire response as List (when response is array)
List<?> responseList = ComplexJsonAssertionUtility.getResponseAsList(response);
```

### Debugging Methods

```java
// Print value at JSONPath
ComplexJsonAssertionUtility.printJsonValue(response, "user.name");
// Output:
// ═════════════════════════════════════════════════════════
// JSONPath: user.name
// Value: John Doe
// Type: String
// ═════════════════════════════════════════════════════════

// Print entire response
ComplexJsonAssertionUtility.printFullResponse(response);
// Shows entire JSON formatted nicely

// Print all properties at JSONPath level
ComplexJsonAssertionUtility.printObjectProperties(response, "user");
// Output shows all keys and their types at that level
```

### Complex JSON Example

```java
// JSON Response:
// {
//   "id": 1,
//   "users": [
//     {
//       "id": 101,
//       "name": "John",
//       "address": {
//         "city": "NYC",
//         "zipCode": "10001"
//       },
//       "skills": ["Java", "Python", "Selenium"]
//     },
//     {
//       "id": 102,
//       "name": "Jane",
//       "address": {
//         "city": "LA",
//         "zipCode": "90001"
//       },
//       "skills": ["JavaScript", "React"]
//     }
//   ]
// }

Response response = given().get("/api/data").then().extract().response();

// Test this complex JSON
ComplexJsonAssertionUtility.assertJsonIntValue(response, "id", 1, "ID should be 1");

ComplexJsonAssertionUtility.assertJsonArraySize(response, "users", 2, "Should have 2 users");

ComplexJsonAssertionUtility.assertNestedObjectProperty(
    response, "users[0].name", "John", "First user name");

ComplexJsonAssertionUtility.assertNestedObjectProperty(
    response, "users[0].address.city", "NYC", "First user city");

ComplexJsonAssertionUtility.assertNestedArrayValue(
    response, "users[0].skills[0]", "Java", "First skill of first user");

ComplexJsonAssertionUtility.assertJsonArrayContains(
    response, "users[1].skills", "React", "Second user has React skill");

// Debug if needed
ComplexJsonAssertionUtility.printFullResponse(response);
ComplexJsonAssertionUtility.printObjectProperties(response, "users[0]");
```

---

## Comparison Table

| Feature | Hard Assertions | Soft Assertions | Hamcrest | Complex JSON |
|---------|-----------------|-----------------|----------|--------------|
| **Execution** | Stops on failure | Continues | Stops on failure | Continues |
| **Error Reports** | Single error | All errors at end | Clear matcher message | Clear path message |
| **Readability** | Good | Good | Excellent | Excellent |
| **Flexibility** | Limited | Limited | High (custom matchers) | Medium |
| **Best For** | Critical checks | Multiple checks | Professional code | Nested JSON |
| **JSONPath** | No | No | No | Yes |
| **Setup Needed** | None | Create instance | No | No |
| **Default Import** | Static | Create instance | Static | Static |

---

## Examples

### Example 1: Hard Assertions (Stop on Fail)

```java
@Test
public void testUserCreation() {
    Response response = given()
        .contentType(ContentType.JSON)
        .body(new User("John", "john@example.com"))
    .when()
        .post("/api/users")
    .then()
        .extract()
        .response();
    
    // Hard assertions - stop on first failure
    HardAssertions.assertStatusCode(response.statusCode(), 201, 
        "Should create user with 201");
    
    HardAssertions.assertJsonStringValue(response, "name", "John",
        "Name should be John");
    
    HardAssertions.assertJsonStringValue(response, "email", "john@example.com",
        "Email should match");
    
    HardAssertions.assertNotNull(response.jsonPath().getInt("id"),
        "ID should be assigned");
}
```

### Example 2: Soft Assertions (Collect All Failures)

```java
@Test
public void testUserProfile() {
    Response response = given()
        .pathParam("userId", 123)
    .when()
        .get("/api/users/{userId}")
    .then()
        .extract()
        .response();
    
    SoftAssertions softAssert = new SoftAssertions();
    
    // All assertions run, failures collected
    softAssert.assertEquals(response.statusCode(), 200, "Should be 200 OK");
    softAssert.assertJsonStringValue(response, "name", "John", "Name should match");
    softAssert.assertJsonStringValue(response, "email", "john@example.com", "Email should match");
    softAssert.assertJsonIntValue(response, "age", 30, "Age should be 30");
    softAssert.assertJsonBooleanValue(response, "isActive", true, "Should be active");
    softAssert.assertJsonArraySize(response, "skills", 3, "Should have 3 skills");
    
    // Report all failures
    softAssert.assertAll();
}
```

### Example 3: Hamcrest Assertions (Expressive)

```java
@Test
public void testApiResponse() {
    Response response = given()
        .get("/api/users")
    .when()
        .then()
        .extract()
        .response();
    
    // Hamcrest - expressive and flexible
    HamcrestAssertions.assertStatusSuccess("API response", response.statusCode());
    
    HamcrestAssertions.assertStringContains("Content type", 
        response.getHeader("Content-Type"), "json");
    
    List<?> users = ComplexJsonAssertionUtility.extractArrayValues(response, "users");
    HamcrestAssertions.assertCollectionSize("Users list", users, 
        greaterThan(0));
    
    Map<String, Object> firstUser = response.jsonPath().getMap("users[0]");
    HamcrestAssertions.assertNotNull("User exists", firstUser);
}
```

### Example 4: Complex JSON (Nested Structures)

```java
@Test
public void testComplexJsonResponse() {
    // Response has multiple levels of nesting
    Response response = given()
        .get("/api/company/departments/engineering/teams")
    .when()
        .then()
        .extract()
        .response();
    
    // Use Complex JSON utility for nested assertions
    
    ComplexJsonAssertionUtility.assertJsonIntValue(response, "id", 1, 
        "Company ID should be 1");
    
    ComplexJsonAssertionUtility.assertNestedObjectProperty(response,
        "departments[0].name", "Engineering", "First department");
    
    ComplexJsonAssertionUtility.assertNestedObjectProperty(response,
        "departments[0].manager.name", "John Smith", "Manager name");
    
    ComplexJsonAssertionUtility.assertNestedArraySize(response,
        "departments[0].teams", 5, "Engineering has 5 teams");
    
    ComplexJsonAssertionUtility.assertNestedArrayValue(response,
        "departments[0].teams[0].members[0].name", "Alice", "First member");
    
    ComplexJsonAssertionUtility.assertNestedObjectExists(response,
        "departments[0].budget", "Budget object should exist");
    
    // Debug complex structure
    ComplexJsonAssertionUtility.printObjectProperties(response, "departments[0]");
    ComplexJsonAssertionUtility.printJsonValue(response, "departments[0].teams");
}
```

### Example 5: Combining All Assertions

```java
@Test
public void testCompleteAPIWorkflow() {
    SoftAssertions softAssert = new SoftAssertions();
    
    // 1. Create user (Hard - critical)
    Response createResponse = given()
        .contentType(ContentType.JSON)
        .body(new User("John", "john@example.com"))
    .when()
        .post("/api/users")
    .then()
        .extract()
        .response();
    
    HardAssertions.assertStatusCode(createResponse.statusCode(), 201, 
        "User creation failed");
    
    int userId = createResponse.jsonPath().getInt("id");
    
    // 2. Get user details (Soft - collect failures)
    Response getResponse = given()
        .pathParam("userId", userId)
    .when()
        .get("/api/users/{userId}")
    .then()
        .extract()
        .response();
    
    softAssert.assertEquals(getResponse.statusCode(), 200, "Get should succeed");
    
    ComplexJsonAssertionUtility.assertJsonStringValue(getResponse, 
        "name", "John", "Name should match");
    
    ComplexJsonAssertionUtility.assertJsonStringValue(getResponse, 
        "email", "john@example.com", "Email should match");
    
    // 3. Verify with Hamcrest (Expressive)
    HamcrestAssertions.assertStringContains("Response type",
        getResponse.getHeader("Content-Type"), "json");
    
    // 4. Report all issues
    softAssert.assertAll();
}
```

---

## Key Takeaways

✓ **Hard Assertions**: Use for critical checks that must pass  
✓ **Soft Assertions**: Use for multiple related checks in one test  
✓ **Hamcrest Assertions**: Use for expressive, professional-grade tests  
✓ **Complex JSON**: Use for assertions on nested JSON structures  

Choose the right tool for the right situation!


