package com.automation.config;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Configuration Constants for API Automation Framework.
 * Centralized configuration to remove hardcoded values.
 *
 * All timeout, retry, and environment-specific values are defined here.
 * External configuration can override these defaults.
 */
public class ConfigurationConstants {
    private static final Logger logger = LogManager.getLogger(ConfigurationConstants.class);

    // ============ TIMEOUT CONFIGURATIONS (in milliseconds) ============
    public static final long REQUEST_CONNECTION_TIMEOUT = 10000;      // 10 seconds
    public static final long REQUEST_SOCKET_TIMEOUT = 30000;          // 30 seconds
    public static final long RESPONSE_TIMEOUT = 30000;                // 30 seconds
    public static final long WAIT_TIMEOUT_DEFAULT = 10000;            // 10 seconds
    public static final long WAIT_TIMEOUT_SHORT = 5000;               // 5 seconds
    public static final long WAIT_TIMEOUT_LONG = 30000;               // 30 seconds

    // ============ RETRY CONFIGURATIONS ============
    public static final int RETRY_MAX_ATTEMPTS = 3;
    public static final long RETRY_INITIAL_WAIT_TIME = 1000;          // 1 second
    public static final long RETRY_MAX_WAIT_TIME = 60000;             // 60 seconds
    public static final double RETRY_BACKOFF_MULTIPLIER = 2.0;

    // ============ POLLING CONFIGURATIONS ============
    public static final long POLL_INTERVAL_DEFAULT = 1000;            // 1 second
    public static final long POLL_INTERVAL_SHORT = 500;               // 500 ms
    public static final long POLL_INTERVAL_LONG = 2000;               // 2 seconds

    // ============ TEST DATA CONFIGURATIONS ============
    public static final String TEST_USER_USERNAME = "testuser";
    public static final String TEST_USER_PASSWORD = "Password@123";
    public static final String TEST_USER_INVALID_USERNAME = "invaliduser";
    public static final String TEST_USER_INVALID_PASSWORD = "wrongpassword";
    public static final String TEST_USER_PASSWORD_PLAIN = "password123";

    // ============ API RESPONSE CODES ============
    public static final int STATUS_OK = 200;
    public static final int STATUS_CREATED = 201;
    public static final int STATUS_ACCEPTED = 202;
    public static final int STATUS_BAD_REQUEST = 400;
    public static final int STATUS_UNAUTHORIZED = 401;
    public static final int STATUS_FORBIDDEN = 403;
    public static final int STATUS_NOT_FOUND = 404;
    public static final int STATUS_CONFLICT = 409;
    public static final int STATUS_UNPROCESSABLE_ENTITY = 422;
    public static final int STATUS_TOO_MANY_REQUESTS = 429;
    public static final int STATUS_INTERNAL_SERVER_ERROR = 500;
    public static final int STATUS_SERVICE_UNAVAILABLE = 503;

    // ============ SLA CONFIGURATIONS (in milliseconds) ============
    public static final long SLA_NORMAL_RESPONSE = 5000;              // 5 seconds
    public static final long SLA_FAST_RESPONSE = 2000;                // 2 seconds
    public static final long SLA_SLOW_RESPONSE = 10000;               // 10 seconds
    public static final long SLA_BULK_OPERATION = 30000;              // 30 seconds

    // ============ TOKEN CONFIGURATIONS ============
    public static final long TOKEN_EXPIRATION_DEFAULT = 3600;         // 1 hour (in seconds)
    public static final long TOKEN_EXPIRATION_REFRESH_THRESHOLD = 300; // 5 minutes (in seconds)

    // ============ REPORTING CONFIGURATIONS ============
    public static final String REPORT_DIR = "reports";
    public static final String EXTENT_REPORT_DIR = "reports/extent-reports";
    public static final String SCREENSHOT_DIR = "reports/screenshots";
    public static final String LOG_DIR = "target/logs";
    public static final String TEST_RESULTS_LOG_DIR = "target/logs/test-results";
    public static final String API_CALLS_LOG_FILE = "api-calls.log";
    public static final String DEBUG_LOG_FILE = "debug.log";
    public static final String ERROR_LOG_FILE = "errors.log";
    public static final String TEST_RESULTS_LOG_FILE = "test-results.log";

