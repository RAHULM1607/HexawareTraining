package com.example.bank.loan;

public record LoanDecision(
        boolean approved,
        String tier,
        String reasonCode
) {
    public static LoanDecision approved(String tier) {
        return new LoanDecision(true, tier, "APPROVED");
    }

    public static LoanDecision rejected(String reasonCode) {
        return new LoanDecision(false, "NONE", reasonCode);
    }
}