
package com.batterysense.ai;

import com.batterysense.model.SensorData;

public class PowerAnalyzer {

    // Illustrative monitoring thresholds.
    // These are not certified battery safety limits.
    private static final double HIGH_POWER_THRESHOLD = 7.0;
    private static final double LOW_POWER_THRESHOLD = 1.0;
    private static final double HIGH_TEMPERATURE_THRESHOLD = 40.0;

    public String analyzePower(SensorData data) {

        if (data == null) {
            return "INVALID DATA";
        }

        double power = data.getPower();
        double temperature = data.getTemperature();

        if (!Double.isFinite(power)
                || !Double.isFinite(temperature)
                || power < 0) {
            return "INVALID DATA";
        }

        if (temperature >= HIGH_TEMPERATURE_THRESHOLD) {
            return "TEMPERATURE ALERT";
        }

        if (power > HIGH_POWER_THRESHOLD) {
            return "HIGH POWER";
        }

        if (power < LOW_POWER_THRESHOLD) {
            return "LOW POWER";
        }

        return "NORMAL";
    }
}
