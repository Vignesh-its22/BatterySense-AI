
package com.batterysense.rmi;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface SensorService extends Remote {

    String analyzeSensorReading(
            double voltage,
            double current,
            double temperature
    ) throws RemoteException;
}
