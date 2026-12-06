
package com.batterysense.database;

import com.batterysense.model.SensorData;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class SensorRepository {

    public void saveReading(SensorData data, String status) {

        String sql = "INSERT INTO sensor_readings "
                + "(voltage, current_value, power, temperature, reading_status) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection connection =
                     DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setDouble(1, data.getVoltage());
            statement.setDouble(2, data.getCurrent());
            statement.setDouble(3, data.getPower());
            statement.setDouble(4, data.getTemperature());
            statement.setString(5, status);

            statement.executeUpdate();

            System.out.println("Reading saved to MySQL!");

        } catch (SQLException e) {
            System.out.println("Database save failed: "
                    + e.getMessage());
        }
    }
}
