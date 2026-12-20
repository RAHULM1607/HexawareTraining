
package com.example.realtime;

import java.util.*;
import java.util.concurrent.*;

public class ZoneSupplyAggregator {

    private final ExecutorService executor =
            Executors.newFixedThreadPool(4);

    public Map<String, Long> calculateSupply(
            Map<String, List<String>> zoneDrivers) {

        Map<String, CompletableFuture<Long>> futures =
                new HashMap<>();

        zoneDrivers.forEach((zone, statuses) -> {

            CompletableFuture<Long> future =
                    CompletableFuture.supplyAsync(
                            () -> statuses.stream()
                                    .filter(s -> s.equalsIgnoreCase("ONLINE"))
                                    .count(),
                            executor
                    );

            futures.put(zone, future);
        });

        CompletableFuture<Void> all =
                CompletableFuture.allOf(
                        futures.values().toArray(
                                new CompletableFuture[0]
                        )
                );

        all.join();

        Map<String, Long> result = new LinkedHashMap<>();

        futures.forEach((zone, future) ->
                result.put(zone, future.join())
        );

        return result;
    }

    public void stop() {
        executor.shutdown();
    }
}
