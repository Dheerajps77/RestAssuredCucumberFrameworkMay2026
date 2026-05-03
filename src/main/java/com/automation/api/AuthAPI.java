package com.automation.api;

import com.automation.config.ConfigurationConstants;
import com.automation.enums.Endpoints;
import com.automation.exceptions.APIException;
import com.automation.pojo.AuthResponse;
import com.automation.specifications.RequestSpecificationBuilder;
import com.automation.specifications.ResponseSpecificationBuilder;
import com.automation.utils.RetryUtil;
import com.automation.utils.TokenManager;
import com.automation.utils.LoggingMessageReader;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.*;

/**
 * AuthAPI class for authentication operations.
 * Handles login, logout, and token refresh operations.
 * Integrates with TokenManager for token management.
 *
 * Design Pattern: API Object Model, Token Management
 */
public class AuthAPI {
    private static final Logger logger = LogManager.getLogger(AuthAPI.class);
    private static final LoggingMessageReader messageReader = LoggingMessageReader.getInstance();

    private String baseUri;
    private TokenManager tokenManager;

    public AuthAPI(String baseUri) {
        this.baseUri = baseUri;
        this.tokenManager = TokenManager.getInstance();
        logger.info(messageReader.getMessage("msg.initialized.with.uri", baseUri));
    }

    /**
     * Logs in a user with credentials.
     * POST /api/auth/login
     * Stores received token in TokenManager.
     *
     * @param username Username
     * @param password Password
     * @return AuthResponse object containing token
     */
    public AuthResponse login(String username, String password) throws Exception {
        logger.info(messageReader.getMessage("msg.auth.login.attempting", username));

        Map<String, Object> credentials = new HashMap<>();
        credentials.put("username", username);
        credentials.put("password", password);

        return RetryUtil.executeWithRetry(new RetryUtil.RetryAction<AuthResponse>() {
            @Override
            public AuthResponse execute() throws Exception {
                Response response = given()
                        .spec(getDefaultRequestSpec())
                        .body(credentials)
                        .when()
                        .post(Endpoints.LOGIN.getPath())
                        .then()
                        .spec(ResponseSpecificationBuilder.successfulResponse())
                        .extract()
                        .response();

                AuthResponse authResponse = response.as(AuthResponse.class);

                // Store token in TokenManager
                if (authResponse.getToken() != null) {
                    long expirationTime = authResponse.getExpiresIn() != null ?
                            authResponse.getExpiresIn() : ConfigurationConstants.TOKEN_EXPIRATION_DEFAULT;
                    tokenManager.setBearerToken(authResponse.getToken(), expirationTime);

                    if (authResponse.getRefreshToken() != null) {
                        tokenManager.setOAuth2Token(
                                authResponse.getToken(),
                                authResponse.getRefreshToken(),
                                expirationTime
                        );
                    }
                    logger.info(messageReader.getMessage("msg.auth.token.storing", username));
                }

                return authResponse;
            }
        });
    }

    /**
     * Logs in a user with custom request body.
     *
     * @param loginPayload Custom login payload as map
     * @return AuthResponse object
     */
    public AuthResponse loginWithCustomPayload(Map<String, Object> loginPayload) throws Exception {
        logger.info(messageReader.getMessage("msg.auth.login.custom.payload"));

        return RetryUtil.executeWithRetry(new com.automation.utils.RetryUtil.RetryAction<AuthResponse>() {
            @Override
            public AuthResponse execute() throws Exception {
                Response response = given()
                        .spec(getDefaultRequestSpec())
                        .body(loginPayload)
                        .when()
                        .post(Endpoints.LOGIN.getPath())
                        .then()
                        .spec(ResponseSpecificationBuilder.successfulResponse())
                        .extract()
                        .response();

                return response.as(AuthResponse.class);
            }
        });
    }

    /**
     * Logs out the current user.
     * POST /api/auth/logout
     * Clears token from TokenManager.
     *
     * @return Response object
     */
    public Response logout() throws Exception {
        logger.info(messageReader.getMessage("msg.auth.logout.attempting"));

        return RetryUtil.executeWithRetry(new com.automation.utils.RetryUtil.RetryAction<Response>() {
            @Override
            public Response execute() throws Exception {
                Response response = given()
                        .spec(getDefaultRequestSpecWithAuth())
                        .when()
                        .post(Endpoints.LOGOUT.getPath())
                        .then()
                        .statusCode(200)
                        .extract()
                        .response();

                // Clear token from TokenManager
                tokenManager.clearAllTokens();
                logger.info(messageReader.getMessage("msg.auth.token.clearing"));

                return response;
            }
        });
    }

