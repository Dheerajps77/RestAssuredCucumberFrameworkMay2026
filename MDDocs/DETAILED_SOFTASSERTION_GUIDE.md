# Detailed SoftAssertion Guide with Examples

## What is SoftAssertion?
**SoftAssertion** is a utility class that collects assertion failures WITHOUT stopping test execution. Unlike HardAssertion, when a SoftAssertion fails, the test continues. All failures are collected and reported at the end using `assertAll()`.

**Key Characteristics:**
- ✓ Continues execution on failure
- ✓ Collects all failures
- ✓ Reports all issues at end
- ✓ Good for multi-field validations
- ✓ Requires instance creation

**Analogy:** Like an exam grader who marks all wrong answers instead of stopping at the first mistake.

---

## When to Use SoftAssertion?
- Form field validations (multiple fields)
- API response body field checks
- UI element validations
- End-to-end scenarios with multiple checkpoints

---

## SoftAssertion Methods with Examples

### Creating SoftAssertion Instance
```java
// Always create a new instance
SoftAssertion softAssert = new SoftAssertion();
```

---

### 1. **assertTrue** - Check if condition is true (Soft)

**What it does:** Validates condition is TRUE but continues execution on failure

```java
// Test: Multiple conditions without stopping
@Test
public void testSoftAssertTrue() {
    SoftAssertion softAssert = new SoftAssertion();
    
    boolean hasPassword = true;
    boolean hasEmail = true;
    boolean hasUsername = false;  // This will fail
    
    softAssert.assertTrue(hasPassword, "Should have password");      // ✓ PASS
    softAssert.assertTrue(hasEmail, "Should have email");             // ✓ PASS
    softAssert.assertTrue(hasUsername, "Should have username");       // ✗ FAIL but continues
    
    // Both checks above execute, then we report all failures
    softAssert.assertAll();
    // ✗ Final result: TEST FAILS with all 3 messages
}
```

---

### 2. **assertFalse** - Check if condition is false (Soft)

**What it does:** Validates condition is FALSE but continues execution

```java
// Test: Continue checking even after failure
@Test
public void testSoftAssertFalse() {
    SoftAssertion softAssert = new SoftAssertion();
    
    boolean isBlocked = false;
    boolean isDeleted = true;   // This will fail
    boolean isSuspended = false;
    
    softAssert.assertFalse(isBlocked, "Should not be blocked");       // ✓ PASS
    softAssert.assertFalse(isDeleted, "Should not be deleted");       // ✗ FAIL but continues
    softAssert.assertFalse(isSuspended, "Should not be suspended");   // ✓ PASS
    
    softAssert.assertAll();  // Reports all failures together
}
```

---

### 3. **assertEquals** - Check equality (Soft)

**What it does:** Compares values but continues execution on mismatch

```java
// Test 1: Form validation with multiple fields
@Test
public void testSoftAssertFormValidation() {
    SoftAssertion softAssert = new SoftAssertion();
    
    // Simulated form submission
    String firstName = "John";
    String lastName = "Doe";
    String email = "john@example.com";
    int age = 25;
    
    softAssert.assertEquals(firstName, "John", "First name should be John");         // ✓ PASS
    softAssert.assertEquals(lastName, "Doe", "Last name should be Doe");             // ✓ PASS
    softAssert.assertEquals(email, "john@gmail.com", "Email should be gmail");       // ✗ FAIL
    softAssert.assertEquals(age, 25, "Age should be 25");                            // ✓ PASS
    
    // All assertions executed, now check results
    softAssert.assertAll();
}

// Test 2: API Response field validation
@Test
public void testSoftAssertAPIResponse() {
    SoftAssertion softAssert = new SoftAssertion();
    
    APIResponse response = callAPI();
    
    softAssert.assertEquals(response.getStatusCode(), 200, "Status should be 200");
    softAssert.assertEquals(response.getId(), 123, "ID should be 123");
    softAssert.assertEquals(response.getName(), "Product", "Name should be Product");
    softAssert.assertEquals(response.getPrice(), 99.99, "Price should be 99.99");
    
    softAssert.assertAll();
}
```

