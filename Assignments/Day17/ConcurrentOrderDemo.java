package com.example;




import java.util.concurrent.*;

public class ConcurrentOrderDemo {

    // FIXED THREAD POOL
    public static void fixedThreadPool() {

        ExecutorService executor =
                Executors.newFixedThreadPool(5);

        try {

            for (int i = 1; i <= 20; i++) {

                final int orderNumber = i;

                executor.submit(() -> {

                    try {
                        System.out.println(
                                "Fixed Thread Order: " + orderNumber
                        );

                        OrderService service = new OrderService();

                        service.placeOrder(1, 1, 1);

                    } catch (Exception e) {
                        System.out.println(
                                "Order " + orderNumber +
                                        " failed: " + e.getMessage()
                        );
                    }
                });
            }

        } finally {
            executor.shutdown();
        }

        try {
            if (!executor.awaitTermination(2, TimeUnit.MINUTES)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }

        System.out.println("Fixed thread pool completed");
    }

    // VIRTUAL THREAD PER TASK
    public static void virtualThreads() {

        try (ExecutorService executor =
                     Executors.newVirtualThreadPerTaskExecutor()) {

            for (int i = 1; i <= 20; i++) {

                final int orderNumber = i;

                executor.submit(() -> {

                    try {
                        System.out.println(
                                "Virtual Thread Order: " + orderNumber
                        );

                        OrderService service = new OrderService();

                        service.placeOrder(1, 1, 1);

                    } catch (Exception e) {
                        System.out.println(
                                "Order " + orderNumber +
                                        " failed: " + e.getMessage()
                        );
                    }
                });
            }
        }

        System.out.println("Virtual thread execution completed");
    }
}

