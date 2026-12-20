
package com.example.realtime;

import java.util.concurrent.CompletableFuture;

public class MatchNotifier {

    public CompletableFuture<Void> notifyMatch(
            int riderId, int driverId, int tripId) {

        CompletableFuture<Void> riderNotification =
                CompletableFuture.runAsync(() -> {

                    System.out.println(
                            "Rider " + riderId +
                                    " notified about Trip " + tripId
                    );
                });

        CompletableFuture<Void> driverNotification =
                CompletableFuture.runAsync(() -> {

                    System.out.println(
                            "Driver " + driverId +
                                    " notified about Trip " + tripId
                    );
                });

        return CompletableFuture.allOf(
                riderNotification,
                driverNotification
        );
    }
}
