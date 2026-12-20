
package com.example.dao;

import com.example.entity.Driver;
import com.example.exception.DatabaseException;
import com.example.exception.NoDriversAvailableException;
import com.example.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;

public class RideMatchingService {

    // 1. Match Driver
    public Driver MatchDriver(int tripId) {

        String findTrip = """
            SELECT RiderID FROM Trip
            WHERE TripID=? AND Status='Requested'
            """;

        String findDriver = """
            SELECT d.DriverID, d.FirstName, d.LastName,
                   d.VehicleID, d.Status
            FROM Driver d
            JOIN LocationPing lp ON lp.DriverID = d.DriverID
            WHERE d.Status = 'Online'
              AND lp.RecordedAt = (
                  SELECT MAX(lp2.RecordedAt)
                  FROM LocationPing lp2
                  WHERE lp2.DriverID = d.DriverID
              )
            ORDER BY lp.RecordedAt DESC
            LIMIT 1
            FOR UPDATE
            """;

        String updateDriver =
                "UPDATE Driver SET Status='OnTrip' " +
                        "WHERE DriverID=? AND Status='Online'";

        String updateTrip = """
            UPDATE Trip
            SET DriverID=?, MatchedAt=?, Status='Matched'
            WHERE TripID=? AND Status='Requested'
            """;

        try (Connection connection = DBConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {
                // Check whether the trip exists
                try (PreparedStatement ps =
                             connection.prepareStatement(findTrip)) {

                    ps.setInt(1, tripId);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new IllegalArgumentException(
                                    "Trip not found or not requestable"
                            );
                        }
                    }
                }

                // Find an available driver
                Driver driver = null;

                try (PreparedStatement ps =
                             connection.prepareStatement(findDriver);
                     ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {
                        driver = new Driver(
                                rs.getInt("DriverID"),
                                rs.getString("FirstName"),
                                rs.getString("LastName"),
                                rs.getInt("VehicleID"),
                                rs.getString("Status")
                        );
                    }
                }

                if (driver == null) {
                    throw new NoDriversAvailableException(
                            "No available drivers found"
                    );
                }

                // Reserve the driver
                try (PreparedStatement ps =
                             connection.prepareStatement(updateDriver)) {

                    ps.setInt(1, driver.getDriverID());

                    if (ps.executeUpdate() != 1) {
                        throw new SQLException(
                                "Driver is no longer available"
                        );
                    }
                }

                // Assign driver to trip
                try (PreparedStatement ps =
                             connection.prepareStatement(updateTrip)) {

                    ps.setInt(1, driver.getDriverID());
                    ps.setTimestamp(2,
                            Timestamp.valueOf(LocalDateTime.now()));
                    ps.setInt(3, tripId);

                    if (ps.executeUpdate() != 1) {
                        throw new SQLException(
                                "Trip could not be assigned"
                        );
                    }
                }

                connection.commit();
                return driver;

            } catch (Exception e) {

                connection.rollback();

                if (e instanceof RuntimeException) {
                    throw (RuntimeException) e;
                }

                throw new DatabaseException("Driver matching failed", e);

            } finally {
                connection.setAutoCommit(true);
            }

        } catch (SQLException e) {
            throw new DatabaseException("Driver matching failed", e);
        }
    }

    // 2. Confirm Match
    public boolean ConfirmMatch(int tripId, int driverId) {

        String sql = """
            UPDATE Trip
            SET Status='Confirmed'
            WHERE TripID=? AND DriverID=? AND Status='Matched'
            """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, tripId);
            ps.setInt(2, driverId);

            return ps.executeUpdate() == 1;

        } catch (SQLException e) {
            throw new DatabaseException("Match confirmation failed", e);
        }
    }

    // 3. Reassign Trip
    public boolean reassignTrip(int tripId) {

        String findTrip = """
            SELECT DriverID FROM Trip
            WHERE TripID=? AND Status='Confirmed'
            FOR UPDATE
            """;

        String releaseDriver = """
            UPDATE Driver SET Status='Online'
            WHERE DriverID=? AND Status='OnTrip'
            """;

        String resetTrip = """
            UPDATE Trip
            SET Status='Requested', DriverID=NULL, MatchedAt=NULL
            WHERE TripID=? AND Status='Confirmed'
            """;

        try (Connection connection = DBConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {
                int driverId;

                try (PreparedStatement ps =
                             connection.prepareStatement(findTrip)) {

                    ps.setInt(1, tripId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            connection.rollback();
                            return false;
                        }

                        driverId = rs.getInt("DriverID");

                        if (rs.wasNull()) {
                            driverId = 0;
                        }
                    }
                }

                // Release the old driver
                if (driverId != 0) {
                    try (PreparedStatement ps =
                                 connection.prepareStatement(releaseDriver)) {

                        ps.setInt(1, driverId);
                        ps.executeUpdate();
                    }
                }

                // Make the trip available for matching again
                try (PreparedStatement ps =
                             connection.prepareStatement(resetTrip)) {

                    ps.setInt(1, tripId);

                    if (ps.executeUpdate() != 1) {
                        throw new SQLException(
                                "Trip could not be reassigned"
                        );
                    }
                }

                connection.commit();
                return true;

            } catch (SQLException e) {

                connection.rollback();
                throw new DatabaseException("Reassignment failed", e);

            } finally {
                connection.setAutoCommit(true);
            }

        } catch (SQLException e) {
            throw new DatabaseException("Reassignment failed", e);
        }
    }
}
