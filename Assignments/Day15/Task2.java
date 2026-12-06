package Day15assign;


import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Stream;
import java.time.LocalDate;

public class Task2 {
    public static void main(String[] args) {

        Predicate<Order> amountCheck =
                o -> o.amount > 0;

        Predicate<Order> pincodeCheck =
                o -> o.pincode.matches("[0-9]{6}");

        Predicate<Order> stockCheck =
                o -> o.stockAvailable;

        Predicate<Order> couponCheck =
                o -> o.couponExpiry != null &&
                        !o.couponExpiry.isBefore(LocalDate.now());

        Predicate<Order> paymentCheck =
                o -> Arrays.asList("UPI", "CARD", "COD")
                        .contains(o.paymentMode);

        // Combine using AND
        Predicate<Order> validOrder =
                amountCheck
                        .and(pincodeCheck)
                        .and(stockCheck)
                        .and(couponCheck)
                        .and(paymentCheck);

        // Using OR
        Predicate<Order> validAmountOrStock =
                amountCheck.or(stockCheck);

        // Using NEGATE
        Predicate<Order> invalidOrder =
                validOrder.negate();

        List<Order> orders = new ArrayList<>();

        for (int i = 1; i <= 10; i++) {
            orders.add(new Order(
                    i, 1000 * i, "600001",
                    true, LocalDate.now().plusDays(5), "UPI"
            ));
        }

        // Filter valid orders
        orders.stream()
                .filter(validOrder)
                .forEach(System.out::println);

        // Print invalid orders
        System.out.println("Invalid Orders:");

        orders.stream()
                .filter(invalidOrder)
                .forEach(System.out::println);
    }
}

