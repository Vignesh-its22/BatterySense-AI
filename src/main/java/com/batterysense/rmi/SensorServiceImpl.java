
package com.batterysense.rmi;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

import com.batterysense.ai.PowerAnalyzer;
import com.batterysense.model.SensorData;

public class SensorServiceImpl
        extends UnicastRemoteObject
        implements SensorService {

    private final PowerAnalyzer analyzer;

    public SensorServiceImpl() throws RemoteException {
        super();
        analyzer = new PowerAnalyzer();
    }

    @Override
    public String analyzeSensorReading(
            double voltage,
            double current,
            double temperature) throws RemoteException {

        SensorData data =
                new SensorData(voltage, current, temperature);

        return analyzer.analyzePower(data);
    }
}
