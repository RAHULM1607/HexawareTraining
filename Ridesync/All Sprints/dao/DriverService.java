
package com.example.dao;

import com.example.entity.Driver;
import com.example.exception.DatabaseException;
import com.example.exception.DriverNotFoundException;
import com.example.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DriverService {

    // 1. Register Driver
    public boolean RegisterDriver(Driver driver) {

        String sql = """
            INSERT INTO Driver
            (DriverID, FirstName, LastName, VehicleID, Status)
            VALUES (?, ?, ?, ?, ?)
            """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, driver.getDriverID());
            ps.setString(2, driver.getFirstName());
            ps.setString(3, driver.getLastName());
            ps.setInt(4, driver.getVehicleID());
            ps.setString(5, driver.getStatus());

            return ps.executeUpdate() == 1;

        } catch (SQLException e) {
            throw new DatabaseException("Driver registration failed", e);
        }
    }

    // 2. Update Driver Status
    public boolean UpdateDriverStatus(int driverId, String status) {

        String sql = "UPDATE Driver SET Status=? WHERE DriverID=?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setInt(2, driverId);

            int rows = ps.executeUpdate();

            if (rows == 0) {
                throw new DriverNotFoundException(
                        "Driver not found: " + driverId
                );
            }

            return true;

        } catch (SQLException e) {
            throw new DatabaseException("Status update failed", e);
        }
    }

    // 3. Get All Drivers
    public List<Driver> getDrivers() {

        List<Driver> drivers = new ArrayList<>();

        String sql = "SELECT * FROM Driver";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Driver driver = new Driver();

                driver.setDriverID(rs.getInt("DriverID"));
                driver.setFirstName(rs.getString("FirstName"));
                driver.setLastName(rs.getString("LastName"));
                driver.setVehicleID(rs.getInt("VehicleID"));
                driver.setStatus(rs.getString("Status"));

                drivers.add(driver);
            }

            return drivers;

        } catch (SQLException e) {
            throw new DatabaseException("Failed to retrieve drivers", e);
        }
    }
}
