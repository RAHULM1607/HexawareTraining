package com.example.entity;




import java.time.LocalDateTime;

import com.example.strategy.SurgeFareStrategy;
import com.example.strategy.FareStrategy;

public class Trip {

    private int tripID;
    private int riderID;
    private int driverID;
    private LocalDateTime requestedAt;
    private LocalDateTime matchedAt;
    private String status;
    private double fare;

    // Runtime pricing strategy (not a database column)
    private FareStrategy fareStrategy;

    // Default constructor
    public Trip() {
    }

    // Parameterized constructor
    public Trip(int tripID, int riderID, int driverID,
                LocalDateTime requestedAt,
                LocalDateTime matchedAt,
                String status, double fare) {

        this.tripID = tripID;
        this.riderID = riderID;
        this.driverID = driverID;
        this.requestedAt = requestedAt;
        this.matchedAt = matchedAt;
        this.status = status;
        setFare(fare);
    }

    public int getTripID() {
        return tripID;
    }

    public void setTripID(int tripID) {
        this.tripID = tripID;
    }

    public int getRiderID() {
        return riderID;
    }

    public void setRiderID(int riderID) {
        this.riderID = riderID;
    }

    public int getDriverID() {
        return driverID;
    }

    public void setDriverID(int driverID) {
        this.driverID = driverID;
    }

    public LocalDateTime getRequestedAt() {
        return requestedAt;
    }

    public void setRequestedAt(LocalDateTime requestedAt) {
        this.requestedAt = requestedAt;
    }

    public LocalDateTime getMatchedAt() {
        return matchedAt;
    }

    public void setMatchedAt(LocalDateTime matchedAt) {
        this.matchedAt = matchedAt;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public double getFare() {
        return fare;
    }

    public void setFare(double fare) {
        if (fare < 0) {
            throw new IllegalArgumentException("Fare cannot be negative");
        }
        this.fare = fare;
    }

    public FareStrategy getFareStrategy() {
        return fareStrategy;
    }

    public void setFareStrategy(FareStrategy fareStrategy) {
        this.fareStrategy = fareStrategy;
    }

    // Calculate fare using the selected strategy
    public double calculateFare() {
        if (fareStrategy == null) {
            throw new IllegalStateException("Fare strategy not assigned");
        }
        return fareStrategy.calculateFare(this);
    }
}