---

### 4. **assertNotEquals** - Check inequality (Soft)

**What it does:** Validates values are different but continues execution

```java
// Test: Verify multiple values are unique
@Test
public void testSoftAssertNotEquals() {
    SoftAssertion softAssert = new SoftAssertion();
    
    int id1 = 101;
    int id2 = 102;
    int id3 = 101;  // Duplicate!
    
    softAssert.assertNotEquals(id1, id2, "IDs should be different");     // ✓ PASS
    softAssert.assertNotEquals(id2, id3, "IDs should be different");     // ✗ FAIL
    softAssert.assertNotEquals(id1, 999, "ID1 should not be 999");       // ✓ PASS
    
    softAssert.assertAll();
}
```

---

### 5. **assertNull** - Check if null (Soft)

**What it does:** Validates value is null but continues execution

```java
// Test: Check optional fields
@Test
public void testSoftAssertNull() {
    SoftAssertion softAssert = new SoftAssertion();
    
    String optional1 = null;
    String optional2 = "HasValue";  // Should be null
    String optional3 = null;
    
    softAssert.assertNull(optional1, "Optional1 should be null");       // ✓ PASS
    softAssert.assertNull(optional2, "Optional2 should be null");       // ✗ FAIL
    softAssert.assertNull(optional3, "Optional3 should be null");       // ✓ PASS
    
    softAssert.assertAll();
}
```

---

### 6. **assertNotNull** - Check if NOT null (Soft)

**What it does:** Validates value exists but continues execution

```java
// Test: Check required fields exist
@Test
public void testSoftAssertNotNull() {
    SoftAssertion softAssert = new SoftAssertion();
    
    String firstName = "John";
    String lastName = null;  // Missing!
    String email = "john@example.com";
    
    softAssert.assertNotNull(firstName, "First name required");         // ✓ PASS
    softAssert.assertNotNull(lastName, "Last name required");           // ✗ FAIL
    softAssert.assertNotNull(email, "Email required");                  // ✓ PASS
    
    softAssert.assertAll();
}
```

---

### 7. **assertStringEquals** - String equality (Soft)

**What it does:** Compares strings but continues on mismatch

```java
// Test: Validate response messages
@Test
public void testSoftAssertStringEquals() {
    SoftAssertion softAssert = new SoftAssertion();
    
    String message1 = "SUCCESS";
    String message2 = "SUCCESS";
    String message3 = "ERROR";  // Wrong!
    
    softAssert.assertStringEquals(message1, "SUCCESS", "Msg1 should be SUCCESS");   // ✓
    softAssert.assertStringEquals(message2, "SUCCESS", "Msg2 should be SUCCESS");   // ✓
    softAssert.assertStringEquals(message3, "SUCCESS", "Msg3 should be SUCCESS");   // ✗
    
    softAssert.assertAll();
}
```

---

### 8. **assertStringEqualsIgnoreCase** - Case-insensitive (Soft)

**What it does:** Compares strings ignoring case but continues on mismatch

```java
// Test: Status validation (case-insensitive)
@Test
public void testSoftAssertStringEqualsIgnoreCase() {
    SoftAssertion softAssert = new SoftAssertion();
    
    String status1 = "ACTIVE";
    String status2 = "active";
    String status3 = "INACTIVE";
    
    softAssert.assertStringEqualsIgnoreCase(status1, "active", "Status should be active");    // ✓
    softAssert.assertStringEqualsIgnoreCase(status2, "ACTIVE", "Status should be active");    // ✓
    softAssert.assertStringEqualsIgnoreCase(status3, "active", "Status should be active");    // ✗
    
    softAssert.assertAll();
}
```

---

