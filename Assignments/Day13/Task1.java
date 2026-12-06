package Day13assignment;


import java.util.*;

class Customer {
    String name;
    String email;

    Customer(String name, String email) {
        this.name = name;
        this.email = email;
    }

    @Override
    public boolean equals(Object obj) {
        Customer c = (Customer) obj;

        return email.trim().equalsIgnoreCase(
                c.email.trim()
        );
    }

    @Override
    public int hashCode() {
        return email.trim().toLowerCase().hashCode();
    }

    @Override
    public String toString() {
        return name + " - " + email;
    }
}

public class Task1 {
    public static void main(String[] args) {

        Customer c1 = new Customer(
                "Rahul", "RAHUL@gmail.com");

        Customer c2 = new Customer(
                "Rahul Kumar", "rahul@gmail.com");

        Customer c3 = new Customer(
                "Arun", "arun@gmail.com");

        HashSet<Customer> set = new HashSet<>();

        set.add(c1);
        set.add(c2);
        set.add(c3);

        for (Customer c : set) {
            System.out.println(c);
        }

        System.out.println("Total: " + set.size());
    }
}
