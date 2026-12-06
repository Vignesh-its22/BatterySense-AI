package com.batterysense.sensor;

import com.batterysense.model.SensorData;
import java.util.Random;

public class SensorSimulator {

    private final Random random = new Random();

    public SensorData generateReading() {

        double voltage = 4.8 + random.nextDouble() * 0.4;
        double current = 0.3 + random.nextDouble() * 1.2;
        double temperature = 25 + random.nextDouble() * 15;

        return new SensorData(
            voltage,
            current,
            temperature
        );
    }
}
