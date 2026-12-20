
package com.example.main;

import com.example.entity.Driver;
import com.example.realtime.*;
import com.example.dao.RideSyncServiceImpl;
import com.example.entity.Trip;

import java.util.*;
import java.util.concurrent.*;

public class MainModule {

    private final GPSPipeline pipeline = new GPSPipeline();
    private final StaleDriverScheduler scheduler =
            new StaleDriverScheduler();

    private final ZoneSupplyAggregator aggregator =
            new ZoneSupplyAggregator();

    private final MatchNotifier notifier = new MatchNotifier();
    private final MatchMetrics metrics = new MatchMetrics();

    private final RideSyncServiceImpl service =
            new RideSyncServiceImpl();

    private final Scanner scanner = new Scanner(System.in);

    public void start() {

        try {

            System.out.println("Starting RideSync application...");

            // Start 500 simulated GPS producers
            List<Integer> driverIds = service.getDrivers()
                    .stream()
                    .map(Driver::getDriverID)
                    .toList();

// Start GPS producers
            pipeline.start(driverIds);

            // Start stale-driver sweep
            scheduler.start();

            // Dashboard refresh
            while (true) {

                displayDashboard();

                System.out.println("\n1. Refresh Dashboard");
                System.out.println("2. Manually Reassign Trip");
                System.out.println("3. Exit");

                System.out.print("Choose option: ");

                int choice;

                try {
                    choice = Integer.parseInt(scanner.nextLine());
                } catch (NumberFormatException e) {
                    System.out.println("Enter a valid number.");
                    continue;
                }

                switch (choice) {

                    case 1:
                        break;

                    case 2:
                        reassignTrip();
                        break;

                    case 3:
                        System.out.println("Stopping RideSync...");
                        return;

                    default:
                        System.out.println("Invalid option.");
                }

            }

        } finally {

            pipeline.stop();
            scheduler.stop();
            aggregator.stop();
        }
    }

    private void displayDashboard() {

        System.out.println("\n================================");
        System.out.println("       RIDESYNC DASHBOARD");
        System.out.println("================================");

        System.out.println(
                "GPS Queue Size: " + pipeline.getQueueSize()
        );

        System.out.println(
                "Completed Matches: " +
                        metrics.getCompletedMatches()
        );

        System.out.println(
                "Average Match Latency: " +
                        metrics.getAverageLatencyMillis() + " ms"
        );

        System.out.println(
                "Database connection: " +
                        (com.example.util.DBConnection.getConnection() != null
                                ? "Connected" : "Disconnected")
        );

        // Example zone supply information.
        Map<String, List<String>> zones = new HashMap<>();

        zones.put("Central", Arrays.asList("ONLINE", "ONLINE"));
        zones.put("North", Arrays.asList("ONLINE", "OFFLINE"));
        zones.put("South", Arrays.asList("OFFLINE"));

        System.out.println("\nZone Supply:");

        System.out.println(
                aggregator.calculateSupply(zones)
        );

        System.out.println("\nRecent Trips:");

        List<Trip> recentTrips = service.getRecentTrips(5);

        for (Trip trip : recentTrips) {

            System.out.println(
                    "Trip ID: " + trip.getTripID() +
                            " | Status: " + trip.getStatus() +
                            " | Fare: " + trip.getFare()
            );
        }

        System.out.println("================================");
    }

    private void reassignTrip() {

        try {

            System.out.print("Enter Trip ID: ");
            int tripId = Integer.parseInt(scanner.nextLine());

            service.reassignTrip(tripId);

            System.out.println("Trip reassignment requested.");

        } catch (Exception e) {

            System.out.println(
                    "Reassignment failed: " + e.getMessage()
            );
        }
    }

    public static void main(String[] args) {

        MainModule app = new MainModule();

        try {
            app.start();
        } catch (Exception e) {
            System.err.println(
                    "RideSync application failed: " + e.getMessage()
            );
        }
    }
}
