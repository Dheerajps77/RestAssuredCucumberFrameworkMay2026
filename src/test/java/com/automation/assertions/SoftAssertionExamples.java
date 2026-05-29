package com.automation.assertions;

import org.testng.annotations.Test;
import java.util.*;

/**
 * SoftAssertion Examples - Demonstrates all assertion methods with practical examples
 * Soft assertions collect failures and continue execution
 * Call assertAll() at end to report all failures together
 * 
 * Use Case: Multiple validations where you want to see all failures at once
 */
public class SoftAssertionExamples {

    // ===== BOOLEAN ASSERTIONS =====

    @Test(description = "assertTrue - Continue on failure with message")
    public void testSoftTrueAssertionWithMessage() {
        SoftAssertion soft = new SoftAssertion();
        
        boolean hasPassword = true;
        boolean hasEmail = true;
        boolean hasUsername = false; // This will fail but continue
        
        soft.assertTrue(hasPassword, "Should have password");
        soft.assertTrue(hasEmail, "Should have email");
        soft.assertTrue(hasUsername, "Should have username"); // Failure collected, not thrown
        
        soft.assertAll(); // Report all failures together
    }

    @Test(description = "assertFalse - Continue on failure with message")
    public void testSoftFalseAssertionWithMessage() {
        SoftAssertion soft = new SoftAssertion();
        
        boolean isBlocked = false;
        boolean isDeleted = false;
        boolean isSuspended = true; // This will fail but continue
        
        soft.assertFalse(isBlocked, "Should not be blocked");
        soft.assertFalse(isDeleted, "Should not be deleted");
        soft.assertFalse(isSuspended, "Should not be suspended"); // Failure collected
        
        soft.assertAll();
    }

    // ===== EQUALITY ASSERTIONS =====

    @Test(description = "assertEquals - Validate multiple fields continue on failure")
    public void testSoftEqualsAssertionWithMessage() {
        SoftAssertion soft = new SoftAssertion();
        
        int userId = 101;
        String username = "john_doe";
        String email = "john@example.com";
        int age = 25;
        
        soft.assertEquals(userId, 101, "UserId should be 101");      // ✓ Pass
        soft.assertEquals(username, "john_doe", "Username match");   // ✓ Pass
        soft.assertEquals(email, "john@gmail.com", "Email match");   // ✗ Fail but continue
        soft.assertEquals(age, 25, "Age should be 25");              // ✓ Pass
        
        soft.assertAll(); // All failures reported
    }

    @Test(description = "assertNotEquals - Validate inequality for multiple values")
    public void testSoftNotEqualsAssertionWithMessage() {
        SoftAssertion soft = new SoftAssertion();
        
        int id1 = 101;
        int id2 = 102;
        int id3 = 101; // Duplicate - will fail but continue
        
        soft.assertNotEquals(id1, id2, "IDs should be different");  // ✓ Pass
        soft.assertNotEquals(id2, id3, "IDs should be different");  // ✗ Fail but continue
        soft.assertNotEquals(id1, 999, "ID1 should not be 999");    // ✓ Pass
        
        soft.assertAll();
    }

    // ===== NULL ASSERTIONS =====

    @Test(description = "assertNull - Validate multiple null checks continue on failure")
    public void testSoftNullAssertionWithMessage() {
        SoftAssertion soft = new SoftAssertion();
        
        String optional1 = null;
        String optional2 = "HasValue"; // Will fail but continue
        String optional3 = null;
        
        soft.assertNull(optional1, "Optional1 should be null");   // ✓ Pass
        soft.assertNull(optional2, "Optional2 should be null");   // ✗ Fail but continue
        soft.assertNull(optional3, "Optional3 should be null");   // ✓ Pass
        
        soft.assertAll();
    }

    @Test(description = "assertNotNull - Validate multiple values are not null continue on failure")
    public void testSoftNotNullAssertionWithMessage() {
        SoftAssertion soft = new SoftAssertion();
        
        String firstName = "John";
        String lastName = null; // Will fail but continue
        String email = "john@example.com";
        
        soft.assertNotNull(firstName, "First name required");   // ✓ Pass
        soft.assertNotNull(lastName, "Last name required");     // ✗ Fail but continue
        soft.assertNotNull(email, "Email required");            // ✓ Pass
        
        soft.assertAll();
    }

