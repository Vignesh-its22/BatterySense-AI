
package com.batterysense.ai;

public class WekaTest {

    public static void main(String[] args) {

        try {

            WekaPowerClassifier model =
                    new WekaPowerClassifier();

            System.out.println("====================================");
            System.out.println("  BATTERYSENSE AI - WEKA TEST");
            System.out.println("====================================");

            model.trainModel();

            // Test different sensor readings
            double[][] testReadings = {
                {5.0, 1.2, 6.0, 30.0},
                {5.0, 1.8, 9.0, 35.0},
                {5.0, 0.1, 0.5, 25.0},
                {5.0, 0.8, 4.0, 42.0}
            };

            String[] testNames = {
                "Normal Reading",
                "High Power Reading",
                "Low Power Reading",
                "High Temperature Reading"
            };

            System.out.println("\n===== ML PREDICTION RESULTS =====");

            for (int i = 0; i < testReadings.length; i++) {

                double voltage = testReadings[i][0];
                double current = testReadings[i][1];
                double power = testReadings[i][2];
                double temperature = testReadings[i][3];

                String prediction = model.predict(
                        voltage,
                        current,
                        power,
                        temperature
                );

                System.out.println("\n" + testNames[i]);

                System.out.println("Voltage     : " + voltage + " V");
                System.out.println("Current     : " + current + " A");
                System.out.println("Power       : " + power + " W");
                System.out.println("Temperature : " + temperature + " C");

                System.out.println("WEKA Prediction: " + prediction);
            }

            System.out.println("\n====================================");
            System.out.println("       WEKA TEST COMPLETED");
            System.out.println("====================================");

        } catch (Exception e) {

            System.out.println("WEKA Test Error!");
            e.printStackTrace();

        }
    }
}
