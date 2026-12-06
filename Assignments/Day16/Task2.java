package Day16assign;


import java.io.*;

class AuditWriter implements AutoCloseable {

    public void write(String message) {
        System.out.println("Audit: " + message);
    }

    @Override
    public void close() {
        System.out.println("AuditWriter closed");
    }
}

public class Task2 {

    public static void main(String[] args) {

        try (
                BufferedReader br =
                        new BufferedReader(new FileReader("payments.csv"));

                AuditWriter audit = new AuditWriter()
        ) {

            System.out.println("Reading payment file...");

            String line;

            while ((line = br.readLine()) != null) {
                audit.write("Processed: " + line);
            }

        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }

        System.out.println("Program completed");
    }
}

