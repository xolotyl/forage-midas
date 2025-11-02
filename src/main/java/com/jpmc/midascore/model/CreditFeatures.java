package com.jpmc.midascore.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreditFeatures {
    private double requestedAmount;
    private double annualIncome;
    private double creditScore;
    private double debtToIncomeRatio;
    private double employmentLengthMonths;
    private double numberOfCreditLines;
    private double creditUtilizationRatio;
    private double numberOfDelinquencies;
    private double numberOfInquiries;
    private double totalDebt;
    private double loanToIncomeRatio;
    private double averageDebtPerCreditLine;

    public double[] toArray() {
        return new double[]{
            requestedAmount,
            annualIncome,
            creditScore,
            debtToIncomeRatio,
            employmentLengthMonths,
            numberOfCreditLines,
            creditUtilizationRatio,
            numberOfDelinquencies,
            numberOfInquiries,
            totalDebt,
            loanToIncomeRatio,
            averageDebtPerCreditLine
        };
    }

    public static String[] getFeatureNames() {
        return new String[]{
            "Requested Amount",
            "Annual Income",
            "Credit Score",
            "Debt-to-Income Ratio",
            "Employment Length (Months)",
            "Number of Credit Lines",
            "Credit Utilization Ratio",
            "Number of Delinquencies",
            "Number of Inquiries",
            "Total Debt",
            "Loan-to-Income Ratio",
            "Average Debt per Credit Line"
        };
    }
}
