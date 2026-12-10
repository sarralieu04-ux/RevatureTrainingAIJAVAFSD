package com.banking.database;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DBConnection {

    private static final String PROPERTIES_FILE = "db.properties";

    private DBConnection() {
    }

    public static Connection getConnection() throws SQLException {
        Properties props = new Properties();

        try (InputStream in = DBConnection.class.getClassLoader().getResourceAsStream(PROPERTIES_FILE)) {
            if (in == null) {
                throw new SQLException("Could not find " + PROPERTIES_FILE + " on the classpath.");
            }
            props.load(in);
        } catch (IOException e) {
            throw new SQLException("Could not read " + PROPERTIES_FILE, e);
        }

        return DriverManager.getConnection(
                props.getProperty("db.url"),
                props.getProperty("db.user"),
                props.getProperty("db.password"));
    }
}