    // ===== STRING ASSERTIONS =====

    @Test(description = "assertStringEquals - Case-sensitive comparison multiple strings")
    public void testSoftStringEqualsAssertionWithMessage() {
        SoftAssertion soft = new SoftAssertion();
        
        String message1 = "SUCCESS";
        String message2 = "SUCCESS";
        String message3 = "ERROR"; // Will fail but continue
        
        soft.assertStringEquals(message1, "SUCCESS", "Msg1 should be SUCCESS");    // ✓
        soft.assertStringEquals(message2, "SUCCESS", "Msg2 should be SUCCESS");    // ✓
        soft.assertStringEquals(message3, "SUCCESS", "Msg3 should be SUCCESS");    // ✗
        
        soft.assertAll();
    }

    @Test(description = "assertStringEqualsIgnoreCase - Case-insensitive validation continues on failure")
    public void testSoftStringEqualsIgnoreCaseAssertionWithMessage() {
        SoftAssertion soft = new SoftAssertion();
        
        String status1 = "ACTIVE";
        String status2 = "active";
        String status3 = "INACTIVE"; // Will fail but continue
        
        soft.assertStringEqualsIgnoreCase(status1, "active", "Status should be active");    // ✓
        soft.assertStringEqualsIgnoreCase(status2, "ACTIVE", "Status should be active");    // ✓
        soft.assertStringEqualsIgnoreCase(status3, "active", "Status should be active");    // ✗
        
        soft.assertAll();
    }

    @Test(description = "assertStringContains - Substring validation continues on failure")
    public void testSoftStringContainsAssertionWithMessage() {
        SoftAssertion soft = new SoftAssertion();
        
        String error1 = "Invalid username or password";
        String error2 = "Database connection timeout";
        String error3 = "Success"; // Will fail but continue
        
        soft.assertStringContains(error1, "Invalid", "Should mention Invalid");        // ✓
        soft.assertStringContains(error2, "timeout", "Should mention timeout");       // ✓
        soft.assertStringContains(error3, "Error", "Should contain Error");           // ✗
        
        soft.assertAll();
    }

    @Test(description = "assertStringStartsWith - Prefix validation continues on failure")
    public void testSoftStringStartsWithAssertionWithMessage() {
        SoftAssertion soft = new SoftAssertion();
        
        String file1 = "report_2024.pdf";
        String file2 = "document_final.docx";
        String file3 = "photo.jpg"; // Will fail but continue
        
        soft.assertStringStartsWith(file1, "report_", "File should start with report_");     // ✓
        soft.assertStringStartsWith(file2, "document_", "File should start with document_"); // ✓
        soft.assertStringStartsWith(file3, "report_", "File should start with report_");     // ✗
        
        soft.assertAll();
    }

    @Test(description = "assertStringEndsWith - Suffix validation continues on failure")
    public void testSoftStringEndsWithAssertionWithMessage() {
        SoftAssertion soft = new SoftAssertion();
        
        String file1 = "document.pdf";
        String file2 = "image.png";
        String file3 = "video.mp4"; // Will fail but continue
        
        soft.assertStringEndsWith(file1, ".pdf", "Should be PDF");    // ✓
        soft.assertStringEndsWith(file2, ".png", "Should be PNG");    // ✓
        soft.assertStringEndsWith(file3, ".jpg", "Should be JPG");    // ✗
        
        soft.assertAll();
    }

    @Test(description = "assertStringEmpty - Empty string validation continues on failure")
    public void testSoftStringEmptyAssertionWithMessage() {
        SoftAssertion soft = new SoftAssertion();
        
        String cleared1 = "";
        String cleared2 = "";
        String cleared3 = "NotCleared"; // Will fail but continue
        
        soft.assertStringEmpty(cleared1, "Field1 should be empty");   // ✓
        soft.assertStringEmpty(cleared2, "Field2 should be empty");   // ✓
        soft.assertStringEmpty(cleared3, "Field3 should be empty");   // ✗
        
        soft.assertAll();
    }

