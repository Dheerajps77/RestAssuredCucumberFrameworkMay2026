package com.automation.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.*;
import java.util.regex.*;

/**
 * Common utility class for miscellaneous operations.
 * Provides general-purpose helper methods for testing.
 *
 * FEATURES:
 * - String operations
 * - Collection operations
 * - Encoding/Decoding
 * - Validation utilities
 *
 * USAGE:
 * boolean isEmail = CommonUtil.isValidEmail("test@example.com");
 * String encoded = CommonUtil.encodeBase64("data");
 * String decoded = CommonUtil.decodeBase64(encoded);
 */
public class CommonUtil {
    private static final Logger logger = LogManager.getLogger(CommonUtil.class);

    // Regex patterns
    private static final String EMAIL_REGEX = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
    private static final String PHONE_REGEX = "^[0-9]{10}$";
    private static final String URL_REGEX = "^(https?|ftp)://[A-Za-z0-9\\-.]+\\.[A-Za-z0-9]{2,}.*$";
    private static final String ALPHA_NUMERIC_REGEX = "^[a-zA-Z0-9]*$";

    /**
     * Validates email format.
     *
     * @param email Email address
     * @return true if valid email format
     */
    public static boolean isValidEmail(String email) {
        logger.debug("Validating email: {}", email);
        boolean valid = email != null && email.matches(EMAIL_REGEX);
        logger.debug("Email validation result: {}", valid);
        return valid;
    }

    /**
     * Validates phone number format.
     *
     * @param phone Phone number
     * @return true if valid phone format
     */
    public static boolean isValidPhoneNumber(String phone) {
        logger.debug("Validating phone number: {}", phone);
        boolean valid = phone != null && phone.matches(PHONE_REGEX);
        logger.debug("Phone validation result: {}", valid);
        return valid;
    }

    /**
     * Validates URL format.
     *
     * @param url URL string
     * @return true if valid URL format
     */
    public static boolean isValidURL(String url) {
        logger.debug("Validating URL: {}", url);
        boolean valid = url != null && url.matches(URL_REGEX);
        logger.debug("URL validation result: {}", valid);
        return valid;
    }

    /**
     * Validates alphanumeric string.
     *
     * @param str String to validate
     * @return true if alphanumeric
     */
    public static boolean isAlphaNumeric(String str) {
        logger.debug("Validating alphanumeric: {}", str);
        boolean valid = str != null && str.matches(ALPHA_NUMERIC_REGEX);
        logger.debug("Alphanumeric validation result: {}", valid);
        return valid;
    }

    /**
     * Encodes string to Base64.
     *
     * @param data String to encode
     * @return Base64 encoded string
     */
    public static String encodeBase64(String data) {
        logger.debug("Encoding to Base64: {}", data);
        String encoded = Base64.getEncoder().encodeToString(data.getBytes());
        logger.debug("Base64 encoded successfully");
        return encoded;
    }

    /**
     * Decodes Base64 string.
     *
     * @param data Base64 string to decode
     * @return Decoded string
     */
    public static String decodeBase64(String data) {
        logger.debug("Decoding Base64");
        try {
            byte[] decodedBytes = Base64.getDecoder().decode(data);
            String decoded = new String(decodedBytes);
            logger.debug("Base64 decoded successfully");
            return decoded;
        } catch (IllegalArgumentException e) {
            logger.error("Error decoding Base64", e);
            throw new RuntimeException("Invalid Base64 string", e);
        }
    }

    /**
     * Extracts numbers from string.
     *
     * @param str Input string
     * @return Extracted numbers
     */
    public static String extractNumbers(String str) {
        logger.debug("Extracting numbers from: {}", str);
        String numbers = str.replaceAll("[^0-9]", "");
        logger.debug("Extracted numbers: {}", numbers);
        return numbers;
    }

    /**
     * Extracts alphabets from string.
     *
     * @param str Input string
     * @return Extracted alphabets
     */
    public static String extractAlphabets(String str) {
        logger.debug("Extracting alphabets from: {}", str);
        String alphabets = str.replaceAll("[^a-zA-Z]", "");
        logger.debug("Extracted alphabets: {}", alphabets);
        return alphabets;
    }

