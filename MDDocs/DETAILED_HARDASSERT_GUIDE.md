# Detailed Explanation of Assertion Utilities with Examples

## Table of Contents
1. [HardAssertion - Complete Guide](#hardassert)
2. [SoftAssertion - Complete Guide](#softassertion)
3. [HamcrestAssertion - Complete Guide](#hamcrestassertion)

---

## HardAssertion - Complete Guide {#hardassert}

### What is HardAssertion?
**HardAssertion** is a utility class that performs immediate, strict validations. When any assertion fails, the test stops immediately and throws an `AssertionError`. It's like a strict teacher who stops the class as soon as something goes wrong.

**Key Characteristics:**
- ✓ Stops execution on first failure
- ✓ Good for critical validations
- ✓ All static methods
- ✓ Similar to TestNG's Assert

### When to Use HardAssertion?
- Authentication/Login validations
- API status code checks
- Critical data validations
- Prerequisites that must pass

---

### HardAssertion Methods with Examples

#### 1. **assertTrue** - Check if condition is true

**What it does:** Validates that a boolean condition is TRUE

```java
// Test 1: Basic assertTrue
@Test
public void testAssertTrue() {
    int age = 25;
    boolean isAdult = age >= 18;
    
    HardAssertion.assertTrue(isAdult, "User should be adult");
    // ✓ PASS - Age is >= 18
}

// Test 2: assertTrue with false condition
@Test
public void testAssertTrueFails() {
    int age = 15;
    boolean isAdult = age >= 18;
    
    HardAssertion.assertTrue(isAdult, "User should be adult");
    // ✗ FAIL - Test stops here, age is < 18
}
```

---

#### 2. **assertFalse** - Check if condition is false

**What it does:** Validates that a boolean condition is FALSE

```java
// Test 1: Basic assertFalse
@Test
public void testAssertFalse() {
    boolean isBlocked = false;
    HardAssertion.assertFalse(isBlocked, "User should not be blocked");
    // ✓ PASS - isBlocked is false
}

// Test 2: assertFalse with true condition
@Test
public void testAssertFalseFails() {
    boolean isBlocked = true;
    HardAssertion.assertFalse(isBlocked, "User should not be blocked");
    // ✗ FAIL - isBlocked is true
}
```

---

#### 3. **assertEquals** - Check if two values are equal

**What it does:** Compares if actual value matches expected value

```java
// Test 1: String equality
@Test
public void testEqualsString() {
    String username = "john_doe";
    HardAssertion.assertEquals(username, "john_doe", "Username should be john_doe");
    // ✓ PASS
}

// Test 2: Integer equality
@Test
public void testEqualsInteger() {
    int statusCode = 200;
    HardAssertion.assertEquals(statusCode, 200, "Status code should be 200");
    // ✓ PASS
}

// Test 3: Equality fails
@Test
public void testEqualsFails() {
    String name = "Alice";
    HardAssertion.assertEquals(name, "Bob", "Name should be Bob");
    // ✗ FAIL - Alice != Bob
}
```

---

#### 4. **assertNotEquals** - Check if two values are NOT equal

**What it does:** Validates that two values are different

```java
// Test 1: Values are different
@Test
public void testNotEquals() {
    int userID1 = 101;
    int userID2 = 102;
    HardAssertion.assertNotEquals(userID1, userID2, "User IDs should be different");
    // ✓ PASS - 101 != 102
}

// Test 2: Values are same (fails)
@Test
public void testNotEqualsFails() {
    String status1 = "active";
    String status2 = "active";
    HardAssertion.assertNotEquals(status1, status2, "Statuses should be different");
    // ✗ FAIL - Both are "active"
}
```

---

#### 5. **assertNull** - Check if value is null

**What it does:** Validates that an object reference is NULL

```java
// Test 1: Value is null
@Test
public void testAssertNull() {
    String emptyToken = null;
    HardAssertion.assertNull(emptyToken, "Token should be null if not authenticated");
    // ✓ PASS - emptyToken is null
}

// Test 2: Value is not null (fails)
@Test
public void testAssertNullFails() {
    String token = "abc123xyz";
    HardAssertion.assertNull(token, "Token should be null");
    // ✗ FAIL - token has value "abc123xyz"
}
```

---

#### 6. **assertNotNull** - Check if value is NOT null

**What it does:** Validates that an object reference is NOT NULL

```java
// Test 1: Value exists
@Test
public void testAssertNotNull() {
    String authToken = "eyJhbGciOiJIUzI1NiIs...";
    HardAssertion.assertNotNull(authToken, "Auth token should exist");
    // ✓ PASS - authToken has value
}

// Test 2: Value is null (fails)
@Test
public void testAssertNotNullFails() {
    String userData = null;
    HardAssertion.assertNotNull(userData, "User data should not be null");
    // ✗ FAIL - userData is null
}
```

---

#### 7. **assertStringEquals** - String equality check

**What it does:** Compares two strings (case-sensitive)

```java
// Test 1: Strings match
@Test
public void testStringEquals() {
    String apiResponse = "SUCCESS";
    HardAssertion.assertStringEquals(apiResponse, "SUCCESS", "Response should be SUCCESS");
    // ✓ PASS
}

// Test 2: Case mismatch fails
@Test
public void testStringEqualsFails() {
    String country = "USA";
    HardAssertion.assertStringEquals(country, "usa", "Country should be USA");
    // ✗ FAIL - USA != usa (case-sensitive)
}
```

---

#### 8. **assertStringEqualsIgnoreCase** - Case-insensitive string comparison

**What it does:** Compares strings WITHOUT caring about uppercase/lowercase

```java
// Test 1: Strings match (ignoring case)
@Test
public void testStringEqualsIgnoreCase() {
    String status = "ACTIVE";
    HardAssertion.assertStringEqualsIgnoreCase(status, "active", "Status should be active");
    // ✓ PASS - "ACTIVE" == "active" (ignoring case)
}

// Test 2: Different strings fail
@Test
public void testStringEqualsIgnoreCaseFails() {
    String role = "admin";
    HardAssertion.assertStringEqualsIgnoreCase(role, "user", "Role should be Admin");
    // ✗ FAIL - "admin" != "user"
}
```

---

#### 9. **assertStringContains** - Check if string contains substring

**What it does:** Validates that a string contains a specific substring

```java
// Test 1: String contains substring
@Test
public void testStringContains() {
    String errorMessage = "Invalid username or password";
    HardAssertion.assertStringContains(errorMessage, "password", "Error should mention password");
    // ✓ PASS - "password" is in the message
}

// Test 2: Substring not found (fails)
@Test
public void testStringContainsFails() {
    String email = "user@example.com";
    HardAssertion.assertStringContains(email, "gmail", "Should be gmail account");
    // ✗ FAIL - "gmail" is not in the email
}
```

---

#### 10. **assertStringStartsWith** - Check if string starts with prefix

**What it does:** Validates that a string begins with a specific prefix

```java
// Test 1: String starts with prefix
@Test
public void testStringStartsWith() {
    String filename = "report_2024_final.pdf";
    HardAssertion.assertStringStartsWith(filename, "report_", "Filename should start with 'report_'");
    // ✓ PASS
}

// Test 2: Different prefix (fails)
@Test
public void testStringStartsWithFails() {
    String url = "https://api.example.com";
    HardAssertion.assertStringStartsWith(url, "http://", "URL should use http");
    // ✗ FAIL - URL starts with "https" not "http"
}
```

---

#### 11. **assertStringEndsWith** - Check if string ends with suffix

**What it does:** Validates that a string ends with a specific suffix

```java
// Test 1: String ends with suffix
@Test
public void testStringEndsWith() {
    String filename = "document.pdf";
    HardAssertion.assertStringEndsWith(filename, ".pdf", "File should be PDF");
    // ✓ PASS
}

// Test 2: Different suffix (fails)
@Test
public void testStringEndsWithFails() {
    String imagePath = "photo.png";
    HardAssertion.assertStringEndsWith(imagePath, ".jpg", "Image should be JPG");
    // ✗ FAIL - ends with ".png" not ".jpg"
}
```

---

#### 12. **assertStringEmpty** - Check if string is empty

**What it does:** Validates that a string is empty or null

```java
// Test 1: String is empty
@Test
public void testStringEmpty() {
    String result = "";
    HardAssertion.assertStringEmpty(result, "Result should be empty");
    // ✓ PASS
}

// Test 2: String has value (fails)
@Test
public void testStringEmptyFails() {
    String name = "John";
    HardAssertion.assertStringEmpty(name, "Name should be empty");
    // ✗ FAIL - name has value
}
```

---

#### 13. **assertStringNotEmpty** - Check if string is NOT empty

**What it does:** Validates that a string has content

```java
// Test 1: String has value
@Test
public void testStringNotEmpty() {
    String username = "john_doe";
    HardAssertion.assertStringNotEmpty(username, "Username should not be empty");
    // ✓ PASS
}

// Test 2: String is empty (fails)
@Test
public void testStringNotEmptyFails() {
    String password = "";
    HardAssertion.assertStringNotEmpty(password, "Password should not be empty");
    // ✗ FAIL - password is empty
}
```

---

#### 14. **assertGreaterThan** (Integer) - Check if number is greater

**What it does:** Validates that actual number is greater than expected

```java
// Test 1: Actual is greater
@Test
public void testGreaterThanInt() {
    int score = 95;
    HardAssertion.assertGreaterThan(score, 80, "Score should be greater than 80");
    // ✓ PASS - 95 > 80
}

// Test 2: Actual is not greater (fails)
@Test
public void testGreaterThanIntFails() {
    int age = 16;
    HardAssertion.assertGreaterThan(age, 18, "Age must be greater than 18");
    // ✗ FAIL - 16 is not > 18
}
```

---

#### 15. **assertLessThan** (Integer) - Check if number is less

**What it does:** Validates that actual number is less than expected

```java
// Test 1: Actual is less
@Test
public void testLessThanInt() {
    int processTime = 2000; // milliseconds
    HardAssertion.assertLessThan(processTime, 5000, "Process should complete in less than 5 seconds");
    // ✓ PASS - 2000 < 5000
}

// Test 2: Actual is not less (fails)
@Test
public void testLessThanIntFails() {
    int waitTime = 10000;
    HardAssertion.assertLessThan(waitTime, 5000, "Wait time should be less than 5 seconds");
    // ✗ FAIL - 10000 is not < 5000
}
```

---

#### 16. **assertGreaterThan** (Double) - Check if decimal is greater

**What it does:** Validates that actual double is greater than expected

```java
// Test 1: Double is greater
@Test
public void testGreaterThanDouble() {
    double rating = 4.8;
    HardAssertion.assertGreaterThan(rating, 4.0, "Rating should be greater than 4.0");
    // ✓ PASS - 4.8 > 4.0
}

// Test 2: Double is not greater (fails)
@Test
public void testGreaterThanDoubleFails() {
    double discount = 0.05; // 5%
    HardAssertion.assertGreaterThan(discount, 0.10, "Discount should be greater than 10%");
    // ✗ FAIL - 0.05 is not > 0.10
}
```

---

#### 17. **assertLessThan** (Double) - Check if decimal is less

**What it does:** Validates that actual double is less than expected

```java
// Test 1: Double is less
@Test
public void testLessThanDouble() {
    double errorRate = 0.01; // 1%
    HardAssertion.assertLessThan(errorRate, 0.05, "Error rate should be less than 5%");
    // ✓ PASS - 0.01 < 0.05
}

// Test 2: Double is not less (fails)
@Test
public void testLessThanDoubleFails() {
    double cpu = 95.5;
    HardAssertion.assertLessThan(cpu, 80.0, "CPU usage should be less than 80%");
    // ✗ FAIL - 95.5 is not < 80.0
}
```

---

#### 18. **assertContains** (Collection) - Check if collection contains element

**What it does:** Validates that a collection has a specific item

```java
// Test 1: Item is in collection
@Test
public void testContains() {
    List<String> fruits = Arrays.asList("Apple", "Banana", "Cherry");
    HardAssertion.assertContains(fruits, "Banana", "List should contain Banana");
    // ✓ PASS
}

// Test 2: Item not in collection (fails)
@Test
public void testContainsFails() {
    List<Integer> numbers = Arrays.asList(1, 2, 3, 4, 5);
    HardAssertion.assertContains(numbers, 10, "List should contain 10");
    // ✗ FAIL - 10 is not in the list
}
```

---

#### 19. **assertNotContains** - Check if collection does NOT contain element

**What it does:** Validates that a collection does NOT have a specific item

```java
// Test 1: Item not in collection
@Test
public void testNotContains() {
    List<String> roles = Arrays.asList("admin", "user", "guest");
    HardAssertion.assertNotContains(roles, "superuser", "Roles should not contain superuser");
    // ✓ PASS - "superuser" not in list
}

// Test 2: Item is in collection (fails)
@Test
public void testNotContainsFails() {
    List<String> tags = Arrays.asList("java", "python", "javascript");
    HardAssertion.assertNotContains(tags, "java", "Tags should not contain java");
    // ✗ FAIL - "java" is in the list
}
```

---

#### 20. **assertCollectionEmpty** - Check if collection is empty

**What it does:** Validates that a collection has no items

```java
// Test 1: Collection is empty
@Test
public void testCollectionEmpty() {
    List<String> emptyList = new ArrayList<>();
    HardAssertion.assertCollectionEmpty(emptyList, "List should be empty");
    // ✓ PASS
}

// Test 2: Collection has items (fails)
@Test
public void testCollectionEmptyFails() {
    List<String> items = Arrays.asList("Item1", "Item2");
    HardAssertion.assertCollectionEmpty(items, "List should be empty");
    // ✗ FAIL - List has 2 items
}
```

---

#### 21. **assertCollectionNotEmpty** - Check if collection is NOT empty

**What it does:** Validates that a collection has at least one item

```java
// Test 1: Collection has items
@Test
public void testCollectionNotEmpty() {
    List<String> users = Arrays.asList("Alice", "Bob", "Charlie");
    HardAssertion.assertCollectionNotEmpty(users, "User list should not be empty");
    // ✓ PASS
}

// Test 2: Collection is empty (fails)
@Test
public void testCollectionNotEmptyFails() {
    List<String> emptyCart = new ArrayList<>();
    HardAssertion.assertCollectionNotEmpty(emptyCart, "Cart should have items");
    // ✗ FAIL - Cart is empty
}
```

---

#### 22. **assertCollectionSize** - Check collection size

**What it does:** Validates that a collection has exactly the expected number of items

```java
// Test 1: Size matches
@Test
public void testCollectionSize() {
    List<String> colors = Arrays.asList("Red", "Green", "Blue");
    HardAssertion.assertCollectionSize(colors, 3, "Should have 3 colors");
    // ✓ PASS - List has 3 items
}

// Test 2: Size doesn't match (fails)
@Test
public void testCollectionSizeFails() {
    List<Integer> numbers = Arrays.asList(10, 20, 30);
    HardAssertion.assertCollectionSize(numbers, 5, "Should have 5 numbers");
    // ✗ FAIL - Has 3, not 5
}
```

---

#### 23. **assertArrayEmpty** - Check if array is empty

**What it does:** Validates that an array has length 0

```java
// Test 1: Array is empty
@Test
public void testArrayEmpty() {
    String[] emptyArray = {};
    HardAssertion.assertArrayEmpty(emptyArray, "Array should be empty");
    // ✓ PASS
}

// Test 2: Array has items (fails)
@Test
public void testArrayEmptyFails() {
    String[] names = {"Alice", "Bob"};
    HardAssertion.assertArrayEmpty(names, "Array should be empty");
    // ✗ FAIL - Array has 2 items
}
```

---

#### 24. **assertArrayLength** - Check array length

**What it does:** Validates that an array has exactly the expected length

```java
// Test 1: Length matches
@Test
public void testArrayLength() {
    int[] numbers = {10, 20, 30, 40, 50};
    HardAssertion.assertArrayLength(numbers, 5, "Array should have length 5");
    // ✓ PASS
}

// Test 2: Length doesn't match (fails)
@Test
public void testArrayLengthFails() {
    String[] fruits = {"Apple", "Banana"};
    HardAssertion.assertArrayLength(fruits, 3, "Array should have 3 fruits");
    // ✗ FAIL - Has 2, not 3
}
```

---

#### 25. **assertMapEmpty** - Check if map is empty

**What it does:** Validates that a map has no entries

```java
// Test 1: Map is empty
@Test
public void testMapEmpty() {
    Map<String, String> emptyMap = new HashMap<>();
    HardAssertion.assertMapEmpty(emptyMap, "Map should be empty");
    // ✓ PASS
}

// Test 2: Map has entries (fails)
@Test
public void testMapEmptyFails() {
    Map<String, Integer> scores = new HashMap<>();
    scores.put("Alice", 95);
    HardAssertion.assertMapEmpty(scores, "Map should be empty");
    // ✗ FAIL - Map has 1 entry
}
```

---

#### 26. **assertMapNotEmpty** - Check if map is NOT empty

**What it does:** Validates that a map has at least one entry

```java
// Test 1: Map has entries
@Test
public void testMapNotEmpty() {
    Map<String, String> config = new HashMap<>();
    config.put("database", "mysql");
    config.put("host", "localhost");
    HardAssertion.assertMapNotEmpty(config, "Config map should not be empty");
    // ✓ PASS
}

// Test 2: Map is empty (fails)
@Test
public void testMapNotEmptyFails() {
    Map<String, Object> cache = new HashMap<>();
    HardAssertion.assertMapNotEmpty(cache, "Cache should not be empty");
    // ✗ FAIL - Cache is empty
}
```

---

#### 27. **assertMapContainsKey** - Check if map contains key

**What it does:** Validates that a map has a specific key

```java
// Test 1: Key exists
@Test
public void testMapContainsKey() {
    Map<String, String> settings = new HashMap<>();
    settings.put("theme", "dark");
    settings.put("language", "en");
    HardAssertion.assertMapContainsKey(settings, "theme", "Map should contain 'theme' key");
    // ✓ PASS
}

// Test 2: Key doesn't exist (fails)
@Test
public void testMapContainsKeyFails() {
    Map<Integer, String> users = new HashMap<>();
    users.put(1, "Alice");
    HardAssertion.assertMapContainsKey(users, 99, "Map should contain key 99");
    // ✗ FAIL - Key 99 doesn't exist
}
```

---

#### 28. **assertMapContainsValue** - Check if map contains value

**What it does:** Validates that a map has a specific value

```java
// Test 1: Value exists
@Test
public void testMapContainsValue() {
    Map<String, String> countries = new HashMap<>();
    countries.put("US", "United States");
    countries.put("UK", "United Kingdom");
    HardAssertion.assertMapContainsValue(countries, "United States", "Map should contain 'United States'");
    // ✓ PASS
}

// Test 2: Value doesn't exist (fails)
@Test
public void testMapContainsValueFails() {
    Map<String, Integer> grades = new HashMap<>();
    grades.put("Alice", 95);
    grades.put("Bob", 87);
    HardAssertion.assertMapContainsValue(grades, 100, "Map should contain value 100");
    // ✗ FAIL - Value 100 doesn't exist
}
```

---

#### 29. **assertSame** - Check if two references are the same object

**What it does:** Validates that two references point to the same object in memory

```java
// Test 1: Same object reference
@Test
public void testSame() {
    String str1 = "Test";
    String str2 = str1;
    HardAssertion.assertSame(str1, str2, "Should reference same object");
    // ✓ PASS
}

// Test 2: Different objects (fails)
@Test
public void testSameFails() {
    String str1 = new String("Test");
    String str2 = new String("Test");
    HardAssertion.assertSame(str1, str2, "Should be same object");
    // ✗ FAIL - Different String objects even though values are equal
}
```

---

#### 30. **assertNotSame** - Check if two references are NOT the same object

**What it does:** Validates that two references point to different objects

```java
// Test 1: Different objects
@Test
public void testNotSame() {
    Integer num1 = new Integer(100);
    Integer num2 = new Integer(100);
    HardAssertion.assertNotSame(num1, num2, "Should be different objects");
    // ✓ PASS
}

// Test 2: Same object (fails)
@Test
public void testNotSameFails() {
    List<String> list1 = Arrays.asList("A", "B");
    List<String> list2 = list1;
    HardAssertion.assertNotSame(list1, list2, "Should be different objects");
    // ✗ FAIL - Both reference same list
}
```

---

#### 31. **fail** - Explicitly fail test with message

**What it does:** Immediately fails the test with a custom message

```java
// Test 1: Fail with message
@Test
public void testFailWithMessage() {
    int result = calculateValue();
    if (result == -1) {
        HardAssertion.fail("Calculation failed - got unexpected value -1");
    }
}

// Test 2: Fail without message
@Test
public void testFailNoMessage() {
    boolean isComplete = false;
    if (!isComplete) {
        HardAssertion.fail();
        // ✗ Test fails immediately
    }
}
```

---

## Summary Table: HardAssertion Methods

| Method | Purpose | Example |
|--------|---------|---------|
| `assertTrue()` | Check if true | `assertTrue(isActive, "Should be active")` |
| `assertFalse()` | Check if false | `assertFalse(isDeleted, "Should not be deleted")` |
| `assertEquals()` | Check equality | `assertEquals(actual, expected, "msg")` |
| `assertNotEquals()` | Check inequality | `assertNotEquals(val1, val2, "msg")` |
| `assertNull()` | Check is null | `assertNull(obj, "Should be null")` |
| `assertNotNull()` | Check not null | `assertNotNull(obj, "Should exist")` |
| `assertStringEquals()` | String equality | `assertStringEquals("Hello", "Hello")` |
| `assertStringEqualsIgnoreCase()` | String equality (case-insensitive) | `assertStringEqualsIgnoreCase("test", "TEST")` |
| `assertStringContains()` | String contains substring | `assertStringContains("Hello World", "World")` |
| `assertStringStartsWith()` | String starts with | `assertStringStartsWith("Hello", "He")` |
| `assertStringEndsWith()` | String ends with | `assertStringEndsWith("Hello", "lo")` |
| `assertStringEmpty()` | String is empty | `assertStringEmpty("", "msg")` |
| `assertStringNotEmpty()` | String not empty | `assertStringNotEmpty("text", "msg")` |
| `assertGreaterThan()` | Greater than | `assertGreaterThan(10, 5, "msg")` |
| `assertLessThan()` | Less than | `assertLessThan(5, 10, "msg")` |
| `assertContains()` | Collection contains | `assertContains(list, item, "msg")` |
| `assertNotContains()` | Collection not contains | `assertNotContains(list, item, "msg")` |
| `assertCollectionEmpty()` | Collection empty | `assertCollectionEmpty(list, "msg")` |
| `assertCollectionNotEmpty()` | Collection not empty | `assertCollectionNotEmpty(list, "msg")` |
| `assertCollectionSize()` | Collection size | `assertCollectionSize(list, 5, "msg")` |
| `assertArrayEmpty()` | Array empty | `assertArrayEmpty(arr, "msg")` |
| `assertArrayLength()` | Array length | `assertArrayLength(arr, 5, "msg")` |
| `assertMapEmpty()` | Map empty | `assertMapEmpty(map, "msg")` |
| `assertMapNotEmpty()` | Map not empty | `assertMapNotEmpty(map, "msg")` |
| `assertMapContainsKey()` | Map has key | `assertMapContainsKey(map, key, "msg")` |
| `assertMapContainsValue()` | Map has value | `assertMapContainsValue(map, value, "msg")` |
| `assertSame()` | Same reference | `assertSame(ref1, ref2, "msg")` |
| `assertNotSame()` | Different reference | `assertNotSame(ref1, ref2, "msg")` |
| `fail()` | Explicit failure | `fail("Custom message")` |


