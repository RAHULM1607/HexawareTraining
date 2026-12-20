package com.example.strategy;




import com.example.entity.Trip;

public abstract class FareStrategy {

    public abstract double calculateFare(Trip trip);

}
