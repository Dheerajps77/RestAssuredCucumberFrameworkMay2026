# Assertion Utilities Guide

## Overview

This framework provides three comprehensive assertion utilities for different testing scenarios:

1. **HardAssertion** - Immediate failure assertion
2. **SoftAssertion** - Collects failures and continues execution
3. **HamcrestAssertion** - Fluent and readable assertions

## 1. HardAssertion

### Purpose
- Stops execution on first assertion failure
- Best for critical assertions where immediate failure is required
- Similar to TestNG's Assert class with additional helper methods

### When to Use
- Validating authentication tokens and credentials
- API status code validations
- Critical data validations where test should stop on failure

### Key Methods

#### Boolean Assertions
```java
HardAssertion.assertTrue(boolean condition, String message)
HardAssertion.assertFalse(boolean condition, String message)
```

#### Equality Assertions
```java
HardAssertion.assertEquals(Object actual, Object expected, String message)
HardAssertion.assertNotEquals(Object actual, Object expected, String message)
HardAssertion.assertNull(Object object, String message)
HardAssertion.assertNotNull(Object object, String message)
```

#### String Assertions
```java
HardAssertion.assertStringEquals(String actual, String expected, String message)
HardAssertion.assertStringEqualsIgnoreCase(String actual, String expected, String message)
HardAssertion.assertStringContains(String text, String substring, String message)
HardAssertion.assertStringStartsWith(String text, String prefix, String message)
HardAssertion.assertStringEndsWith(String text, String suffix, String message)
HardAssertion.assertStringEmpty(String text, String message)
HardAssertion.assertStringNotEmpty(String text, String message)
```

#### Numeric Assertions
```java
HardAssertion.assertGreaterThan(int actual, int expected, String message)
HardAssertion.assertLessThan(int actual, int expected, String message)
HardAssertion.assertGreaterThan(double actual, double expected, String message)
HardAssertion.assertLessThan(double actual, double expected, String message)
```

#### Collection Assertions
```java
HardAssertion.assertContains(Collection<?> collection, Object element, String message)
HardAssertion.assertNotContains(Collection<?> collection, Object element, String message)
HardAssertion.assertCollectionEmpty(Collection<?> collection, String message)
HardAssertion.assertCollectionNotEmpty(Collection<?> collection, String message)
HardAssertion.assertCollectionSize(Collection<?> collection, int size, String message)
```

#### Array Assertions
```java
HardAssertion.assertArrayEmpty(Object[] array, String message)
HardAssertion.assertArrayLength(Object[] array, int length, String message)
```

#### Map Assertions
```java
HardAssertion.assertMapEmpty(Map<?, ?> map, String message)
HardAssertion.assertMapNotEmpty(Map<?, ?> map, String message)
HardAssertion.assertMapContainsKey(Map<?, ?> map, Object key, String message)
HardAssertion.assertMapContainsValue(Map<?, ?> map, Object value, String message)
```

### Example Usage
```java
@Test
public void testLoginAPI() {
    AuthAPI authAPI = new AuthAPI("https://api.example.com");
    
    // Critical assertions - will stop on first failure
    HardAssertion.assertEquals(response.getStatusCode(), 200, "Status code should be 200");
    HardAssertion.assertNotNull(response.getToken(), "Token should not be null");
    HardAssertion.assertStringNotEmpty(response.getToken(), "Token should not be empty");
}
```

---

## 2. SoftAssertion

### Purpose
- Collects all assertion failures without stopping execution
- All assertions are executed regardless of failures
- Failures are reported at the end with assertAll()

### When to Use
- Form field validations (multiple fields)
- API response body validations (multiple fields)
- UI element validations (multiple elements)
- End-to-end test scenarios with multiple checkpoints

### Key Methods

#### Basic Assertions
```java
SoftAssertion softAssert = new SoftAssertion();

softAssert.assertTrue(boolean condition, String message)
softAssert.assertEquals(Object actual, Object expected, String message)
softAssert.assertNull(Object object, String message)
// ... and many more similar to HardAssertion
```

