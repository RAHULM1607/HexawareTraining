package bank.loan;

import com.example.bank.loan.Applicant;
import com.example.bank.loan.LoanDecision;
import com.example.bank.loan.LoanEligibilityEngine;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Loan Eligibility Engine Regression Suite")
class LoanEligibilityEngineTest {

    private LoanEligibilityEngine engine;
    private Applicant baselineApplicant;

    @BeforeEach
    void setUp() {
        engine = new LoanEligibilityEngine();
        baselineApplicant = new Applicant(
                "APP-1001",
                30,
                100_000.0,
                760,
                0.25,
                250_000.0,
                3
        );
    }

    @AfterEach
    void tearDown() {
        baselineApplicant = null;
        engine = null;
    }

    @Test
    @Tag("smoke")
    @Tag("regression")
    @DisplayName("R1/R2 Positive: Prime applicant is approved")
    void shouldApprovePrimeApplicant() {
        LoanDecision decision = engine.evaluate(baselineApplicant);

        assertAll("Prime approval assertions",
                () -> assertTrue(decision.approved()),
                () -> assertEquals("PRIME", decision.tier()),
                () -> assertEquals("APPROVED", decision.reasonCode())
        );
    }

    @Test
    @Tag("regression")
    @DisplayName("R1 Boundary: Age 21 is eligible")
    void shouldAllowMinimumAgeBoundary() {
        Applicant applicant = new Applicant("APP-1002", 21, 100_000.0, 720, 0.30, 100_000.0, 2);

        LoanDecision decision = engine.evaluate(applicant);

        assertAll(
                () -> assertTrue(decision.approved()),
                () -> assertEquals("STANDARD", decision.tier())
        );
    }

    @Test
    @Tag("regression")
    @DisplayName("R1 Negative: Age below 21 is rejected")
    void shouldRejectUnderageApplicant() {
        Applicant applicant = new Applicant("APP-1003", 20, 100_000.0, 760, 0.20, 100_000.0, 2);

        LoanDecision decision = engine.evaluate(applicant);

        assertAll(
                () -> assertFalse(decision.approved()),
                () -> assertEquals("NONE", decision.tier()),
                () -> assertEquals("AGE_BELOW_MIN", decision.reasonCode())
        );
    }

    @ParameterizedTest(name = "Credit score {0} -> tier {1}")
    @CsvSource({
            "850, PRIME",
            "750, PRIME",
            "749, STANDARD",
            "650, STANDARD",
            "649, REJECTED",
            "300, REJECTED"
    })
    @Tag("smoke")
    @Tag("regression")
    @DisplayName("R2 Parameterized (@CsvSource): Credit-score bands and boundaries")
    void shouldClassifyCreditScoreBands(int score, String expectedTier) {
        assertEquals(expectedTier, engine.classifyCreditScore(score));
    }

    @ParameterizedTest(name = "Invalid credit score {0} throws IllegalArgumentException")
    @ValueSource(ints = {-1, 0, 299, 851, 1200})
    @Tag("regression")
    @DisplayName("R2 Edge (@ValueSource): Out-of-range credit scores throw exception")
    void shouldThrowOnOutOfRangeCreditScores(int invalidScore) {
        assertThrows(IllegalArgumentException.class, () -> engine.classifyCreditScore(invalidScore));
    }

    @Test
    @Tag("regression")
    @DisplayName("R2 Negative: Credit score below 650 rejects loan evaluation")
    void shouldRejectWhenCreditScoreBelowMinimum() {
        Applicant applicant = new Applicant("APP-1004", 30, 100_000.0, 620, 0.20, 100_000.0, 2);

        LoanDecision decision = engine.evaluate(applicant);

        assertAll(
                () -> assertFalse(decision.approved()),
                () -> assertEquals("NONE", decision.tier()),
                () -> assertEquals("LOW_CREDIT_SCORE", decision.reasonCode())
        );
    }

    @Test
    @Tag("regression")
    @DisplayName("R3 Boundary: Income exactly 30,000 is eligible")
    void shouldAllowMinimumIncomeBoundary() {
        Applicant applicant = new Applicant("APP-1005", 28, 30_000.0, 700, 0.20, 60_000.0, 2);

        LoanDecision decision = engine.evaluate(applicant);

        assertTrue(decision.approved());
    }

    @Test
    @Tag("regression")
    @DisplayName("R3 Negative: Income below 30,000 is rejected")
    void shouldRejectLowIncomeApplicant() {
        Applicant applicant = new Applicant("APP-1006", 28, 29_999.0, 750, 0.20, 50_000.0, 2);

        LoanDecision decision = engine.evaluate(applicant);

        assertAll(
                () -> assertFalse(decision.approved()),
                () -> assertEquals("INSUFFICIENT_INCOME", decision.reasonCode())
        );
    }

