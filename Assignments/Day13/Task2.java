package Day13assignment;
record customer(String name, String email, String phone) {
}

public class Task2 {
    public static void main(String[] args) {

        customer c1 = new customer(
                "Rahul", "rahul@gmail.com", "9876543210");

        customer c2 = new customer(
                "Rahul", "rahul@gmail.com", "9876543210");

        System.out.println(c1);

        System.out.println("Are equal? " + c1.equals(c2));

        System.out.println("Hashcode 1: " + c1.hashCode());
        System.out.println("Hashcode 2: " + c2.hashCode());
    }
}