    /**
     * Compares two objects.
     *
     * @param obj1 First object
     * @param obj2 Second object
     * @return true if objects are equal
     */
    public static boolean compareObjects(Object obj1, Object obj2) {
        logger.debug("Comparing objects");
        boolean equal = obj1 != null && obj1.equals(obj2);
        logger.debug("Comparison result: {}", equal);
        return equal;
    }

    /**
     * Checks if string is empty or null.
     *
     * @param str String to check
     * @return true if empty or null
     */
    public static boolean isNullOrEmpty(String str) {
        return str == null || str.isEmpty();
    }

    /**
     * Checks if list is empty or null.
     *
     * @param list List to check
     * @return true if empty or null
     */
    public static boolean isNullOrEmpty(List<?> list) {
        return list == null || list.isEmpty();
    }

    /**
     * Checks if map is empty or null.
     *
     * @param map Map to check
     * @return true if empty or null
     */
    public static boolean isNullOrEmpty(Map<?, ?> map) {
        return map == null || map.isEmpty();
    }

    /**
     * Reverses string.
     *
     * @param str String to reverse
     * @return Reversed string
     */
    public static String reverseString(String str) {
        logger.debug("Reversing string: {}", str);
        String reversed = new StringBuilder(str).reverse().toString();
        logger.debug("String reversed successfully");
        return reversed;
    }

    /**
     * Counts occurrences of substring.
     *
     * @param str Main string
     * @param subStr Substring to count
     * @return Number of occurrences
     */
    public static int countOccurrences(String str, String subStr) {
        logger.debug("Counting occurrences of '{}' in '{}'", subStr, str);

        if (str == null || subStr == null) {
            return 0;
        }

        int count = str.split(Pattern.quote(subStr), -1).length - 1;
        logger.debug("Found {} occurrences", count);
        return count;
    }

    /**
     * Converts list to comma-separated string.
     *
     * @param list Input list
     * @return Comma-separated string
     */
    public static String listToString(List<?> list) {
        logger.debug("Converting list to string");

        if (list == null || list.isEmpty()) {
            return "";
        }

        String result = String.join(",", list.stream()
                .map(Object::toString)
                .toArray(String[]::new));
        logger.debug("List converted to string successfully");
        return result;
    }

    /**
     * Converts comma-separated string to list.
     *
     * @param str Comma-separated string
     * @return List of items
     */
    public static List<String> stringToList(String str) {
        logger.debug("Converting string to list");

        if (str == null || str.isEmpty()) {
            return new ArrayList<>();
        }

        List<String> list = Arrays.asList(str.split(","));
        logger.debug("String converted to list successfully. Items: {}", list.size());
        return list;
    }

    /**
     * Gets current timestamp.
     *
     * @return Current timestamp in milliseconds
     */
    public static long getCurrentTimestamp() {
        return System.currentTimeMillis();
    }

    /**
     * Formats timestamp to readable format.
     *
     * @param timestamp Timestamp in milliseconds
     * @return Formatted date-time string
     */
    public static String formatTimestamp(long timestamp) {
        logger.debug("Formatting timestamp: {}", timestamp);
        return new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
                .format(new java.util.Date(timestamp));
    }

    /**
     * Capitalizes first letter of string.
     *
     * @param str Input string
     * @return String with first letter capitalized
     */
    public static String capitalizeFirstLetter(String str) {
        logger.debug("Capitalizing first letter: {}", str);

        if (str == null || str.isEmpty()) {
            return str;
        }

        return str.substring(0, 1).toUpperCase() + str.substring(1);
    }

    /**
     * Removes whitespace from string.
     *
     * @param str Input string
     * @return String without whitespace
     */
    public static String removeWhitespace(String str) {
        logger.debug("Removing whitespace from string");
        return str != null ? str.replaceAll("\\s+", "") : "";
    }

    /**
     * Checks if two strings are equal ignoring case.
     *
     * @param str1 First string
     * @param str2 Second string
     * @return true if equal (ignoring case)
     */
    public static boolean equalsIgnoreCase(String str1, String str2) {
        logger.debug("Comparing strings (ignoring case)");
        return str1 != null && str1.equalsIgnoreCase(str2);
    }
}