### 9. **assertStringContains** - String contains substring (Soft)

**What it does:** Checks substring presence but continues execution

```java
// Test: Validate error messages contain keywords
@Test
public void testSoftAssertStringContains() {
    SoftAssertion softAssert = new SoftAssertion();
    
    String error1 = "Invalid username or password";
    String error2 = "Database connection timeout";
    String error3 = "Success";  // Doesn't contain error keyword
    
    softAssert.assertStringContains(error1, "Invalid", "Should mention Invalid");            // ✓
    softAssert.assertStringContains(error2, "timeout", "Should mention timeout");           // ✓
    softAssert.assertStringContains(error3, "Error", "Should contain Error");               // ✗
    
    softAssert.assertAll();
}
```

---

### 10. **assertStringStartsWith** - String starts with prefix (Soft)

**What it does:** Checks prefix but continues execution

```java
// Test: Validate file names start correctly
@Test
public void testSoftAssertStringStartsWith() {
    SoftAssertion softAssert = new SoftAssertion();
    
    String file1 = "report_2024.pdf";
    String file2 = "document_final.docx";
    String file3 = "photo.jpg";  // Doesn't start with expected prefix
    
    softAssert.assertStringStartsWith(file1, "report_", "File should start with report_");     // ✓
    softAssert.assertStringStartsWith(file2, "document_", "File should start with document_"); // ✓
    softAssert.assertStringStartsWith(file3, "report_", "File should start with report_");     // ✗
    
    softAssert.assertAll();
}
```

---

### 11. **assertStringEndsWith** - String ends with suffix (Soft)

**What it does:** Checks suffix but continues execution

```java
// Test: Validate file extensions
@Test
public void testSoftAssertStringEndsWith() {
    SoftAssertion softAssert = new SoftAssertion();
    
    String file1 = "document.pdf";
    String file2 = "image.png";
    String file3 = "video.mp4";  // Wrong extension
    
    softAssert.assertStringEndsWith(file1, ".pdf", "Should be PDF");    // ✓
    softAssert.assertStringEndsWith(file2, ".png", "Should be PNG");    // ✓
    softAssert.assertStringEndsWith(file3, ".jpg", "Should be JPG");    // ✗
    
    softAssert.assertAll();
}
```

---

### 12. **assertStringEmpty** - String is empty (Soft)

**What it does:** Checks if string is empty but continues execution

```java
// Test: Validate optional fields are cleared
@Test
public void testSoftAssertStringEmpty() {
    SoftAssertion softAssert = new SoftAssertion();
    
    String cleared1 = "";
    String cleared2 = "";
    String cleared3 = "NotCleared";  // Has value
    
    softAssert.assertStringEmpty(cleared1, "Field1 should be empty");   // ✓
    softAssert.assertStringEmpty(cleared2, "Field2 should be empty");   // ✓
    softAssert.assertStringEmpty(cleared3, "Field3 should be empty");   // ✗
    
    softAssert.assertAll();
}
```

---

### 13. **assertStringNotEmpty** - String NOT empty (Soft)

**What it does:** Checks if string has content but continues execution

```java
// Test: Validate required fields are filled
@Test
public void testSoftAssertStringNotEmpty() {
    SoftAssertion softAssert = new SoftAssertion();
    
    String field1 = "John";
    String field2 = "Doe";
    String field3 = "";  // Empty!
    
    softAssert.assertStringNotEmpty(field1, "First name should not be empty");      // ✓
    softAssert.assertStringNotEmpty(field2, "Last name should not be empty");       // ✓
    softAssert.assertStringNotEmpty(field3, "Middle name should not be empty");     // ✗
    
    softAssert.assertAll();
}
```

---

### 14. **assertGreaterThan** (Integer) - Greater than (Soft)

**What it does:** Checks numeric comparison but continues execution

