package Day13assignment;
// Marker interface
interface Verified {
}

class Customers implements Verified {
    String name = "Rahul";
}


// Functional interface
@FunctionalInterface
interface Greeting {
    void sayHello(String name);
}

public class Task5 {
    public static void main(String[] args) {

        // Marker interface
        Customers c = new Customers();

        if (c instanceof Verified) {
            System.out.println("Customer is verified");
        }

        // Functional interface using Lambda
        Greeting g = (name) -> {
            System.out.println("Hello " + name);
        };

        g.sayHello("Rahul");
    }
}
