package Day16assign;


public class Task4B {

    public static void main(String[] args) {

        System.out.println("Payment Processing Started");

        try {

            String amount = "500";

            int paymentAmount = Integer.parseInt(amount);

            System.out.println("Payment Amount: " + paymentAmount);

            int result = paymentAmount / 0;

            System.out.println("Result: " + result);

        } catch (NumberFormatException e) {

            System.out.println("Error: Invalid number format");

        } catch (ArithmeticException e) {

            System.out.println("Error: Cannot divide by zero");

        }

        System.out.println("Payment Processing Completed");
    }
}
