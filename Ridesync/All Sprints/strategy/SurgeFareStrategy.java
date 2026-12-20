package com.example.strategy;




import com.example.entity.Trip;

public class SurgeFareStrategy extends FareStrategy {

    private double surgeMultiplier;

    public SurgeFareStrategy() {
        this.surgeMultiplier = 1.5;
    }

    public SurgeFareStrategy(double surgeMultiplier) {
        if (surgeMultiplier < 1.0) {
            throw new IllegalArgumentException(
                    "Surge multiplier must be at least 1"
            );
        }
        this.surgeMultiplier = surgeMultiplier;
    }

    @Override
    public double calculateFare(Trip trip) {

        return trip.getFare() * surgeMultiplier;
    }
}

