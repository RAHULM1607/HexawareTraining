
package com.example.realtime;

import com.example.entity.LocationPing;
import com.example.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

public class GPSPipeline {

    private final BlockingQueue<LocationPing> queue =
            new ArrayBlockingQueue<>(10000);

    private final AtomicBoolean running =
            new AtomicBoolean(true);

    private ExecutorService producerExecutor;
    private ExecutorService workerExecutor;

    public void start(List<Integer> driverIds) {

        producerExecutor =
                Executors.newVirtualThreadPerTaskExecutor();

        workerExecutor =
                Executors.newFixedThreadPool(4);

        // Start producers
        for (int driverId : driverIds) {

            producerExecutor.submit(
                    new LocationPingProducer(
                            driverId,
                            13.0827,
                            80.2707,
                            queue,
                            running
                    )
            );
        }

        // Start four batch workers
        for (int i = 0; i < 4; i++) {
            workerExecutor.submit(this::processEvents);
        }

        System.out.println("GPS pipeline started!");
    }

    private void processEvents() {

        String sql = """
            INSERT INTO LocationPing
            (DriverID, Latitude, Longitude, RecordedAt)
            VALUES (?, ?, ?, ?)
            """;

        while (running.get() ||
                !queue.isEmpty()) {

            List<LocationPing> batch = new ArrayList<>();

            try {

                LocationPing first =
                        queue.poll(1, TimeUnit.SECONDS);

                if (first == null) {
                    continue;
                }

                batch.add(first);

                queue.drainTo(batch, 99);

                try (Connection connection =
                             DBConnection.getConnection();
                     PreparedStatement ps =
                             connection.prepareStatement(sql)) {

                    for (LocationPing ping : batch) {

                        ps.setInt(1, ping.getDriverID());
                        ps.setDouble(2, ping.getLatitude());
                        ps.setDouble(3, ping.getLongitude());

                        ps.setTimestamp(
                                4,
                                Timestamp.valueOf(ping.getRecordedAt())
                        );

                        ps.addBatch();
                    }

                    ps.executeBatch();
                }

            } catch (InterruptedException e) {

                Thread.currentThread().interrupt();
                break;

            } catch (SQLException e) {

                System.err.println(
                        "GPS batch failed: " + e.getMessage()
                );
            }
        }
    }

    public void stop() {

        running.set(false);

        producerExecutor.shutdownNow();
        workerExecutor.shutdown();

        try {
            workerExecutor.awaitTermination(10, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public int getQueueSize() {
        return queue.size();
    }
}