```java
// Test: Validate multiple score thresholds
@Test
public void testSoftAssertGreaterThanInt() {
    SoftAssertion softAssert = new SoftAssertion();
    
    int score1 = 95;
    int score2 = 78;  // Below threshold
    int score3 = 88;
    
    softAssert.assertGreaterThan(score1, 80, "Score1 should be > 80");  // ✓
    softAssert.assertGreaterThan(score2, 80, "Score2 should be > 80");  // ✗
    softAssert.assertGreaterThan(score3, 80, "Score3 should be > 80");  // ✓
    
    softAssert.assertAll();
}
```

---

### 15. **assertLessThan** (Integer) - Less than (Soft)

**What it does:** Checks if value is less than limit but continues

```java
// Test: Validate response times
@Test
public void testSoftAssertLessThanInt() {
    SoftAssertion softAssert = new SoftAssertion();
    
    int time1 = 200;  // ms
    int time2 = 5000; // Too slow!
    int time3 = 300;  // ms
    
    softAssert.assertLessThan(time1, 1000, "Response time should be < 1s");  // ✓
    softAssert.assertLessThan(time2, 1000, "Response time should be < 1s");  // ✗
    softAssert.assertLessThan(time3, 1000, "Response time should be < 1s");  // ✓
    
    softAssert.assertAll();
}
```

---

### 16. **assertGreaterThan** (Double) - Double greater (Soft)

**What it does:** Checks double comparison but continues

```java
// Test: Validate rating scores
@Test
public void testSoftAssertGreaterThanDouble() {
    SoftAssertion softAssert = new SoftAssertion();
    
    double rating1 = 4.8;
    double rating2 = 3.2;  // Below threshold
    double rating3 = 4.5;
    
    softAssert.assertGreaterThan(rating1, 4.0, "Rating1 should be > 4.0");  // ✓
    softAssert.assertGreaterThan(rating2, 4.0, "Rating2 should be > 4.0");  // ✗
    softAssert.assertGreaterThan(rating3, 4.0, "Rating3 should be > 4.0");  // ✓
    
    softAssert.assertAll();
}
```

---

### 17. **assertLessThan** (Double) - Double less (Soft)

**What it does:** Checks if double is less than limit but continues

```java
// Test: Validate error percentages
@Test
public void testSoftAssertLessThanDouble() {
    SoftAssertion softAssert = new SoftAssertion();
    
    double errorRate1 = 0.01; // 1%
    double errorRate2 = 0.15; // 15% - too high!
    double errorRate3 = 0.02; // 2%
    
    softAssert.assertLessThan(errorRate1, 0.05, "Error rate should be < 5%");   // ✓
    softAssert.assertLessThan(errorRate2, 0.05, "Error rate should be < 5%");   // ✗
    softAssert.assertLessThan(errorRate3, 0.05, "Error rate should be < 5%");   // ✓
    
    softAssert.assertAll();
}
```

---

### 18. **assertContains** (Collection) - Contains element (Soft)

**What it does:** Checks collection contains element but continues

```java
// Test: Validate response includes required items
@Test
public void testSoftAssertContains() {
    SoftAssertion softAssert = new SoftAssertion();
    
    List<String> features = Arrays.asList("Login", "Logout", "Profile");
    
    softAssert.assertContains(features, "Login", "Should have Login");           // ✓
    softAssert.assertContains(features, "Dashboard", "Should have Dashboard");   // ✗
    softAssert.assertContains(features, "Profile", "Should have Profile");       // ✓
    
    softAssert.assertAll();
}
```

---

### 19. **assertNotContains** - NOT contains (Soft)

**What it does:** Checks collection doesn't contain element but continues

```java
// Test: Validate blocked items don't appear
@Test
public void testSoftAssertNotContains() {
    SoftAssertion softAssert = new SoftAssertion();
    
    List<String> permissions = Arrays.asList("read", "write", "execute");
    
    softAssert.assertNotContains(permissions, "delete", "Should not have delete");   // ✓
    softAssert.assertNotContains(permissions, "write", "Should not have write");     // ✗
    softAssert.assertNotContains(permissions, "admin", "Should not have admin");     // ✓
    
    softAssert.assertAll();
}
```

