package Day15assign;


import java.util.*;
import java.time.LocalDate;

public class Task4 {

    static List<Order> orders = new ArrayList<>();

    // Return Optional instead of null
    public static Optional<Order> findOrderById(int id) {

        return orders.stream()
                .filter(o -> o.orderId == id)
                .findFirst();
    }

    public static void main(String[] args) {

        orders.add(new Order(
                101, 5000, "600001",
                true, LocalDate.now().plusDays(5), "UPI"
        ));

        orders.add(new Order(
                102, 3000, "600002",
                true, LocalDate.now().plusDays(3), "CARD"
        ));

        // 1. Using map()
        String result = findOrderById(101)
                .map(o -> "Order Amount: " + o.amount)
                .orElse("Order not found");

        System.out.println(result);

        // 2. Using orElse()
        Order order = findOrderById(103)
                .orElse(new Order(
                        0, 0, "000000", false,
                        LocalDate.now(), "COD"
                ));

        System.out.println(order);

        // 3. Using orElseThrow()
        try {
            Order found = findOrderById(104)
                    .orElseThrow(() ->
                            new RuntimeException("Order not found"));

            System.out.println(found);

        } catch (RuntimeException e) {
            System.out.println(e.getMessage());
        }
    }
}

