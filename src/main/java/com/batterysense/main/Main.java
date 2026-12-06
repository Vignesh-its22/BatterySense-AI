
package com.batterysense.main;

import com.batterysense.model.SensorData;
import com.batterysense.sensor.ESP32SerialReader;
import com.batterysense.ai.PowerAnalyzer;
import com.batterysense.ai.WekaPowerClassifier;
import com.batterysense.database.SensorRepository;
import com.batterysense.datastructure.SensorDataManager;
import com.batterysense.dashboard.BatterySenseDashboard;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class Main {

    private static final String SERIAL_PORT = "COM9";
    private static final int BAUD_RATE = 115200;

    private static final PowerAnalyzer analyzer = new PowerAnalyzer();
    private static final SensorRepository repository = new SensorRepository();
    private static final SensorDataManager dataManager = new SensorDataManager();
    private static final WekaPowerClassifier wekaModel = new WekaPowerClassifier();

    private static BatterySenseDashboard dashboard;

    private static volatile boolean running = false;
    private static volatile Thread monitoringThread;

    private static int readingNumber = 1;
    private static String lastAlertKey = "";

    private static final DateTimeFormatter formatter =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    public static void main(String[] args) {

        System.out.println("========================================");
        System.out.println("       BATTERYSENSE AI INITIALIZATION");
        System.out.println("========================================");

        // Train WEKA once
        try {
            wekaModel.trainModel();

            System.out.println("WEKA Model Training Successful!");

        } catch (Exception e) {
            System.out.println("WEKA Model Training Failed!");
            e.printStackTrace();
            return;
        }

        // Create dashboard
        SwingUtilities.invokeLater(() -> {

            dashboard = new BatterySenseDashboard();

            dashboard.setControlActions(
                    Main::startMonitoring,
                    Main::stopMonitoring,
                    Main::exportCSV,
                    Main::clearAlerts
            );

            dashboard.setVisible(true);
        });
    }

    // START button action
    private static synchronized void startMonitoring() {

        if (monitoringThread != null
                && monitoringThread.isAlive()) {

            System.out.println("Monitoring is already running.");
            return;
        }

        running = true;

        dashboard.setMonitoringState(true);

        monitoringThread = new Thread(
                Main::monitorESP32,
                "BatterySense-Monitoring-Thread"
        );

        monitoringThread.start();

        System.out.println("Monitoring Started.");
    }

    // STOP button action
    private static void stopMonitoring() {

        running = false;

        dashboard.setMonitoringState(false);

        System.out.println("Stopping monitoring...");

        // The serial read uses a timeout, so the worker exits
        // after the current read operation completes.
    }

    // Physical ESP32 monitoring
    private static void monitorESP32() {

        try (ESP32SerialReader serialReader =
                     new ESP32SerialReader(SERIAL_PORT, BAUD_RATE)) {

            if (!serialReader.connect()) {

                System.out.println("ESP32 connection failed.");
                return;
            }

            System.out.println("ESP32 Connected Successfully.");

            while (running) {

                SensorData data =
                        serialReader.readNextSensorData();

                if (!running) {
                    break;
                }

                if (data == null) {
                    continue;
                }

                processSensorReading(data);
            }

        } catch (Exception e) {

            System.out.println("Hardware Monitoring Error!");
            e.printStackTrace();

        } finally {

            running = false;

            synchronized (Main.class) {
                monitoringThread = null;
            }

            if (dashboard != null) {
                dashboard.setMonitoringState(false);
            }

            System.out.println("ESP32 Monitoring Stopped.");
        }
    }

    // Process one actual sensor reading
    private static void processSensorReading(SensorData data) {

        // Rule-based analysis
        String ruleStatus = analyzer.analyzePower(data);

        // WEKA prediction
        String wekaStatus;

        try {

            wekaStatus = wekaModel.predict(
                    data.getVoltage(),
                    data.getCurrent(),
                    data.getPower(),
                    data.getTemperature()
            );

        } catch (Exception e) {

            System.out.println("WEKA Prediction Error!");
            e.printStackTrace();

            wekaStatus = "PREDICTION_ERROR";
        }

        // Store reading
        dataManager.addReading(data);

        // Final status
        String finalStatus = ruleStatus;

        if ("NORMAL".equals(ruleStatus)
                && !"NORMAL".equals(wekaStatus)
                && !"PREDICTION_ERROR".equals(wekaStatus)) {

            finalStatus = wekaStatus;
        }

        // Abnormal reading detection
        boolean abnormal =
                !"NORMAL".equals(ruleStatus)
                || (!"NORMAL".equals(wekaStatus)
                && !"PREDICTION_ERROR".equals(wekaStatus));


if (abnormal) {

    String currentAlertKey = ruleStatus + "|" + wekaStatus;

    if (!currentAlertKey.equals(lastAlertKey)) {

        String alert = "Reading " + readingNumber
                + ": Rule-Based=" + ruleStatus
                + ", WEKA=" + wekaStatus;

        dataManager.addAlert(alert);

        System.out.println("\n*** NEW ALERT ***");
        System.out.println(alert);

        lastAlertKey = currentAlertKey;
    }

} else {

    lastAlertKey = "";
}

        // Save to MySQL
        repository.saveReading(data, finalStatus);

        // Console output
        System.out.println("\n========================================");
        System.out.println("Reading Number: " + readingNumber);
        System.out.println("========================================");

        System.out.println(
                "Timestamp   : "
                        + data.getTimestamp().format(formatter)
        );

        System.out.printf(
                "Voltage     : %.2f V%n",
                data.getVoltage()
        );

        System.out.printf(
                "Current     : %.5f A%n",
                data.getCurrent()
        );

        System.out.printf(
                "Power       : %.3f W%n",
                data.getPower()
        );

        System.out.printf(
                "Temperature : %.2f C%n",
                data.getTemperature()
        );

        System.out.println("Rule Status : " + ruleStatus);
        System.out.println("WEKA Status : " + wekaStatus);
        System.out.println("Final Status: " + finalStatus);

        // Update dashboard
        dashboard.updateReadings(
                data.getVoltage(),
                data.getCurrent(),
                data.getPower(),
                data.getTemperature(),
                ruleStatus,
                wekaStatus,
                finalStatus,
                dataManager.getReadingCount(),
                dataManager.getAlertCount()
        );

        readingNumber++;
    }

    // Export sensor readings to CSV
    private static void exportCSV() {

        JFileChooser chooser = new JFileChooser();

        chooser.setDialogTitle("Save BatterySense AI Sensor Readings");

        chooser.setSelectedFile(
                new File("BatterySenseAI_Readings.csv")
        );

        chooser.setFileFilter(
                new FileNameExtensionFilter(
                        "CSV Files (*.csv)", "csv"
                )
        );

        int result = chooser.showSaveDialog(dashboard);

        if (result != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();

        if (!file.getName().toLowerCase().endsWith(".csv")) {
            file = new File(file.getAbsolutePath() + ".csv");
        }

        List<SensorData> readings = dataManager.getReadings();

        try (BufferedWriter writer =
                     new BufferedWriter(new FileWriter(file))) {

            writer.write(
                    "Timestamp,Voltage,Current,Power,Temperature"
            );

            writer.newLine();

            for (SensorData data : readings) {

                writer.write(
                        data.getTimestamp().format(formatter)
                                + ","
                                + data.getVoltage()
                                + ","
                                + data.getCurrent()
                                + ","
                                + data.getPower()
                                + ","
                                + data.getTemperature()
                );

                writer.newLine();
            }

            JOptionPane.showMessageDialog(
                    dashboard,
                    readings.size() + " sensor readings exported successfully.\n"
                            + file.getAbsolutePath(),
                    "CSV Export Successful",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    dashboard,
                    "CSV Export Failed: " + e.getMessage(),
                    "Export Error",
                    JOptionPane.ERROR_MESSAGE
            );

            e.printStackTrace();
        }
    }

    // Clear alerts
    private static void clearAlerts() {

        dataManager.clearAlerts();

        dashboard.clearAlertsDisplay();

        dashboard.updateAlertCount(0);

        System.out.println("Alert queue cleared.");
    }
}
