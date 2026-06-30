package com.hms.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import com.hms.util.CustomExceptions.DatabaseException;

public class DBConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/hms_db";
    private static final String USER = "root";
    private static final String PASSWORD = "manav";

    static {
        try {
            // Load the MySQL JDBC Driver
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("MySQL JDBC Driver not found. Check classpath.", e);
        }
    }

    public static Connection getConnection() {
        try {
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to connect to the database: " + URL, e);
        }
    }
}
