package com.jpmc.midascore.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreditApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false)
    private Double requestedAmount;

    @Column(nullable = false)
    private Double annualIncome;

    @Column(nullable = false)
    private Integer creditScore;

    @Column(nullable = false)
    private Double debtToIncomeRatio;

    @Column(nullable = false)
    private Integer employmentLengthMonths;

    @Column(nullable = false)
    private Integer numberOfCreditLines;

    @Column(nullable = false)
    private Double creditUtilizationRatio;

    @Column(nullable = false)
    private Integer numberOfDelinquencies;

    @Column(nullable = false)
    private Integer numberOfInquiries;

    @Column(nullable = false)
    private Double totalDebt;

    @Column(nullable = false)
    private LocalDateTime applicationDate;

    @Column
    private String purpose;

    public CreditApplication(Long userId, Double requestedAmount, Double annualIncome, 
                           Integer creditScore, Double debtToIncomeRatio, 
                           Integer employmentLengthMonths, Integer numberOfCreditLines,
                           Double creditUtilizationRatio, Integer numberOfDelinquencies,
                           Integer numberOfInquiries, Double totalDebt, String purpose) {
        this.userId = userId;
        this.requestedAmount = requestedAmount;
        this.annualIncome = annualIncome;
        this.creditScore = creditScore;
        this.debtToIncomeRatio = debtToIncomeRatio;
        this.employmentLengthMonths = employmentLengthMonths;
        this.numberOfCreditLines = numberOfCreditLines;
        this.creditUtilizationRatio = creditUtilizationRatio;
        this.numberOfDelinquencies = numberOfDelinquencies;
        this.numberOfInquiries = numberOfInquiries;
        this.totalDebt = totalDebt;
        this.purpose = purpose;
        this.applicationDate = LocalDateTime.now();
    }
}
