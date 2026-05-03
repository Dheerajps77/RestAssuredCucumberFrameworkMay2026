package com.automation.utils;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Serialization Utility for converting Java objects to JSON.
 * Supports both Jackson and Gson serialization libraries.
 * Provides flexible, enterprise-grade JSON serialization capabilities.
 * <p>
 * Design Pattern: Utility/Helper
 */
public class SerializationUtility {
    private static final Logger logger = LogManager.getLogger(SerializationUtility.class);
    private static final LoggingMessageReader messageReader = LoggingMessageReader.getInstance();

    // Jackson ObjectMapper instances
    private static final ObjectMapper jacksonMapper = createJacksonMapper();
    private static final ObjectMapper jacksonPrettyMapper = createJacksonPrettyMapper();

    // Gson instances
    private static final Gson gson = createGson();
    private static final Gson gsonPretty = createGsonPretty();

    private SerializationUtility() {
        // Private constructor to prevent instantiation
    }

    /**
     * Creates a configured Jackson ObjectMapper.
     *
     * @return Configured ObjectMapper
     */
    private static ObjectMapper createJacksonMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        return mapper;
    }

    /**
     * Creates a Jackson ObjectMapper for pretty printing.
     *
     * @return Configured ObjectMapper with pretty printing
     */
    private static ObjectMapper createJacksonPrettyMapper() {
        ObjectMapper baseMapper = createJacksonMapper();
        baseMapper.enable(SerializationFeature.INDENT_OUTPUT);
        return baseMapper;
    }

    /**
     * Creates a configured Gson instance.
     *
     * @return Configured Gson
     */
    private static Gson createGson() {
        GsonBuilder builder = new GsonBuilder();
        builder.serializeNulls();
        builder.disableHtmlEscaping();
        return builder.create();
    }

    /**
     * Creates a Gson instance for pretty printing.
     *
     * @return Configured Gson with pretty printing
     */
    private static Gson createGsonPretty() {
        GsonBuilder builder = new GsonBuilder();
        builder.serializeNulls();
        builder.disableHtmlEscaping();
        builder.setPrettyPrinting();
        return builder.create();
    }

    /**
     * Serializes object to JSON using Jackson (compact format).
     *
     * @param object Object to serialize
     * @return JSON string
     * @throws Exception if serialization fails
     */
    public static String toJsonUsingJackson(Object object) throws Exception {
        try {
            logger.debug(messageReader.getMessage("msg.serialization.using.jackson"));
            String json = jacksonMapper.writeValueAsString(object);
            logger.info(messageReader.getMessage("msg.serialization.success"));
            return json;
        } catch (Exception e) {
            logger.error(messageReader.getMessage("msg.serialization.failed", e.getMessage()), e);
            throw e;
        }
    }

    /**
     * Serializes object to JSON using Jackson (pretty format).
     *
     * @param object Object to serialize
     * @return Pretty-printed JSON string
     * @throws Exception if serialization fails
     */
    public static String toJsonPrettyUsingJackson(Object object) throws Exception {
        try {
            logger.debug(messageReader.getMessage("msg.serialization.using.jackson"));
            String json = jacksonPrettyMapper.writeValueAsString(object);
            logger.info(messageReader.getMessage("msg.serialization.success"));
            return json;
        } catch (Exception e) {
            logger.error(messageReader.getMessage("msg.serialization.failed", e.getMessage()), e);
            throw e;
        }
    }

    /**
     * Serializes object to JSON using Gson (compact format).
     *
     * @param object Object to serialize
     * @return JSON string
     */
    public static String toJsonUsingGson(Object object) {
        try {
            logger.debug(messageReader.getMessage("msg.serialization.using.gson"));
            String json = gson.toJson(object);
            logger.info(messageReader.getMessage("msg.serialization.success"));
            return json;
        } catch (Exception e) {
            logger.error(messageReader.getMessage("msg.serialization.failed", e.getMessage()), e);
            throw e;
        }
    }

    /**
     * Serializes object to JSON using Gson (pretty format).
     *
     * @param object Object to serialize
     * @return Pretty-printed JSON string
     */
    public static String toJsonPrettyUsingGson(Object object) {
        try {
            logger.debug(messageReader.getMessage("msg.serialization.using.gson"));
            String json = gsonPretty.toJson(object);
            logger.info(messageReader.getMessage("msg.serialization.success"));
            return json;
        } catch (Exception e) {
            logger.error(messageReader.getMessage("msg.serialization.failed", e.getMessage()), e);
            throw e;
        }
    }

    /**
     * Serializes object to JSON using default strategy (Jackson).
     * This is the preferred method.
     *
     * @param object Object to serialize
     * @return JSON string
     * @throws Exception if serialization fails
     */
    public static String toJson(Object object) throws Exception {
        return toJsonUsingJackson(object);
    }

    /**
     * Serializes object to pretty JSON using default strategy (Jackson).
     *
     * @param object Object to serialize
     * @return Pretty-printed JSON string
     * @throws Exception if serialization fails
     */
    public static String toJsonPretty(Object object) throws Exception {
        return toJsonPrettyUsingJackson(object);
    }

    /**
     * Gets the Jackson ObjectMapper instance.
     *
     * @return ObjectMapper
     */
    public static ObjectMapper getJacksonMapper() {
        return jacksonMapper;
    }

    /**
     * Gets the Pretty Jackson ObjectMapper instance.
     *
     * @return Pretty ObjectMapper
     */
    public static ObjectMapper getJacksonPrettyMapper() {
        return jacksonPrettyMapper;
    }

    /**
     * Gets the Gson instance.
     *
     * @return Gson
     */
    public static Gson getGson() {
        return gson;
    }

    /**
     * Gets the Pretty Gson instance.
     *
     * @return Pretty Gson
     */
    public static Gson getGsonPretty() {
        return gsonPretty;
    }
}

