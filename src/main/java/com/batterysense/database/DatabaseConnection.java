
package com.batterysense.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/batterysense_db";

    public static Connection getConnection() {

        String url = System.getenv("BATTERYSENSE_DB_URL");
        if (url == null || url.isBlank()) {
            url = DEFAULT_URL;
        }

        String user = System.getenv("BATTERYSENSE_DB_USER");
        String password = System.getenv("BATTERYSENSE_DB_PASSWORD");

        if (user == null || user.isBlank() || password == null) {
            System.out.println(
                    "MySQL credentials not configured! Set BATTERYSENSE_DB_USER and BATTERYSENSE_DB_PASSWORD environment variables."
            );
            return null;
        }

        try {
            Connection connection = DriverManager.getConnection(
                    url, user, password
            );

            System.out.println("MySQL connection successful!");

            return connection;

        } catch (SQLException e) {

            System.out.println("MySQL connection failed!");
            System.out.println(e.getMessage());

            return null;
        }
    }
}
