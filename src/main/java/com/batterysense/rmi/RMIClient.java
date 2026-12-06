
package com.batterysense.rmi;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.Scanner;

public class RMIClient {

    public static void main(String[] args) {

        try {
            Registry registry = LocateRegistry.getRegistry("localhost", 1099);

            SensorService service = (SensorService) registry.lookup("BatterySenseService");

            Scanner scanner = new Scanner(System.in);

            System.out.println("====================================");
            System.out.println("   BATTERYSENSE AI RMI CLIENT");
            System.out.println("====================================");

            System.out.print("Enter Voltage (V): ");
            double voltage = scanner.nextDouble();

            System.out.print("Enter Current (A): ");
            double current = scanner.nextDouble();

            System.out.print("Enter Temperature (C): ");
            double temperature = scanner.nextDouble();

            String result = service.analyzeSensorReading(
                    voltage, current, temperature
            );

            System.out.println("\nRMI Server Response: " + result);

            scanner.close();

        } catch (Exception e) {
            System.out.println("RMI Client Error!");
            e.printStackTrace();
        }
    }
}