    @Test(description = "assertStringNotEmpty - Non-empty string validation continues on failure")
    public void testSoftStringNotEmptyAssertionWithMessage() {
        SoftAssertion soft = new SoftAssertion();
        
        String field1 = "John";
        String field2 = "Doe";
        String field3 = ""; // Will fail but continue
        
        soft.assertStringNotEmpty(field1, "First name should not be empty");      // ✓
        soft.assertStringNotEmpty(field2, "Last name should not be empty");       // ✓
        soft.assertStringNotEmpty(field3, "Middle name should not be empty");     // ✗
        
        soft.assertAll();
    }

    // ===== NUMERIC ASSERTIONS =====

    @Test(description = "assertGreaterThan (int) - Numeric validation continues on failure")
    public void testSoftGreaterThanIntAssertionWithMessage() {
        SoftAssertion soft = new SoftAssertion();
        
        int score1 = 95;
        int score2 = 78; // Will fail but continue
        int score3 = 88;
        
        soft.assertGreaterThan(score1, 80, "Score1 should be > 80");  // ✓
        soft.assertGreaterThan(score2, 80, "Score2 should be > 80");  // ✗
        soft.assertGreaterThan(score3, 80, "Score3 should be > 80");  // ✓
        
        soft.assertAll();
    }

    @Test(description = "assertLessThan (int) - Response time validation continues on failure")
    public void testSoftLessThanIntAssertionWithMessage() {
        SoftAssertion soft = new SoftAssertion();
        
        int time1 = 200;  // ms
        int time2 = 5000; // Too slow - will fail but continue
        int time3 = 300;  // ms
        
        soft.assertLessThan(time1, 1000, "Response time should be < 1s");  // ✓
        soft.assertLessThan(time2, 1000, "Response time should be < 1s");  // ✗
        soft.assertLessThan(time3, 1000, "Response time should be < 1s");  // ✓
        
        soft.assertAll();
    }

    @Test(description = "assertGreaterThan (double) - Double comparison continues on failure")
    public void testSoftGreaterThanDoubleAssertionWithMessage() {
        SoftAssertion soft = new SoftAssertion();
        
        double rating1 = 4.8;
        double rating2 = 3.2; // Will fail but continue
        double rating3 = 4.5;
        
        soft.assertGreaterThan(rating1, 4.0, "Rating1 should be > 4.0");  // ✓
        soft.assertGreaterThan(rating2, 4.0, "Rating2 should be > 4.0");  // ✗
        soft.assertGreaterThan(rating3, 4.0, "Rating3 should be > 4.0");  // ✓
        
        soft.assertAll();
    }

    @Test(description = "assertLessThan (double) - Double comparison continues on failure")
    public void testSoftLessThanDoubleAssertionWithMessage() {
        SoftAssertion soft = new SoftAssertion();
        
        double errorRate1 = 0.01; // 1%
        double errorRate2 = 0.15; // 15% - too high - will fail but continue
        double errorRate3 = 0.02; // 2%
        
        soft.assertLessThan(errorRate1, 0.05, "Error rate should be < 5%");   // ✓
        soft.assertLessThan(errorRate2, 0.05, "Error rate should be < 5%");   // ✗
        soft.assertLessThan(errorRate3, 0.05, "Error rate should be < 5%");   // ✓
        
        soft.assertAll();
    }

    // ===== COLLECTION ASSERTIONS =====

    @Test(description = "assertContains - Collection contains validation continues on failure")
    public void testSoftContainsAssertionWithMessage() {
        SoftAssertion soft = new SoftAssertion();
        
        List<String> features = Arrays.asList("Login", "Logout", "Profile");
        
        soft.assertContains(features, "Login", "Should have Login");           // ✓
        soft.assertContains(features, "Dashboard", "Should have Dashboard");   // ✗
        soft.assertContains(features, "Profile", "Should have Profile");       // ✓
        
        soft.assertAll();
    }

    @Test(description = "assertNotContains - Does NOT contain validation continues on failure")
    public void testSoftNotContainsAssertionWithMessage() {
        SoftAssertion soft = new SoftAssertion();
        
        List<String> permissions = Arrays.asList("read", "write", "execute");
        
        soft.assertNotContains(permissions, "delete", "Should not have delete");   // ✓
        soft.assertNotContains(permissions, "write", "Should not have write");     // ✗
        soft.assertNotContains(permissions, "admin", "Should not have admin");     // ✓
        
        soft.assertAll();
    }

