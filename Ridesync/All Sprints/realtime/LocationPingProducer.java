
package com.example.realtime;

import com.example.entity.LocationPing;

import java.time.LocalDateTime;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicBoolean;

public class LocationPingProducer implements Runnable {

    private final int driverId;
    private final BlockingQueue<LocationPing> queue;
    private final AtomicBoolean running;

    private double latitude;
    private double longitude;
    private int pingId;

    public LocationPingProducer(
            int driverId,
            double latitude,
            double longitude,
            BlockingQueue<LocationPing> queue,
            AtomicBoolean running) {

        this.driverId = driverId;
        this.latitude = latitude;
        this.longitude = longitude;
        this.queue = queue;
        this.running = running;
    }

    @Override
    public void run() {

        while (running.get() &&
                !Thread.currentThread().isInterrupted()) {

            try {

                latitude += ThreadLocalRandom.current()
                        .nextDouble(-0.001, 0.001);

                longitude += ThreadLocalRandom.current()
                        .nextDouble(-0.001, 0.001);

                LocationPing ping = new LocationPing(
                        0,  // Database generates PingID automatically
                        driverId,
                        latitude,
                        longitude,
                        LocalDateTime.now()
                );

                queue.put(ping);

                Thread.sleep(
                        ThreadLocalRandom.current()
                                .nextLong(2000, 3001)
                );

            } catch (InterruptedException e) {

                Thread.currentThread().interrupt();
                break;
            }
        }
    }
}
