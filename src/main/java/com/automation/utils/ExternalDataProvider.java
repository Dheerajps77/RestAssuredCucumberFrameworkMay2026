package com.automation.utils;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.apache.commons.io.FilenameUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

/**
 * External Data Provider Utility for loading test data from various file formats.
 * Supports CSV, JSON, Properties, and Excel files.
 * Simplifies data-driven testing with flexible data loading mechanisms.
 *
 * Design Pattern: Data Provider/Factory
 */
public class ExternalDataProvider {
    private static final Logger logger = LogManager.getLogger(ExternalDataProvider.class);
    private static final LoggingMessageReader messageReader = LoggingMessageReader.getInstance();

    private static final String DATA_DIR = "src/test/resources/testdata/";
    private static final ObjectMapper objectMapper = SerializationUtility.getJacksonMapper();

    private ExternalDataProvider() {
        // Private constructor to prevent instantiation
    }

    /**
     * Loads test data from CSV file.
     * First row is treated as headers.
     *
     * @param fileName CSV file name
     * @return List of Maps representing CSV records
     * @throws IOException if file reading fails
     */
    public static List<Map<String, String>> loadFromCsv(String fileName) throws IOException {
        try {
            String filePath = DATA_DIR + fileName;
            logger.info(messageReader.getMessage("msg.data.provider.loading.csv", filePath));

            List<Map<String, String>> records = new ArrayList<>();
            
            try (FileReader reader = new FileReader(filePath, StandardCharsets.UTF_8);
                 CSVParser csvParser = new CSVParser(reader, CSVFormat.DEFAULT.withFirstRecordAsHeader())) {

                for (CSVRecord record : csvParser) {
                    Map<String, String> recordMap = record.toMap();
                    records.add(recordMap);
                }
            }

            logger.info(messageReader.getMessage("msg.data.provider.record.count", records.size()));
            logger.info(messageReader.getMessage("msg.data.provider.loading.success", filePath));
            return records;

        } catch (IOException e) {
            logger.error(messageReader.getMessage("msg.data.provider.loading.failed", 
                    fileName, e.getMessage()), e);
            throw e;
        }
    }

    /**
     * Loads test data from JSON file.
     * Expects JSON array at root level.
     *
     * @param fileName JSON file name
     * @return List of Maps representing JSON array
     * @throws IOException if file reading fails
     */
    public static List<Map<String, Object>> loadFromJson(String fileName) throws IOException {
        try {
            String filePath = DATA_DIR + fileName;
            logger.info(messageReader.getMessage("msg.data.provider.loading.json", filePath));

            String content = new String(Files.readAllBytes(Paths.get(filePath)), StandardCharsets.UTF_8);
            List<Map<String, Object>> records = objectMapper.readValue(content,
                    new TypeReference<List<Map<String, Object>>>() {});

            logger.info(messageReader.getMessage("msg.data.provider.record.count", records.size()));
            logger.info(messageReader.getMessage("msg.data.provider.loading.success", filePath));
            return records;

        } catch (IOException e) {
            logger.error(messageReader.getMessage("msg.data.provider.loading.failed", 
                    fileName, e.getMessage()), e);
            throw e;
        }
    }

    /**
     * Loads test data from JSON file as a single object.
     * Useful when JSON contains a single object instead of array.
     *
     * @param fileName JSON file name
     * @return Map representing JSON object
     * @throws IOException if file reading fails
     */
    public static Map<String, Object> loadSingleJsonObject(String fileName) throws IOException {
        try {
            String filePath = DATA_DIR + fileName;
            logger.info(messageReader.getMessage("msg.data.provider.loading.json", filePath));

            String content = new String(Files.readAllBytes(Paths.get(filePath)), StandardCharsets.UTF_8);
            Map<String, Object> data = objectMapper.readValue(content,
                    new TypeReference<Map<String, Object>>() {});

            logger.info(messageReader.getMessage("msg.data.provider.loading.success", filePath));
            return data;

        } catch (IOException e) {
            logger.error(messageReader.getMessage("msg.data.provider.loading.failed", 
                    fileName, e.getMessage()), e);
            throw e;
        }
    }

    /**
     * Loads test data from Properties file.
     *
     * @param fileName Properties file name
     * @return Properties object
     * @throws IOException if file reading fails
     */
    public static Properties loadFromProperties(String fileName) throws IOException {
        try {
            String filePath = DATA_DIR + fileName;
            logger.info(messageReader.getMessage("msg.data.provider.loading.properties", filePath));

            Properties properties = new Properties();
            try (InputStream input = Files.newInputStream(Paths.get(filePath))) {
                properties.load(input);
            }

            logger.info(messageReader.getMessage("msg.data.provider.record.count", properties.size()));
            logger.info(messageReader.getMessage("msg.data.provider.loading.success", filePath));
            return properties;

        } catch (IOException e) {
            logger.error(messageReader.getMessage("msg.data.provider.loading.failed", 
                    fileName, e.getMessage()), e);
            throw e;
        }
    }

    /**
     * Loads test data from Properties file and returns as Map.
     *
     * @param fileName Properties file name
     * @return Map representation of properties
     * @throws IOException if file reading fails
     */
    public static Map<String, String> loadFromPropertiesAsMap(String fileName) throws IOException {
        try {
            String filePath = DATA_DIR + fileName;
            logger.info(messageReader.getMessage("msg.data.provider.loading.properties", filePath));

            Properties properties = new Properties();
            try (InputStream input = Files.newInputStream(Paths.get(filePath))) {
                properties.load(input);
            }

            Map<String, String> map = new HashMap<>();
            for (String key : properties.stringPropertyNames()) {
                map.put(key, properties.getProperty(key));
            }

            logger.info(messageReader.getMessage("msg.data.provider.record.count", map.size()));
            logger.info(messageReader.getMessage("msg.data.provider.loading.success", filePath));
            return map;

        } catch (IOException e) {
            logger.error(messageReader.getMessage("msg.data.provider.loading.failed", 
                    fileName, e.getMessage()), e);
            throw e;
        }
    }