    @Test(description = "assertCollectionEmpty - Empty collection validation continues on failure")
    public void testSoftCollectionEmptyAssertionWithMessage() {
        SoftAssertion soft = new SoftAssertion();
        
        List<String> cache1 = new ArrayList<>();
        List<String> cache2 = Arrays.asList("Item1"); // Not empty - will fail but continue
        List<String> cache3 = new ArrayList<>();
        
        soft.assertCollectionEmpty(cache1, "Cache1 should be empty");    // ✓
        soft.assertCollectionEmpty(cache2, "Cache2 should be empty");    // ✗
        soft.assertCollectionEmpty(cache3, "Cache3 should be empty");    // ✓
        
        soft.assertAll();
    }

    @Test(description = "assertCollectionNotEmpty - Not empty validation continues on failure")
    public void testSoftCollectionNotEmptyAssertionWithMessage() {
        SoftAssertion soft = new SoftAssertion();
        
        List<String> users = Arrays.asList("Alice", "Bob");
        List<String> products = new ArrayList<>(); // Empty - will fail but continue
        List<String> orders = Arrays.asList("Order1", "Order2");
        
        soft.assertCollectionNotEmpty(users, "Users should not be empty");           // ✓
        soft.assertCollectionNotEmpty(products, "Products should not be empty");     // ✗
        soft.assertCollectionNotEmpty(orders, "Orders should not be empty");         // ✓
        
        soft.assertAll();
    }

    @Test(description = "assertCollectionSize - Collection size validation continues on failure")
    public void testSoftCollectionSizeAssertionWithMessage() {
        SoftAssertion soft = new SoftAssertion();
        
        List<String> items1 = Arrays.asList("1", "2", "3");
        List<String> items2 = Arrays.asList("1", "2"); // Size 2, not 3 - will fail but continue
        List<String> items3 = Arrays.asList("1", "2", "3");
        
        soft.assertCollectionSize(items1, 3, "Items1 should have size 3");    // ✓
        soft.assertCollectionSize(items2, 3, "Items2 should have size 3");    // ✗
        soft.assertCollectionSize(items3, 3, "Items3 should have size 3");    // ✓
        
        soft.assertAll();
    }

    // ===== ARRAY ASSERTIONS =====

    @Test(description = "assertArrayEmpty - Empty array validation continues on failure")
    public void testSoftArrayEmptyAssertionWithMessage() {
        SoftAssertion soft = new SoftAssertion();
        
        String[] arr1 = {};
        String[] arr2 = {"Item1", "Item2"}; // Not empty - will fail but continue
        String[] arr3 = {};
        
        soft.assertArrayEmpty(arr1, "Array1 should be empty");   // ✓
        soft.assertArrayEmpty(arr2, "Array2 should be empty");   // ✗
        soft.assertArrayEmpty(arr3, "Array3 should be empty");   // ✓
        
        soft.assertAll();
    }

    @Test(description = "assertArrayLength - Array length validation continues on failure")
    public void testSoftArrayLengthAssertionWithMessage() {
        SoftAssertion soft = new SoftAssertion();
        
        String[] arr1 = {"A", "B", "C"};
        String[] arr2 = {"X", "Y"}; // Length 2, not 3 - will fail but continue
        String[] arr3 = {"1", "2", "3"};
        
        soft.assertArrayLength(arr1, 3, "Arr1 should have length 3");   // ✓
        soft.assertArrayLength(arr2, 3, "Arr2 should have length 3");   // ✗
        soft.assertArrayLength(arr3, 3, "Arr3 should have length 3");   // ✓
        
        soft.assertAll();
    }

    // ===== MAP ASSERTIONS =====

    @Test(description = "assertMapEmpty - Empty map validation continues on failure")
    public void testSoftMapEmptyAssertionWithMessage() {
        SoftAssertion soft = new SoftAssertion();
        
        Map<String, String> map1 = new HashMap<>();
        Map<String, String> map2 = new HashMap<>();
        map2.put("key", "value"); // Not empty - will fail but continue
        Map<String, String> map3 = new HashMap<>();
        
        soft.assertMapEmpty(map1, "Map1 should be empty");   // ✓
        soft.assertMapEmpty(map2, "Map2 should be empty");   // ✗
        soft.assertMapEmpty(map3, "Map3 should be empty");   // ✓
        
        soft.assertAll();
    }

