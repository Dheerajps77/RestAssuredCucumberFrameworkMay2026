package com.automation.assertions;

import org.testng.annotations.Test;
import java.util.*;

/**
 * HardAssertion Examples - Demonstrates all assertion methods with practical examples
 * Hard assertions stop execution immediately on failure
 * 
 * Use Case: Critical validations where test should fail fast
 */
public class HardAssertionExamples {

    // ===== BOOLEAN ASSERTIONS =====

    @Test(description = "assertTrue - Validate condition is true")
    public void testTrueAssertionWithMessage() {
        boolean isLoginSuccessful = true;
        HardAssertion.assertTrue(isLoginSuccessful, "User should be logged in successfully");
    }

    @Test(description = "assertTrue - Validate condition without message")
    public void testTrueAssertionWithoutMessage() {
        boolean isUserActive = true;
        HardAssertion.assertTrue(isUserActive);
    }

    @Test(description = "assertFalse - Validate condition is false")
    public void testFalseAssertionWithMessage() {
        boolean isAccountLocked = false;
        HardAssertion.assertFalse(isAccountLocked, "Account should not be locked");
    }

    @Test(description = "assertFalse - Validate condition without message")
    public void testFalseAssertionWithoutMessage() {
        boolean isUserDeleted = false;
        HardAssertion.assertFalse(isUserDeleted);
    }

    // ===== EQUALITY ASSERTIONS =====

    @Test(description = "assertEquals - Validate objects are equal with message")
    public void testEqualAssertionWithMessage() {
        int actualStatusCode = 200;
        int expectedStatusCode = 200;
        HardAssertion.assertEquals(actualStatusCode, expectedStatusCode, "Status code should be 200 OK");
    }

    @Test(description = "assertEquals - Validate strings are equal")
    public void testStringEqualAssertionWithMessage() {
        String actualUsername = "john_doe";
        String expectedUsername = "john_doe";
        HardAssertion.assertEquals(actualUsername, expectedUsername, "Usernames should match");
    }

    @Test(description = "assertEquals - Validate without message")
    public void testEqualAssertionWithoutMessage() {
        String actual = "ACTIVE";
        String expected = "ACTIVE";
        HardAssertion.assertEquals(actual, expected);
    }

    @Test(description = "assertNotEquals - Validate objects are not equal")
    public void testNotEqualAssertionWithMessage() {
        int userId1 = 101;
        int userId2 = 102;
        HardAssertion.assertNotEquals(userId1, userId2, "User IDs should be different");
    }

    @Test(description = "assertNotEquals - Validate without message")
    public void testNotEqualAssertionWithoutMessage() {
        String status1 = "PENDING";
        String status2 = "ACTIVE";
        HardAssertion.assertNotEquals(status1, status2);
    }

    // ===== NULL ASSERTIONS =====

    @Test(description = "assertNull - Validate object is null")
    public void testNullAssertionWithMessage() {
        Object optionalField = null;
        HardAssertion.assertNull(optionalField, "Optional field should be null");
    }

    @Test(description = "assertNull - Validate without message")
    public void testNullAssertionWithoutMessage() {
        String middleName = null;
        HardAssertion.assertNull(middleName);
    }

    @Test(description = "assertNotNull - Validate object is not null")
    public void testNotNullAssertionWithMessage() {
        String firstName = "John";
        HardAssertion.assertNotNull(firstName, "First name should not be null");
    }

    @Test(description = "assertNotNull - Validate without message")
    public void testNotNullAssertionWithoutMessage() {
        String email = "john@example.com";
        HardAssertion.assertNotNull(email);
    }

    // ===== STRING ASSERTIONS =====

    @Test(description = "assertStringEquals - Validate string equality (case-sensitive)")
    public void testStringEqualsAssertionWithMessage() {
        String actualResponse = "LOGIN_SUCCESS";
        String expectedResponse = "LOGIN_SUCCESS";
        HardAssertion.assertStringEquals(actualResponse, expectedResponse, "Response should match");
    }

    @Test(description = "assertStringEqualsIgnoreCase - Validate case-insensitive equality")
    public void testStringEqualsIgnoreCaseAssertionWithMessage() {
        String actualStatus = "active";
        String expectedStatus = "ACTIVE";
        HardAssertion.assertStringEqualsIgnoreCase(actualStatus, expectedStatus, "Status should match (ignore case)");
    }

