package com.automation.config;

import com.automation.enums.Environment;
import com.automation.utils.LoggingMessageReader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * Configuration reader for environment-based configuration.
 * Supports QA, UAT, and PROD environments.
 * Loads configuration from properties files or environment variables.
 * Uses externalized logging messages from LoggingMessage.properties.
 *
 * Design Pattern: Singleton
 */
public class ConfigReader {
    private static final Logger logger = LogManager.getLogger(ConfigReader.class);
    private static final LoggingMessageReader messageReader = LoggingMessageReader.getInstance();
    private static ConfigReader instance;
    private final Properties properties;
    private final Environment environment;

    private ConfigReader(Environment environment) {
        this.environment = environment;
        this.properties = new Properties();
        loadConfiguration(environment);
    }

    /**
     * Gets singleton instance of ConfigReader for specified environment.
     *
     * @param environment Target environment
     * @return ConfigReader instance
     */
    public static synchronized ConfigReader getInstance(Environment environment) {
        if (instance == null) {
            instance = new ConfigReader(environment);
        }
        return instance;
    }

    /**
     * Loads configuration from properties file based on environment.
     *
     * @param environment Target environment
     */
    private void loadConfiguration(Environment environment) {
        String configFileName = String.format("src/test/resources/config/%s.properties",
                environment.name().toLowerCase());

        try (FileInputStream fis = new FileInputStream(configFileName)) {
            properties.load(fis);
            String message = messageReader.getMessage("msg.config.loading", environment);
            logger.info(message);
        } catch (IOException e) {
            String message = messageReader.getMessage("msg.config.loading.failed", configFileName);
            logger.warn(message);
            loadDefaults(environment);
        }
    }

    /**
     * Loads default configuration for environment.
     *
     * @param environment Target environment
     */
    private void loadDefaults(Environment environment) {
        properties.setProperty("base.uri", environment.getBaseUri());
        properties.setProperty("request.timeout", "30000");
        properties.setProperty("response.timeout", "30000");
        properties.setProperty("ssl.enabled", "false");
        String message = messageReader.getMessage("msg.config.defaults.loaded", environment);
        logger.info(message);
    }

    /**
     * Gets property value by key.
     *
     * @param key Property key
     * @return Property value or null
     */
    public String getProperty(String key) {
        return properties.getProperty(key);
    }

    /**
     * Gets property value by key with default value.
     *
     * @param key Property key
     * @param defaultValue Default value if key not found
     * @return Property value or default value
     */
    public String getProperty(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue);
    }

    /**
     * Gets base URI for current environment.
     *
     * @return Base URI
     */
    public String getBaseUri() {
        return environment.getBaseUri();
    }

    /**
     * Gets request timeout in milliseconds.
     *
     * @return Request timeout
     */
    public long getRequestTimeout() {
        return Long.parseLong(getProperty("request.timeout", "30000"));
    }

    /**
     * Gets response timeout in milliseconds.
     *
     * @return Response timeout
     */
    public long getResponseTimeout() {
        return Long.parseLong(getProperty("response.timeout", "30000"));
    }

    /**
     * Gets SSL enabled flag.
     *
     * @return SSL enabled flag
     */
    public boolean isSslEnabled() {
        return Boolean.parseBoolean(getProperty("ssl.enabled", "false"));
    }

    /**
     * Gets current environment.
     *
     * @return Environment
     */
    public Environment getEnvironment() {
        return environment;
    }
}
