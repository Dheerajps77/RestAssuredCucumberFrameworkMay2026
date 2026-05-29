package DemoTestOfJacksonAndGson;

import io.restassured.RestAssured;
import io.restassured.response.Response;

import java.util.HashSet;
import java.util.Set;

import static io.restassured.RestAssured.given;

public class SecurityManager {

    private static String token;
    private static final Set<String>SENSITIVE_HEADERS =new HashSet<>();
    static {

        SENSITIVE_HEADERS.add("Authorization");
        SENSITIVE_HEADERS.add("Cookie");
        SENSITIVE_HEADERS.add("Set-Cookie");
        SENSITIVE_HEADERS.add("X-API-KEY");
        SENSITIVE_HEADERS.add("Client-Secret");
    }

    /**
     * Returns Token
     */
    public static synchronized String getToken() {
        if (token == null) {
            generateToken();
        }
        return token;
    }

    /**
     * Refresh Token
     */
    public static synchronized void refreshToken() {
        generateToken();
    }

    /**
     * Clear Token
     */
    public static void clearToken() {
        token = null;
    }

    /**
     * Generate Token
     */
    private static void generateToken() {
        Response response =given()
                        .contentType("application/json")
                        .body(getAuthPayload())
                        .post("/auth");

        token =response.jsonPath().getString("access_token");
    }

    /**
     * Auth Payload
     */
    private static String getAuthPayload() {
        return """
                {
                    "username":"admin",
                    "password":"admin123"
                }
                """;
    }

    /**
     * Check Blacklisted Header
     */
    public static boolean isBlacklisted(String headerName) {
        return SENSITIVE_HEADERS.contains(headerName);
    }

    /**
     * Mask Header Value
     */
    public static String maskValue(String headerName, String headerValue) {
        if (isBlacklisted(headerName)) {
            return "********";
        }
        return headerValue;
    }

    /**
     * Print Header
     */
    public static void logHeader(String headerName, String headerValue) {
        if (isBlacklisted(headerName)) {
            System.out.println(headerName + " : " + "********");
            return;
        }
        System.out.println(headerName + " : " + headerValue);
    }

    /**
     * Auto Refresh Token
     */
    public static Response executeWithTokenRefresh(String endpoint) {
        Response response =
                given()
                        .header("Authorization", "Bearer " + getToken())
                        .get(endpoint);
        if (response.statusCode() == 401) {
            System.out.println("Token Expired. Refreshing...");
            refreshToken();

            response = given()
                    .header("Authorization", "Bearer " + getToken())
                    .get(endpoint);
        }
        return response;
    }
}