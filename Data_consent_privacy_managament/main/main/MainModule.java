package main;
import dao.*;
import entity.*;
import exception.*;
import util.DBConnection;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;
public class MainModule {
    private static final Scanner in=new Scanner(System.in);
    private static final PrivacyService service=new PrivacyServiceImpl();
    public static void main(String[] args){
        try(Connection c=DBConnection.getConnection()){System.out.println("Database connected.");}
        catch(SQLException e){System.out.println("Cannot connect to database: "+e.getMessage());return;}
        boolean run=true;
        while(run){
            System.out.println("""
            ===== DATA PRIVACY & CONSENT SYSTEM =====
            1 Register principal       2 Register purpose
            3 Register data category   4 Link purpose/category
            5 Capture consent          6 Withdraw consent
            7 Check processing         8 Submit rights request
            9 Update request status    10 Consent-rate report
            11 Deadline report         12 Retention report
            0 Exit
            """);
            int choice=number("Choice: ");
            try{
                switch(choice){
                    case 1->{int id=service.registerPrincipal(new DataPrincipal(0,ask("Name: "),ask("Email: "),ask("Phone: "),null));System.out.println("Created principal ID "+id);}
                    case 2->{int id=service.registerPurpose(new ProcessingPurpose(0,ask("Purpose: "),ask("Description: ")));System.out.println("Created purpose ID "+id);}
                    case 3->{int id=service.registerCategory(new DataCategory(0,ask("Category: "),ask("Description: ")));System.out.println("Created category ID "+id);}
                    case 4->{service.linkPurposeCategory(number("Purpose ID: "),number("Category ID: "));System.out.println("Link created.");}
                    case 5->{int pid=number("Principal ID: "),pur=number("Purpose ID: ");String d=ask("Expiry YYYY-MM-DD (blank=no expiry): ");LocalDate date=d.isBlank()?null:LocalDate.parse(d);System.out.println("Consent ID "+service.captureConsent(pid,pur,date));}
                    case 6->{service.withdrawConsent(number("Principal ID: "),number("Purpose ID: "));System.out.println("Consent withdrawn.");}
                    case 7->{System.out.println("Allowed: "+service.checkPermission(number("Principal ID: "),number("Purpose ID: ")));}
                    case 8->{int id=service.submitRequest(number("Principal ID: "),ask("ACCESS or ERASURE: "));System.out.println("Request ID "+id);}
                    case 9->{service.updateRequest(number("Request ID: "),ask("Status: "));System.out.println("Status updated.");}
                    case 10->show("Consent rate",service.reportConsentRate());
                    case 11->show("Completed within deadline",service.reportCompletedOnTime());
                    case 12->show("Past retention",service.reportExpiredRetention());
                    case 0->run=false;
                    default->System.out.println("Choose a listed option.");
                }
            }catch(PrivacySystemException|SQLException|IllegalArgumentException e){System.out.println("Error: "+e.getMessage());}
        }
        System.out.println("Goodbye.");
    }
    private static String ask(String prompt){System.out.print(prompt);return in.nextLine().trim();}
    private static int number(String prompt){while(true){try{return Integer.parseInt(ask(prompt));}catch(NumberFormatException e){System.out.println("Enter a valid integer.");}}}
    private static void show(String title,List<String> rows){System.out.println("--- "+title+" ---");if(rows.isEmpty())System.out.println("No records.");else rows.forEach(System.out::println);}
}
