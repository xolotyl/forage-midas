package com.jpmc.midascore.dto;

import com.jpmc.midascore.enums.RiskCategory;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreditRiskResponse {
    private Long predictionId;
    private Long applicationId;
    private Double riskScore;
    private RiskCategory riskCategory;
    private Double defaultProbability;
    private Boolean approved;
    private String explanation;
    private Map<String, Double> featureImportance;
    private Map<String, Double> shapValues;
    private Map<String, Double> limeWeights;
    private LocalDateTime predictionDate;
}
