package com.jpmc.midascore.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreditApplicationRequest {

    @NotNull(message = "User ID is required")
    private Long userId;

    @NotNull(message = "Requested amount is required")
    @Positive(message = "Requested amount must be positive")
    private Double requestedAmount;

    @NotNull(message = "Annual income is required")
    @Positive(message = "Annual income must be positive")
    private Double annualIncome;

    @NotNull(message = "Credit score is required")
    @Min(value = 300, message = "Credit score must be at least 300")
    @Max(value = 850, message = "Credit score must not exceed 850")
    private Integer creditScore;

    @NotNull(message = "Debt-to-income ratio is required")
    @DecimalMin(value = "0.0", message = "Debt-to-income ratio must be non-negative")
    @DecimalMax(value = "1.0", message = "Debt-to-income ratio must not exceed 1.0")
    private Double debtToIncomeRatio;

    @NotNull(message = "Employment length is required")
    @Min(value = 0, message = "Employment length must be non-negative")
    private Integer employmentLengthMonths;

    @NotNull(message = "Number of credit lines is required")
    @Min(value = 0, message = "Number of credit lines must be non-negative")
    private Integer numberOfCreditLines;

    @NotNull(message = "Credit utilization ratio is required")
    @DecimalMin(value = "0.0", message = "Credit utilization ratio must be non-negative")
    @DecimalMax(value = "1.0", message = "Credit utilization ratio must not exceed 1.0")
    private Double creditUtilizationRatio;

    @NotNull(message = "Number of delinquencies is required")
    @Min(value = 0, message = "Number of delinquencies must be non-negative")
    private Integer numberOfDelinquencies;

    @NotNull(message = "Number of inquiries is required")
    @Min(value = 0, message = "Number of inquiries must be non-negative")
    private Integer numberOfInquiries;

    @NotNull(message = "Total debt is required")
    @PositiveOrZero(message = "Total debt must be non-negative")
    private Double totalDebt;

    private String purpose;
}
