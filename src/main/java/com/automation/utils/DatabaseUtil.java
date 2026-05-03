package com.automation.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.*;
import java.util.*;

/**
 * Database utility for validating API responses against database.
 * Provides database connectivity and query execution capabilities.
 *
 * FEATURES:
 * - Database connection management
 * - Query execution
 * - Result mapping to maps/lists
 * - Transaction support
 * - Connection pooling ready
 *
 * USAGE:
 * DatabaseUtil.initConnection("jdbc:mysql://localhost:3306/db", "user", "pass");
 * List<Map<String, Object>> results = DatabaseUtil.executeQuery("SELECT * FROM users");
 * DatabaseUtil.closeConnection();
 */
public class DatabaseUtil {
    private static final Logger logger = LogManager.getLogger(DatabaseUtil.class);

    private static Connection connection;
    private static final Map<String, Connection> connectionPool = new HashMap<>();

    /**
     * Initializes database connection.
     *
     * @param url JDBC URL
     * @param user Database username
     * @param password Database password
     */
    public static void initConnection(String url, String user, String password) {
        logger.info("Initializing database connection to: {}", url);

        try {
            connection = DriverManager.getConnection(url, user, password);
            logger.info("Database connection established successfully");
        } catch (SQLException e) {
            logger.error("Error establishing database connection", e);
            throw new RuntimeException("Failed to connect to database", e);
        }
    }

    /**
     * Initializes named connection for connection pooling.
     *
     * @param connectionName Unique connection name
     * @param url JDBC URL
     * @param user Database username
     * @param password Database password
     */
    public static void initNamedConnection(String connectionName, String url, String user, String password) {
        logger.info("Initializing named connection: {} to: {}", connectionName, url);

        try {
            Connection conn = DriverManager.getConnection(url, user, password);
            connectionPool.put(connectionName, conn);
            logger.info("Named connection established: {}", connectionName);
        } catch (SQLException e) {
            logger.error("Error establishing named connection: {}", connectionName, e);
            throw new RuntimeException("Failed to connect to database", e);
        }
    }

    /**
     * Gets named connection from pool.
     *
     * @param connectionName Connection name
     * @return Connection object
     */
    public static Connection getNamedConnection(String connectionName) {
        return connectionPool.get(connectionName);
    }

    /**
     * Executes SELECT query and returns results as list of maps.
     *
     * @param query SQL query
     * @return List of maps representing rows
     */
    public static List<Map<String, Object>> executeQuery(String query) {
        logger.info("Executing query: {}", query);
        List<Map<String, Object>> results = new ArrayList<>();

        try {
            Statement statement = connection.createStatement();
            ResultSet resultSet = statement.executeQuery(query);

            results = resultSetToList(resultSet);

            resultSet.close();
            statement.close();

            logger.info("Query executed successfully. Rows returned: {}", results.size());
        } catch (SQLException e) {
            logger.error("Error executing query", e);
            throw new RuntimeException("Query execution failed", e);
        }

        return results;
    }

    /**
     * Executes parameterized query.
     *
     * @param query SQL query with placeholders
     * @param params Query parameters
     * @return List of maps representing rows
     */
    public static List<Map<String, Object>> executeQuery(String query, Object... params) {
        logger.info("Executing parameterized query: {}", query);
        List<Map<String, Object>> results = new ArrayList<>();

        try {
            PreparedStatement statement = connection.prepareStatement(query);

            // Set parameters
            for (int i = 0; i < params.length; i++) {
                statement.setObject(i + 1, params[i]);
            }

            ResultSet resultSet = statement.executeQuery();
            results = resultSetToList(resultSet);

            resultSet.close();
            statement.close();

            logger.info("Parameterized query executed successfully. Rows returned: {}", results.size());
        } catch (SQLException e) {
            logger.error("Error executing parameterized query", e);
            throw new RuntimeException("Query execution failed", e);
        }

        return results;
    }

    /**
     * Executes UPDATE/INSERT/DELETE query.
     *
     * @param query SQL query
     * @return Number of affected rows
     */
    public static int executeUpdate(String query) {
        logger.info("Executing update query: {}", query);

        try {
            Statement statement = connection.createStatement();
            int rowsAffected = statement.executeUpdate(query);
            statement.close();

            logger.info("Update query executed. Rows affected: {}", rowsAffected);
            return rowsAffected;
        } catch (SQLException e) {
            logger.error("Error executing update query", e);
            throw new RuntimeException("Update execution failed", e);
        }
    }

