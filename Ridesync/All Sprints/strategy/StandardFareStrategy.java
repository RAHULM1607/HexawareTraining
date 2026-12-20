package com.example.strategy;




import com.example.entity.Trip;

public class StandardFareStrategy extends FareStrategy {

    @Override
    public double calculateFare(Trip trip) {

        return trip.getFare();
    }
}

