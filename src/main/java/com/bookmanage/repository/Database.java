package com.bookmanage.repository;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class Database {

    static {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }

    private Database() {
    }

    public static Connection getConnection() throws SQLException {
        String url = System.getProperty("DB_URL");
        if (url == null) {
            url = System.getenv("DB_URL");
        }
        return DriverManager.getConnection(
                url == null || url.isBlank() ? "jdbc:sqlite:bookmanage.db" : url);
    }

    private static String setting(String name, String defaultValue) {
        String value = System.getProperty(name);
        if (value == null) {
            value = System.getenv(name);
        }
        return value == null || value.isBlank() ? defaultValue : value;
    }
}
