package Day15assign;


public class Task5 {
    public static void main(String[] args) {

        int discount = 10;

        // Anonymous Inner Class
        Runnable r1 = new Runnable() {
            @Override
            public void run() {
                System.out.println(
                        "Discount: " + discount + "%"
                );
            }
        };

        r1.run();

        // Lambda Expression
        Runnable r2 = () -> {
            System.out.println(
                    "Discount: " + discount + "%"
            );
        };

        r2.run();
    }
}

