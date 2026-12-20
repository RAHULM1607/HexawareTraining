
package com.example.realtime;

import com.example.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.concurrent.*;

public class StaleDriverScheduler {

    private final ScheduledExecutorService scheduler =
            Executors.newSingleThreadScheduledExecutor();

    public void start() {

        scheduler.scheduleAtFixedRate(
                this::markStaleDrivers,
                0,
                15,
                TimeUnit.SECONDS
        );
    }

    private void markStaleDrivers() {

        String sql = """
            UPDATE Driver d
            LEFT JOIN (
                SELECT DriverID, MAX(RecordedAt) AS LastPing
                FROM LocationPing
                GROUP BY DriverID
            ) lp ON d.DriverID = lp.DriverID
            SET d.Status = 'Offline'
            WHERE d.Status = 'Online'
              AND (
                lp.LastPing IS NULL
                OR lp.LastPing < NOW() - INTERVAL 60 SECOND
              )
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            int updated = ps.executeUpdate();

            System.out.println(
                    "Stale drivers marked offline: " + updated
            );

        } catch (SQLException e) {
            System.err.println(
                    "Stale driver sweep failed: " + e.getMessage()
            );
        }
    }

    public void stop() {
        scheduler.shutdownNow();
    }
}
