# Assertion Utilities Quick Reference

## HardAssertion Static Methods

### Boolean Assertions
```java
assertTrue(boolean condition)
assertTrue(boolean condition, String message)
assertFalse(boolean condition)
assertFalse(boolean condition, String message)
```

### Equality Assertions
```java
assertEquals(Object actual, Object expected)
assertEquals(Object actual, Object expected, String message)
assertNotEquals(Object actual, Object expected)
assertNotEquals(Object actual, Object expected, String message)
assertNull(Object object)
assertNull(Object object, String message)
assertNotNull(Object object)
assertNotNull(Object object, String message)
```

### String Assertions
```java
assertStringEquals(String actual, String expected, String message)
assertStringEqualsIgnoreCase(String actual, String expected, String message)
assertStringContains(String text, String substring, String message)
assertStringStartsWith(String text, String prefix, String message)
assertStringEndsWith(String text, String suffix, String message)
assertStringEmpty(String text, String message)
assertStringNotEmpty(String text, String message)
```

### Numeric Assertions
```java
assertGreaterThan(int actual, int expected, String message)
assertLessThan(int actual, int expected, String message)
assertGreaterThan(double actual, double expected, String message)
assertLessThan(double actual, double expected, String message)
```

### Collection Assertions
```java
assertContains(Collection<?> collection, Object element, String message)
assertNotContains(Collection<?> collection, Object element, String message)
assertCollectionEmpty(Collection<?> collection, String message)
assertCollectionNotEmpty(Collection<?> collection, String message)
assertCollectionSize(Collection<?> collection, int expectedSize, String message)
```

### Array Assertions
```java
assertArrayEmpty(Object[] array, String message)
assertArrayLength(Object[] array, int expectedLength, String message)
```

### Map Assertions
```java
assertMapEmpty(Map<?, ?> map, String message)
assertMapNotEmpty(Map<?, ?> map, String message)
assertMapContainsKey(Map<?, ?> map, Object key, String message)
assertMapContainsValue(Map<?, ?> map, Object value, String message)
```

### Identity Assertions
```java
assertSame(Object actual, Object expected, String message)
assertNotSame(Object actual, Object expected, String message)
```

### Fail Methods
```java
fail(String message)
fail()
```

---

## SoftAssertion Instance Methods

### Create Instance
```java
SoftAssertion softAssert = new SoftAssertion();
```

### All HardAssertion methods (same signatures):
```java
softAssert.assertTrue(...)
softAssert.assertEquals(...)
softAssert.assertStringContains(...)
// ... etc (same as HardAssertion but without stopping execution)
```

### SoftAssertion-Specific Methods
```java
// Report all collected failures (throws AssertionError if any failed)
softAssert.assertAll()

// Get list of failed assertions
List<String> failures = softAssert.getFailedAssertions()

// Get count of failed assertions
int count = softAssert.getFailedAssertionCount()

// Check if any assertions failed
boolean hasFailed = softAssert.hasFailed()

// Print all failures to logger
softAssert.printFailedAssertions()

// Clear all collected data
softAssert.clear()
```

---

## HamcrestAssertion Static Methods

### String Assertions
```java
assertStringIsEmpty(String actual, String reason)
assertStringIsNotEmpty(String actual, String reason)
assertStringContains(String actual, String substring, String reason)
assertStringDoesNotContain(String actual, String substring, String reason)
assertStringStartsWith(String actual, String prefix, String reason)
assertStringEndsWith(String actual, String suffix, String reason)
assertStringMatchesRegex(String actual, String regex, String reason)
assertStringEqualsIgnoreCase(String actual, String expected, String reason)
assertStringEqualsIgnoringWhitespace(String actual, String expected, String reason)
```

### Equality Assertions
```java
assertIsEqualTo(T actual, T expected, String reason)
assertIsNotEqualTo(T actual, T expected, String reason)
assertIsNull(Object actual, String reason)
assertIsNotNull(Object actual, String reason)
```

### Numeric Assertions
```java
assertGreaterThan(int actual, int expected, String reason)
assertGreaterThan(double actual, double expected, String reason)
assertGreaterThanOrEqualTo(int actual, int expected, String reason)
assertGreaterThanOrEqualTo(double actual, double expected, String reason)
assertLessThan(int actual, int expected, String reason)
assertLessThan(double actual, double expected, String reason)
assertLessThanOrEqualTo(int actual, int expected, String reason)
assertLessThanOrEqualTo(double actual, double expected, String reason)
assertNumberIsCloseTo(double actual, double expected, double delta, String reason)
```

### Collection Assertions
```java
assertCollectionIsEmpty(Collection<E> collection, String reason)
assertCollectionIsNotEmpty(Collection<E> collection, String reason)
assertCollectionHasSize(Collection<E> collection, int expectedSize, String reason)
assertCollectionContains(Collection<E> collection, E element, String reason)
assertCollectionContainsAll(Collection<E> collection, String reason, E... elements)
assertCollectionDoesNotContain(Collection<E> collection, E element, String reason)
assertCollectionContainsInOrder(Collection<E> collection, String reason, E... items)
```

### Array Assertions
```java
assertArrayIsEmpty(E[] array, String reason)
assertArrayHasLength(E[] array, int expectedLength, String reason)
assertArrayContains(E[] array, E element, String reason)
```