---

### 20. **assertCollectionEmpty** - Collection empty (Soft)

**What it does:** Checks collection is empty but continues

```java
// Test: Validate caches cleared
@Test
public void testSoftAssertCollectionEmpty() {
    SoftAssertion softAssert = new SoftAssertion();
    
    List<String> cache1 = new ArrayList<>();
    List<String> cache2 = Arrays.asList("Item1");  // Not empty!
    List<String> cache3 = new ArrayList<>();
    
    softAssert.assertCollectionEmpty(cache1, "Cache1 should be empty");    // ✓
    softAssert.assertCollectionEmpty(cache2, "Cache2 should be empty");    // ✗
    softAssert.assertCollectionEmpty(cache3, "Cache3 should be empty");    // ✓
    
    softAssert.assertAll();
}
```

---

### 21. **assertCollectionNotEmpty** - Collection NOT empty (Soft)

**What it does:** Checks collection has items but continues

```java
// Test: Validate collections loaded
@Test
public void testSoftAssertCollectionNotEmpty() {
    SoftAssertion softAssert = new SoftAssertion();
    
    List<String> users = Arrays.asList("Alice", "Bob");
    List<String> products = new ArrayList<>();  // Empty!
    List<String> orders = Arrays.asList("Order1", "Order2");
    
    softAssert.assertCollectionNotEmpty(users, "Users should not be empty");           // ✓
    softAssert.assertCollectionNotEmpty(products, "Products should not be empty");     // ✗
    softAssert.assertCollectionNotEmpty(orders, "Orders should not be empty");         // ✓
    
    softAssert.assertAll();
}
```

---

### 22. **assertCollectionSize** - Collection size (Soft)

**What it does:** Checks collection size but continues

```java
// Test: Validate data counts
@Test
public void testSoftAssertCollectionSize() {
    SoftAssertion softAssert = new SoftAssertion();
    
    List<String> items1 = Arrays.asList("1", "2", "3");
    List<String> items2 = Arrays.asList("1", "2");  // Size 2, not 3
    List<String> items3 = Arrays.asList("1", "2", "3");
    
    softAssert.assertCollectionSize(items1, 3, "Items1 should have size 3");    // ✓
    softAssert.assertCollectionSize(items2, 3, "Items2 should have size 3");    // ✗
    softAssert.assertCollectionSize(items3, 3, "Items3 should have size 3");    // ✓
    
    softAssert.assertAll();
}
```

---

### 23. **assertArrayEmpty** - Array empty (Soft)

**What it does:** Checks array is empty but continues

```java
// Test: Validate arrays cleared
@Test
public void testSoftAssertArrayEmpty() {
    SoftAssertion softAssert = new SoftAssertion();
    
    String[] arr1 = {};
    String[] arr2 = {"Item1", "Item2"};  // Not empty!
    String[] arr3 = {};
    
    softAssert.assertArrayEmpty(arr1, "Array1 should be empty");   // ✓
    softAssert.assertArrayEmpty(arr2, "Array2 should be empty");   // ✗
    softAssert.assertArrayEmpty(arr3, "Array3 should be empty");   // ✓
    
    softAssert.assertAll();
}
```

---

### 24. **assertArrayLength** - Array length (Soft)

**What it does:** Checks array length but continues

```java
// Test: Validate array sizes
@Test
public void testSoftAssertArrayLength() {
    SoftAssertion softAssert = new SoftAssertion();
    
    String[] arr1 = {"A", "B", "C"};
    String[] arr2 = {"X", "Y"};  // Length 2, not 3
    String[] arr3 = {"1", "2", "3"};
    
    softAssert.assertArrayLength(arr1, 3, "Arr1 should have length 3");   // ✓
    softAssert.assertArrayLength(arr2, 3, "Arr2 should have length 3");   // ✗
    softAssert.assertArrayLength(arr3, 3, "Arr3 should have length 3");   // ✓
    
    softAssert.assertAll();
}
```

