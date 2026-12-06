
package com.batterysense.datastructure;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

import com.batterysense.model.SensorData;

public class SensorDataManager {

    private final List<SensorData> readings = new ArrayList<>();
    private final Queue<String> alertQueue = new LinkedList<>();

    public synchronized void addReading(SensorData data) {
        readings.add(data);
    }

    public synchronized void addAlert(String alert) {
        alertQueue.offer(alert);
    }

    public synchronized List<SensorData> getReadings() {
        return new ArrayList<>(readings);
    }

    public synchronized String getNextAlert() {
        return alertQueue.poll();
    }

    public synchronized int getReadingCount() {
        return readings.size();
    }

    public synchronized int getAlertCount() {
        return alertQueue.size();
    }

    public synchronized void clearAlerts() {
        alertQueue.clear();
    }

    public synchronized void displaySummary() {
        System.out.println("\n===== SENSOR DATA SUMMARY =====");
        System.out.println("Total Readings: " + readings.size());
        System.out.println("Pending Alerts: " + alertQueue.size());
    }
}
