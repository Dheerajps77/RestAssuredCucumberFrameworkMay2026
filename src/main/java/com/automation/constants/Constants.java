package com.automation.constants;

public class Constants {
    // HTTP Status Codes
    public static final int STATUS_OK = 200;
    public static final int STATUS_CREATED = 201;
    public static final int STATUS_NO_CONTENT = 204;
    public static final int STATUS_BAD_REQUEST = 400;
    public static final int STATUS_UNAUTHORIZED = 401;
    public static final int STATUS_FORBIDDEN = 403;
    public static final int STATUS_NOT_FOUND = 404;
    public static final int STATUS_CONFLICT = 409;
    public static final int STATUS_TOO_MANY_REQUESTS = 429;
    public static final int STATUS_INTERNAL_SERVER_ERROR = 500;
    public static final int STATUS_BAD_GATEWAY = 502;
    public static final int STATUS_SERVICE_UNAVAILABLE = 503;
    public static final int STATUS_GATEWAY_TIMEOUT = 504;

    // Headers
    public static final String HEADER_CONTENT_TYPE = "Content-Type";
    public static final String HEADER_AUTHORIZATION = "Authorization";
    public static final String HEADER_ACCEPT = "Accept";
    public static final String HEADER_USER_AGENT = "User-Agent";
    public static final String HEADER_X_API_KEY = "X-API-Key";

    // Content Types
    public static final String CONTENT_TYPE_JSON = "application/json";
    public static final String CONTENT_TYPE_XML = "application/xml";
    public static final String CONTENT_TYPE_FORM = "application/x-www-form-urlencoded";

    // Token Types
    public static final String TOKEN_TYPE_BEARER = "Bearer";
    public static final String TOKEN_TYPE_BASIC = "Basic";

    // Default Timeouts (in milliseconds)
    public static final long DEFAULT_REQUEST_TIMEOUT = 30000;
    public static final long DEFAULT_RESPONSE_TIMEOUT = 30000;
    public static final long DEFAULT_CONNECTION_TIMEOUT = 10000;

    // Retry Configuration
    public static final int DEFAULT_MAX_RETRIES = 3;
    public static final long DEFAULT_RETRY_WAIT_MS = 1000;
    public static final double DEFAULT_BACKOFF_MULTIPLIER = 2.0;
    public static final long MAX_RETRY_WAIT_MS = 60000;

    // Response Time SLA (in milliseconds)
    public static final long RESPONSE_TIME_SLA_NORMAL = 5000;  // 5 seconds
    public static final long RESPONSE_TIME_SLA_STRICT = 2000;  // 2 seconds
    public static final long RESPONSE_TIME_SLA_RELAXED = 10000; // 10 seconds

    // Paths
    public static final String SCHEMA_PATH = "src/test/resources/schemas/";
    public static final String TESTDATA_PATH = "src/test/resources/testdata/";
    public static final String CONFIG_PATH = "src/test/resources/config/";
    public static final String LOG_PATH = "target/logs/";
    public static final String REPORT_PATH = "target/surefire-reports/";

    // Date Formats
    public static final String DATE_FORMAT = "yyyy-MM-dd";
    public static final String DATETIME_FORMAT = "yyyy-MM-dd'T'HH:mm:ss";
    public static final String DATETIME_MS_FORMAT = "yyyy-MM-dd'T'HH:mm:ss.SSS";

    // Test Data
    public static final String TEST_USER_FIRST_NAME = "John";
    public static final String TEST_USER_LAST_NAME = "Doe";
    public static final String TEST_USER_PASSWORD = "Password@123";

    // Assertion Messages
    public static final String ASSERT_STATUS_CODE = "Status code does not match";
    public static final String ASSERT_CONTENT_TYPE = "Content type does not match";
    public static final String ASSERT_RESPONSE_TIME = "Response time exceeds SLA";
    public static final String ASSERT_FIELD_NOT_NULL = "Field should not be null";
    public static final String ASSERT_FIELD_MATCH = "Field values do not match";

    private Constants() {
        // Private constructor to prevent instantiation
    }
}
