package com.mycompany.smarthospitalmanagmentsystem.domain.clinical;

import java.io.Serializable;

public class VitalSigns implements Serializable {

    private static final long serialVersionUID = 1L;

    private final double temperatureCelsius;
    private final int systolicPressure;
    private final int diastolicPressure;
    private final int heartRate;
    private final int respiratoryRate;
    private final double oxygenSaturation;
    private final double weightKg;
    private final double heightCm;

    public VitalSigns(
            double temperatureCelsius,
            int systolicPressure,
            int diastolicPressure,
            int heartRate,
            int respiratoryRate,
            double oxygenSaturation,
            double weightKg,
            double heightCm) {

        validate(temperatureCelsius, systolicPressure,
                diastolicPressure, heartRate, respiratoryRate,
                oxygenSaturation, weightKg, heightCm);

        this.temperatureCelsius = temperatureCelsius;
        this.systolicPressure = systolicPressure;
        this.diastolicPressure = diastolicPressure;
        this.heartRate = heartRate;
        this.respiratoryRate = respiratoryRate;
        this.oxygenSaturation = oxygenSaturation;
        this.weightKg = weightKg;
        this.heightCm = heightCm;
    }

    private void validate(
            double temperature,
            int systolic,
            int diastolic,
            int heartRate,
            int respiratoryRate,
            double oxygen,
            double weight,
            double height) {

        if (!Double.isFinite(temperature) || temperature < 25 || temperature > 45)
            throw new IllegalArgumentException("Invalid temperature.");

        if (systolic <= 0 || diastolic <= 0 || systolic <= diastolic)
            throw new IllegalArgumentException("Invalid blood pressure.");

        if (heartRate <= 0 || respiratoryRate <= 0)
            throw new IllegalArgumentException("Heart rate and respiratory rate must be positive.");

        if (!Double.isFinite(oxygen) || oxygen < 0 || oxygen > 100)
            throw new IllegalArgumentException("Invalid oxygen saturation.");

        if (!Double.isFinite(weight) || weight <= 0)
            throw new IllegalArgumentException("Invalid weight.");

        if (!Double.isFinite(height) || height <= 0)
            throw new IllegalArgumentException("Invalid height.");
    }

    public double getTemperatureCelsius() {
        return temperatureCelsius;
    }

    public int getSystolicPressure() {
        return systolicPressure;
    }

    public int getDiastolicPressure() {
        return diastolicPressure;
    }

    public int getHeartRate() {
        return heartRate;
    }

    public int getRespiratoryRate() {
        return respiratoryRate;
    }

    public double getOxygenSaturation() {
        return oxygenSaturation;
    }

    public double getWeightKg() {
        return weightKg;
    }

    public double getHeightCm() {
        return heightCm;
    }
}
