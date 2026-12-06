
package com.batterysense.ai;

import weka.classifiers.trees.J48;
import weka.core.Attribute;
import weka.core.DenseInstance;
import weka.core.Instances;

import java.util.ArrayList;

public class WekaPowerClassifier {

    private J48 classifier;
    private Instances trainingData;

    public void trainModel() throws Exception {

        ArrayList<Attribute> attributes = new ArrayList<>();

        attributes.add(new Attribute("voltage"));
        attributes.add(new Attribute("current"));
        attributes.add(new Attribute("power"));
        attributes.add(new Attribute("temperature"));

        ArrayList<String> classValues = new ArrayList<>();

        classValues.add("NORMAL");
        classValues.add("HIGH_POWER");
        classValues.add("LOW_POWER");
        classValues.add("TEMPERATURE_ALERT");

        attributes.add(new Attribute("status", classValues));

        trainingData = new Instances(
                "BatterySenseTrainingData",
                attributes,
                0
        );

        trainingData.setClassIndex(
                trainingData.numAttributes() - 1
        );

        // NORMAL readings
        addTrainingRecord(5.0, 0.5, 2.5, 28, "NORMAL");
        addTrainingRecord(5.0, 1.0, 5.0, 30, "NORMAL");
        addTrainingRecord(5.0, 1.2, 6.0, 30, "NORMAL");
        addTrainingRecord(5.0, 1.3, 6.5, 32, "NORMAL");
        addTrainingRecord(5.0, 1.4, 7.0, 35, "NORMAL");

        // HIGH POWER readings
        addTrainingRecord(5.0, 1.5, 7.5, 30, "HIGH_POWER");
        addTrainingRecord(5.0, 1.6, 8.0, 32, "HIGH_POWER");
        addTrainingRecord(5.0, 1.8, 9.0, 35, "HIGH_POWER");
        addTrainingRecord(5.0, 2.0, 10.0, 38, "HIGH_POWER");

        // LOW POWER readings
        addTrainingRecord(5.0, 0.1, 0.5, 25, "LOW_POWER");
        addTrainingRecord(5.0, 0.15, 0.75, 28, "LOW_POWER");
        addTrainingRecord(5.0, 0.19, 0.95, 30, "LOW_POWER");

        // TEMPERATURE ALERT readings
        addTrainingRecord(5.0, 0.5, 2.5, 40, "TEMPERATURE_ALERT");
        addTrainingRecord(5.0, 0.8, 4.0, 42, "TEMPERATURE_ALERT");
        addTrainingRecord(5.0, 1.0, 5.0, 43, "TEMPERATURE_ALERT");
        addTrainingRecord(5.0, 1.5, 7.5, 45, "TEMPERATURE_ALERT");

        classifier = new J48();
        classifier.buildClassifier(trainingData);

        System.out.println("WEKA model trained successfully!");
        System.out.println("Training records: "
                + trainingData.numInstances());

        System.out.println("\nDecision Tree Model:");
        System.out.println(classifier);
    }

    private void addTrainingRecord(
            double voltage,
            double current,
            double power,
            double temperature,
            String status) {

        double[] values = new double[5];

        values[0] = voltage;
        values[1] = current;
        values[2] = power;
        values[3] = temperature;

        values[4] = trainingData.classAttribute()
                .indexOfValue(status);

        trainingData.add(new DenseInstance(1.0, values));
    }

    public String predict(
            double voltage,
            double current,
            double power,
            double temperature) throws Exception {

        if (classifier == null) {
            throw new IllegalStateException(
                    "Train the WEKA model before prediction."
            );
        }

        DenseInstance instance =
                new DenseInstance(trainingData.numAttributes());

        instance.setDataset(trainingData);

        instance.setValue(0, voltage);
        instance.setValue(1, current);
        instance.setValue(2, power);
        instance.setValue(3, temperature);

        instance.setMissing(4);

        double prediction =
                classifier.classifyInstance(instance);

        return trainingData.classAttribute()
                .value((int) prediction);
    }
}