    @Test(description = "assertStringContains - Validate substring exists")
    public void testStringContainsAssertionWithMessage() {
        String errorMessage = "Invalid username or password";
        HardAssertion.assertStringContains(errorMessage, "Invalid", "Error message should contain 'Invalid'");
    }

    @Test(description = "assertStringStartsWith - Validate string starts with prefix")
    public void testStringStartsWithAssertionWithMessage() {
        String filename = "report_2024.pdf";
        HardAssertion.assertStringStartsWith(filename, "report_", "Filename should start with 'report_'");
    }

    @Test(description = "assertStringEndsWith - Validate string ends with suffix")
    public void testStringEndsWithAssertionWithMessage() {
        String filename = "document.pdf";
        HardAssertion.assertStringEndsWith(filename, ".pdf", "File should be PDF format");
    }

    @Test(description = "assertStringEmpty - Validate string is empty")
    public void testStringEmptyAssertionWithMessage() {
        String emptyField = "";
        HardAssertion.assertStringEmpty(emptyField, "Field should be empty");
    }

    @Test(description = "assertStringNotEmpty - Validate string is not empty")
    public void testStringNotEmptyAssertionWithMessage() {
        String username = "john_doe";
        HardAssertion.assertStringNotEmpty(username, "Username should not be empty");
    }

    // ===== NUMERIC ASSERTIONS =====

    @Test(description = "assertGreaterThan (int) - Validate integer is greater than")
    public void testGreaterThanIntAssertionWithMessage() {
        int actualScore = 95;
        int minimumScore = 80;
        HardAssertion.assertGreaterThan(actualScore, minimumScore, "Score should be greater than 80");
    }

    @Test(description = "assertLessThan (int) - Validate integer is less than")
    public void testLessThanIntAssertionWithMessage() {
        int responseTime = 200; // ms
        int maxResponseTime = 1000;
        HardAssertion.assertLessThan(responseTime, maxResponseTime, "Response time should be less than 1000ms");
    }

    @Test(description = "assertGreaterThan (double) - Validate double is greater than")
    public void testGreaterThanDoubleAssertionWithMessage() {
        double rating = 4.8;
        double minimumRating = 4.0;
        HardAssertion.assertGreaterThan(rating, minimumRating, "Rating should be greater than 4.0");
    }

    @Test(description = "assertLessThan (double) - Validate double is less than")
    public void testLessThanDoubleAssertionWithMessage() {
        double errorRate = 0.01; // 1%
        double maxErrorRate = 0.05; // 5%
        HardAssertion.assertLessThan(errorRate, maxErrorRate, "Error rate should be less than 5%");
    }

    // ===== COLLECTION ASSERTIONS =====

    @Test(description = "assertContains - Validate collection contains element")
    public void testContainsAssertionWithMessage() {
        List<String> features = Arrays.asList("Login", "Logout", "Profile", "Settings");
        HardAssertion.assertContains(features, "Login", "Features should contain 'Login'");
    }

    @Test(description = "assertNotContains - Validate collection does NOT contain element")
    public void testNotContainsAssertionWithMessage() {
        List<String> permissions = Arrays.asList("read", "write", "execute");
        HardAssertion.assertNotContains(permissions, "delete", "Permissions should not contain 'delete'");
    }

    @Test(description = "assertCollectionEmpty - Validate collection is empty")
    public void testCollectionEmptyAssertionWithMessage() {
        List<String> emptyList = new ArrayList<>();
        HardAssertion.assertCollectionEmpty(emptyList, "List should be empty");
    }

    @Test(description = "assertCollectionNotEmpty - Validate collection is not empty")
    public void testCollectionNotEmptyAssertionWithMessage() {
        List<String> users = Arrays.asList("Alice", "Bob", "Charlie");
        HardAssertion.assertCollectionNotEmpty(users, "Users list should not be empty");
    }

    @Test(description = "assertCollectionSize - Validate collection has specific size")
    public void testCollectionSizeAssertionWithMessage() {
        List<String> items = Arrays.asList("Item1", "Item2", "Item3");
        HardAssertion.assertCollectionSize(items, 3, "Collection should have 3 items");
    }

    // ===== ARRAY ASSERTIONS =====

    @Test(description = "assertArrayEmpty - Validate array is empty")
    public void testArrayEmptyAssertionWithMessage() {
        String[] emptyArray = {};
        HardAssertion.assertArrayEmpty(emptyArray, "Array should be empty");
    }

