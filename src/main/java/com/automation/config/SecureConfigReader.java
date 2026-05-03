package com.automation.config;

import com.automation.utils.LoggingMessageReader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Secure Configuration Reader for handling sensitive information.
 * Retrieves credentials from environment variables instead of property files.
 * Uses externalized logging messages from LoggingMessage.properties.
 *
 * Design Pattern: Singleton
 */
public class SecureConfigReader {
    private static final Logger logger = LogManager.getLogger(SecureConfigReader.class);
    private static final LoggingMessageReader messageReader = LoggingMessageReader.getInstance();
    private static SecureConfigReader instance;

    private SecureConfigReader() {
        logger.info("SecureConfigReader initialized");
    }

    /**
     * Gets singleton instance of SecureConfigReader.
     *
     * @return SecureConfigReader instance
     */
    public static synchronized SecureConfigReader getInstance() {
        if (instance == null) {
            instance = new SecureConfigReader();
        }
        return instance;
    }

    /**
     * Gets bearer token from environment variable.
     * Environment variable: AUTH_BEARER_TOKEN
     *
     * @return Bearer token or null if not set
     */
    public String getBearerToken() {
        String token = System.getenv("AUTH_BEARER_TOKEN");
        if (token == null || token.isEmpty()) {
            String message = messageReader.getMessage("msg.config.bearer.token.not.found");
            logger.warn(message);
            return null;
        }
        logger.debug("Bearer token retrieved from environment");
        return token;
    }

    /**
     * Gets OAuth2 client ID from environment variable.
     * Environment variable: AUTH_CLIENT_ID
     *
     * @return Client ID or null if not set
     */
    public String getOAuth2ClientId() {
        String clientId = System.getenv("AUTH_CLIENT_ID");
        if (clientId == null || clientId.isEmpty()) {
            String message = messageReader.getMessage("msg.config.client.id.not.found");
            logger.warn(message);
            return null;
        }
        logger.debug("OAuth2 Client ID retrieved from environment");
        return clientId;
    }

    /**
     * Gets OAuth2 client secret from environment variable.
     * Environment variable: AUTH_CLIENT_SECRET
     *
     * @return Client secret or null if not set
     */
    public String getOAuth2ClientSecret() {
        String clientSecret = System.getenv("AUTH_CLIENT_SECRET");
        if (clientSecret == null || clientSecret.isEmpty()) {
            String message = messageReader.getMessage("msg.config.client.secret.not.found");
            logger.warn(message);
            return null;
        }
        logger.debug("OAuth2 Client Secret retrieved from environment");
        return clientSecret;
    }

    /**
     * Gets API key from environment variable.
     * Environment variable: AUTH_API_KEY
     *
     * @return API Key or null if not set
     */
    public String getApiKey() {
        String apiKey = System.getenv("AUTH_API_KEY");
        if (apiKey == null || apiKey.isEmpty()) {
            String message = messageReader.getMessage("msg.config.api.key.not.found");
            logger.warn(message);
            return null;
        }
        logger.debug("API Key retrieved from environment");
        return apiKey;
    }

    /**
     * Gets OAuth2 token endpoint from environment variable.
     * Environment variable: AUTH_TOKEN_ENDPOINT
     *
     * @return Token endpoint URL or null if not set
     */
    public String getTokenEndpoint() {
        String endpoint = System.getenv("AUTH_TOKEN_ENDPOINT");
        if (endpoint == null || endpoint.isEmpty()) {
            String message = messageReader.getMessage("msg.config.token.endpoint.not.found");
            logger.warn(message);
            return null;
        }
        String message = messageReader.getMessage("msg.config.token.endpoint.not.found");
        logger.info(message);
        return endpoint;
    }

    /**
     * Gets OAuth2 scope from environment variable.
     * Environment variable: AUTH_OAUTH2_SCOPE
     *
     * @return OAuth2 scope or null if not set
     */
    public String getOAuth2Scope() {
        String scope = System.getenv("AUTH_OAUTH2_SCOPE");
        if (scope == null || scope.isEmpty()) {
            String message = messageReader.getMessage("msg.config.oauth2.scope.not.found");
            logger.debug(message);
            return null;
        }
        logger.debug("OAuth2 scope retrieved from environment");
        return scope;
    }

    /**
     * Gets username from environment variable.
     * Environment variable: AUTH_USERNAME
     *
     * @return Username or null if not set
     */
    public String getUsername() {
        String username = System.getenv("AUTH_USERNAME");
        if (username == null || username.isEmpty()) {
            String message = messageReader.getMessage("msg.config.username.not.found");
            logger.warn(message);
            return null;
        }
        logger.debug("Username retrieved from environment");
        return username;
    }

    /**
     * Gets password from environment variable.
     * Environment variable: AUTH_PASSWORD
     *
     * @return Password or null if not set
     */
    public String getPassword() {
        String password = System.getenv("AUTH_PASSWORD");
        if (password == null || password.isEmpty()) {
            String message = messageReader.getMessage("msg.config.password.not.found");
            logger.warn(message);
            return null;
        }
        logger.debug("Password retrieved from environment");
        return password;
    }

    /**
     * Gets basic authentication credentials from environment variable.
     * Environment variable: AUTH_BASIC (format: username:password)
     *
     * @return Basic auth credentials or null if not set
     */
    public String getBasicAuthCredentials() {
        String credentials = System.getenv("AUTH_BASIC");
        if (credentials == null || credentials.isEmpty()) {
            String message = messageReader.getMessage("msg.config.basic.auth.not.found");
            logger.warn(message);
            return null;
        }
        logger.debug("Basic auth credentials retrieved from environment");
        return credentials;
    }

    /**
     * Gets generic secret value from environment variable.
     *
     * @param variableName Name of the environment variable
     * @return Secret value or null if not set
     */
    public String getSecret(String variableName) {
        String secret = System.getenv(variableName);
        if (secret == null || secret.isEmpty()) {
            String message = messageReader.getMessage("msg.config.secret.not.found", variableName);
            logger.warn(message);
            return null;
        }
        logger.debug("Secret retrieved from environment variable '{}'", variableName);
        return secret;
    }

    /**
     * Checks if a secret is configured in environment.
     *
     * @param variableName Name of the environment variable
     * @return true if secret is configured, false otherwise
     */
    public boolean isSecretConfigured(String variableName) {
        String value = System.getenv(variableName);
        boolean isConfigured = value != null && !value.isEmpty();
        String message = messageReader.getMessage("msg.config.secret.checking", variableName, isConfigured);
        logger.debug(message);
        return isConfigured;
    }
}

