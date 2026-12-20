package com.example.entity;




public class Vehicle {

    private int vehicleID;
    private String plateNumber;
    private String model;

    // Default constructor
    public Vehicle() {
    }

    // Parameterized constructor
    public Vehicle(int vehicleID, String plateNumber,
                   String model) {
        this.vehicleID = vehicleID;
        this.plateNumber = plateNumber;
        this.model = model;
    }

    public int getVehicleID() {
        return vehicleID;
    }

    public void setVehicleID(int vehicleID) {
        this.vehicleID = vehicleID;
    }

    public String getPlateNumber() {
        return plateNumber;
    }

    public void setPlateNumber(String plateNumber) {
        this.plateNumber = plateNumber;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }
}

