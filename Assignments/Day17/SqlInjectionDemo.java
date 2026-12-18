package com.example;




import java.sql.*;

public class SqlInjectionDemo {

    // VULNERABLE METHOD
    public void unsafeSearch(String name) throws SQLException {

        String sql =
                "SELECT * FROM customers WHERE name = '" + name + "'";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            System.out.println("Unsafe query results:");

            while (rs.next()) {
                System.out.println(
                        rs.getInt("id") + " " +
                                rs.getString("name")
                );
            }
        }
    }

    // SECURE METHOD
    public void safeSearch(String name) throws SQLException {

        String sql = "SELECT * FROM customers WHERE name = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name);

            try (ResultSet rs = ps.executeQuery()) {

                System.out.println("Safe query results:");

                while (rs.next()) {
                    System.out.println(
                            rs.getInt("id") + " " +
                                    rs.getString("name")
                    );
                }
            }
        }
    }
}