---

### 25. **assertMapEmpty** - Map empty (Soft)

**What it does:** Checks map is empty but continues

```java
// Test: Validate maps cleared
@Test
public void testSoftAssertMapEmpty() {
    SoftAssertion softAssert = new SoftAssertion();
    
    Map<String, String> map1 = new HashMap<>();
    Map<String, String> map2 = new HashMap<>();
    map2.put("key", "value");  // Not empty!
    Map<String, String> map3 = new HashMap<>();
    
    softAssert.assertMapEmpty(map1, "Map1 should be empty");   // ✓
    softAssert.assertMapEmpty(map2, "Map2 should be empty");   // ✗
    softAssert.assertMapEmpty(map3, "Map3 should be empty");   // ✓
    
    softAssert.assertAll();
}
```

---

### 26. **assertMapNotEmpty** - Map NOT empty (Soft)

**What it does:** Checks map has entries but continues

```java
// Test: Validate maps loaded
@Test
public void testSoftAssertMapNotEmpty() {
    SoftAssertion softAssert = new SoftAssertion();
    
    Map<String, String> map1 = new HashMap<>();
    map1.put("key1", "value1");
    
    Map<String, String> map2 = new HashMap<>();  // Empty!
    
    Map<String, String> map3 = new HashMap<>();
    map3.put("key3", "value3");
    
    softAssert.assertMapNotEmpty(map1, "Map1 should not be empty");   // ✓
    softAssert.assertMapNotEmpty(map2, "Map2 should not be empty");   // ✗
    softAssert.assertMapNotEmpty(map3, "Map3 should not be empty");   // ✓
    
    softAssert.assertAll();
}
```

---

### 27. **assertMapContainsKey** - Map has key (Soft)

**What it does:** Checks map has key but continues

```java
// Test: Validate config keys exist
@Test
public void testSoftAssertMapContainsKey() {
    SoftAssertion softAssert = new SoftAssertion();
    
    Map<String, String> config = new HashMap<>();
    config.put("database", "mysql");
    config.put("host", "localhost");
    config.put("user", "admin");
    
    softAssert.assertMapContainsKey(config, "database", "Should have database key");     // ✓
    softAssert.assertMapContainsKey(config, "password", "Should have password key");     // ✗
    softAssert.assertMapContainsKey(config, "host", "Should have host key");             // ✓
    
    softAssert.assertAll();
}
```

---

### 28. **assertMapContainsValue** - Map has value (Soft)

**What it does:** Checks map has value but continues

```java
// Test: Validate response contains values
@Test
public void testSoftAssertMapContainsValue() {
    SoftAssertion softAssert = new SoftAssertion();
    
    Map<String, String> response = new HashMap<>();
    response.put("status", "OK");
    response.put("message", "Success");
    
    softAssert.assertMapContainsValue(response, "OK", "Should contain OK value");         // ✓
    softAssert.assertMapContainsValue(response, "Unknown", "Should contain Unknown value");  // ✗
    softAssert.assertMapContainsValue(response, "Success", "Should contain Success value"); // ✓
    
    softAssert.assertAll();
}
```

---

### 29. **assertSame** - Same reference (Soft)

**What it does:** Checks same object reference but continues

```java
// Test: Validate object references
@Test
public void testSoftAssertSame() {
    SoftAssertion softAssert = new SoftAssertion();
    
    String str1 = "Test";
    String str2 = str1;
    String str3 = new String("Test");
    
    softAssert.assertSame(str1, str2, "Should be same reference");     // ✓
    softAssert.assertSame(str1, str3, "Should be same reference");     // ✗
    
    softAssert.assertAll();
}
```

