package com.filters;
import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * SensitiveDataMaskingFilter — masks sensitive data in request/response LOGS.
 *
 * WHAT IT DOES:
 *   Scans request body and response body for sensitive patterns.
 *   Replaces sensitive values with *** before writing to logs.
 *   DOES NOT modify the actual request or response — only affects log output.
 *
 * IMPORTANT DISTINCTION:
 *   This filter ONLY affects what gets LOGGED — not what gets sent/received.
 *   The actual request body still has the real password/card number.
 *   The log file will show "password": "***" instead of "password": "secret123".
 *
 * WHAT IS MASKED?
 *   JSON fields: password, token, secret, creditCard, ssn, cvv, pin, apiKey
 *   Patterns:    credit card numbers (16 digits), SSN formats (xxx-xx-xxxx)
 *   Headers:     Authorization, Cookie (handled in RequestLoggingFilter too)
 *
 * WHY NEEDED?
 *   Test logs often go to CI/CD tools (Jenkins, GitLab) where many people have access.
 *   Logging real passwords/tokens violates GDPR, PCI-DSS, SOC2.
 *   This filter prevents accidental credential leakage in test logs.
 *
 * DESIGN PATTERN: Filter Chain + Strategy (pluggable masking rules)
 *
 * USAGE:
 *   builder.addFilter(new SensitiveDataMaskingFilter());
 */
public class SensitiveDataMaskingFilter implements Filter {

    private static final Logger logger = LogManager.getLogger(SensitiveDataMaskingFilter.class);

    // Mask replacement string
    private static final String MASK = "***";

    // JSON field names whose VALUES should be masked (case-insensitive matching applied in regex)
    private static final Set<String> SENSITIVE_JSON_FIELDS = new HashSet<String>(Arrays.asList(
            "password",
            "passwd",
            "secret",
            "token",
            "accessToken",
            "access_token",
            "refreshToken",
            "refresh_token",
            "apiKey",
            "api_key",
            "creditCard",
            "credit_card",
            "cardNumber",
            "card_number",
            "cvv",
            "cvc",
            "pin",
            "ssn",
            "socialSecurityNumber",
            "privateKey",
            "private_key",
            "clientSecret",
            "client_secret"
    ));

    // Regex patterns for sensitive data not stored in named fields
    // Group 1 captures the prefix/surrounding context, Group 2 is the value to mask
    private static final Pattern CREDIT_CARD_PATTERN = Pattern.compile(
            "\\b(\\d{4})[- ]?(\\d{4})[- ]?(\\d{4})[- ]?(\\d{4})\\b"
    );

    private static final Pattern SSN_PATTERN = Pattern.compile(
            "\\b(\\d{3})[-](\\d{2})[-](\\d{4})\\b"
    );

    // Whether to also log masked versions for debugging (set false in prod-like runs)
    private final boolean logMaskedBodies;

    /**
     * Create filter with masked body logging ON (shows body structure with *** values).
     */
    public SensitiveDataMaskingFilter() {
        this(true);
    }

    /**
     * Create filter with configurable body logging.
     *
     * @param logMaskedBodies true = log body with values masked, false = skip body logging entirely
     */
    public SensitiveDataMaskingFilter(boolean logMaskedBodies) {
        this.logMaskedBodies = logMaskedBodies;
        logger.debug("SensitiveDataMaskingFilter created, logMaskedBodies={}", logMaskedBodies);
    }

    /**
     * Core filter — log request/response with sensitive data masked.
     *
     * HOW IT WORKS:
     *   1. Extract request body
     *   2. Apply masking to a COPY of the body string
     *   3. Log the masked copy (real body still sent unchanged)
     *   4. Send request via ctx.next()
     *   5. Get response body
     *   6. Apply masking to a COPY for logging
     *   7. Return ORIGINAL response (unchanged)
     *
     * KEY POINT: We never modify requestSpec body or response body.
     * We only mask for log output.
     *
     * @param requestSpec  Request (read for logging — NOT modified)
     * @param responseSpec Response assertions (not modified)
     * @param ctx          Filter chain
     * @return Original response (body is NOT masked)
     */
    @Override
    public Response filter(FilterableRequestSpecification requestSpec,
                           FilterableResponseSpecification responseSpec,
                           FilterContext ctx) {

        // Log masked request body (if body logging enabled)
        if (logMaskedBodies && requestSpec.getBody() != null) {
            String rawBody    = requestSpec.getBody().toString();
            String maskedBody = maskSensitiveData(rawBody);
            logger.info("[MASKED REQUEST BODY]\n{}", maskedBody);
        }

        // Send actual request (unmodified)
        Response response = ctx.next(requestSpec, responseSpec);

        // Log masked response body (if body logging enabled)
        if (logMaskedBodies) {
            String rawBody    = response.getBody().asString();
            String maskedBody = maskSensitiveData(rawBody);
            logger.info("[MASKED RESPONSE BODY]\n{}", maskedBody);
        }

        // Return ORIGINAL response — tests need real values for assertions
        return response;
    }

