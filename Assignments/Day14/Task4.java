package Day14assign;


import java.util.*;

class Ticket4 {
    int ticketNo;
    String user;
    String category;

    Ticket4(int ticketNo, String user, String category) {
        this.ticketNo = ticketNo;
        this.user = user;
        this.category = category;
    }
}

public class Task4 {
    public static void main(String[] args) {

        List<Ticket4> tickets = new ArrayList<>();

        tickets.add(new Ticket(101, "Rahul", "Technical"));
        tickets.add(new Ticket(102, "Arun", "Payment"));
        tickets.add(new Ticket(103, "Priya", "Technical"));
        tickets.add(new Ticket(104, "Rahul", "Payment"));
        tickets.add(new Ticket(105, "Arun", "Technical"));
        tickets.add(new Ticket(106, "Divya", "Account"));

        // Category report using HashMap
        Map<String, Integer> categoryMap = new HashMap<>();

        // User report using TreeMap
        Map<String, Integer> userMap = new TreeMap<>();

        for (Ticket4 t : tickets) {

            categoryMap.put(
                    t.category,
                    categoryMap.getOrDefault(t.category, 0) + 1
            );

            userMap.put(
                    t.user,
                    userMap.getOrDefault(t.user, 0) + 1
            );
        }

        System.out.println("Category Report:");
        System.out.println(categoryMap);

        System.out.println("User Report:");
        System.out.println(userMap);
    }
}

