package com.proyecto.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class dbConnect {

    private static final String URL = "jdbc:mysql://localhost:3306/Sistema_Bancario3";
    private static final String USER = "root";
    private static final String PASSWORD = "0920";

    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}