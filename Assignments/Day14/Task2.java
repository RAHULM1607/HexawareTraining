package Day14assign;


import java.util.*;

class Ticket1 {
    int ticketNo;
    int priority;
    int creationTime;

    Ticket1(int ticketNo, int priority, int creationTime) {
        this.ticketNo = ticketNo;
        this.priority = priority;
        this.creationTime = creationTime;
    }

    public String toString() {
        return "Ticket: " + ticketNo +
                " Priority: " + priority +
                " Time: " + creationTime;
    }
}

public class Task2 {
    public static void main(String[] args) {

        List<Ticket2> tickets = new ArrayList<>();

        tickets.add(new Ticket(103, 3, 5));
        tickets.add(new Ticket(101, 5, 2));
        tickets.add(new Ticket(104, 5, 1));
        tickets.add(new Ticket(102, 4, 3));
        tickets.add(new Ticket(105, 3, 2));

        tickets.sort(
                Comparator.comparingInt((Ticket2 t) -> t.priority)
                        .reversed()
                        .thenComparingInt(t -> t.creationTime)
                        .thenComparingInt(t -> t.ticketNo)
        );

        System.out.println("Sorted Tickets:");

        for (Ticket2 t : tickets) {
            System.out.println(t);
        }
    }
}