#### Soft Assertion Specific Methods
```java
// Get failed assertion count
int failCount = softAssert.getFailedAssertionCount();

// Check if any assertions failed
boolean hasFailed = softAssert.hasFailed();

// Get list of failed assertions
List<String> failures = softAssert.getFailedAssertions();

// Print all failures to log
softAssert.printFailedAssertions();

// Assert all and throw if any failed
softAssert.assertAll();

// Clear all collected data
softAssert.clear();
```

### Example Usage
```java
@Test
public void testUserRegistrationForm() {
    SoftAssertion softAssert = new SoftAssertion();
    
    // All assertions will be executed
    softAssert.assertStringNotEmpty(firstName, "First name should not be empty");
    softAssert.assertStringNotEmpty(lastName, "Last name should not be empty");
    softAssert.assertStringContains(email, "@", "Email should contain @");
    softAssert.assertGreaterThan(age, 18, "Age should be greater than 18");
    softAssert.assertStringNotEmpty(phone, "Phone should not be empty");
    
    // Print failures if any
    softAssert.printFailedAssertions();
    
    // Throw AssertionError if any assertion failed
    softAssert.assertAll();
}
```

---

## 3. HamcrestAssertion

### Purpose
- Fluent and highly readable assertion syntax
- Uses Hamcrest matchers for expressive assertions
- Better error messages than traditional assertions
- Stops execution on first failure (like HardAssertion)

### When to Use
- Complex assertion logic
- Assertions that need to be highly readable
- Mathematical or complex validations
- When you need composable matchers (allOf, anyOf)

### Key Methods

#### String Assertions
```java
HamcrestAssertion.assertStringIsEmpty(String actual, String reason)
HamcrestAssertion.assertStringIsNotEmpty(String actual, String reason)
HamcrestAssertion.assertStringContains(String actual, String substring, String reason)
HamcrestAssertion.assertStringDoesNotContain(String actual, String substring, String reason)
HamcrestAssertion.assertStringStartsWith(String actual, String prefix, String reason)
HamcrestAssertion.assertStringEndsWith(String actual, String suffix, String reason)
HamcrestAssertion.assertStringMatchesRegex(String actual, String regex, String reason)
HamcrestAssertion.assertStringEqualsIgnoreCase(String actual, String expected, String reason)
HamcrestAssertion.assertStringEqualsIgnoringWhitespace(String actual, String expected, String reason)
```

#### Equality Assertions
```java
HamcrestAssertion.assertIsEqualTo(T actual, T expected, String reason)
HamcrestAssertion.assertIsNotEqualTo(T actual, T expected, String reason)
HamcrestAssertion.assertIsNull(Object actual, String reason)
HamcrestAssertion.assertIsNotNull(Object actual, String reason)
```

#### Numeric Assertions
```java
HamcrestAssertion.assertGreaterThan(int actual, int expected, String reason)
HamcrestAssertion.assertGreaterThanOrEqualTo(int actual, int expected, String reason)
HamcrestAssertion.assertLessThan(int actual, int expected, String reason)
HamcrestAssertion.assertLessThanOrEqualTo(int actual, int expected, String reason)
HamcrestAssertion.assertNumberIsCloseTo(double actual, double expected, double delta, String reason)
```

#### Collection Assertions
```java
HamcrestAssertion.assertCollectionIsEmpty(Collection<E> collection, String reason)
HamcrestAssertion.assertCollectionIsNotEmpty(Collection<E> collection, String reason)
HamcrestAssertion.assertCollectionHasSize(Collection<E> collection, int size, String reason)
HamcrestAssertion.assertCollectionContains(Collection<E> collection, E element, String reason)
HamcrestAssertion.assertCollectionContainsAll(Collection<E> collection, Collection<E> elements, String reason)
HamcrestAssertion.assertCollectionDoesNotContain(Collection<E> collection, E element, String reason)
HamcrestAssertion.assertCollectionContainsInOrder(Collection<E> collection, String reason, E... items)
```

#### Array Assertions
```java
HamcrestAssertion.assertArrayIsEmpty(E[] array, String reason)
HamcrestAssertion.assertArrayHasLength(E[] array, int length, String reason)
HamcrestAssertion.assertArrayContains(E[] array, E element, String reason)
```

