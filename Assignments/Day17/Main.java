
package com.example;

import java.sql.SQLException;

public class Main {

    public static void main(String[] args) {

        OrderDao dao = new OrderDao();

        OrderService service = new OrderService();

        SqlInjectionDemo demo = new SqlInjectionDemo();

        try {

            // TASK 1: CRUD OPERATIONS

            System.out.println("\n===== TASK 1: CRUD =====");

            int createdId = dao.create(1, "PLACED");

            Order order = dao.findById(createdId);

            System.out.println("Find Order: " + order);

            dao.updateStatus(createdId, "SHIPPED");

            System.out.println("\nAll Orders:");

            for (Order o : dao.list()) {
                System.out.println(o);
            }


            // TASK 2: STORED PROCEDURE AND ROLLBACK

            System.out.println("\n===== TASK 2: STORED PROCEDURE =====");

            // Successful order
            service.placeOrder(1, 1, 2);

            // Insufficient stock
            service.placeOrder(1, 3, 5);


            // TASK 3: SQL INJECTION

            System.out.println("\n===== TASK 3: SQL INJECTION =====");

            String input = "' OR '1'='1";

            demo.unsafeSearch(input);

            demo.safeSearch(input);


            // TASK 4: DATABASE VIEW

            System.out.println("\n===== TASK 4: ORDER SUMMARY =====");

            for (OrderSummary summary : dao.getOrderSummary()) {
                System.out.println(summary);
            }


            // TASK 5: CONCURRENT EXECUTION

            System.out.println("\n===== FIXED THREAD POOL =====");

            ConcurrentOrderDemo.fixedThreadPool();


            System.out.println("\n===== VIRTUAL THREADS =====");

            ConcurrentOrderDemo.virtualThreads();


            // DELETE

            System.out.println("\n===== DELETE ORDER =====");

            dao.delete(createdId);


            System.out.println("\n===== ALL TASKS COMPLETED =====");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