### Map Assertions
```java
assertMapIsEmpty(Map<K, V> map, String reason)
assertMapIsNotEmpty(Map<K, V> map, String reason)
assertMapHasSize(Map<K, V> map, int expectedSize, String reason)
assertMapContainsKey(Map<K, V> map, K key, String reason)
assertMapContainsValue(Map<K, V> map, V value, String reason)
assertMapContainsEntry(Map<K, V> map, K key, V value, String reason)
```

### Type and Boolean Assertions
```java
assertIsInstanceOf(Object value, Class<?> clazz, String reason)
assertBooleanIsEqualTo(boolean actual, boolean expected, String reason)
assertBooleanIsTrue(boolean actual, String reason)
assertBooleanIsFalse(boolean actual, String reason)
```

### Advanced Matcher Combinations
```java
assertAnyOf(T actual, String reason, Matcher<T>... matchers)
assertAllOf(T actual, String reason, Matcher<T>... matchers)
```

### Generic Matcher Support
```java
assertThat(T actual, Matcher<T> matcher)
assertThat(T actual, Matcher<T> matcher, String reason)
```

---

## Common Usage Patterns

### Pattern 1: Single Critical Assertion (HardAssertion)
```java
@Test
public void testLoginSuccess() {
    response = authAPI.login("user", "pass");
    HardAssertion.assertEquals(response.getStatusCode(), 200, "Login should succeed");
}
```

### Pattern 2: Multiple Field Validation (SoftAssertion)
```java
@Test
public void testUserCreation() {
    SoftAssertion softAssert = new SoftAssertion();
    User user = createUser();
    
    softAssert.assertStringNotEmpty(user.getFirstName(), "First name required");
    softAssert.assertStringNotEmpty(user.getLastName(), "Last name required");
    softAssert.assertStringContains(user.getEmail(), "@", "Email invalid");
    softAssert.assertGreaterThan(user.getAge(), 18, "Age must be 18+");
    
    softAssert.assertAll();
}
```

### Pattern 3: Complex Readable Assertion (HamcrestAssertion)
```java
@Test
public void testOrderResponse() {
    response = orderAPI.getOrder(123);
    
    HamcrestAssertion.assertIsNotNull(response.getId(), "Order ID should exist");
    HamcrestAssertion.assertGreaterThan(response.getTotal(), 0, "Total must be positive");
    HamcrestAssertion.assertCollectionHasSize(response.getItems(), 3, "Order should have 3 items");
    HamcrestAssertion.assertStringStartsWith(response.getStatus(), "PENDING", "Status should be PENDING");
}
```

### Pattern 4: Mixed Assertions in Test
```java
@Test
public void testCompleteFlow() {
    // Critical check
    HardAssertion.assertTrue(isConnected, "Should be connected");
    
    // Multiple validations
    SoftAssertion softAssert = new SoftAssertion();
    softAssert.assertEquals(getCount(), 5, "Count should be 5");
    softAssert.assertCollectionNotEmpty(items, "Items should not be empty");
    softAssert.assertAll();
    
    // Complex assertion
    HamcrestAssertion.assertMapContainsEntry(map, "key", "value", "Map should have entry");
}
```

---

## Error Message Examples

### HardAssertion Error
```
Exception in thread "main" java.lang.AssertionError: expected [200] but found [404]
```

### SoftAssertion Report
```
✗ Total failed assertions: 2
✗ assertEquals failed: Email format invalid
✗ assertGreaterThan failed: Age must be 18+
```

### HamcrestAssertion Error
```
Expected: all of (a string containing "success", a string of length 5)
     but: was "fail"
```

---

## Tips & Tricks

1. **Always provide meaningful messages** - Helps with debugging
   ```java
   HardAssertion.assertEquals(actual, expected, "User should be created with ID 123");
   ```

2. **Use SoftAssertion for integration tests** - Continue testing even if some assertions fail
   ```java
   SoftAssertion softAssert = new SoftAssertion();
   // ... multiple assertions ...
   softAssert.assertAll();
   ```

3. **Chain Hamcrest assertions for readability** - More expressive than traditional assertions
   ```java
   HamcrestAssertion.assertStringContains(email, "@", "Email must be valid");
   ```

4. **Leverage logging** - All assertions are logged automatically
   ```java
   // Check logs for detailed trace of all assertions
   ```

5. **Use variable assertions with Hamcrest** - For complex comparisons
   ```java
   HamcrestAssertion.assertNumberIsCloseTo(actual, 100.0, 0.5, "Value should be close to 100");
   ```

---

## Import Statements

```java
// Single utility
import com.automation.assertions.HardAssertion;
import com.automation.assertions.SoftAssertion;
import com.automation.assertions.HamcrestAssertion;

// All utilities
import com.automation.assertions.*;
```

---

## Troubleshooting

### Issue: SoftAssert not collecting failures
- **Solution:** Make sure to call `softAssert.assertAll()` at the end to report failures

### Issue: Hamcrest assertion fails on type mismatch
- **Solution:** Ensure generic types match or use wildcards appropriately

### Issue: Assertions not being logged
- **Solution:** Verify Log4j2 is configured correctly in `log4j2.xml`

---

**Last Updated:** May 2026
**Version:** 1.0
**Status:** Production Ready


