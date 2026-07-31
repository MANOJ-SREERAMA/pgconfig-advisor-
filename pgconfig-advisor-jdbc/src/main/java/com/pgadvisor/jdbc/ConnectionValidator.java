package com.pgadvisor.jdbc;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class ConnectionValidator {
    public boolean isValid(Connection connection) throws SQLException {
        return connection != null && connection.isValid(5);
    }

    public boolean testConnection(String jdbcUrl, Properties properties) throws SQLException {
        try (Connection connection = DriverManager.getConnection(jdbcUrl, properties)) {
            return isValid(connection);
        }
    }
}
