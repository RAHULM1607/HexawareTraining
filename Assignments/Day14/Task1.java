package Day14assign;


import java.util.*;

class Ticket {
    int ticketNo;
    String user;
    String summary;

    Ticket(int ticketNo, String user, String summary) {
        this.ticketNo = ticketNo;
        this.user = user;
        this.summary = summary;
    }

    @Override
    public boolean equals(Object obj) {
        Ticket t = (Ticket) obj;

        return user.equalsIgnoreCase(t.user) &&
                summary.equalsIgnoreCase(t.summary);
    }

    @Override
    public int hashCode() {
        return Objects.hash(
                user.toLowerCase(),
                summary.toLowerCase()
        );
    }

    public String toString() {
        return ticketNo + " " + user + " " + summary;
    }
}

public class Task1 {
    public static void main(String[] args) {

        LinkedHashSet<Ticket> tickets = new LinkedHashSet<>();

        tickets.add(new Ticket(101, "Rahul", "Login Issue"));
        tickets.add(new Ticket(102, "Arun", "Payment Failed"));
        tickets.add(new Ticket(103, "Priya", "App Crash"));
        tickets.add(new Ticket(104, "Rahul", "Login Issue"));
        tickets.add(new Ticket(105, "Arun", "Network Error"));
        tickets.add(new Ticket(106, "Priya", "App Crash"));

        System.out.println("Unique Tickets:");

        for (Ticket t : tickets) {
            System.out.println(t);
        }
    }
}