    @Test(description = "assertArrayLength - Validate array has specific length")
    public void testArrayLengthAssertionWithMessage() {
        String[] array = {"A", "B", "C"};
        HardAssertion.assertArrayLength(array, 3, "Array should have length 3");
    }

    // ===== MAP ASSERTIONS =====

    @Test(description = "assertMapEmpty - Validate map is empty")
    public void testMapEmptyAssertionWithMessage() {
        Map<String, String> emptyMap = new HashMap<>();
        HardAssertion.assertMapEmpty(emptyMap, "Map should be empty");
    }

    @Test(description = "assertMapNotEmpty - Validate map is not empty")
    public void testMapNotEmptyAssertionWithMessage() {
        Map<String, String> config = new HashMap<>();
        config.put("database", "mysql");
        HardAssertion.assertMapNotEmpty(config, "Config map should not be empty");
    }

    @Test(description = "assertMapContainsKey - Validate map contains key")
    public void testMapContainsKeyAssertionWithMessage() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "OK");
        response.put("message", "Success");
        HardAssertion.assertMapContainsKey(response, "status", "Response should contain 'status' key");
    }

    @Test(description = "assertMapContainsValue - Validate map contains value")
    public void testMapContainsValueAssertionWithMessage() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "OK");
        response.put("message", "Success");
        HardAssertion.assertMapContainsValue(response, "OK", "Response should contain 'OK' value");
    }

    // ===== REFERENCE ASSERTIONS =====

    @Test(description = "assertSame - Validate objects are same reference")
    public void testSameAssertionWithMessage() {
        String str1 = "Test";
        String str2 = str1;
        HardAssertion.assertSame(str1, str2, "Should be same reference");
    }

    @Test(description = "assertNotSame - Validate objects are NOT same reference")
    public void testNotSameAssertionWithMessage() {
        List<String> list1 = new ArrayList<>();
        List<String> list2 = new ArrayList<>();
        HardAssertion.assertNotSame(list1, list2, "Should be different references");
    }

    // ===== FAIL ASSERTIONS =====

    @Test(description = "fail with message - Mark test as failed with message")
    public void testFailWithMessage() {
        // Only executed if condition met
        boolean shouldFail = false;
        if (shouldFail) {
            HardAssertion.fail("Test should not reach this point");
        }
        // If we reach here, test passes
        HardAssertion.assertTrue(true, "Our conditional logic worked");
    }

    // ===== COMPLEX EXAMPLE: API RESPONSE VALIDATION =====

    @Test(description = "Complex Example - Validate complete API response")
    public void testCompleteAPIResponseValidation() {
        // Simulated API response
        Map<String, Object> response = new HashMap<>();
        response.put("statusCode", 200);
        response.put("message", "SUCCESS");
        response.put("userId", 123);
        response.put("username", "john_doe");
        response.put("email", "john@example.com");
        response.put("isActive", true);

        // Validate all response fields using HardAssertion
        // Test will STOP at first failure
        HardAssertion.assertEquals(response.get("statusCode"), 200, "Status code should be 200");
        HardAssertion.assertEquals(response.get("message"), "SUCCESS", "Message should be SUCCESS");
        HardAssertion.assertNotNull(response.get("userId"), "UserId should not be null");
        HardAssertion.assertEquals(response.get("username"), "john_doe", "Username should be john_doe");
        HardAssertion.assertStringContains((String) response.get("email"), "@", "Email should be valid");
        HardAssertion.assertTrue((Boolean) response.get("isActive"), "User should be active");
    }

    @Test(description = "Complex Example - Validate form submission with multiple fields")
    public void testFormSubmissionValidation() {
        // Simulated form data
        String firstName = "John";
        String lastName = "Doe";
        String email = "john@example.com";
        int age = 25;
        boolean termsAccepted = true;

        // All validations must pass for test to continue to next check
        HardAssertion.assertStringNotEmpty(firstName, "First name is required");
        HardAssertion.assertStringNotEmpty(lastName, "Last name is required");
        HardAssertion.assertStringContains(email, "@", "Valid email required");
        HardAssertion.assertGreaterThan(age, 18, "Must be 18 or older");
        HardAssertion.assertTrue(termsAccepted, "Must accept terms and conditions");
    }
}

