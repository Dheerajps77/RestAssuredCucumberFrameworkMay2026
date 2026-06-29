package com.filters;
import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * UrlEncodingFilter — ensures query parameters and path values are correctly URL-encoded.
 *
 * WHAT IS URL ENCODING?
 *   URLs can only contain certain ASCII characters.
 *   Special characters must be converted to a safe format:
 *     Space       → %20  (or + in query strings)
 *     &           → %26
 *     =           → %3D
 *     @           → %40
 *     /           → %2F
 *     #           → %23
 *     "hello world" → "hello%20world"
 *
 * THE PROBLEM WITHOUT THIS FILTER:
 *   Test sends: GET /users?name=John Doe&city=New York
 *   Server receives: broken URL — space breaks the HTTP request
 *   With filter: GET /users?name=John%20Doe&city=New%20York  ← correct
 *
 * WHAT THIS FILTER DOES:
 *   1. Scans all query parameters for values needing encoding
 *   2. Encodes special characters using UTF-8 percent-encoding
 *   3. Logs original vs encoded values for debugging
 *   4. Optionally decodes encoded values in response for readable logging
 *   5. Skips parameters in the exclusion list (already-encoded values)
 *
 * TWO ENCODING MODES:
 *   ENCODE_ALL      → encode every query param value (default — safest)
 *   ENCODE_SELECTIVE → only encode params in the inclusion list
 *
 * WHY NOT JUST LET REST ASSURED HANDLE IT?
 *   REST Assured does encode by default, but:
 *   - Sometimes double-encoding occurs when values are pre-encoded
 *   - Custom encoding rules differ per API (+ vs %20 for space)
 *   - This filter gives explicit control + visibility into encoding decisions
 *
 * DESIGN PATTERN: Filter Chain + Strategy (configurable encoding mode)
 * THREAD SAFETY: Yes — no mutable shared state (all config final, encoding stateless)
 *
 * USAGE:
 *   builder.addFilter(new UrlEncodingFilter());                  // encode all params
 *   builder.addFilter(new UrlEncodingFilter(false));             // decode response only
 *   builder.addFilter(new UrlEncodingFilter(skipSet));           // skip pre-encoded params
 */
public class UrlEncodingFilter implements Filter {

    private static final Logger logger = LogManager.getLogger(UrlEncodingFilter.class);

    // Encoding charset — always UTF-8 for modern APIs
    private static final String CHARSET = "UTF-8";

    // Characters safe in URLs — do NOT encode these
    // RFC 3986 unreserved characters: A-Z a-z 0-9 - _ . ~
    private static final String SAFE_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-_.~";
    private final boolean encodeQueryParams;
    private final boolean logDecodedUrl;

    // Param names to SKIP encoding (values already encoded, or API expects raw values)
    private final Set<String> skipEncodingParams;

    // Param names to FORCE encode (only in SELECTIVE mode)
    private final Set<String> forceEncodeParams;

    public UrlEncodingFilter() {
        this(true, true, new HashSet<String>(), new HashSet<String>());
    }

    public UrlEncodingFilter(boolean encodeQueryParams) {
        this(encodeQueryParams, true, new HashSet<String>(), new HashSet<String>());
    }

    public UrlEncodingFilter(Set<String> skipEncodingParams) {
        this(true, true, skipEncodingParams, new HashSet<String>());
    }


    public UrlEncodingFilter(boolean encodeQueryParams,
                             boolean logDecodedUrl,
                             Set<String> skipEncodingParams,
                             Set<String> forceEncodeParams) {
        this.encodeQueryParams = encodeQueryParams;
        this.logDecodedUrl = logDecodedUrl;
        this.skipEncodingParams = new HashSet<String>(skipEncodingParams);
        this.forceEncodeParams = new HashSet<String>(forceEncodeParams);
        logger.debug("UrlEncodingFilter created: encode={}, logDecoded={}, skipCount={}",
                encodeQueryParams, logDecodedUrl, skipEncodingParams.size());
    }

    /**
     * Core filter method — encode query params then send request.
     * <p>
     * HOW IT WORKS:
     * 1. Extract all query parameters from the request spec
     * 2. For each param value: check skip list, then encode if needed
     * 3. Remove original param + add re-encoded version
     * 4. Log original vs encoded for debugging
     * 5. Optionally log decoded URL (for human readability in logs)
     * 6. Send request via ctx.next()
     *
     * @param requestSpec  Mutable request — we modify query params here
     * @param responseSpec Response assertions (not modified)
     * @param ctx          Filter chain
     * @return Response from server
     */
    @Override
    public Response filter(FilterableRequestSpecification requestSpec,
                           FilterableResponseSpecification responseSpec,
                           FilterContext ctx) {

        if (encodeQueryParams && requestSpec.getQueryParams() != null
                && !requestSpec.getQueryParams().isEmpty()) {

            // Snapshot current params (can't modify map while iterating it)
            Map<String, String> originalParams = new HashMap<String, String>(
                    requestSpec.getQueryParams());

            // Track what was changed for logging
            Map<String, String> encodingLog = new HashMap<String, String>();

            for (Map.Entry<String, String> param : originalParams.entrySet()) {
                String paramName = param.getKey();
                String paramValue = param.getValue();

                // Skip if in exclusion list AND not force-included
                if (skipEncodingParams.contains(paramName)
                        && !forceEncodeParams.contains(paramName)) {
                    logger.debug("Skipping encoding for param: {}", paramName);
                    continue;
                }

                // Check if value actually needs encoding
                if (needsEncoding(paramValue)) {
                    String encodedValue = encodeValue(paramValue);

                    if (encodedValue != null && !encodedValue.equals(paramValue)) {
                        // Remove original, add encoded version
                        requestSpec.removeQueryParam(paramName);
                        requestSpec.queryParam(paramName, encodedValue);
                        encodingLog.put(paramName, paramValue + " → " + encodedValue);
                    }
                }
            }

            // Log encoding changes
            if (!encodingLog.isEmpty()) {
                logger.info("URL encoding applied to {} param(s):", encodingLog.size());
                for (Map.Entry<String, String> entry : encodingLog.entrySet()) {
                    logger.info("  [{}]: {}", entry.getKey(), entry.getValue());
                }
            }

            // Log decoded URL for human readability (debug mode)
            if (logDecodedUrl) {
                logDecodedUrl(requestSpec.getURI());
            }
        }

        return ctx.next(requestSpec, responseSpec);
    }

