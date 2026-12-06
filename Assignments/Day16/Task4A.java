package Day16assign;


public class Task4A {

    public static void main(String[] args) {

        System.out.println("Payment Processing Started");

        try {

            String amount = "abc";

            int paymentAmount = Integer.parseInt(amount);

            System.out.println("Payment Amount: " + paymentAmount);

        } catch (NumberFormatException e) {

            // Correctly handle the exception
            System.out.println("Error: Invalid payment amount");

            System.out.println("Reason: " + e.getMessage());

            e.printStackTrace();
        }

        System.out.println("Payment Processing Completed");
    }
}
