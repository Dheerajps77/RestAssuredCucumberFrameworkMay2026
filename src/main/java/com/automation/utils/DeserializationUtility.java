package com.automation.utils;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;
import java.util.Map;

/**
 * Deserialization Utility for converting JSON to Java objects.
 * Supports both Jackson and Gson deserialization libraries.
 * Provides flexible, enterprise-grade JSON deserialization capabilities.
 *
 * Design Pattern: Utility/Helper
 */
public class DeserializationUtility {
    private static final Logger logger = LogManager.getLogger(DeserializationUtility.class);
    private static final LoggingMessageReader messageReader = LoggingMessageReader.getInstance();

    private DeserializationUtility() {
        // Private constructor to prevent instantiation
    }

    /**
     * Deserializes JSON string to object using Jackson.
     *
     * @param json JSON string
     * @param targetClass Target class to deserialize to
     * @param <T> Type parameter
     * @return Deserialized object
     * @throws Exception if deserialization fails
     */
    public static <T> T fromJsonUsingJackson(String json, Class<T> targetClass) throws Exception {
        try {
            logger.debug(messageReader.getMessage("msg.deserialization.using.jackson"));
            ObjectMapper mapper = SerializationUtility.getJacksonMapper();
            T object = mapper.readValue(json, targetClass);
            logger.info(messageReader.getMessage("msg.deserialization.success"));
            return object;
        } catch (Exception e) {
            logger.error(messageReader.getMessage("msg.deserialization.failed", e.getMessage()), e);
            throw e;
        }
    }

    /**
     * Deserializes JSON string to object using Jackson with TypeReference.
     * Useful for deserializing generic types like List, Map, etc.
     *
     * @param json JSON string
     * @param typeReference Type reference for complex types
     * @param <T> Type parameter
     * @return Deserialized object
     * @throws Exception if deserialization fails
     */
    public static <T> T fromJsonUsingJackson(String json, TypeReference<T> typeReference) throws Exception {
        try {
            logger.debug(messageReader.getMessage("msg.deserialization.using.jackson"));
            ObjectMapper mapper = SerializationUtility.getJacksonMapper();
            T object = mapper.readValue(json, typeReference);
            logger.info(messageReader.getMessage("msg.deserialization.success"));
            return object;
        } catch (Exception e) {
            logger.error(messageReader.getMessage("msg.deserialization.failed", e.getMessage()), e);
            throw e;
        }
    }

    /**
     * Deserializes JSON string to object using Gson.
     *
     * @param json JSON string
     * @param targetClass Target class to deserialize to
     * @param <T> Type parameter
     * @return Deserialized object
     */
    public static <T> T fromJsonUsingGson(String json, Class<T> targetClass) {
        try {
            logger.debug(messageReader.getMessage("msg.deserialization.using.gson"));
            Gson gson = SerializationUtility.getGson();
            T object = gson.fromJson(json, targetClass);
            logger.info(messageReader.getMessage("msg.deserialization.success"));
            return object;
        } catch (JsonSyntaxException e) {
            logger.error(messageReader.getMessage("msg.deserialization.failed", e.getMessage()), e);
            throw e;
        }
    }

    /**
     * Deserializes JSON string to object using default strategy (Jackson).
     * This is the preferred method.
     *
     * @param json JSON string
     * @param targetClass Target class to deserialize to
     * @param <T> Type parameter
     * @return Deserialized object
     * @throws Exception if deserialization fails
     */
    public static <T> T fromJson(String json, Class<T> targetClass) throws Exception {
        return fromJsonUsingJackson(json, targetClass);
    }

    /**
     * Deserializes JSON string to object using default strategy with TypeReference.
     *
     * @param json JSON string
     * @param typeReference Type reference for complex types
     * @param <T> Type parameter
     * @return Deserialized object
     * @throws Exception if deserialization fails
     */
    public static <T> T fromJson(String json, TypeReference<T> typeReference) throws Exception {
        return fromJsonUsingJackson(json, typeReference);
    }

