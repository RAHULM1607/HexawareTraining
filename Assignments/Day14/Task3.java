package Day14assign;


import java.util.*;

class Ticket2 {
    int ticketNo;
    int priority;
    int creationTime;

    Ticket2(int ticketNo, int priority, int creationTime) {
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

public class Task3 {
    public static void main(String[] args) {

        PriorityQueue<Ticket> queue = new PriorityQueue<>(
                Comparator.comparingInt((Ticket t) -> t.priority)
                        .reversed()
                        .thenComparingInt(t -> t.creationTime)
                        .thenComparingInt(t -> t.ticketNo)
        );

        queue.add(new Ticket(101, 3, 5));
        queue.add(new Ticket(102, 5, 2));
        queue.add(new Ticket(103, 4, 3));
        queue.add(new Ticket(104, 5, 1));
        queue.add(new Ticket(105, 2, 4));

        System.out.println("Serving Tickets:");

        while (!queue.isEmpty()) {
            System.out.println(queue.poll());
        }
    }
}

