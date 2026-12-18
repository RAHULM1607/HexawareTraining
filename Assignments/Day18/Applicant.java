package com.example.bank.loan;

public record Applicant(
        String applicantId,
        int age,
        double annualIncome,
        int creditScore,
        double debtToIncomeRatio,
        double requestedLoanAmount,
        int yearsEmployed
) {}