    /**
     * Executes parameterized UPDATE/INSERT/DELETE.
     *
     * @param query SQL query with placeholders
     * @param params Query parameters
     * @return Number of affected rows
     */
    public static int executeUpdate(String query, Object... params) {
        logger.info("Executing parameterized update: {}", query);

        try {
            PreparedStatement statement = connection.prepareStatement(query);

            // Set parameters
            for (int i = 0; i < params.length; i++) {
                statement.setObject(i + 1, params[i]);
            }

            int rowsAffected = statement.executeUpdate();
            statement.close();

            logger.info("Parameterized update executed. Rows affected: {}", rowsAffected);
            return rowsAffected;
        } catch (SQLException e) {
            logger.error("Error executing parameterized update", e);
            throw new RuntimeException("Update execution failed", e);
        }
    }

    /**
     * Gets single value from database.
     *
     * @param query SQL query
     * @return Single value
     */
    public static Object getSingleValue(String query) {
        logger.info("Fetching single value from query: {}", query);

        try {
            List<Map<String, Object>> results = executeQuery(query);
            if (!results.isEmpty()) {
                Map<String, Object> firstRow = results.get(0);
                return firstRow.values().iterator().next();
            }
            return null;
        } catch (Exception e) {
            logger.error("Error fetching single value", e);
            throw new RuntimeException("Failed to fetch single value", e);
        }
    }

    /**
     * Converts ResultSet to list of maps.
     *
     * @param resultSet ResultSet to convert
     * @return List of maps
     * @throws SQLException If error occurs
     */
    private static List<Map<String, Object>> resultSetToList(ResultSet resultSet) throws SQLException {
        List<Map<String, Object>> results = new ArrayList<>();
        ResultSetMetaData metadata = resultSet.getMetaData();
        int columnCount = metadata.getColumnCount();

        while (resultSet.next()) {
            Map<String, Object> row = new LinkedHashMap<>();
            for (int i = 1; i <= columnCount; i++) {
                String columnName = metadata.getColumnName(i);
                Object value = resultSet.getObject(i);
                row.put(columnName, value);
            }
            results.add(row);
        }

        return results;
    }

    /**
     * Executes query in named connection.
     *
     * @param connectionName Connection name
     * @param query SQL query
     * @return List of maps
     */
    public static List<Map<String, Object>> executeQueryWithNamedConnection(String connectionName, String query) {
        logger.info("Executing query with named connection: {}", connectionName);
        Connection conn = connectionPool.get(connectionName);

        if (conn == null) {
            logger.error("Named connection not found: {}", connectionName);
            throw new RuntimeException("Connection not found: " + connectionName);
        }

        try {
            Statement statement = conn.createStatement();
            ResultSet resultSet = statement.executeQuery(query);

            List<Map<String, Object>> results = resultSetToList(resultSet);

            resultSet.close();
            statement.close();

            return results;
        } catch (SQLException e) {
            logger.error("Error executing query with named connection", e);
            throw new RuntimeException("Query execution failed", e);
        }
    }

    /**
     * Closes database connection.
     */
    public static void closeConnection() {
        logger.info("Closing database connection");
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                logger.info("Database connection closed");
            }
        } catch (SQLException e) {
            logger.error("Error closing connection", e);
        }
    }

    /**
     * Closes named connection.
     *
     * @param connectionName Connection name
     */
    public static void closeNamedConnection(String connectionName) {
        logger.info("Closing named connection: {}", connectionName);
        Connection conn = connectionPool.get(connectionName);

        try {
            if (conn != null && !conn.isClosed()) {
                conn.close();
                connectionPool.remove(connectionName);
                logger.info("Named connection closed: {}", connectionName);
            }
        } catch (SQLException e) {
            logger.error("Error closing named connection", e);
        }
    }

    /**
     * Closes all connections in pool.
     */
    public static void closeAllConnections() {
        logger.info("Closing all connections");
        closeConnection();

        for (String connectionName : connectionPool.keySet()) {
            closeNamedConnection(connectionName);
        }
    }

    /**
     * Verifies data in database.
     *
     * @param query Query to execute
     * @param expectedValue Expected value
     * @return true if data matches
     */
    public static boolean verifyData(String query, Object expectedValue) {
        logger.info("Verifying data in database");

        try {
            Object actualValue = getSingleValue(query);
            boolean matches = expectedValue.equals(actualValue);

            if (matches) {
                logger.info("Data verification PASSED");
            } else {
                logger.warn("Data verification FAILED. Expected: {}, Actual: {}", expectedValue, actualValue);
            }

            return matches;
        } catch (Exception e) {
            logger.error("Error verifying data", e);
            return false;
        }
    }
}