    @Test(description = "assertMapNotEmpty - Not empty map validation continues on failure")
    public void testSoftMapNotEmptyAssertionWithMessage() {
        SoftAssertion soft = new SoftAssertion();
        
        Map<String, String> map1 = new HashMap<>();
        map1.put("key1", "value1");
        
        Map<String, String> map2 = new HashMap<>(); // Empty - will fail but continue
        
        Map<String, String> map3 = new HashMap<>();
        map3.put("key3", "value3");
        
        soft.assertMapNotEmpty(map1, "Map1 should not be empty");   // ✓
        soft.assertMapNotEmpty(map2, "Map2 should not be empty");   // ✗
        soft.assertMapNotEmpty(map3, "Map3 should not be empty");   // ✓
        
        soft.assertAll();
    }

    @Test(description = "assertMapContainsKey - Map key existence continues on failure")
    public void testSoftMapContainsKeyAssertionWithMessage() {
        SoftAssertion soft = new SoftAssertion();
        
        Map<String, String> config = new HashMap<>();
        config.put("database", "mysql");
        config.put("host", "localhost");
        config.put("user", "admin");
        
        soft.assertMapContainsKey(config, "database", "Should have database key");     // ✓
        soft.assertMapContainsKey(config, "password", "Should have password key");     // ✗
        soft.assertMapContainsKey(config, "host", "Should have host key");             // ✓
        
        soft.assertAll();
    }

    @Test(description = "assertMapContainsValue - Map value existence continues on failure")
    public void testSoftMapContainsValueAssertionWithMessage() {
        SoftAssertion soft = new SoftAssertion();
        
        Map<String, String> response = new HashMap<>();
        response.put("status", "OK");
        response.put("message", "Success");
        
        soft.assertMapContainsValue(response, "OK", "Should contain OK value");         // ✓
        soft.assertMapContainsValue(response, "Unknown", "Should contain Unknown value");  // ✗
        soft.assertMapContainsValue(response, "Success", "Should contain Success value"); // ✓
        
        soft.assertAll();
    }

    // ===== REFERENCE ASSERTIONS =====

    @Test(description = "assertSame - Same reference validation continues on failure")
    public void testSoftSameAssertionWithMessage() {
        SoftAssertion soft = new SoftAssertion();
        
        String str1 = "Test";
        String str2 = str1;
        String str3 = new String("Test"); // Different reference - will fail but continue
        
        soft.assertSame(str1, str2, "Should be same reference");     // ✓
        soft.assertSame(str1, str3, "Should be same reference");     // ✗
        
        soft.assertAll();
    }

    @Test(description = "assertNotSame - Different reference validation continues on failure")
    public void testSoftNotSameAssertionWithMessage() {
        SoftAssertion soft = new SoftAssertion();
        
        List<String> list1 = new ArrayList<>();
        List<String> list2 = new ArrayList<>();
        List<String> list3 = list1; // Same reference - will fail but continue
        
        soft.assertNotSame(list1, list2, "Should be different");   // ✓
        soft.assertNotSame(list1, list3, "Should be different");   // ✗
        
        soft.assertAll();
    }

    // ===== SOFT ASSERTION-SPECIFIC METHODS =====

    @Test(description = "getFailedAssertions - Inspect failures without assertAll")
    public void testGetFailedAssertions() {
        SoftAssertion soft = new SoftAssertion();
        
        soft.assertEquals(1, 2, "First fails");    // ✗
        soft.assertEquals(3, 3, "Second passes");  // ✓
        soft.assertEquals(4, 5, "Third fails");    // ✗
        
        List<String> failures = soft.getFailedAssertions();
        
        // Now we can inspect without throwing
        System.out.println("Total failures: " + failures.size());
        for (String failure : failures) {
            System.out.println(failure);
        }
        
        soft.assertAll();
    }

    @Test(description = "getFailedAssertionCount - Get count of failures")
    public void testGetFailedAssertionCount() {
        SoftAssertion soft = new SoftAssertion();
        
        soft.assertEquals(1, 2, "Fails");   // ✗
        soft.assertEquals(3, 3, "Passes");  // ✓
        soft.assertEquals(4, 5, "Fails");   // ✗
        
        int failCount = soft.getFailedAssertionCount();
        
        System.out.println("Found " + failCount + " failures");
        
        soft.assertAll();
    }

