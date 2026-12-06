
package com.batterysense.sensor;

import com.fazecast.jSerialComm.SerialPort;
import com.batterysense.model.SensorData;

import java.io.BufferedReader;
import java.io.InputStreamReader;

public class ESP32SerialReader implements AutoCloseable {

    private final SerialPort port;
    private BufferedReader reader;

    public ESP32SerialReader(String portName, int baudRate) {

        port = SerialPort.getCommPort(portName);

        port.setBaudRate(baudRate);
        port.setNumDataBits(8);
        port.setNumStopBits(SerialPort.ONE_STOP_BIT);
        port.setParity(SerialPort.NO_PARITY);

        port.setComPortTimeouts(
            SerialPort.TIMEOUT_READ_SEMI_BLOCKING,
            3000,
            0
        );
    }

    public boolean connect() {

        if (!port.openPort()) {
            System.out.println("Cannot open ESP32 serial port!");
            return false;
        }

        try {
            reader = new BufferedReader(
                new InputStreamReader(port.getInputStream())
            );

            System.out.println("ESP32 Connected Successfully!");
            System.out.println("Port: " + port.getSystemPortName());

            // Allow ESP32 to restart after serial connection
            Thread.sleep(3000);

            return true;

        } catch (Exception e) {
            System.out.println("Connection Error: " + e.getMessage());
            close();
            return false;
        }
    }

    public SensorData readNextSensorData() {

        if (reader == null) {
            return null;
        }

        try {
            String line;

            while ((line = reader.readLine()) != null) {

                line = line.trim();

                if (!line.startsWith("DATA,")) {
                    System.out.println("ESP32: " + line);
                    continue;
                }
             // Ignore ESP32 CSV header row
                if (line.startsWith("DATA,Voltage,")) {
                    System.out.println("ESP32 CSV header detected and skipped.");
                    continue;
                }

                String[] values = line.split(",");

                if (values.length != 6) {
                    System.out.println("Invalid ESP32 data: " + line);
                    continue;
                }

                try {
                    double voltage =
                        Double.parseDouble(values[1].trim());

                    double current =
                        Double.parseDouble(values[2].trim());

                    // Power is calculated by SensorData
                    double temperature =
                        Double.parseDouble(values[4].trim());

                    if (!Double.isFinite(voltage)
                            || !Double.isFinite(current)
                            || !Double.isFinite(temperature)) {
                        System.out.println("Invalid sensor values.");
                        continue;
                    }

                    return new SensorData(
                        voltage,
                        current,
                        temperature
                    );

                } catch (NumberFormatException e) {
                    System.out.println("Invalid numeric data: " + line);
                }
            }

        } catch (com.fazecast.jSerialComm.SerialPortTimeoutException e) {
            // No new reading yet; caller can try again.

        } catch (Exception e) {
            System.out.println("Serial Reading Error: " + e.getMessage());
        }

        return null;
    }

    @Override
    public void close() {

        if (port.isOpen()) {
            port.closePort();
            System.out.println("ESP32 Serial Port Closed.");
        }
    }
}
