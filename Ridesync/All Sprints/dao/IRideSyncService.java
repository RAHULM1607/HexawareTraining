
package com.example.dao;

import com.example.entity.Driver;
import com.example.entity.LocationPing;
import com.example.entity.Trip;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public interface IRideSyncService {

    boolean RegisterDriver(Driver driver);

    boolean UpdateDriverStatus(int driverId, String status);

    Trip RequestRide(int riderId, double lat, double lng);

    Driver MatchDriver(int tripId);

    boolean ConfirmMatch(int tripId, int driverId);

    boolean StartTrip(int tripId);

    boolean CompleteTrip(int tripId, double fare);

    boolean CancelTrip(int tripId, String reason);
    void addLocationPing(LocationPing ping);
    List<Driver> getDrivers();
    List<Trip> getTrips();
    List<Driver> GetDriversByStatus(List<Driver> drivers, String status);
    Map<String, Long> GetTripCountByZone(
            List<Trip> trips,
            Function<Trip, String> zoneExtractor
    );List<Driver> GetStaleDrivers(
            List<Driver> drivers,
            Map<Integer, LocalDateTime> lastPings,
            Duration threshold
    );Map<String, Long> GetLowSupplyZones(
            List<String> zones,
            List<Driver> drivers,
            int minimumDrivers
    );
}
