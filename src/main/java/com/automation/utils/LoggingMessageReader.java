package com.automation.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import java.util.Set;

/**
 * Utility class for retrieving logging messages from LoggingMessage.properties.
 * Centralizes all message strings to support easy maintenance and localization.
 *
 * Design Pattern: Singleton, Resource Management
 */
public class LoggingMessageReader {
    private static final Logger logger = LogManager.getLogger(LoggingMessageReader.class);
    private static LoggingMessageReader instance;
    private final Properties messageProperties;

    private LoggingMessageReader() {
        this.messageProperties = new Properties();
        loadMessages();
    }

    /**
     * Gets singleton instance of LoggingMessageReader.
     *
     * @return LoggingMessageReader instance
     */
    public static synchronized LoggingMessageReader getInstance() {
        if (instance == null) {
            instance = new LoggingMessageReader();
        }
        return instance;
    }

    /**
     * Loads messages from LoggingMessage.properties file.
     */
    private void loadMessages() {
        try (InputStream inputStream = this.getClass().getClassLoader()
                .getResourceAsStream("LoggingMessage.properties")) {
            if (inputStream == null) {
                logger.warn("LoggingMessage.properties file not found. Some messages may be unavailable.");
                return;
            }
            messageProperties.load(inputStream);
            logger.info("LoggingMessage.properties loaded successfully. Total messages: {}", 
                    messageProperties.size());
        } catch (IOException e) {
            logger.error("Error loading LoggingMessage.properties", e);
        }
    }

    /**
     * Gets message by key.
     *
     * @param key Message key
     * @return Message value or key if not found
     */
    public String getMessage(String key) {
        String value = messageProperties.getProperty(key);
        if (value == null) {
            logger.debug("Message key not found: {}", key);
            return key;
        }
        return value;
    }

    /**
     * Gets message by key with parameter substitution.
     * Supports {0}, {1}, {2}, etc. for parameter replacement.
     *
     * @param key Message key
     * @param params Parameters to substitute
     * @return Message with substituted parameters
     */
    public String getMessage(String key, Object... params) {
        String message = getMessage(key);
        
        if (params == null || params.length == 0) {
            return message;
        }

        // Replace {0}, {1}, {2}, etc. with provided parameters
        for (int i = 0; i < params.length; i++) {
            message = message.replace("{" + i + "}", 
                    params[i] != null ? params[i].toString() : "null");
        }
        
        return message;
    }

    /**
     * Gets HTTP status code message.
     *
     * @param statusCode HTTP status code
     * @return Status message
     */
    public String getHttpStatusMessage(int statusCode) {
        String key = "http." + statusCode + ".ok";
        return getMessage(key, statusCode);
    }

    /**
     * Gets HTTP error message and description.
     *
     * @param statusCode HTTP error code
     * @return Error message and description
     */
    public String getHttpErrorMessage(int statusCode) {
        String descKey = "http.err." + statusCode;
        String message = messageProperties.getProperty(descKey);
        if (message == null) {
            return "HTTP Error " + statusCode;
        }
        return message;
    }

    /**
     * Gets all available keys in the properties file.
     *
     * @return Set of all keys
     */
    public Set<String> getAllKeys() {
        return messageProperties.stringPropertyNames();
    }

    /**
     * Reloads all messages from properties file.
     * Use this if properties file is updated at runtime.
     */
    public synchronized void reload() {
        logger.info("Reloading LoggingMessage.properties");
        messageProperties.clear();
        loadMessages();
    }

    /**
     * Checks if a message key exists.
     *
     * @param key Message key
     * @return true if key exists, false otherwise
     */
    public boolean containsKey(String key) {
        return messageProperties.containsKey(key);
    }

    /**
     * Gets total number of loaded messages.
     *
     * @return Number of messages
     */
    public int getTotalMessages() {
        return messageProperties.size();
    }
}

