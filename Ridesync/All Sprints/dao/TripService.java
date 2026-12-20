
package com.example.dao;

import com.example.entity.Trip;
import com.example.exception.DatabaseException;
import com.example.util.DBConnection;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class TripService {

    // 1. Request Ride
    public Trip RequestRide(int riderId, double lat, double lng) {

        if (lat < -90 || lat > 90 || lng < -180 || lng > 180) {
            throw new IllegalArgumentException("Invalid GPS coordinates");
        }

        String sql = """
            INSERT INTO Trip
            (RiderID, DriverID, RequestedAt, MatchedAt, Status, Fare)
            VALUES (?, NULL, ?, NULL, 'Requested', 0)
            """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, riderId);
            ps.setTimestamp(2,
                    Timestamp.valueOf(LocalDateTime.now()));

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {

                if (rs.next()) {
                    return new Trip(
                            rs.getInt(1),
                            riderId,
                            0,
                            LocalDateTime.now(),
                            null,
                            "REQUESTED",
                            0
                    );
                }
            }

            throw new DatabaseException(
                    "Trip ID was not generated",
                    new SQLException("Missing generated key")
            );

        } catch (SQLException e) {
            throw new DatabaseException("Ride request failed", e);
        }
    }

    // 2. Start Trip
    public boolean StartTrip(int tripId) {

        String sql = """
            UPDATE Trip
            SET Status='InProgress'
            WHERE TripID=? AND Status='Confirmed'
            """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, tripId);

            return ps.executeUpdate() == 1;

        } catch (SQLException e) {
            throw new DatabaseException("Trip start failed", e);
        }
    }

    // 3. Complete Trip
    public boolean CompleteTrip(int tripId, double fare) {

        if (fare < 0) {
            throw new IllegalArgumentException("Invalid fare");
        }

        String findTrip = """
            SELECT DriverID FROM Trip
            WHERE TripID=? AND Status='InProgress'
            FOR UPDATE
            """;

        String updateTrip = """
            UPDATE Trip
            SET Fare=?, Status='Completed'
            WHERE TripID=?
            """;

        String updateDriver = """
            UPDATE Driver SET Status='Online'
            WHERE DriverID=?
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
                    }
                }

                try (PreparedStatement ps =
                             connection.prepareStatement(updateTrip)) {

                    ps.setDouble(1, fare);
                    ps.setInt(2, tripId);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps =
                             connection.prepareStatement(updateDriver)) {

                    ps.setInt(1, driverId);
                    ps.executeUpdate();
                }

                connection.commit();
                return true;

            } catch (SQLException | RuntimeException e) {

                connection.rollback();

                if (e instanceof SQLException) {
                    throw new DatabaseException(
                            "Trip completion failed", e
                    );
                }

                throw e;

            } finally {
                connection.setAutoCommit(true);
            }

        } catch (SQLException e) {
            throw new DatabaseException("Trip completion failed", e);
        }
    }

    // 4. Cancel Trip
    public boolean CancelTrip(int tripId, String reason) {

        String findTrip = """
            SELECT DriverID, Status
            FROM Trip WHERE TripID=? FOR UPDATE
            """;

        String updateTrip =
                "UPDATE Trip SET Status='Cancelled' WHERE TripID=?";

        String updateDriver = """
            UPDATE Driver SET Status='Online'
            WHERE DriverID=? AND Status='OnTrip'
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

                        String status = rs.getString("Status");

                        if (status.equalsIgnoreCase("Completed")
                                || status.equalsIgnoreCase("Cancelled")) {
                            connection.rollback();
                            return false;
                        }

                        driverId = rs.getInt("DriverID");

                        if (rs.wasNull()) {
                            driverId = 0;
                        }
                    }
                }

                try (PreparedStatement ps =
                             connection.prepareStatement(updateTrip)) {

                    ps.setInt(1, tripId);
                    ps.executeUpdate();
                }

                if (driverId != 0) {
                    try (PreparedStatement ps =
                                 connection.prepareStatement(updateDriver)) {

                        ps.setInt(1, driverId);
                        ps.executeUpdate();
                    }
                }

                connection.commit();
                return true;

            } catch (SQLException e) {

                connection.rollback();
                throw new DatabaseException("Trip cancellation failed", e);

            } finally {
                connection.setAutoCommit(true);
            }

        } catch (SQLException e) {
            throw new DatabaseException("Trip cancellation failed", e);
        }
    }

    // 5. Get All Trips
    public List<Trip> getTrips() {

        List<Trip> trips = new ArrayList<>();

        String sql = "SELECT * FROM Trip";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Trip trip = new Trip();

                trip.setTripID(rs.getInt("TripID"));
                trip.setRiderID(rs.getInt("RiderID"));
                trip.setDriverID(rs.getInt("DriverID"));
                trip.setStatus(rs.getString("Status"));
                trip.setFare(rs.getDouble("Fare"));

                trips.add(trip);
            }

            return trips;

        } catch (SQLException e) {
            throw new DatabaseException("Failed to retrieve trips", e);
        }
    }

    // 6. Get Recent Trips
    public List<Trip> getRecentTrips(int limit) {

        List<Trip> result = new ArrayList<>();

        if (limit <= 0) {
            return result;
        }

        String sql = """
            SELECT TripID, RiderID, DriverID,
                   RequestedAt, MatchedAt, Status, Fare
            FROM Trip
            ORDER BY RequestedAt DESC
            LIMIT ?
            """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, limit);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Timestamp requested = rs.getTimestamp("RequestedAt");
                    Timestamp matched = rs.getTimestamp("MatchedAt");

                    result.add(new Trip(
                            rs.getInt("TripID"),
                            rs.getInt("RiderID"),
                            rs.getInt("DriverID"),
                            requested == null ? null :
                                    requested.toLocalDateTime(),
                            matched == null ? null :
                                    matched.toLocalDateTime(),
                            rs.getString("Status"),
                            rs.getDouble("Fare")
                    ));
                }
            }

            return result;

        } catch (SQLException e) {
            throw new DatabaseException("Unable to load recent trips", e);
        }
    }
}
