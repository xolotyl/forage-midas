package com.jpmc.midascore.xai;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExplanationResult {
    private Map<String, Double> featureImportance;
    private Map<String, Double> shapValues;
    private Map<String, Double> limeWeights;
    private String textExplanation;
    private double baseValue;
    private double predictedValue;

    public String generateTextExplanation() {
        StringBuilder sb = new StringBuilder();
        sb.append("Credit Risk Analysis:\n\n");
        
        sb.append("Top Risk Factors:\n");
        featureImportance.entrySet().stream()
            .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
            .limit(5)
            .forEach(entry -> {
                sb.append(String.format("- %s: %.2f%% importance\n", 
                    entry.getKey(), entry.getValue() * 100));
            });
        
        sb.append("\nSHAP Value Analysis:\n");
        shapValues.entrySet().stream()
            .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
            .limit(5)
            .forEach(entry -> {
                String impact = entry.getValue() > 0 ? "increases" : "decreases";
                sb.append(String.format("- %s %s risk by %.2f points\n", 
                    entry.getKey(), impact, Math.abs(entry.getValue())));
            });
        
        this.textExplanation = sb.toString();
        return this.textExplanation;
    }
}
