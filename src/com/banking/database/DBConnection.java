package com.banking.database;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DBConnection {

    public static Connection getConnection() throws SQLException {
        Properties props = new Properties();

        try (FileInputStream in = new FileInputStream("resources/db.properties")) {
            props.load(in);
        } catch (IOException e) {
            throw new SQLException("Could not read resources/db.properties", e);
        }

        return DriverManager.getConnection(
                props.getProperty("db.url"),
                props.getProperty("db.user"),
                props.getProperty("db.password"));
    }
}