package com.example;




import java.sql.*;

public class OrderService {

    public void placeOrder(int customerId,
                           int productId,
                           int quantity) throws SQLException {

        String sql = "{CALL sp_place_order(?, ?, ?, ?, ?)}";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                try (CallableStatement cs = con.prepareCall(sql)) {

                    // IN parameters
                    cs.setInt(1, customerId);
                    cs.setInt(2, productId);
                    cs.setInt(3, quantity);

                    // OUT parameters
                    cs.registerOutParameter(4, Types.INTEGER);
                    cs.registerOutParameter(5, Types.VARCHAR);

                    cs.execute();

                    int orderId = cs.getInt(4);
                    String message = cs.getString(5);

                    con.commit();

                    System.out.println(message);
                    System.out.println("Order ID: " + orderId);
                }

            }catch (SQLException e) {

                con.rollback();

                System.out.println("Order failed: " + e.getMessage());
                System.out.println("Transaction rolled back");

                // Do not throw e again
            }
        }
    }
}

