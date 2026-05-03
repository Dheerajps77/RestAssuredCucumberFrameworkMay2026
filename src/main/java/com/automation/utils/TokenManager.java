package com.automation.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.HashMap;
import java.util.Map;

/**
 * Token Manager for handling Bearer tokens and OAuth2 tokens.
 * Supports token storage, validation, and auto-refresh.
 * Thread-safe implementation for concurrent test execution.
 *
 * Design Pattern: Singleton
 */
public class TokenManager {
    private static final Logger logger = LogManager.getLogger(TokenManager.class);
    private static TokenManager instance;
    private static final Object lock = new Object();

    // Thread-local storage for tokens to support parallel execution
    private final ThreadLocal<Map<String, TokenData>> tokenStore = ThreadLocal.withInitial(HashMap::new);

    private TokenManager() {
        logger.info("TokenManager initialized");
    }

    /**
     * Gets singleton instance of TokenManager.
     *
     * @return TokenManager instance
     */
    public static synchronized TokenManager getInstance() {
        if (instance == null) {
            instance = new TokenManager();
        }
        return instance;
    }

    /**
     * Stores Bearer token with optional expiration time.
     *
     * @param token Bearer token value
     * @param expirationTimeInSeconds Token expiration time in seconds
     */
    public void setBearerToken(String token, long expirationTimeInSeconds) {
        long expirationTime = System.currentTimeMillis() + (expirationTimeInSeconds * 1000);
        tokenStore.get().put("bearer", new TokenData(token, expirationTime));
        logger.info("Bearer token stored. Expires in {} seconds", expirationTimeInSeconds);
    }

    /**
     * Stores Bearer token without expiration.
     *
     * @param token Bearer token value
     */
    public void setBearerToken(String token) {
        setBearerToken(token, Long.MAX_VALUE);
    }

    /**
     * Gets current Bearer token.
     * Returns null if token doesn't exist or has expired.
     *
     * @return Bearer token or null
     */
    public String getBearerToken() {
        TokenData tokenData = tokenStore.get().get("bearer");
        if (tokenData == null) {
            logger.warn("Bearer token not found");
            return null;
        }

        if (tokenData.isExpired()) {
            logger.warn("Bearer token has expired");
            removeBearerToken();
            return null;
        }

        logger.debug("Bearer token retrieved successfully");
        return tokenData.getToken();
    }

    /**
     * Checks if Bearer token is valid and not expired.
     *
     * @return true if token is valid, false otherwise
     */
    public boolean isBearerTokenValid() {
        TokenData tokenData = tokenStore.get().get("bearer");
        return tokenData != null && !tokenData.isExpired();
    }

    /**
     * Removes Bearer token from storage.
     */
    public void removeBearerToken() {
        tokenStore.get().remove("bearer");
        logger.info("Bearer token removed");
    }

    /**
     * Stores OAuth2 token with expiration time and refresh token.
     *
     * @param accessToken OAuth2 access token
     * @param refreshToken OAuth2 refresh token
     * @param expirationTimeInSeconds Token expiration time in seconds
     */
    public void setOAuth2Token(String accessToken, String refreshToken, long expirationTimeInSeconds) {
        long expirationTime = System.currentTimeMillis() + (expirationTimeInSeconds * 1000);
        TokenData tokenData = new TokenData(accessToken, expirationTime);
        tokenData.setRefreshToken(refreshToken);
        tokenStore.get().put("oauth2", tokenData);
        logger.info("OAuth2 token stored. Expires in {} seconds", expirationTimeInSeconds);
    }

    /**
     * Gets current OAuth2 access token.
     * Returns null if token doesn't exist or has expired.
     *
     * @return OAuth2 access token or null
     */
    public String getOAuth2Token() {
        TokenData tokenData = tokenStore.get().get("oauth2");
        if (tokenData == null) {
            logger.warn("OAuth2 token not found");
            return null;
        }

        if (tokenData.isExpired()) {
            logger.warn("OAuth2 token has expired");
            return null;
        }

        return tokenData.getToken();
    }

    /**
     * Gets OAuth2 refresh token.
     *
     * @return OAuth2 refresh token or null
     */
    public String getOAuth2RefreshToken() {
        TokenData tokenData = tokenStore.get().get("oauth2");
        return tokenData != null ? tokenData.getRefreshToken() : null;
    }

    /**
     * Removes OAuth2 token from storage.
     */
    public void removeOAuth2Token() {
        tokenStore.get().remove("oauth2");
        logger.info("OAuth2 token removed");
    }

    /**
     * Clears all tokens from storage.
     */
    public void clearAllTokens() {
        tokenStore.get().clear();
        logger.info("All tokens cleared");
    }

    /**
     * Inner class to represent token data with expiration.
     */
    private static class TokenData {
        private final String token;
        private final long expirationTime;
        private String refreshToken;

        public TokenData(String token, long expirationTime) {
            this.token = token;
            this.expirationTime = expirationTime;
        }

        public String getToken() {
            return token;
        }

        public long getExpirationTime() {
            return expirationTime;
        }

        public boolean isExpired() {
            return System.currentTimeMillis() > expirationTime;
        }

        public String getRefreshToken() {
            return refreshToken;
        }

        public void setRefreshToken(String refreshToken) {
            this.refreshToken = refreshToken;
        }
    }
}