    // ============ FILE CONFIGURATIONS ============
    public static final int SCREENSHOT_CLEANUP_DAYS = 7;              // Delete screenshots older than 7 days
    public static final long LOG_FILE_SIZE_LIMIT = 10485760;          // 10 MB
    public static final int LOG_FILE_MAX_BACKUPS = 10;

    // ============ DATABASE CONFIGURATIONS (template) ============
    // These should be externalized to properties file
    public static final String DB_HOST = getPropertyOrDefault("db.host", "localhost");
    public static final String DB_PORT = getPropertyOrDefault("db.port", "3306");
    public static final String DB_NAME = getPropertyOrDefault("db.name", "api_db");
    public static final String DB_USER = getPropertyOrDefault("db.user", "root");
    public static final String DB_PASSWORD = getPropertyOrDefault("db.password", "password");
    public static final String DB_JDBC_URL = String.format("jdbc:mysql://%s:%s/%s", DB_HOST, DB_PORT, DB_NAME);

    // ============ EXTENT REPORT CONFIGURATIONS ============
    public static final String EXTENT_REPORT_NAME = "REST Assured API Automation Report";
    public static final String EXTENT_REPORT_DOCUMENT_TITLE = "API Test Execution Report";
    public static final String EXTENT_REPORT_THEME = "DARK";           // Options: DARK, LIGHT

    // ============ LOGGING CONFIGURATIONS ============
    public static final String LOG_PATTERN = "%d{yyyy-MM-dd HH:mm:ss.SSS} [%t] %-5level %logger{36} - %msg%n";
    public static final String LOG_DETAILED_PATTERN = "%d{yyyy-MM-dd HH:mm:ss.SSS} [%t] %-5level %logger{36} [%class.%method:%line] - %msg%n";
    public static final String LOG_ARCHIVE_PATTERN = "%d{yyyy-MM-dd}";

    // ============ ENVIRONMENT CONFIGURATIONS ============
    public static final String ENV_QA = "QA";
    public static final String ENV_UAT = "UAT";
    public static final String ENV_PROD = "PROD";
    public static final String ENV_DEV = "DEV";

    // ============ PARALLEL EXECUTION ============
    public static final int PARALLEL_THREAD_COUNT = 4;

    /**
     * Helper method to get property from system or return default.
     * This allows external override of configuration values.
     *
     * @param propertyName Property name
     * @param defaultValue Default value if property not found
     * @return Property value or default
     */
    private static String getPropertyOrDefault(String propertyName, String defaultValue) {
        String value = System.getProperty(propertyName);
        if (value == null || value.isEmpty()) {
            value = System.getenv(propertyName);
        }
        return (value != null && !value.isEmpty()) ? value : defaultValue;
    }

    /**
     * Gets integer property with default value.
     *
     * @param propertyName Property name
     * @param defaultValue Default value
     * @return Property value as integer or default
     */
    public static int getIntPropertyOrDefault(String propertyName, int defaultValue) {
        try {
            String value = getPropertyOrDefault(propertyName, String.valueOf(defaultValue));
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            logger.warn("Invalid integer value for property: {}", propertyName);
            return defaultValue;
        }
    }

    /**
     * Gets long property with default value.
     *
     * @param propertyName Property name
     * @param defaultValue Default value
     * @return Property value as long or default
     */
    public static long getLongPropertyOrDefault(String propertyName, long defaultValue) {
        try {
            String value = getPropertyOrDefault(propertyName, String.valueOf(defaultValue));
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            logger.warn("Invalid long value for property: {}", propertyName);
            return defaultValue;
        }
    }
}
