
package com.example.dao;

import com.example.entity.Driver;
import com.example.entity.Trip;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public class RideAnalyticsService {

    // 1. Get Drivers By Status
    public List<Driver> GetDriversByStatus(
            List<Driver> drivers, String status) {

        List<Driver> result = new ArrayList<>();

        for (Driver driver : drivers) {

            if (driver.getStatus().equalsIgnoreCase(status)) {
                result.add(driver);
            }
        }

        return result;
    }

    // 2. Get Trip Count By Zone
    public Map<String, Long> GetTripCountByZone(
            List<Trip> trips,
            Function<Trip, String> zoneExtractor) {

        Map<String, Long> result = new HashMap<>();

        for (Trip trip : trips) {

            String zone = zoneExtractor.apply(trip);

            result.put(
                    zone,
                    result.getOrDefault(zone, 0L) + 1
            );
        }

        return result;
    }

    // 3. Get Stale Drivers
    public List<Driver> GetStaleDrivers(
            List<Driver> drivers,
            Map<Integer, LocalDateTime> lastPings,
            Duration threshold) {

        List<Driver> staleDrivers = new ArrayList<>();

        LocalDateTime currentTime = LocalDateTime.now();

        for (Driver driver : drivers) {

            LocalDateTime lastPing =
                    lastPings.get(driver.getDriverID());

            if (lastPing == null ||
                    Duration.between(lastPing, currentTime)
                            .compareTo(threshold) > 0) {

                staleDrivers.add(driver);
            }
        }

        return staleDrivers;
    }

    // 4. Get Low Supply Zones
    public Map<String, Long> GetLowSupplyZones(
            List<String> zones,
            List<Driver> drivers,
            int minimumDrivers) {

        Map<String, Long> result = new HashMap<>();

        for (String zone : zones) {

            long onlineCount = 0;

            for (Driver driver : drivers) {

                if (zone.equalsIgnoreCase(driver.getZone())
                        && "ONLINE".equalsIgnoreCase(
                        driver.getStatus())) {

                    onlineCount++;
                }
            }

            if (onlineCount < minimumDrivers) {
                result.put(zone, onlineCount);
            }
        }

        return result;
    }
}
