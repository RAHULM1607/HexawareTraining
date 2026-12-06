package Day13assignment;
interface Notifier {

    void send(String message);

    default void receipt() {
        System.out.println("Message sent successfully");
    }

    static void info() {
        System.out.println("Notification Service");
    }
}

class EmailNotifier implements Notifier {

    public void send(String message) {
        System.out.println("Email: " + message);
    }
}

class SmsNotifier implements Notifier {

    public void send(String message) {
        System.out.println("SMS: " + message);
    }
}

public class Task4 {
    public static void main(String[] args) {

        EmailNotifier email = new EmailNotifier();

        email.send("Welcome Rahul");
        email.receipt();

        SmsNotifier sms = new SmsNotifier();

        sms.send("Your OTP is 1234");
        sms.receipt();

        Notifier.info();
    }
}
