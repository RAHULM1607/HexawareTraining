package Day14assign;


import java.util.*;

class Ticket3 {
    int ticketNo;
    String user;
    boolean resolved;

    Ticket3(int ticketNo, String user, boolean resolved) {
        this.ticketNo = ticketNo;
        this.user = user;
        this.resolved = resolved;
    }

    public String toString() {
        return ticketNo + " " + user + " Resolved: " + resolved;
    }
}

public class Task5 {
    public static void main(String[] args) {

        List<Ticket3> tickets = new ArrayList<>();

        tickets.add(new Ticket(101, "Rahul", false));
        tickets.add(new Ticket(102, "Arun", true));
        tickets.add(new Ticket(103, "Priya", false));
        tickets.add(new Ticket(104, "Divya", true));
        tickets.add(new Ticket(105, "Kumar", false));

        System.out.println("Before Removing:");

        for (Ticket3 t : tickets) {
            System.out.println(t);
        }

        Iterator<Ticket3> itr = tickets.iterator();

        while (itr.hasNext()) {

            Ticket3 t = itr.next();

            if (t.resolved) {
                itr.remove();
            }
        }

        System.out.println("\nAfter Removing Resolved Tickets:");

        for (Ticket3 t : tickets) {
            System.out.println(t);
        }
    }
}
