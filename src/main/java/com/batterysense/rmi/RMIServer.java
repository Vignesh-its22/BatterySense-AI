
package com.batterysense.rmi;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.concurrent.CountDownLatch;

public class RMIServer {

    public static void main(String[] args) {

        try {
            SensorService service = new SensorServiceImpl();

            Registry registry = LocateRegistry.createRegistry(1099);

            registry.rebind("BatterySenseService", service);

            System.out.println("====================================");
            System.out.println("   BATTERYSENSE AI RMI SERVER");
            System.out.println("====================================");
            System.out.println("RMI Server started successfully!");
            System.out.println("Port: 1099");
            System.out.println("Service: BatterySenseService");
            System.out.println("Waiting for client requests...");

            // Keep the server running continuously
            new CountDownLatch(1).await();

        } catch (Exception e) {
            System.out.println("RMI Server Error!");
            e.printStackTrace();
        }
    }
}