---

### 30. **assertNotSame** - Different reference (Soft)

**What it does:** Checks different object references but continues

```java
// Test: Validate different instances
@Test
public void testSoftAssertNotSame() {
    SoftAssertion softAssert = new SoftAssertion();
    
    List<String> list1 = new ArrayList<>();
    List<String> list2 = new ArrayList<>();
    List<String> list3 = list1;  // Same reference!
    
    softAssert.assertNotSame(list1, list2, "Should be different");   // ✓
    softAssert.assertNotSame(list1, list3, "Should be different");   // ✗
    
    softAssert.assertAll();
}
```

---

### SoftAssertion-Specific Methods

#### **assertAll()** - Report all failures

**What it does:** Throws AssertionError if ANY assertion failed

```java
// Test: Standard usage
@Test
public void testAssertAll() {
    SoftAssertion softAssert = new SoftAssertion();
    
    // Perform multiple assertions
    softAssert.assertEquals(5, 5, "Equal");        // ✓ PASS
    softAssert.assertEquals(10, 20, "Not equal"); // ✗ FAIL (but continues)
    softAssert.assertEquals(3, 3, "Equal");        // ✓ PASS
    
    // Now check all - will throw if any failed
    softAssert.assertAll();  // ✗ Throws AssertionError with all failures
}
```

---

#### **getFailedAssertions()** - Get list of failures

**What it does:** Returns list of all failed assertion messages

```java
// Test: Inspect failures before assertAll
@Test
public void testGetFailedAssertions() {
    SoftAssertion softAssert = new SoftAssertion();
    
    softAssert.assertEquals(1, 2, "First fails");    // ✗
    softAssert.assertEquals(3, 3, "Second passes");  // ✓
    softAssert.assertEquals(4, 5, "Third fails");    // ✗
    
    List<String> failures = softAssert.getFailedAssertions();
    
    System.out.println("Total failures: " + failures.size());  // Output: 2
    for (String failure : failures) {
        System.out.println(failure);
    }
    // Output:
    // ✗ assertEquals failed: First fails
    // ✗ assertEquals failed: Third fails
}
```

---

#### **getFailedAssertionCount()** - Get count of failures

**What it does:** Returns number of failed assertions

```java
// Test: Check count of failures
@Test
public void testGetFailedAssertionCount() {
    SoftAssertion softAssert = new SoftAssertion();
    
    softAssert.assertEquals(1, 2, "Fails");   // ✗
    softAssert.assertEquals(3, 3, "Passes");  // ✓
    softAssert.assertEquals(4, 5, "Fails");   // ✗
    
    int failCount = softAssert.getFailedAssertionCount();
    
    if (failCount > 0) {
        System.out.println("Found " + failCount + " failures");  // Output: Found 2 failures
    }
}
```

---

#### **hasFailed()** - Check if any failed

**What it does:** Returns true if ANY assertion failed

```java
// Test: Conditional check before assertAll
@Test
public void testHasFailed() {
    SoftAssertion softAssert = new SoftAssertion();
    
    softAssert.assertEquals(5, 5, "Pass");      // ✓
    softAssert.assertEquals(10, 20, "Fail");   // ✗
    
    if (softAssert.hasFailed()) {
        System.out.println("Some assertions failed!");
        softAssert.printFailedAssertions();
    }
    
    softAssert.assertAll();
}
```

---

#### **printFailedAssertions()** - Print failures to log

**What it does:** Logs all failed assertions to Log4j

```java
// Test: View failure details
@Test
public void testPrintFailedAssertions() {
    SoftAssertion softAssert = new SoftAssertion();
    
    softAssert.assertEquals("Alice", "Bob", "Names should match");     // ✗
    softAssert.assertEquals(100, 200, "Scores should match");          // ✗
    
    // Print to log
    softAssert.printFailedAssertions();
    // Log output:
    // ✗ Total failed assertions: 2
    // ✗ assertEquals failed: Names should match
    // ✗ assertEquals failed: Scores should match
}
```