    /**
     * Refreshes the current Bearer token.
     * POST /api/auth/refresh
     * Stores new token in TokenManager.
     *
     * @return AuthResponse object with new token
     */
    public AuthResponse refreshToken() throws Exception {
        logger.info(messageReader.getMessage("msg.auth.token.refresh.attempting"));

        String currentToken = tokenManager.getBearerToken();
        if (currentToken == null) {
            String errorMsg = messageReader.getMessage("msg.auth.token.not.found");
            logger.error(errorMsg);
            throw new APIException(errorMsg);
        }

        return RetryUtil.executeWithRetry(new com.automation.utils.RetryUtil.RetryAction<AuthResponse>() {
            @Override
            public AuthResponse execute() throws Exception {
                Response response = given()
                        .spec(getDefaultRequestSpecWithAuth())
                        .when()
                        .post(Endpoints.REFRESH_TOKEN.getPath())
                        .then()
                        .spec(ResponseSpecificationBuilder.successfulResponse())
                        .extract()
                        .response();

                AuthResponse authResponse = response.as(AuthResponse.class);

                // Store new token
                if (authResponse.getToken() != null) {
                    long expirationTime = authResponse.getExpiresIn() != null ?
                            authResponse.getExpiresIn() : ConfigurationConstants.TOKEN_EXPIRATION_DEFAULT;
                    tokenManager.setBearerToken(authResponse.getToken(), expirationTime);
                    logger.info(messageReader.getMessage("msg.auth.token.refreshed"));
                }

                return authResponse;
            }
        });
    }

    /**
     * Refreshes token using refresh token.
     * OAuth2 token refresh flow.
     *
     * @return AuthResponse object with new access token
     */
    public AuthResponse refreshTokenWithRefreshToken() throws Exception {
        logger.info(messageReader.getMessage("msg.auth.token.refresh.with.refresh.token"));

        String refreshToken = tokenManager.getOAuth2RefreshToken();
        if (refreshToken == null) {
            String errorMsg = messageReader.getMessage("msg.auth.token.refresh.not.found");
            logger.error(errorMsg);
            throw new APIException(errorMsg);
        }

        Map<String, Object> refreshPayload = new HashMap<>();
        refreshPayload.put("refreshToken", refreshToken);

        return RetryUtil.executeWithRetry(new com.automation.utils.RetryUtil.RetryAction<AuthResponse>() {
            @Override
            public AuthResponse execute() throws Exception {
                Response response = given()
                        .spec(getDefaultRequestSpec())
                        .body(refreshPayload)
                        .when()
                        .post(Endpoints.REFRESH_TOKEN.getPath())
                        .then()
                        .spec(ResponseSpecificationBuilder.successfulResponse())
                        .extract()
                        .response();

                return response.as(AuthResponse.class);
            }
        });
    }

    /**
     * Gets default request specification without authentication.
     *
     * @return RequestSpecification
     */
    private io.restassured.specification.RequestSpecification getDefaultRequestSpec() {
        return new RequestSpecificationBuilder()
                .withBaseUri(baseUri)
                .withJsonContentType()
                .withLogging()
                .build();
    }

    /**
     * Gets default request specification with Bearer token authentication.
     *
     * @return RequestSpecification
     */
    private io.restassured.specification.RequestSpecification getDefaultRequestSpecWithAuth() {
        RequestSpecificationBuilder builder = new RequestSpecificationBuilder()
                .withBaseUri(baseUri)
                .withJsonContentType()
                .withLogging();

        String token = tokenManager.getBearerToken();
        if (token != null) {
            builder.withBearerToken(token);
        } else {
            String warnMsg = messageReader.getMessage("msg.auth.token.not.found.for.request");
            logger.warn(warnMsg);
        }

        return builder.build();
    }

    /**
     * Validates if user is authenticated.
     *
     * @return true if valid token exists, false otherwise
     */
    public boolean isAuthenticated() {
        return tokenManager.isBearerTokenValid();
    }

    /**
     * Gets current stored Bearer token.
     *
     * @return Bearer token or null
     */
    public String getCurrentToken() {
        return tokenManager.getBearerToken();
    }

    /**
     * Clears all tokens.
     */
    public void clearAllTokens() {
        tokenManager.clearAllTokens();
        logger.info(messageReader.getMessage("msg.auth.token.all.cleared"));
    }
}
