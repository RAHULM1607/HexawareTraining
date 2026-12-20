
package com.example.dao;

import com.example.entity.LocationPing;
import com.example.exception.DatabaseException;
import com.example.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;

public class LocationService {

    public void addLocationPing(LocationPing ping) {

        String sql = """
            INSERT INTO LocationPing
            (DriverID, Latitude, Longitude, RecordedAt)
            VALUES (?, ?, ?, ?)
            """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, ping.getDriverID());
            ps.setDouble(2, ping.getLatitude());
            ps.setDouble(3, ping.getLongitude());
            ps.setTimestamp(4,
                    Timestamp.valueOf(ping.getRecordedAt()));

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new DatabaseException("Failed to save location ping", e);
        }
    }
}
