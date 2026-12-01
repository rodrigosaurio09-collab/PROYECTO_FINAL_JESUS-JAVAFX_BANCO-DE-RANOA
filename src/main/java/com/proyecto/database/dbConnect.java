package com.proyecto.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class dbConnect {

    private static final String URL = setting("DB_URL", "db.url",
            "jdbc:mysql://localhost:3306/Sistema_Bancario3");
    private static final String USER = setting("DB_USER", "db.user", "root");
    private static final String PASSWORD = setting("DB_PASSWORD", "db.password", "");

    private dbConnect() {
    }

    private static String setting(String environmentVariable, String systemProperty, String defaultValue) {
        String value = System.getProperty(systemProperty);
        if (value == null || value.isBlank()) {
            value = System.getenv(environmentVariable);
        }
        return value == null || value.isBlank() ? defaultValue : value;
    }

    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
