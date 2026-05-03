package com.automation.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Random;
import java.util.UUID;

/**
 * Utility class for generating random test data.
 * Provides methods for generating random strings, numbers, emails, etc.
 *
 * Design Pattern: Utility/Helper
 */
public class RandomDataGenerator {
    private static final Logger logger = LogManager.getLogger(RandomDataGenerator.class);
    private static final Random random = new Random();
    private static final String ALPHA_NUMERIC = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final String ALPHA_LOWERCASE = "abcdefghijklmnopqrstuvwxyz";
    private static final String NUMERIC = "0123456789";

    private RandomDataGenerator() {
        // Private constructor to prevent instantiation
    }

    /**
     * Generates random string of specified length.
     *
     * @param length Length of the string to generate
     * @return Random alphanumeric string
     */
    public static String generateRandomString(int length) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append(ALPHA_NUMERIC.charAt(random.nextInt(ALPHA_NUMERIC.length())));
        }
        String result = sb.toString();
        logger.debug("Generated random string of length {}: {}", length, result);
        return result;
    }

    /**
     * Generates random lowercase string of specified length.
     *
     * @param length Length of the string to generate
     * @return Random lowercase string
     */
    public static String generateRandomLowercaseString(int length) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append(ALPHA_LOWERCASE.charAt(random.nextInt(ALPHA_LOWERCASE.length())));
        }
        String result = sb.toString();
        logger.debug("Generated random lowercase string of length {}: {}", length, result);
        return result;
    }

    /**
     * Generates random number of specified length.
     *
     * @param length Length of the number to generate
     * @return Random numeric string
     */
    public static String generateRandomNumber(int length) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append(NUMERIC.charAt(random.nextInt(NUMERIC.length())));
        }
        String result = sb.toString();
        logger.debug("Generated random number of length {}: {}", length, result);
        return result;
    }

    /**
     * Generates random email address.
     *
     * @return Random email address
     */
    public static String generateRandomEmail() {
        String email = generateRandomLowercaseString(10) + "@example.com";
        logger.debug("Generated random email: {}", email);
        return email;
    }

    /**
     * Generates random email address with specified domain.
     *
     * @param domain Email domain
     * @return Random email address with specified domain
     */
    public static String generateRandomEmail(String domain) {
        String email = generateRandomLowercaseString(10) + "@" + domain;
        logger.debug("Generated random email: {}", email);
        return email;
    }

    /**
     * Generates random UUID.
     *
     * @return Random UUID string
     */
    public static String generateRandomUUID() {
        String uuid = UUID.randomUUID().toString();
        logger.debug("Generated random UUID: {}", uuid);
        return uuid;
    }

    /**
     * Generates random integer between min and max (inclusive).
     *
     * @param min Minimum value
     * @param max Maximum value
     * @return Random integer
     */
    public static int generateRandomInteger(int min, int max) {
        int result = random.nextInt((max - min) + 1) + min;
        logger.debug("Generated random integer between {} and {}: {}", min, max, result);
        return result;
    }

    /**
     * Generates random phone number.
     *
     * @return Random phone number (10 digits)
     */
    public static String generateRandomPhoneNumber() {
        String phoneNumber = generateRandomNumber(10);
        logger.debug("Generated random phone number: {}", phoneNumber);
        return phoneNumber;
    }

    /**
     * Generates random boolean value.
     *
     * @return Random boolean
     */
    public static boolean generateRandomBoolean() {
        boolean result = random.nextBoolean();
        logger.debug("Generated random boolean: {}", result);
        return result;
    }

    /**
     * Generates random username.
     *
     * @return Random username
     */
    public static String generateRandomUsername() {
        String username = "user_" + generateRandomLowercaseString(8);
        logger.debug("Generated random username: {}", username);
        return username;
    }
}
