package Day16assign;


public class Task4 {

    public static void main(String[] args) {

        System.out.println("Payment File Processing Started");

        // Example 1: Swallowed exception fixed
        try {

            int amount = Integer.parseInt("abc");

            System.out.println("Amount: " + amount);

        } catch (NumberFormatException e) {

            System.out.println("Invalid amount format");
            System.out.println("Cause: " + e.getMessage());
        }

        // Example 2: Broad exception catching fixed
        try {

            int paymentAmount = 500;

            int result = paymentAmount / 0;

            System.out.println("Result: " + result);

        } catch (ArithmeticException e) {

            System.out.println("Arithmetic Error: " + e.getMessage());

        } catch (NumberFormatException e) {

            System.out.println("Number Format Error: " + e.getMessage());
        }

        System.out.println("Payment File Processing Completed");
    }
}

