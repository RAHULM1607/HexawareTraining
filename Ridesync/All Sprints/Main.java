
package com.example;

import com.example.dao.RideSyncServiceImpl;
import com.example.entity.Driver;
import com.example.entity.LocationPing;
import com.example.entity.Trip;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;

public class Main {

    public static void main(String[] args) {

        RideSyncServiceImpl service = new RideSyncServiceImpl();

        // ==================================
        // TASK 1: REGISTER DRIVERS
        // ==================================

        Driver d1 = new Driver(201, "Arun", "Kumar", 301, "ONLINE");
        Driver d2 = new Driver(202, "Ravi", "Raj", 302, "ONLINE");
        Driver d3 = new Driver(203, "Karthik", "S", 303, "OFFLINE");

        d1.setZone("Central");
        d2.setZone("North");
        d3.setZone("South");

        service.RegisterDriver(d1);
        service.RegisterDriver(d2);
        service.RegisterDriver(d3);

        System.out.println("Drivers registered successfully!");

        // ==================================
        // TASK 2: ADD DRIVER LOCATION PINGS
        // ==================================

        service.addLocationPing(
                new LocationPing(1, 201, 13.0827, 80.2707,
                        LocalDateTime.now())
        );

        service.addLocationPing(
                new LocationPing(2, 202, 13.0604, 80.2496,
                        LocalDateTime.now())
        );

        service.addLocationPing(
                new LocationPing(3, 203, 13.0674, 80.2376,
                        LocalDateTime.now())
        );

        // ==================================
        // TASK 3: UPDATE DRIVER STATUS
        // ==================================

        service.UpdateDriverStatus(203, "ONLINE");

        // ==================================
        // TASK 4: REQUEST RIDE
        // ==================================

        Trip trip = service.RequestRide(
                101, 13.0827, 80.2707
        );

        System.out.println("Ride requested!");
        System.out.println("Trip ID: " + trip.getTripID());

        // ==================================
        // TASK 5: MATCH NEAREST DRIVER
        // ==================================

        Driver matchedDriver =
                service.MatchDriver(trip.getTripID());

        if (matchedDriver != null) {

            System.out.println(
                    "Matched Driver: " +
                            matchedDriver.getFirstName()
            );

            // ==================================
            // TASK 6: CONFIRM MATCH
            // ==================================

            boolean confirmed = service.ConfirmMatch(
                    trip.getTripID(),
                    matchedDriver.getDriverID()
            );

            System.out.println("Match Confirmed: " + confirmed);

            // ==================================
            // TASK 7: START TRIP
            // ==================================

            boolean started =
                    service.StartTrip(trip.getTripID());

            System.out.println("Trip Started: " + started);

            // ==================================
            // TASK 8: COMPLETE TRIP
            // ==================================

            boolean completed =
                    service.CompleteTrip(trip.getTripID(), 250);

            System.out.println("Trip Completed: " + completed);
            System.out.println("Final Fare: " + trip.getFare());
        }

        // ==================================
        // TASK 9: GET DRIVERS BY STATUS
        // ==================================

        System.out.println("\n--- ONLINE DRIVERS ---");

        List<Driver> onlineDrivers =
                service.GetDriversByStatus(
                        service.getDrivers(), "ONLINE"
                );

        for (Driver driver : onlineDrivers) {
            System.out.println(driver.getFirstName());
        }

        // ==================================
        // TASK 10: TRIP COUNT BY ZONE
        // ==================================

        System.out.println("\n--- TRIP COUNT BY ZONE ---");

        Map<String, Long> tripCounts =
                service.GetTripCountByZone(
                        service.getTrips(),
                        t -> "Central"
                );

        System.out.println(tripCounts);

        // ==================================
        // TASK 11: GET STALE DRIVERS
        // ==================================

        System.out.println("\n--- STALE DRIVERS ---");

        Map<Integer, LocalDateTime> lastPing = new HashMap<>();

        lastPing.put(201, LocalDateTime.now());
        lastPing.put(202, LocalDateTime.now().minusMinutes(30));
        lastPing.put(203, LocalDateTime.now().minusMinutes(60));

        List<Driver> staleDrivers =
                service.GetStaleDrivers(
                        service.getDrivers(),
                        lastPing,
                        Duration.ofMinutes(10)
                );

        for (Driver driver : staleDrivers) {
            System.out.println(driver.getFirstName());
        }

        // ==================================
        // TASK 12: LOW SUPPLY ZONES
        // ==================================

        System.out.println("\n--- LOW SUPPLY ZONES ---");

        List<String> zones =
                Arrays.asList("Central", "North", "South", "West");

        Map<String, Long> lowSupply =
                service.GetLowSupplyZones(
                        zones,
                        service.getDrivers(),
                        3
                );

        System.out.println(lowSupply);

    }
}
