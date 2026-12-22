package tests;
import dao.PrivacyRules;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;
class PrivacyRulesTest {
    LocalDate d=LocalDate.of(2026,12,19);
    @Test void dueDateThirtyDays(){assertEquals(d.plusDays(30),PrivacyRules.dueDate(d));}
    @Test void dueDateAcrossYear(){assertEquals(LocalDate.of(2027,1,30),PrivacyRules.dueDate(LocalDate.of(2026,12,31)));}
    @Test void onDueDateIsOnTime(){assertTrue(PrivacyRules.completedOnTime(d,d));}
    @Test void beforeDueDateIsOnTime(){assertTrue(PrivacyRules.completedOnTime(d,d.minusDays(1)));}
    @Test void afterDueDateIsLate(){assertFalse(PrivacyRules.completedOnTime(d,d.plusDays(1)));}
    @Test void noCompletionIsNotOnTime(){assertFalse(PrivacyRules.completedOnTime(d,null));}
    @Test void activeNoExpiryValid(){assertTrue(PrivacyRules.consentValid(true,null,d));}
    @Test void activeFutureExpiryValid(){assertTrue(PrivacyRules.consentValid(true,d.plusDays(1),d));}
    @Test void expiryTodayValid(){assertTrue(PrivacyRules.consentValid(true,d,d));}
    @Test void expiredConsentInvalid(){assertFalse(PrivacyRules.consentValid(true,d.minusDays(1),d));}
    @Test void withdrawnConsentInvalid(){assertFalse(PrivacyRules.consentValid(false,null,d));}
    @Test void retentionEndAddsDays(){assertEquals(d.plusDays(365),PrivacyRules.retentionEnd(d,365));}
    @Test void zeroRetentionRejected(){assertThrows(IllegalArgumentException.class,()->PrivacyRules.retentionEnd(d,0));}
    @Test void negativeRetentionRejected(){assertThrows(IllegalArgumentException.class,()->PrivacyRules.retentionEnd(d,-2));}
    @Test void legalHoldBlocksErasure(){assertFalse(PrivacyRules.erasureAllowed(true));}
    @Test void noHoldAllowsErasure(){assertTrue(PrivacyRules.erasureAllowed(false));}
    @Test void overdueInProgressEscalates(){assertEquals("ESCALATED",PrivacyRules.escalate("IN_PROGRESS",d.minusDays(1),d));}
    @Test void completedDoesNotEscalate(){assertEquals("COMPLETED",PrivacyRules.escalate("COMPLETED",d.minusDays(1),d));}
}
