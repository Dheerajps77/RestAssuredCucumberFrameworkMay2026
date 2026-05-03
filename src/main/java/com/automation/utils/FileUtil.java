package com.automation.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.*;
import java.nio.file.*;
import java.util.*;

/**
 * File utility for file operations in API testing.
 * Provides file reading, writing, and manipulation capabilities.
 *
 * FEATURES:
 * - File reading/writing
 * - CSV operations
 * - Properties file handling
 * - File comparison
 * - Directory management
 *
 * USAGE:
 * String content = FileUtil.readFileAsString("path/to/file.txt");
 * FileUtil.writeToFile("output.txt", content);
 * List<String[]> csvData = FileUtil.readCSV("data.csv");
 */
public class FileUtil {
    private static final Logger logger = LogManager.getLogger(FileUtil.class);

    /**
     * Reads file as string.
     *
     * @param filePath Path to file
     * @return File content as string
     */
    public static String readFileAsString(String filePath) {
        logger.info("Reading file: {}", filePath);

        try {
            byte[] encoded = Files.readAllBytes(Paths.get(filePath));
            String content = new String(encoded);
            logger.info("File read successfully. Size: {} bytes", encoded.length);
            return content;
        } catch (IOException e) {
            logger.error("Error reading file: {}", filePath, e);
            throw new RuntimeException("Failed to read file: " + filePath, e);
        }
    }

    /**
     * Reads file as list of lines.
     *
     * @param filePath Path to file
     * @return List of lines
     */
    public static List<String> readFileAsLines(String filePath) {
        logger.info("Reading file as lines: {}", filePath);

        try {
            List<String> lines = Files.readAllLines(Paths.get(filePath));
            logger.info("File read successfully. Lines: {}", lines.size());
            return lines;
        } catch (IOException e) {
            logger.error("Error reading file: {}", filePath, e);
            throw new RuntimeException("Failed to read file: " + filePath, e);
        }
    }

    /**
     * Writes content to file.
     *
     * @param filePath Path to file
     * @param content Content to write
     */
    public static void writeToFile(String filePath, String content) {
        logger.info("Writing to file: {}", filePath);

        try {
            Files.write(Paths.get(filePath), content.getBytes());
            logger.info("Content written to file successfully");
        } catch (IOException e) {
            logger.error("Error writing to file: {}", filePath, e);
            throw new RuntimeException("Failed to write to file: " + filePath, e);
        }
    }

