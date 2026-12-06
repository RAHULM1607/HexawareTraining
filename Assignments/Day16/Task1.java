package Day16assign;


import java.io.*;

class InvalidAmountException extends Exception {

    public InvalidAmountException(String message, Throwable cause) {
        super(message, cause);
    }
}

public class Task1 {

    public static void main(String[] args) {

        int success = 0;
        int failure = 0;

        try (BufferedReader br =
                     new BufferedReader(new FileReader("payments.csv"))) {

            String line;
            br.readLine(); // Skip header

            while ((line = br.readLine()) != null) {

                try {
                    String[] data = line.split(",");

                    String paymentId = data[0];
                    double amount;

                    try {
                        amount = Double.parseDouble(data[1]);

                    } catch (NumberFormatException e) {

                        throw new InvalidAmountException(
                                "Invalid amount for " + paymentId, e
                        );
                    }

                    if (amount <= 0) {
                        throw new InvalidAmountException(
                                "Amount must be positive for " + paymentId,
                                null
                        );
                    }

                    System.out.println(
                            "Valid Payment: " + paymentId +
                                    " Amount: " + amount
                    );

                    success++;

                } catch (InvalidAmountException e) {

                    failure++;

                    System.out.println("Error: " + e.getMessage());

                    if (e.getCause() != null) {
                        System.out.println(
                                "Original Cause: " +
                                        e.getCause().getClass().getSimpleName()
                        );
                    }
                }
            }

        } catch (IOException e) {
            System.out.println("File Error: " + e.getMessage());
        }

        System.out.println("\nTotal Successful: " + success);
        System.out.println("Total Failed: " + failure);
    }
}

