package com.example.entity;




import java.time.LocalDateTime;

public class LocationPing {

    private int pingID;
    private int driverID;
    private double latitude;
    private double longitude;
    private LocalDateTime recordedAt;

    // Default constructor
    public LocationPing() {
    }

    // Parameterized constructor
    public LocationPing(int pingID, int driverID,
                        double latitude, double longitude,
                        LocalDateTime recordedAt) {
        this.pingID = pingID;
        this.driverID = driverID;
        setLatitude(latitude);
        setLongitude(longitude);
        this.recordedAt = recordedAt;
    }

    public int getPingID() {
        return pingID;
    }

    public void setPingID(int pingID) {
        this.pingID = pingID;
    }

    public int getDriverID() {
        return driverID;
    }

    public void setDriverID(int driverID) {
        this.driverID = driverID;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        if (latitude < -90 || latitude > 90) {
            throw new IllegalArgumentException("Invalid latitude");
        }
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        if (longitude < -180 || longitude > 180) {
            throw new IllegalArgumentException("Invalid longitude");
        }
        this.longitude = longitude;
    }

    public LocalDateTime getRecordedAt() {
        return recordedAt;
    }

    public void setRecordedAt(LocalDateTime recordedAt) {
        this.recordedAt = recordedAt;
    }
}

