
package com.example.realtime;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class MatchMetrics {

    private final ConcurrentHashMap<Integer, Long> requests =
            new ConcurrentHashMap<>();

    private final AtomicLong completedMatches =
            new AtomicLong();

    private final AtomicLong totalLatency =
            new AtomicLong();

    public void recordRequest(int tripId) {

        requests.put(tripId, System.nanoTime());
    }

    public void recordConfirmation(int tripId) {

        Long start = requests.remove(tripId);

        if (start != null) {

            long elapsed =
                    System.nanoTime() - start;

            totalLatency.addAndGet(elapsed);
            completedMatches.incrementAndGet();
        }
    }

    public long getCompletedMatches() {
        return completedMatches.get();
    }

    public double getAverageLatencyMillis() {

        long count = completedMatches.get();

        if (count == 0) {
            return 0;
        }

        return totalLatency.get() / 1_000_000.0 / count;
    }
}
