package com.qaframework.utils;

import com.qaframework.config.ConfigReader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * DatabaseUtil — JDBC utility for SQL-level test validation.
 * Supports SELECT queries, DML execution, and row-level assertions.
 *
 * Usage:
 *   DatabaseUtil db = new DatabaseUtil();
 *   List<Map<String, Object>> rows = db.executeQuery("SELECT * FROM users WHERE email = ?", "test@test.com");
 *   db.close();
 */
public class DatabaseUtil {

    private static final Logger log = LogManager.getLogger(DatabaseUtil.class);
    private static final ConfigReader config = ConfigReader.getInstance();

    private Connection connection;

    public DatabaseUtil() {
        connect();
    }

    private void connect() {
        try {
            Class.forName(config.getDbDriver());
            connection = DriverManager.getConnection(
                    config.getDbUrl(),
                    config.getDbUsername(),
                    config.getDbPassword()
            );
            log.info("Database connection established: {}", config.getDbUrl());
        } catch (ClassNotFoundException e) {
            log.error("JDBC driver not found: {}", e.getMessage());
            throw new RuntimeException("JDBC driver class not found", e);
        } catch (SQLException e) {
            log.error("DB connection failed: {}", e.getMessage());
            throw new RuntimeException("Cannot connect to database", e);
        }
    }

    /**
     * Executes a SELECT query with optional parameters.
     *
     * @param sql    query string, use ? for params
     * @param params parameters to bind
     * @return list of rows as column-name -> value maps
     */
    public List<Map<String, Object>> executeQuery(String sql, Object... params) {
        List<Map<String, Object>> results = new ArrayList<>();
        log.info("Executing SQL: {} | params: {}", sql, params);

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                stmt.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = stmt.executeQuery()) {
                ResultSetMetaData meta = rs.getMetaData();
                int colCount = meta.getColumnCount();
                while (rs.next()) {
                    Map<String, Object> row = new HashMap<>();
                    for (int i = 1; i <= colCount; i++) {
                        row.put(meta.getColumnLabel(i), rs.getObject(i));
                    }
                    results.add(row);
                }
            }
        } catch (SQLException e) {
            log.error("Query execution failed: {}", e.getMessage());
            throw new RuntimeException("SQL execution error", e);
        }
        log.info("Query returned {} row(s)", results.size());
        return results;
    }

    /**
     * Executes INSERT / UPDATE / DELETE. Returns affected row count.
     */
    public int executeUpdate(String sql, Object... params) {
        log.info("Executing DML: {} | params: {}", sql, params);
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                stmt.setObject(i + 1, params[i]);
            }
            int affected = stmt.executeUpdate();
            log.info("Rows affected: {}", affected);
            return affected;
        } catch (SQLException e) {
            log.error("DML execution failed: {}", e.getMessage());
            throw new RuntimeException("SQL update error", e);
        }
    }

    /**
     * Returns the count of rows matching a query.
     */
    public int getRowCount(String tableName, String whereClause, Object... params) {
        String sql = "SELECT COUNT(*) FROM " + tableName +
                (whereClause != null && !whereClause.isEmpty() ? " WHERE " + whereClause : "");
        List<Map<String, Object>> result = executeQuery(sql, params);
        if (!result.isEmpty()) {
            return ((Number) result.get(0).values().iterator().next()).intValue();
        }
        return 0;
    }

    /**
     * Checks whether a record exists in the given table.
     */
    public boolean recordExists(String tableName, String whereClause, Object... params) {
        return getRowCount(tableName, whereClause, params) > 0;
    }

    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                log.info("Database connection closed.");
            }
        } catch (SQLException e) {
            log.warn("Error closing DB connection: {}", e.getMessage());
        }
    }
}
