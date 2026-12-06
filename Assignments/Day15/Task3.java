package Day15assign;


import java.util.function.Function;
import java.util.function.BiFunction;
import java.util.function.UnaryOperator;

public class Task3 {
    public static void main(String[] args) {

        Order order = new Order(
                101, 5000, "600001",
                true, java.time.LocalDate.now().plusDays(5), "UPI"
        );

        // Function: Get original amount
        Function<Order, Double> getAmount =
                o -> o.amount;

        // UnaryOperator: Apply 10% discount
        UnaryOperator<Double> discount =
                amount -> amount - (amount * 0.10);

        // BiFunction: Calculate tax
        BiFunction<Double, Double, Double> calculateTax =
                (amount, rate) -> amount * rate;

        double originalAmount = getAmount.apply(order);

        double discountedAmount =
                discount.apply(originalAmount);

        double tax = calculateTax.apply(discountedAmount, 0.18);

        double payableAmount = discountedAmount + tax;

        System.out.println("Original Amount: " + originalAmount);
        System.out.println("Discount: " +
                (originalAmount - discountedAmount));
        System.out.println("Tax: " + tax);
        System.out.println("Payable Amount: " + payableAmount);
    }
}

