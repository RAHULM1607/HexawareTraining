package Day15assign;


import java.util.function.Predicate;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

public class Task1 {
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

        Order order = new Order(
                101, 2000, "600001",
                true, LocalDate.now().plusDays(5), "UPI"
        );

        System.out.println(amountCheck.test(order));
        System.out.println(pincodeCheck.test(order));
        System.out.println(stockCheck.test(order));
        System.out.println(couponCheck.test(order));
        System.out.println(paymentCheck.test(order));
    }
}