    /**
     * Apply all masking rules to a JSON/text body string.
     * Returns a new string with sensitive values replaced by ***.
     *
     * @param body Original body string
     * @return New string with sensitive data masked
     */
    public String maskSensitiveData(String body) {
        if (body == null || body.isEmpty()) {
            return body;
        }

        String masked = body;

        // Mask JSON field values by field name
        masked = maskJsonFields(masked);

        // Mask credit card numbers (16-digit patterns)
        masked = maskCreditCards(masked);

        // Mask SSN patterns (xxx-xx-xxxx)
        masked = maskSSNs(masked);

        return masked;
    }

    /**
     * Mask JSON field values by name.
     * For each sensitive field name, replaces its string or number value with ***.
     *
     * Input:  {"name": "John", "password": "secret123", "email": "j@test.com"}
     * Output: {"name": "John", "password": "***", "email": "j@test.com"}
     *
     * @param body JSON string to mask
     * @return Masked JSON string
     */
    private String maskJsonFields(String body) {
        String result = body;

        for (String fieldName : SENSITIVE_JSON_FIELDS) {
            // Pattern matches: "fieldName": "anyValue" or "fieldName": 12345
            // Capture group 1 = the field name + colon + quote
            // Capture group 2 = the value to mask

            // Pattern for string values: "password": "anyvalue"
            // (?i) = case insensitive, \s* = optional whitespace
            String stringPattern = "(?i)(\"" + Pattern.quote(fieldName) + "\"\\s*:\\s*\")([^\"]*)(\")" ;
            result = result.replaceAll(stringPattern, "\"" + fieldName + "\": \"" + MASK + "\"");

            // Pattern for numeric values: "pin": 1234
            String numericPattern = "(?i)(\"" + Pattern.quote(fieldName) + "\"\\s*:\\s*)(\\d+)";
            result = result.replaceAll(numericPattern, "\"" + fieldName + "\": " + MASK);
        }

        return result;
    }

    /**
     * Mask credit card number patterns in body text.
     * Matches: 1234567812345678 or 1234-5678-1234-5678 or 1234 5678 1234 5678
     *
     * @param body Text to scan
     * @return Text with card numbers replaced by ****-****-****-XXXX (last 4 kept for reference)
     */
    private String maskCreditCards(String body) {
        // Keep last 4 digits visible (common masking practice: ****-****-****-5678)
        return CREDIT_CARD_PATTERN.matcher(body).replaceAll("****-****-****-$4");
    }

    /**
     * Mask Social Security Number patterns (xxx-xx-xxxx).
     *
     * @param body Text to scan
     * @return Text with SSNs replaced by ***-**-XXXX (last 4 kept)
     */
    private String maskSSNs(String body) {
        return SSN_PATTERN.matcher(body).replaceAll("***-**-$3");
    }

    /**
     * Add a custom JSON field name to the masking list.
     * Call during framework setup to add project-specific sensitive fields.
     *
     * @param fieldName JSON field name to mask (case-insensitive match)
     */
    public static synchronized void addSensitiveField(String fieldName) {
        SENSITIVE_JSON_FIELDS.add(fieldName);
        logger.info("Added sensitive field to masking list: {}", fieldName);
    }

    /**
     * Remove a field from the masking list (for debugging specific tests).
     *
     * @param fieldName Field name to unmask
     */
    public static synchronized void removeSensitiveField(String fieldName) {
        SENSITIVE_JSON_FIELDS.remove(fieldName);
        logger.info("Removed field from masking list: {}", fieldName);
    }

    /**
     * Get count of configured sensitive field patterns.
     * Useful for verifying filter configuration in tests.
     *
     * @return Number of sensitive field patterns configured
     */
    public static int getSensitiveFieldCount() {
        return SENSITIVE_JSON_FIELDS.size();
    }
}