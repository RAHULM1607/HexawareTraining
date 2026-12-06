package Day16assign;


class PaymentException extends Exception {

    public PaymentException(String message) {
        super(message);
    }
}

class ValidationException extends PaymentException {

    public ValidationException(String message) {
        super(message);
    }
}

class ReconciliationException extends PaymentException {

    public ReconciliationException(String message) {
        super(message);
    }
}

public class Task3 {

    static void validatePayment(double amount)
            throws ValidationException {

        if (amount <= 0) {
            throw new ValidationException(
                    "Invalid payment amount"
            );
        }

        System.out.println("Payment validation successful");
    }

    static void reconcilePayment(boolean matched)
            throws ReconciliationException {

        if (!matched) {
            throw new ReconciliationException(
                    "Payment reconciliation failed"
            );
        }

        System.out.println("Payment reconciled successfully");
    }

    public static void main(String[] args) {

        try {

            validatePayment(-500);

            reconcilePayment(false);

        } catch (ValidationException e) {

            System.out.println(
                    "Validation Error: " + e.getMessage()
            );

        } catch (ReconciliationException e) {

            System.out.println(
                    "Reconciliation Error: " + e.getMessage()
            );

        } catch (PaymentException e) {

            System.out.println(
                    "Payment Error: " + e.getMessage()
            );
        }
    }
}