    @Test
    @Tag("regression")
    @DisplayName("R4 Boundary: DTI ratio exactly 0.45 is eligible")
    void shouldAllowMaxDtiBoundary() {
        Applicant applicant = new Applicant("APP-1007", 32, 100_000.0, 750, 0.45, 200_000.0, 3);

        LoanDecision decision = engine.evaluate(applicant);

        assertTrue(decision.approved());
    }

    @Test
    @Tag("regression")
    @DisplayName("R4 Negative: DTI ratio above 0.45 is rejected")
    void shouldRejectHighDtiApplicant() {
        Applicant applicant = new Applicant("APP-1008", 32, 100_000.0, 750, 0.46, 200_000.0, 3);

        LoanDecision decision = engine.evaluate(applicant);

        assertAll(
                () -> assertFalse(decision.approved()),
                () -> assertEquals("HIGH_DTI", decision.reasonCode())
        );
    }

    @Test
    @Tag("regression")
    @DisplayName("R5 Boundary: 1 year of employment is eligible")
    void shouldAllowMinimumEmploymentTenure() {
        Applicant applicant = new Applicant("APP-1009", 25, 80_000.0, 710, 0.25, 100_000.0, 1);

        LoanDecision decision = engine.evaluate(applicant);

        assertTrue(decision.approved());
    }

    @Test
    @Tag("regression")
    @DisplayName("R5 Negative: 0 years of employment is rejected")
    void shouldRejectZeroEmploymentTenure() {
        Applicant applicant = new Applicant("APP-1010", 25, 80_000.0, 710, 0.25, 100_000.0, 0);

        LoanDecision decision = engine.evaluate(applicant);

        assertAll(
                () -> assertFalse(decision.approved()),
                () -> assertEquals("INSUFFICIENT_TENURE", decision.reasonCode())
        );
    }

    @Test
    @Tag("regression")
    @DisplayName("R6 Boundary: Loan at exactly 4x income is eligible")
    void shouldAllowMaxLoanToIncomeBoundary() {
        Applicant applicant = new Applicant("APP-1011", 34, 100_000.0, 770, 0.25, 400_000.0, 5);

        LoanDecision decision = engine.evaluate(applicant);

        assertTrue(decision.approved());
    }

    @Test
    @Tag("regression")
    @DisplayName("R6 Edge: Loan exceeding 4x income is rejected")
    void shouldRejectLoanExceedingMultiplier() {
        Applicant applicant = new Applicant("APP-1012", 34, 100_000.0, 770, 0.25, 400_001.0, 5);

        LoanDecision decision = engine.evaluate(applicant);

        assertAll(
                () -> assertFalse(decision.approved()),
                () -> assertEquals("LOAN_EXCEEDS_LIMIT", decision.reasonCode())
        );
    }

    @Test
    @Tag("regression")
    @DisplayName("Validation: Null applicant throws IllegalArgumentException")
    void shouldThrowOnNullApplicant() {
        assertThrows(IllegalArgumentException.class, () -> engine.evaluate(null));
    }

    @Test
    @Tag("regression")
    @DisplayName("Validation: Negative age throws IllegalArgumentException")
    void shouldThrowOnNegativeAge() {
        Applicant invalid = new Applicant("APP-1013", -5, 80_000.0, 750, 0.20, 100_000.0, 2);
        assertThrows(IllegalArgumentException.class, () -> engine.evaluate(invalid));
    }

    @Test
    @Tag("regression")
    @DisplayName("Validation: Negative income throws IllegalArgumentException")
    void shouldThrowOnNegativeIncome() {
        Applicant invalid = new Applicant("APP-1014", 30, -1.0, 750, 0.20, 100_000.0, 2);
        assertThrows(IllegalArgumentException.class, () -> engine.evaluate(invalid));
    }

    @Test
    @Tag("regression")
    @DisplayName("Validation: Invalid DTI or loan amount throws IllegalArgumentException")
    void shouldThrowOnInvalidDtiOrLoanAmount() {
        Applicant badDti = new Applicant("APP-1015", 30, 80_000.0, 750, 1.2, 100_000.0, 2);
        Applicant badLoan = new Applicant("APP-1016", 30, 80_000.0, 750, 0.2, 0.0, 2);
        Applicant badTenure = new Applicant("APP-1017", 30, 80_000.0, 750, 0.2, 100_000.0, -1);

        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> engine.evaluate(badDti)),
                () -> assertThrows(IllegalArgumentException.class, () -> engine.evaluate(badLoan)),
                () -> assertThrows(IllegalArgumentException.class, () -> engine.evaluate(badTenure))
        );
    }

    @Test
    @Disabled("Blocked pending Day 12 credit-bureau API contract for co-applicant debt aggregation")
    @Tag("regression")
    @DisplayName("Co-applicant joint DTI calculation")
    void shouldEvaluateJointApplicantDti() {
        // Pending external spec
    }
}