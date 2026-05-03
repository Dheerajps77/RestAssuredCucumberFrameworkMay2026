package com.automation.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

/**
 * Date and time utility for handling date operations.
 * Provides date formatting, calculation, and manipulation methods.
 *
 * Design Pattern: Utility/Helper
 */
public class DateUtil {
    private static final Logger logger = LogManager.getLogger(DateUtil.class);

    private static final String DEFAULT_DATE_FORMAT = "yyyy-MM-dd";
    private static final String DEFAULT_DATETIME_FORMAT = "yyyy-MM-dd'T'HH:mm:ss";
    private static final String DEFAULT_DATETIME_MS_FORMAT = "yyyy-MM-dd'T'HH:mm:ss.SSS";

    private DateUtil() {
        // Private constructor to prevent instantiation
    }

    /**
     * Gets current date in default format (yyyy-MM-dd).
     *
     * @return Current date as string
     */
    public static String getCurrentDate() {
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern(DEFAULT_DATE_FORMAT));
        logger.debug("Current date: {}", date);
        return date;
    }

    /**
     * Gets current date in specified format.
     *
     * @param format Date format pattern
     * @return Current date as string
     */
    public static String getCurrentDate(String format) {
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern(format));
        logger.debug("Current date (format: {}): {}", format, date);
        return date;
    }

    /**
     * Gets current date and time in default format (yyyy-MM-dd'T'HH:mm:ss).
     *
     * @return Current date and time as string
     */
    public static String getCurrentDateTime() {
        String dateTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern(DEFAULT_DATETIME_FORMAT));
        logger.debug("Current date-time: {}", dateTime);
        return dateTime;
    }

    /**
     * Gets current date and time in specified format.
     *
     * @param format DateTime format pattern
     * @return Current date and time as string
     */
    public static String getCurrentDateTime(String format) {
        String dateTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern(format));
        logger.debug("Current date-time (format: {}): {}", format, dateTime);
        return dateTime;
    }

    /**
     * Gets future date by adding days to current date.
     *
     * @param days Number of days to add
     * @return Future date as string in default format
     */
    public static String getFutureDate(long days) {
        String futureDate = LocalDate.now().plus(days, ChronoUnit.DAYS)
                .format(DateTimeFormatter.ofPattern(DEFAULT_DATE_FORMAT));
        logger.debug("Future date (+{} days): {}", days, futureDate);
        return futureDate;
    }

    /**
     * Gets past date by subtracting days from current date.
     *
     * @param days Number of days to subtract
     * @return Past date as string in default format
     */
    public static String getPastDate(long days) {
        String pastDate = LocalDate.now().minus(days, ChronoUnit.DAYS)
                .format(DateTimeFormatter.ofPattern(DEFAULT_DATE_FORMAT));
        logger.debug("Past date (-{} days): {}", days, pastDate);
        return pastDate;
    }

    /**
     * Calculates days between two dates.
     *
     * @param startDate Start date (yyyy-MM-dd format)
     * @param endDate End date (yyyy-MM-dd format)
     * @return Number of days between dates
     */
    public static long getDaysBetweenDates(String startDate, String endDate) {
        LocalDate start = LocalDate.parse(startDate, DateTimeFormatter.ofPattern(DEFAULT_DATE_FORMAT));
        LocalDate end = LocalDate.parse(endDate, DateTimeFormatter.ofPattern(DEFAULT_DATE_FORMAT));
        long days = ChronoUnit.DAYS.between(start, end);
        logger.debug("Days between {} and {}: {}", startDate, endDate, days);
        return days;
    }

    /**
     * Formats date string from one format to another.
     *
     * @param dateString Date string to format
     * @param fromFormat Current format of date string
     * @param toFormat Target format
     * @return Formatted date string
     */
    public static String formatDate(String dateString, String fromFormat, String toFormat) {
        LocalDate date = LocalDate.parse(dateString, DateTimeFormatter.ofPattern(fromFormat));
        String formattedDate = date.format(DateTimeFormatter.ofPattern(toFormat));
        logger.debug("Formatted date from {} to {}: {}", fromFormat, toFormat, formattedDate);
        return formattedDate;
    }

    /**
     * Checks if given date string is in past.
     *
     * @param dateString Date string (yyyy-MM-dd format)
     * @return true if date is in past, false otherwise
     */
    public static boolean isDateInPast(String dateString) {
        LocalDate date = LocalDate.parse(dateString, DateTimeFormatter.ofPattern(DEFAULT_DATE_FORMAT));
        boolean isPast = date.isBefore(LocalDate.now());
        logger.debug("Is date {} in past? {}", dateString, isPast);
        return isPast;
    }

    /**
     * Checks if given date string is in future.
     *
     * @param dateString Date string (yyyy-MM-dd format)
     * @return true if date is in future, false otherwise
     */
    public static boolean isDateInFuture(String dateString) {
        LocalDate date = LocalDate.parse(dateString, DateTimeFormatter.ofPattern(DEFAULT_DATE_FORMAT));
        boolean isFuture = date.isAfter(LocalDate.now());
        logger.debug("Is date {} in future? {}", dateString, isFuture);
        return isFuture;
    }
}