#### Map Assertions
```java
HamcrestAssertion.assertMapIsEmpty(Map<K, V> map, String reason)
HamcrestAssertion.assertMapIsNotEmpty(Map<K, V> map, String reason)
HamcrestAssertion.assertMapHasSize(Map<K, V> map, int size, String reason)
HamcrestAssertion.assertMapContainsKey(Map<K, V> map, K key, String reason)
HamcrestAssertion.assertMapContainsValue(Map<K, V> map, V value, String reason)
HamcrestAssertion.assertMapContainsEntry(Map<K, V> map, K key, V value, String reason)
```

#### Type Assertions
```java
HamcrestAssertion.assertIsInstanceOf(Object value, Class<?> clazz, String reason)
HamcrestAssertion.assertBooleanIsTrue(boolean actual, String reason)
HamcrestAssertion.assertBooleanIsFalse(boolean actual, String reason)
```

#### Advanced Matchers
```java
// Any of the matchers match
HamcrestAssertion.assertAnyOf(T actual, String reason, Matcher<T>... matchers)

// All matchers match
HamcrestAssertion.assertAllOf(T actual, String reason, Matcher<T>... matchers)
```

### Example Usage
```java
@Test
public void testCreateUserAPI() {
    Map<String, Object> userResponse = new HashMap<>();
    userResponse.put("id", 1);
    userResponse.put("username", "john_doe");
    userResponse.put("email", "john@example.com");
    userResponse.put("roles", Arrays.asList("USER", "ADMIN"));
    
    // Hamcrest assertions with fluent syntax
    HamcrestAssertion.assertMapIsNotEmpty(userResponse, "Response should not be empty");
    HamcrestAssertion.assertMapContainsKey(userResponse, "id", "Response should contain id");
    HamcrestAssertion.assertIsEqualTo(userResponse.get("id"), 1, "ID should be 1");
    HamcrestAssertion.assertStringContains((String) userResponse.get("email"), "@", 
                                           "Email should contain @");
    HamcrestAssertion.assertCollectionHasSize((Collection) userResponse.get("roles"), 2, 
                                              "Should have 2 roles");
}
```

---

## Comparison Table

| Feature | HardAssertion | SoftAssertion | HamcrestAssertion |
|---------|---------------|---------------|-------------------|
| Execution Stop | ✓ Immediate | ✗ Continues | ✓ Immediate |
| Error Collection | ✗ No | ✓ Yes | ✗ No |
| Readability | Good | Good | Excellent |
| Learning Curve | Low | Low | Medium |
| Message Clarity | Good | Good | Excellent |
| Use Case | Critical checks | Multiple validations | Complex assertions |

---

## Best Practices

1. **Use HardAssertion for:**
   - Authentication/authorization checks
   - Critical business logic validations
   - Prerequisites for subsequent tests

2. **Use SoftAssertion for:**
   - Form field validations
   - Multiple API response field validations
   - End-to-end test scenarios

3. **Use HamcrestAssertion for:**
   - Complex mathematical validations
   - Highly readable test requirements
   - When you need advanced matchers

4. **General Tips:**
   - Always provide meaningful error messages
   - Chain your assertions logically
   - Use SoftAssertion.assertAll() at the end to report failures
   - Log before and after critical assertions
   - Keep assertion messages descriptive for debugging

---

## Integration with TestNG & Cucumber

### With TestNG
```java
@Test
public void testWithTestNG() {
    SoftAssertion softAssert = new SoftAssertion();
    // ... perform test actions ...
    softAssert.assertAll(); // Will throw AssertionError if any failed
}
```

### With Cucumber Step Definitions
```java
@When("I validate the API response")
public void validateResponse() {
    SoftAssertion softAssert = new SoftAssertion();
    softAssert.assertEquals(response.getStatusCode(), 200, "Status should be 200");
    softAssert.assertNotNull(response.getBody(), "Body should not be null");
    softAssert.assertAll();
}
```

---

## Logging Integration

All assertion utilities are integrated with Log4j2 logging:
- ✓ - Success logs
- ✗ - Failure logs
- Messages include assertion details and descriptions

Example log output:
```
✓ Assertion passed: assertEquals - Strings should match
✗ Assertion failed: assertGreaterThan failed: Value should be greater
```