    /**
     * Gets a specific value from CSV data by row and column.
     *
     * @param fileName CSV file name
     * @param rowIndex Row index (0-based)
     * @param columnName Column name
     * @return Value at specified location
     * @throws IOException if file reading fails
     */
    public static String getCsvValue(String fileName, int rowIndex, String columnName) throws IOException {
        try {
            List<Map<String, String>> records = loadFromCsv(fileName);
            
            if (rowIndex >= records.size()) {
                logger.warn("Row index {} not found in CSV", rowIndex);
                return null;
            }
            
            Map<String, String> record = records.get(rowIndex);
            String value = record.get(columnName);
            
            if (value == null) {
                logger.warn(messageReader.getMessage("msg.data.provider.null.data", columnName));
            }
            
            return value;

        } catch (IOException e) {
            logger.error("Error getting CSV value: {0}", e.getMessage());
            throw e;
        }
    }

    /**
     * Gets a specific value from JSON data by record index and key.
     *
     * @param fileName JSON file name
     * @param recordIndex Record index (0-based)
     * @param key Key name
     * @return Value at specified location
     * @throws IOException if file reading fails
     */
    public static Object getJsonValue(String fileName, int recordIndex, String key) throws IOException {
        try {
            List<Map<String, Object>> records = loadFromJson(fileName);
            
            if (recordIndex >= records.size()) {
                logger.warn("Record index {} not found in JSON", recordIndex);
                return null;
            }
            
            Map<String, Object> record = records.get(recordIndex);
            Object value = record.get(key);
            
            if (value == null) {
                logger.warn(messageReader.getMessage("msg.data.provider.null.data", key));
            }
            
            return value;

        } catch (IOException e) {
            logger.error("Error getting JSON value: {0}", e.getMessage());
            throw e;
        }
    }

    /**
     * Gets a specific value from Properties by key.
     *
     * @param fileName Properties file name
     * @param key Property key
     * @return Property value
     * @throws IOException if file reading fails
     */
    public static String getPropertyValue(String fileName, String key) throws IOException {
        try {
            Properties properties = loadFromProperties(fileName);
            String value = properties.getProperty(key);
            
            if (value == null) {
                logger.warn(messageReader.getMessage("msg.data.provider.null.data", key));
            }
            
            return value;

        } catch (IOException e) {
            logger.error("Error getting property value: {0}", e.getMessage());
            throw e;
        }
    }

    /**
     * Loads test data from any supported format by detecting file extension.
     * Supports: .csv, .json, .properties
     *
     * @param fileName File name with extension
     * @return List of Maps containing data
     * @throws IOException if file reading fails
     */
    public static List<Map<String, Object>> loadDataByExtension(String fileName) throws IOException {
        try {
            String extension = FilenameUtils.getExtension(fileName).toLowerCase();

            if (extension.equals("csv")) {
                return loadCsvAsObjects(fileName);
            }
            
            if (extension.equals("json")) {
                return loadFromJson(fileName);
            }
            
            if (extension.equals("properties")) {
                return loadPropertiesAsObjects(fileName);
            }

            logger.error("Unsupported file extension: {0}", extension);
            throw new IOException("Unsupported file format: " + extension);

        } catch (IOException e) {
            logger.error(messageReader.getMessage("msg.data.provider.loading.failed", 
                    fileName, e.getMessage()), e);
            throw e;
        }
    }

    /**
     * Helper method: Convert CSV records to List of Objects.
     */
    private static List<Map<String, Object>> loadCsvAsObjects(String fileName) throws IOException {
        List<Map<String, String>> csvRecords = loadFromCsv(fileName);
        List<Map<String, Object>> result = new ArrayList<>();
        
        for (Map<String, String> record : csvRecords) {
            Map<String, Object> objectRecord = new HashMap<>(record);
            result.add(objectRecord);
        }
        
        return result;
    }

    /**
     * Helper method: Convert Properties to List of Objects.
     */
    private static List<Map<String, Object>> loadPropertiesAsObjects(String fileName) throws IOException {
        Map<String, String> propsMap = loadFromPropertiesAsMap(fileName);
        Map<String, Object> objectMap = new HashMap<>(propsMap);
        List<Map<String, Object>> result = new ArrayList<>();
        result.add(objectMap);
        
        return result;
    }

    /**
     * Checks if a file exists in the test data directory.
     *
     * @param fileName File name
     * @return true if file exists, false otherwise
     */
    public static boolean fileExists(String fileName) {
        File file = new File(DATA_DIR + fileName);
        boolean exists = file.exists();
        if (!exists) {
            logger.warn("Data file not found: {0}", DATA_DIR + fileName);
        }
        return exists;
    }

    /**
     * Gets the full path to a test data file.
     *
     * @param fileName File name
     * @return Full path
     */
    public static String getFilePath(String fileName) {
        return DATA_DIR + fileName;
    }

    /**
     * Gets the test data directory.
     *
     * @return Test data directory path
     */
    public static String getDataDirectory() {
        return DATA_DIR;
    }
}

