
package Day13assignment;
public class Task3 {
    public static void main(String[] args) {

        // Trim
        String name = "  Rahul Kumar  ";
        System.out.println(name.trim());

        // Normalize email
        String email = " RAHUL@GMAIL.COM ";
        System.out.println(email.trim().toLowerCase());

        // Split full name
        String[] parts = name.trim().split("\\s+");

        System.out.println("First name: " + parts[0]);
        System.out.println("Last name: " + parts[1]);

        // Mask phone number
        String phone = "9876543210";

        String masked = "******" +
                phone.substring(phone.length() - 4);

        System.out.println(masked);

        // String immutability
        String s = "Hello";
        s.concat(" World");

        System.out.println(s);

        s = s.concat(" World");
        System.out.println(s);

        // String Constant Pool
        String a = "Java";
        String b = "Java";
        String c = new String("Java");

        System.out.println(a == b);
        System.out.println(a == c);
        System.out.println(a.equals(c));
    }
}
