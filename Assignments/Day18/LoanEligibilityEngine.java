package com.example.bank.loan;

public class LoanEligibilityEngine {

    public static final int MIN_AGE = 21;
    public static final int MIN_CREDIT_SCORE = 650;
    public static final double MIN_ANNUAL_INCOME = 30_000.0;
    public static final double MAX_DTI_RATIO = 0.45;
    public static final int MIN_EMPLOYMENT_YEARS = 1;
    public static final double MAX_LOAN_TO_INCOME_MULTIPLIER = 4.0;

    public LoanDecision evaluate(Applicant applicant) {
        validate(applicant);

        // Rule 1: Minimum age
        if (applicant.age() < MIN_AGE) {
            return LoanDecision.rejected("AGE_BELOW_MIN");
        }

        // Rule 3: Minimum annual income
        if (applicant.annualIncome() < MIN_ANNUAL_INCOME) {
            return LoanDecision.rejected("INSUFFICIENT_INCOME");
        }

        // Rule 4: Debt-to-income cap
        if (applicant.debtToIncomeRatio() > MAX_DTI_RATIO) {
            return LoanDecision.rejected("HIGH_DTI");
        }

        // Rule 5: Employment tenure
        if (applicant.yearsEmployed() < MIN_EMPLOYMENT_YEARS) {
            return LoanDecision.rejected("INSUFFICIENT_TENURE");
        }

        // Rule 6: Max loan-to-income ratio
        if (applicant.requestedLoanAmount() > applicant.annualIncome() * MAX_LOAN_TO_INCOME_MULTIPLIER) {
            return LoanDecision.rejected("LOAN_EXCEEDS_LIMIT");
        }

        // Rule 2: Credit-score bands
        String tier = classifyCreditScore(applicant.creditScore());
        if ("REJECTED".equals(tier)) {
            return LoanDecision.rejected("LOW_CREDIT_SCORE");
        }

        return LoanDecision.approved(tier);
    }

    public String classifyCreditScore(int creditScore) {
        if (creditScore < 300 || creditScore > 850) {
            throw new IllegalArgumentException("Credit score must be between 300 and 850: " + creditScore);
        }
        if (creditScore >= 750) {
            return "PRIME";
        }
        if (creditScore >= MIN_CREDIT_SCORE) {
            return "STANDARD";
        }
        return "REJECTED";
    }

    private void validate(Applicant applicant) {
        if (applicant == null) {
            throw new IllegalArgumentException("Applicant must not be null");
        }
        if (applicant.age() < 0) {
            throw new IllegalArgumentException("Age must not be negative");
        }
        if (applicant.annualIncome() < 0) {
            throw new IllegalArgumentException("Annual income must not be negative");
        }
        if (applicant.debtToIncomeRatio() < 0.0 || applicant.debtToIncomeRatio() > 1.0) {
            throw new IllegalArgumentException("DTI ratio must be between 0.0 and 1.0");
        }
        if (applicant.requestedLoanAmount() <= 0) {
            throw new IllegalArgumentException("Requested loan amount must be positive");
        }
        if (applicant.yearsEmployed() < 0) {
            throw new IllegalArgumentException("Employment years must not be negative");
        }
        classifyCreditScore(applicant.creditScore());
    }
}