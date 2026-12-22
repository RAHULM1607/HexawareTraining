package dao;
import java.time.LocalDate;
public final class PrivacyRules {
    private PrivacyRules() {}
    public static LocalDate dueDate(LocalDate submitted) { return submitted.plusDays(30); }
    public static LocalDate retentionEnd(LocalDate start,int days) {
        if(days<=0) throw new IllegalArgumentException("Retention days must be positive");
        return start.plusDays(days);
    }
    public static boolean consentValid(boolean active,LocalDate expiry,LocalDate today) {
        return active && (expiry==null || !expiry.isBefore(today));
    }
    public static boolean completedOnTime(LocalDate due,LocalDate completed) {
        return completed!=null && !completed.isAfter(due);
    }
    public static String escalate(String status,LocalDate due,LocalDate today) {
        return (!"COMPLETED".equalsIgnoreCase(status) && today.isAfter(due)) ? "ESCALATED" : status.toUpperCase();
    }
    public static boolean erasureAllowed(boolean legalHold) { return !legalHold; }
}