    /**
     * Deserializes JSON to a Map using Jackson.
     *
     * @param json JSON string
     * @return Map representation of JSON
     * @throws Exception if deserialization fails
     */
    public static Map<String, Object> fromJsonToMap(String json) throws Exception {
        try {
            logger.debug(messageReader.getMessage("msg.deserialization.using.jackson"));
            ObjectMapper mapper = SerializationUtility.getJacksonMapper();
            TypeReference<Map<String, Object>> typeRef = new TypeReference<Map<String, Object>>() {};
            Map<String, Object> map = mapper.readValue(json, typeRef);
            logger.info(messageReader.getMessage("msg.deserialization.success"));
            return map;
        } catch (Exception e) {
            logger.error(messageReader.getMessage("msg.deserialization.failed", e.getMessage()), e);
            throw e;
        }
    }

    /**
     * Deserializes JSON to a List using Jackson.
     *
     * @param json JSON string
     * @param elementClass Element class type
     * @param <T> Type parameter
     * @return List representation of JSON array
     * @throws Exception if deserialization fails
     */
    public static <T> List<T> fromJsonToList(String json, Class<T> elementClass) throws Exception {
        try {
            logger.debug(messageReader.getMessage("msg.deserialization.using.jackson"));
            ObjectMapper mapper = SerializationUtility.getJacksonMapper();
            List<T> list = mapper.readValue(json, mapper.getTypeFactory().constructCollectionType(List.class, elementClass));
            logger.info(messageReader.getMessage("msg.deserialization.success"));
            return list;
        } catch (Exception e) {
            logger.error(messageReader.getMessage("msg.deserialization.failed", e.getMessage()), e);
            throw e;
        }
    }

    /**
     * Converts one object type to another using Jackson.
     * Useful for converting between similar objects or maps to objects.
     *
     * @param fromObject Object to convert
     * @param toClass Target class
     * @param <T> Type parameter
     * @return Converted object
     * @throws Exception if conversion fails
     */
    public static <T> T convertValue(Object fromObject, Class<T> toClass) throws Exception {
        try {
            logger.debug("Converting object to type: {0}", toClass.getSimpleName());
            ObjectMapper mapper = SerializationUtility.getJacksonMapper();
            T convertedObject = mapper.convertValue(fromObject, toClass);
            logger.info("Object converted successfully");
            return convertedObject;
        } catch (Exception e) {
            logger.error(messageReader.getMessage("msg.deserialization.failed", e.getMessage()), e);
            throw e;
        }
    }

    /**
     * Converts one object type to another using Jackson with TypeReference.
     *
     * @param fromObject Object to convert
     * @param toTypeReference Target type reference
     * @param <T> Type parameter
     * @return Converted object
     */
    public static <T> T convertValue(Object fromObject, TypeReference<T> toTypeReference) {
        try {
            logger.debug("Converting object to complex type");
            ObjectMapper mapper = SerializationUtility.getJacksonMapper();
            T convertedObject = mapper.convertValue(fromObject, toTypeReference);
            logger.info("Object converted successfully");
            return convertedObject;
        } catch (Exception e) {
            logger.error(messageReader.getMessage("msg.deserialization.failed", e.getMessage()), e);
            throw e;
        }
    }

    /**
     * Safely deserializes JSON to object, returns null if deserialization fails.
     *
     * @param json JSON string
     * @param targetClass Target class
     * @param <T> Type parameter
     * @return Deserialized object or null
     */
    public static <T> T fromJsonSafe(String json, Class<T> targetClass) {
        try {
            return fromJson(json, targetClass);
        } catch (Exception e) {
            logger.warn("Safe deserialization failed, returning null: {0}", e.getMessage());
            return null;
        }
    }

    /**
     * Creates a new instance of targetClass and populates from JSON.
     *
     * @param json JSON string
     * @param targetClass Target class
     * @param <T> Type parameter
     * @return Populated instance
     * @throws Exception if deserialization fails
     */
    public static <T> T populateObject(String json, Class<T> targetClass) throws Exception {
        try {
            logger.debug("Populating object of type: {0}", targetClass.getSimpleName());
            T object = targetClass.getDeclaredConstructor().newInstance();
            ObjectMapper mapper = SerializationUtility.getJacksonMapper();
            T populatedObject = mapper.readerForUpdating(object).readValue(json);
            logger.info("Object populated successfully");
            return populatedObject;
        } catch (Exception e) {
            logger.error(messageReader.getMessage("msg.deserialization.failed", e.getMessage()), e);
            throw e;
        }
    }
}

