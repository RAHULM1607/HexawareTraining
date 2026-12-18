package com.example;




import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderDao {

    // CREATE
    public int create(int customerId, String status)
            throws SQLException {

        String sql = "INSERT INTO orders(customer_id, status) VALUES (?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, customerId);
            ps.setString(2, status);

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    System.out.println("Order created: " + id);
                    return id;
                }
            }
        }

        throw new SQLException("Order creation failed");
    }

    // FIND BY ID
    public Order findById(int id) throws SQLException {

        String sql = "SELECT * FROM orders WHERE id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return new Order(
                            rs.getInt("id"),
                            rs.getInt("customer_id"),
                            rs.getString("status")
                    );
                }
            }
        }

        return null;
    }

    // UPDATE STATUS
    public void updateStatus(int id, String status)
            throws SQLException {

        String sql = "UPDATE orders SET status = ? WHERE id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setInt(2, id);

            int rows = ps.executeUpdate();

            System.out.println(rows > 0
                    ? "Order status updated"
                    : "Order not found");
        }
    }

    // DELETE
    public void delete(int id) throws SQLException {

        String sql = "DELETE FROM orders WHERE id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            int rows = ps.executeUpdate();

            System.out.println(rows > 0
                    ? "Order deleted"
                    : "Order not found");
        }
    }

    // LIST ALL ORDERS
    public List<Order> list() throws SQLException {

        List<Order> orders = new ArrayList<>();

        String sql = "SELECT * FROM orders";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Order order = new Order(
                        rs.getInt("id"),
                        rs.getInt("customer_id"),
                        rs.getString("status")
                );

                orders.add(order);
            }
        }

        return orders;
    }

    // READ DATABASE VIEW AND MAP TO RECORD
    public List<OrderSummary> getOrderSummary()
            throws SQLException {

        List<OrderSummary> summaries = new ArrayList<>();

        String sql = "SELECT * FROM vw_order_summary";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                OrderSummary summary = new OrderSummary(
                        rs.getInt("order_id"),
                        rs.getString("customer_name"),
                        rs.getString("product_name"),
                        rs.getInt("quantity"),
                        rs.getString("status"),
                        rs.getTimestamp("order_date")
                );

                summaries.add(summary);
            }
        }

        return summaries;
    }
}

