package com.jpmc.midascore.entity;

import com.jpmc.midascore.enums.RiskCategory;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreditRiskPrediction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long applicationId;

    @Column(nullable = false)
    private Double riskScore;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RiskCategory riskCategory;

    @Column(nullable = false)
    private Double defaultProbability;

    @Column(nullable = false)
    private Boolean approved;

    @Column(nullable = false)
    private LocalDateTime predictionDate;

    @Column(length = 2000)
    private String explanation;

    @Column(length = 5000)
    private String featureImportance;

    public CreditRiskPrediction(Long applicationId, Double riskScore, RiskCategory riskCategory,
                               Double defaultProbability, Boolean approved, String explanation,
                               String featureImportance) {
        this.applicationId = applicationId;
        this.riskScore = riskScore;
        this.riskCategory = riskCategory;
        this.defaultProbability = defaultProbability;
        this.approved = approved;
        this.explanation = explanation;
        this.featureImportance = featureImportance;
        this.predictionDate = LocalDateTime.now();
    }
}