    @Test(description = "hasFailed - Check if any assertion failed")
    public void testHasFailed() {
        SoftAssertion soft = new SoftAssertion();
        
        soft.assertEquals(5, 5, "Pass");      // ✓
        soft.assertEquals(10, 20, "Fail");   // ✗
        
        if (soft.hasFailed()) {
            System.out.println("Some assertions failed!");
            soft.printFailedAssertions();
        }
        
        soft.assertAll();
    }

    @Test(description = "printFailedAssertions - Print failures to logger")
    public void testPrintFailedAssertions() {
        SoftAssertion soft = new SoftAssertion();
        
        soft.assertEquals("Alice", "Bob", "Names should match");     // ✗
        soft.assertEquals(100, 200, "Scores should match");          // ✗
        
        soft.printFailedAssertions();
        soft.assertAll();
    }

    @Test(description = "clear - Reset SoftAssertion for reuse")
    public void testClear() {
        SoftAssertion soft = new SoftAssertion();
        
        // First batch
        soft.assertEquals(1, 2, "Fail 1");   // ✗
        int failCount1 = soft.getFailedAssertionCount();  // 1
        
        // Clear for reuse
        soft.clear();
        int failCount2 = soft.getFailedAssertionCount();  // 0
        
        // Second batch
        soft.assertEquals(3, 3, "Pass");     // ✓
        int failCount3 = soft.getFailedAssertionCount();  // 0
        
        soft.assertAll();
    }

    // ===== COMPLEX EXAMPLE: MULTI-FIELD FORM VALIDATION =====

    @Test(description = "Complex Example - Complete form validation with SoftAssertion")
    public void testCompleteFormValidation() {
        SoftAssertion soft = new SoftAssertion();
        
        // Simulated form submission
        String firstName = "John";
        String lastName = "Doe";
        String email = "john@example.com";
        int age = 25;
        String password = "SecurePass123";
        boolean termsAccepted = true;
        List<String> interests = Arrays.asList("Tech", "Sports", "Music");
        
        // Validate all fields - CONTINUE on each failure
        soft.assertStringNotEmpty(firstName, "First name is required");
        soft.assertStringNotEmpty(lastName, "Last name is required");
        soft.assertStringContains(email, "@", "Valid email format required");
        soft.assertGreaterThan(age, 18, "Must be 18 or older");
        soft.assertGreaterThan(password.length(), 8, "Password must be 8+ characters");
        soft.assertTrue(termsAccepted, "Must accept terms and conditions");
        soft.assertCollectionNotEmpty(interests, "Must select at least one interest");
        
        // Print summary
        if (soft.hasFailed()) {
            System.out.println("Form validation failed with " + soft.getFailedAssertionCount() + " errors:");
            soft.printFailedAssertions();
        }
        
        // Report all failures
        soft.assertAll();
    }

    @Test(description = "Complex Example - API Response Multi-Field Validation")
    public void testAPIResponseMultiFieldValidation() {
        SoftAssertion soft = new SoftAssertion();
        
        // Simulated API response
        int statusCode = 200;
        String message = "SUCCESS";
        int userId = 123;
        String username = "john_doe";
        String email = "john@example.com";
        boolean isActive = true;
        List<String> roles = Arrays.asList("user", "admin");
        Map<String, String> metadata = new HashMap<>();
        metadata.put("created", "2024-01-15");
        metadata.put("lastLogin", "2024-05-22");
        
        // Validate response - CONTINUE on each failure
        soft.assertEquals(statusCode, 200, "Status code should be 200");
        soft.assertEquals(message, "SUCCESS", "Message should be SUCCESS");
        soft.assertNotNull(userId, "UserId should not be null");
        soft.assertGreaterThan(userId, 0, "UserId should be positive");
        soft.assertStringNotEmpty(username, "Username should not be empty");
        soft.assertStringContains(email, "@", "Email should be valid");
        soft.assertTrue(isActive, "User should be active");
        soft.assertCollectionNotEmpty(roles, "User should have roles");
        soft.assertMapContainsKey(metadata, "created", "Metadata should have 'created'");
        soft.assertMapContainsKey(metadata, "lastLogin", "Metadata should have 'lastLogin'");
        
        // Report all at once
        soft.assertAll();
    }
}

