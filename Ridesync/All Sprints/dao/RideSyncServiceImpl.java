
package com.example.dao;

import com.example.entity.Driver;
import com.example.entity.LocationPing;
import com.example.entity.Trip;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public class RideSyncServiceImpl implements IRideSyncService {

    private final DriverService driverService;
    private final TripService tripService;
    private final RideMatchingService matchingService;
    private final RideAnalyticsService analyticsService;
    private final LocationService locationService;

    // Constructor
    public RideSyncServiceImpl() {

        driverService = new DriverService();
        tripService = new TripService();
        matchingService = new RideMatchingService();
        analyticsService = new RideAnalyticsService();
        locationService = new LocationService();
    }

    // 1. Register Driver
    @Override
    public boolean RegisterDriver(Driver driver) {
        return driverService.RegisterDriver(driver);
    }

    // 2. Update Driver Status
    @Override
    public boolean UpdateDriverStatus(int driverId, String status) {
        return driverService.UpdateDriverStatus(driverId, status);
    }

    // 3. Request Ride
    @Override
    public Trip RequestRide(int riderId, double lat, double lng) {
        return tripService.RequestRide(riderId, lat, lng);
    }

    // 4. Match Driver
    @Override
    public Driver MatchDriver(int tripId) {
        return matchingService.MatchDriver(tripId);
    }

    // 5. Confirm Match
    @Override
    public boolean ConfirmMatch(int tripId, int driverId) {
        return matchingService.ConfirmMatch(tripId, driverId);
    }

    // 6. Start Trip
    @Override
    public boolean StartTrip(int tripId) {
        return tripService.StartTrip(tripId);
    }

    // 7. Complete Trip
    @Override
    public boolean CompleteTrip(int tripId, double fare) {
        return tripService.CompleteTrip(tripId, fare);
    }

    // 8. Cancel Trip
    @Override
    public boolean CancelTrip(int tripId, String reason) {
        return tripService.CancelTrip(tripId, reason);
    }

    // 9. Save GPS Location
    @Override
    public void addLocationPing(LocationPing ping) {
        locationService.addLocationPing(ping);
    }

    // 10. Get Drivers
    @Override
    public List<Driver> getDrivers() {
        return driverService.getDrivers();
    }

    // 11. Get Trips
    @Override
    public List<Trip> getTrips() {
        return tripService.getTrips();
    }

    // 12. Get Drivers By Status
    @Override
    public List<Driver> GetDriversByStatus(
            List<Driver> drivers, String status) {

        return analyticsService.GetDriversByStatus(
                drivers, status
        );
    }

    // 13. Get Trip Count By Zone
    @Override
    public Map<String, Long> GetTripCountByZone(
            List<Trip> trips,
            Function<Trip, String> zoneExtractor) {

        return analyticsService.GetTripCountByZone(
                trips, zoneExtractor
        );
    }

    // 14. Get Stale Drivers
    @Override
    public List<Driver> GetStaleDrivers(
            List<Driver> drivers,
            Map<Integer, LocalDateTime> lastPings,
            Duration threshold) {

        return analyticsService.GetStaleDrivers(
                drivers, lastPings, threshold
        );
    }

    // 15. Get Low Supply Zones
    @Override
    public Map<String, Long> GetLowSupplyZones(
            List<String> zones,
            List<Driver> drivers,
            int minimumDrivers) {

        return analyticsService.GetLowSupplyZones(
                zones, drivers, minimumDrivers
        );
    }

    // Additional method: Get Recent Trips
    public List<Trip> getRecentTrips(int limit) {
        return tripService.getRecentTrips(limit);
    }

    // Additional method: Reassign Trip
    public boolean reassignTrip(int tripId) {
        return matchingService.reassignTrip(tripId);
    }
}