    /**
     * Appends content to file.
     *
     * @param filePath Path to file
     * @param content Content to append
     */
    public static void appendToFile(String filePath, String content) {
        logger.info("Appending to file: {}", filePath);

        try {
            Files.write(Paths.get(filePath), content.getBytes(),
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            logger.info("Content appended to file successfully");
        } catch (IOException e) {
            logger.error("Error appending to file: {}", filePath, e);
            throw new RuntimeException("Failed to append to file: " + filePath, e);
        }
    }

    /**
     * Reads CSV file.
     *
     * @param filePath Path to CSV file
     * @return List of string arrays (each row)
     */
    public static List<String[]> readCSV(String filePath) {
        logger.info("Reading CSV file: {}", filePath);
        List<String[]> csvData = new ArrayList<>();

        try {
            List<String> lines = Files.readAllLines(Paths.get(filePath));
            for (String line : lines) {
                String[] row = line.split(",");
                csvData.add(row);
            }
            logger.info("CSV file read successfully. Rows: {}", csvData.size());
            return csvData;
        } catch (IOException e) {
            logger.error("Error reading CSV file: {}", filePath, e);
            throw new RuntimeException("Failed to read CSV file: " + filePath, e);
        }
    }

    /**
     * Reads CSV file with custom delimiter.
     *
     * @param filePath Path to CSV file
     * @param delimiter Field delimiter
     * @return List of string arrays
     */
    public static List<String[]> readCSV(String filePath, String delimiter) {
        logger.info("Reading CSV file with delimiter '{}': {}", delimiter, filePath);
        List<String[]> csvData = new ArrayList<>();

        try {
            List<String> lines = Files.readAllLines(Paths.get(filePath));
            for (String line : lines) {
                String[] row = line.split(delimiter);
                csvData.add(row);
            }
            logger.info("CSV file read successfully. Rows: {}", csvData.size());
            return csvData;
        } catch (IOException e) {
            logger.error("Error reading CSV file: {}", filePath, e);
            throw new RuntimeException("Failed to read CSV file: " + filePath, e);
        }
    }

    /**
     * Writes data to CSV file.
     *
     * @param filePath Path to CSV file
     * @param data List of string arrays
     */
    public static void writeCSV(String filePath, List<String[]> data) {
        logger.info("Writing CSV file: {}", filePath);

        try {
            StringBuilder csv = new StringBuilder();
            for (String[] row : data) {
                csv.append(String.join(",", row)).append("\n");
            }
            Files.write(Paths.get(filePath), csv.toString().getBytes());
            logger.info("CSV file written successfully. Rows: {}", data.size());
        } catch (IOException e) {
            logger.error("Error writing CSV file: {}", filePath, e);
            throw new RuntimeException("Failed to write CSV file: " + filePath, e);
        }
    }

    /**
     * Checks if file exists.
     *
     * @param filePath Path to file
     * @return true if file exists
     */
    public static boolean fileExists(String filePath) {
        boolean exists = Files.exists(Paths.get(filePath));
        logger.debug("File exists check - {}: {}", filePath, exists);
        return exists;
    }

    /**
     * Deletes file.
     *
     * @param filePath Path to file
     * @return true if deletion successful
     */
    public static boolean deleteFile(String filePath) {
        logger.info("Deleting file: {}", filePath);

        try {
            boolean deleted = Files.deleteIfExists(Paths.get(filePath));
            if (deleted) {
                logger.info("File deleted successfully");
            } else {
                logger.warn("File not found for deletion");
            }
            return deleted;
        } catch (IOException e) {
            logger.error("Error deleting file: {}", filePath, e);
            return false;
        }
    }

    /**
     * Copies file.
     *
     * @param source Source file path
     * @param destination Destination file path
     */
    public static void copyFile(String source, String destination) {
        logger.info("Copying file from {} to {}", source, destination);

        try {
            Files.copy(Paths.get(source), Paths.get(destination),
                    StandardCopyOption.REPLACE_EXISTING);
            logger.info("File copied successfully");
        } catch (IOException e) {
            logger.error("Error copying file", e);
            throw new RuntimeException("Failed to copy file", e);
        }
    }

    /**
     * Gets file size in bytes.
     *
     * @param filePath Path to file
     * @return File size
     */
    public static long getFileSize(String filePath) {
        logger.debug("Getting file size: {}", filePath);

        try {
            long size = Files.size(Paths.get(filePath));
            logger.debug("File size: {} bytes", size);
            return size;
        } catch (IOException e) {
            logger.error("Error getting file size: {}", filePath, e);
            return -1;
        }
    }

    /**
     * Creates directory if not exists.
     *
     * @param dirPath Directory path
     */
    public static void createDirectoryIfNotExists(String dirPath) {
        logger.info("Creating directory if not exists: {}", dirPath);

        try {
            Files.createDirectories(Paths.get(dirPath));
            logger.info("Directory created/verified: {}", dirPath);
        } catch (IOException e) {
            logger.error("Error creating directory: {}", dirPath, e);
            throw new RuntimeException("Failed to create directory: " + dirPath, e);
        }
    }

    /**
     * Gets all files in directory.
     *
     * @param dirPath Directory path
     * @return List of file paths
     */
    public static List<String> listFilesInDirectory(String dirPath) {
        logger.info("Listing files in directory: {}", dirPath);
        List<String> files = new ArrayList<>();

        try {
            Files.list(Paths.get(dirPath))
                    .filter(Files::isRegularFile)
                    .forEach(path -> files.add(path.toString()));
            logger.info("Found {} files in directory", files.size());
            return files;
        } catch (IOException e) {
            logger.error("Error listing files in directory: {}", dirPath, e);
            throw new RuntimeException("Failed to list files", e);
        }
    }

    /**
     * Compares two files.
     *
     * @param file1 First file path
     * @param file2 Second file path
     * @return true if files are identical
     */
    public static boolean compareFiles(String file1, String file2) {
        logger.info("Comparing files: {} and {}", file1, file2);

        try {
            String content1 = readFileAsString(file1);
            String content2 = readFileAsString(file2);

            boolean identical = content1.equals(content2);
            logger.info("File comparison result: {}", identical ? "IDENTICAL" : "DIFFERENT");
            return identical;
        } catch (Exception e) {
            logger.error("Error comparing files", e);
            return false;
        }
    }
}