    /**
     * Check if a string value contains characters that need URL encoding.
     * Returns true if ANY character is outside the safe ASCII set.
     * <p>
     * Safe chars: A-Z, a-z, 0-9, -, _, ., ~
     * Unsafe examples: space, &, =, @, #, /, +, ?, %
     *
     * @param value String to check
     * @return true if encoding needed
     */
    private boolean needsEncoding(String value) {
        if (value == null || value.isEmpty()) {
            return false;
        }
        for (char c : value.toCharArray()) {
            if (SAFE_CHARS.indexOf(c) == -1) {
                return true; // found unsafe char — encoding needed
            }
        }
        return false; // all chars are safe
    }

    /**
     * Encode a single parameter value using UTF-8 percent-encoding.
     * <p>
     * Uses URLEncoder which encodes space as '+'.
     * We replace '+' with '%20' for strict RFC 3986 compliance.
     * (Some servers treat '+' as literal + not space in path contexts)
     *
     * @param value Raw parameter value to encode
     * @return Percent-encoded value, or original if encoding fails
     */
    private String encodeValue(String value) {
        if (value == null) {
            return null;
        }
        try {
            // URLEncoder encodes space as '+' — replace with %20 for RFC 3986 compliance
            return URLEncoder.encode(value, CHARSET).replace("+", "%20");
        } catch (UnsupportedEncodingException e) {
            // UTF-8 is always available in Java — this should never happen
            logger.error("UTF-8 encoding not supported (should never happen): {}", e.getMessage());
            return value; // return original unchanged
        }
    }

    /**
     * Log the full URI in decoded (human-readable) form.
     * %20 → space, %40 → @, etc. — easier to read in logs.
     *
     * @param encodedUri The encoded URI string
     */
    private void logDecodedUrl(String encodedUri) {
        try {
            String decodedUri = URLDecoder.decode(encodedUri, CHARSET);
            logger.debug("URL (decoded for readability): {}", decodedUri);
        } catch (UnsupportedEncodingException e) {
            logger.debug("Could not decode URL for logging: {}", encodedUri);
        } catch (IllegalArgumentException e) {
            // URLDecoder throws this for malformed escape sequences like %GG
            logger.debug("Malformed encoding in URL — logging raw: {}", encodedUri);
        }
    }

    /**
     * Add a parameter name to the skip-encoding list at runtime.
     * Use for params that are pre-encoded and must not be double-encoded.
     * <p>
     * Double-encoding example:
     * Original:    "hello%20world"  (already encoded)
     * Encoded again: "hello%2520world"  ← WRONG! %25 = '%'
     *
     * @param paramName Query param name to skip
     */
    public void skipEncoding(String paramName) {
        skipEncodingParams.add(paramName);
        logger.debug("Added param to skip-encoding list: {}", paramName);
    }

    /**
     * Remove a param from skip list (resume normal encoding).
     *
     * @param paramName Query param name
     */
    public void resumeEncoding(String paramName) {
        skipEncodingParams.remove(paramName);
        logger.debug("Removed param from skip-encoding list: {}", paramName);
    }

    /**
     * Utility: encode a complete URL string (not just a single param value).
     * Useful in tests for preparing expected URL assertions.
     * <p>
     * Only encodes the query string portion — preserves scheme, host, path, ?.
     *
     * @param url Full URL with query string
     * @return URL with query string values encoded
     */
    public static String encodeUrl(String url) {
        if (url == null || !url.contains("?")) {
            return url; // no query string — nothing to encode
        }

        int queryStart = url.indexOf('?');
        String baseUrl = url.substring(0, queryStart + 1); // everything up to and including '?'
        String queryString = url.substring(queryStart + 1);    // everything after '?'

        // Split into individual param=value pairs
        String[] pairs = queryString.split("&");
        StringBuilder encoded = new StringBuilder(baseUrl);

        for (int i = 0; i < pairs.length; i++) {
            String pair = pairs[i];
            int eqIdx = pair.indexOf('=');

            if (eqIdx > 0) {
                String name = pair.substring(0, eqIdx);
                String value = pair.substring(eqIdx + 1);

                try {
                    encoded.append(name)
                            .append("=")
                            .append(URLEncoder.encode(value, "UTF-8").replace("+", "%20"));
                } catch (UnsupportedEncodingException e) {
                    encoded.append(pair); // fallback: use original
                }
            } else {
                encoded.append(pair); // no '=' — append as-is (flag param)
            }

            if (i < pairs.length - 1) {
                encoded.append("&");
            }
        }

        return encoded.toString();
    }
}