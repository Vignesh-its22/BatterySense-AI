
package com.batterysense.database;

import java.sql.Connection;

public class DatabaseTest {

    public static void main(String[] args) {

        Connection connection =
                DatabaseConnection.getConnection();

        if (connection != null) {

            System.out.println(
                    "BatterySense AI database is ready!"
            );

            try {
                connection.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
