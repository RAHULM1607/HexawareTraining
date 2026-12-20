package com.example.entity;



public class Driver {

    private int driverID;
    private String firstName;
    private String lastName;
    private int vehicleID;
    private String status;

    // Default constructor
    public Driver() {
    }

    // Parameterized constructor
    public Driver(int driverID, String firstName,
                  String lastName, int vehicleID,
                  String status) {
        this.driverID = driverID;
        this.firstName = firstName;
        this.lastName = lastName;
        this.vehicleID = vehicleID;
        this.status = status;
    }

    public int getDriverID() {
        return driverID;
    }

    public void setDriverID(int driverID) {
        this.driverID = driverID;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public int getVehicleID() {
        return vehicleID;
    }

    public void setVehicleID(int vehicleID) {
        this.vehicleID = vehicleID;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
    private String zone;

    public String getZone() {
        return zone;
    }

    public void setZone(String zone) {
        this.zone = zone;
    }
}

