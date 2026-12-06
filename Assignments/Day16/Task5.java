package Day16assign;


import java.util.*;
import java.util.stream.Collectors;

class Payment {

    String paymentId;
    double amount;
    String paymentMode;

    Payment(String paymentId, double amount, String paymentMode) {
        this.paymentId = paymentId;
        this.amount = amount;
        this.paymentMode = paymentMode;
    }
}

class ErrorRecord {

    String errorType;

    ErrorRecord(String errorType) {
        this.errorType = errorType;
    }
}

public class Task5 {

    public static void main(String[] args) {

        // Payment records
        List<Payment> payments = new ArrayList<>();

        payments.add(new Payment("P101", 5000, "UPI"));
        payments.add(new Payment("P102", 2500, "CARD"));
        payments.add(new Payment("P103", 3000, "UPI"));
        payments.add(new Payment("P104", 1500, "CASH"));
        payments.add(new Payment("P105", 2000, "CARD"));
        payments.add(new Payment("P106", 1000, "UPI"));

        // Error records
        List<ErrorRecord> errors = new ArrayList<>();

        errors.add(new ErrorRecord("NumberFormatException"));
        errors.add(new ErrorRecord("InvalidAmountException"));
        errors.add(new ErrorRecord("NumberFormatException"));
        errors.add(new ErrorRecord("IOException"));
        errors.add(new ErrorRecord("InvalidAmountException"));

        // TASK 1: Count failures per error type

        Map<String, Long> failureCount =
                errors.stream()
                        .collect(Collectors.groupingBy(
                                e -> e.errorType,
                                Collectors.counting()
                        ));

        System.out.println("Failures Per Error Type:");

        failureCount.forEach((type, count) -> {
            System.out.println(type + " = " + count);
        });

        // TASK 2: Total amount per payment mode

        Map<String, Double> totalAmount =
                payments.stream()
                        .collect(Collectors.groupingBy(
                                p -> p.paymentMode,
                                Collectors.summingDouble(
                                        p -> p.amount
                                )
                        ));

        System.out.println("\nTotal Amount Per Payment Mode:");

        totalAmount.forEach((mode, total) -> {
            System.out.println(mode + " = " + total);
        });

    }
}

