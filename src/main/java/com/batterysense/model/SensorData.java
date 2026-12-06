
package com.batterysense.model;

import java.time.LocalDateTime;

public class SensorData {

    private double voltage;
    private double current;
    private double power;
    private double temperature;
    private LocalDateTime timestamp;

    public SensorData(double voltage, double current,
                      double temperature) {

        this.voltage = voltage;
        this.current = current;
        this.power = voltage * current;
        this.temperature = temperature;
        this.timestamp = LocalDateTime.now();
    }

    public double getVoltage() {
        return voltage;
    }

    public double getCurrent() {
        return current;
    }

    public double getPower() {
        return power;
    }

    public double getTemperature() {
        return temperature;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }
}