---

#### **clear()** - Clear all collected data

**What it does:** Resets the SoftAssertion object for reuse

```java
// Test: Reuse same instance
@Test
public void testClear() {
    SoftAssertion softAssert = new SoftAssertion();
    
    // First batch
    softAssert.assertEquals(1, 2, "Fail 1");   // ✗
    int failCount1 = softAssert.getFailedAssertionCount();  // 1
    
    // Clear for reuse
    softAssert.clear();
    int failCount2 = softAssert.getFailedAssertionCount();  // 0
    
    // Second batch
    softAssert.assertEquals(3, 3, "Pass");     // ✓
    int failCount3 = softAssert.getFailedAssertionCount();  // 0
}
```

---

## Practical Example: Complete Form Validation

```java
@Test
public void testCompleteFormValidation() {
    SoftAssertion softAssert = new SoftAssertion();
    
    // Get form data
    UserForm form = submitForm();
    
    // Validate all fields
    softAssert.assertStringNotEmpty(form.getFirstName(), "First name required");
    sofAssert.assertStringNotEmpty(form.getLastName(), "Last name required");
    softAssert.assertStringContains(form.getEmail(), "@", "Email must be valid");
    softAssert.assertGreaterThan(form.getAge(), 18, "Must be 18+");
    softAssert.assertStringNotEmpty(form.getPassword(), "Password required");
    softAssert.assertGreaterThan(form.getPassword().length(), 8, "Password must be 8+ chars");
    softAssert.assertTrue(form.isTermsAccepted(), "Must accept terms");
    
    // Check all validations
    softAssert.printFailedAssertions();
    softAssert.assertAll();  // Throws if any failed
}
```

---

## Summary Table: SoftAssertion Methods

| Method | Purpose | Returns |
|--------|---------|---------|
| `assertTrue()` | Soft check true | void |
| `assertFalse()` | Soft check false | void |
| `assertEquals()` | Soft check equality | void |
| `assertNotEquals()` | Soft check inequality | void |
| `assertNull()` | Soft check null | void |
| `assertNotNull()` | Soft check not null | void |
| `assertStringEquals()` | Soft string equality | void |
| `assertStringEqualsIgnoreCase()` | Soft case-insensitive | void |
| `assertStringContains()` | Soft substring check | void |
| `assertStringStartsWith()` | Soft prefix check | void |
| `assertStringEndsWith()` | Soft suffix check | void |
| `assertStringEmpty()` | Soft empty check | void |
| `assertStringNotEmpty()` | Soft not empty | void |
| `assertGreaterThan()` | Soft greater check | void |
| `assertLessThan()` | Soft less check | void |
| `assertContains()` | Soft collection contains | void |
| `assertNotContains()` | Soft not contains | void |
| `assertCollectionEmpty()` | Soft collection empty | void |
| `assertCollectionNotEmpty()` | Soft collection not empty | void |
| `assertCollectionSize()` | Soft collection size | void |
| `assertArrayEmpty()` | Soft array empty | void |
| `assertArrayLength()` | Soft array length | void |
| `assertMapEmpty()` | Soft map empty | void |
| `assertMapNotEmpty()` | Soft map not empty | void |
| `assertMapContainsKey()` | Soft has key | void |
| `assertMapContainsValue()` | Soft has value | void |
| `assertSame()` | Soft same reference | void |
| `assertNotSame()` | Soft different reference | void |
| `assertAll()` | Report all failures | void (throws if any failed) |
| `getFailedAssertions()` | Get failure list | `List<String>` |
| `getFailedAssertionCount()` | Get failure count | `int` |
| `hasFailed()` | Check if any failed | `boolean` |
| `printFailedAssertions()` | Print to logger | void |
| `clear()` | Reset object | void |


