package com.jpmc.midascore.xai;

import com.jpmc.midascore.model.CreditFeatures;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class FeatureImportanceCalculator {

    public Map<String, Double> calculateImportance(CreditFeatures features) {
        Map<String, Double> importance = new HashMap<>();
        String[] featureNames = CreditFeatures.getFeatureNames();
        double[] featureValues = features.toArray();
        
        // Calculate normalized importance based on feature contribution
        // These weights are based on typical credit risk modeling
        double[] weights = {
            0.08,  // Requested Amount
            0.10,  // Annual Income
            0.20,  // Credit Score (most important)
            0.15,  // Debt-to-Income Ratio
            0.05,  // Employment Length
            0.07,  // Number of Credit Lines
            0.12,  // Credit Utilization Ratio
            0.10,  // Number of Delinquencies
            0.05,  // Number of Inquiries
            0.08,  // Total Debt
            0.06,  // Loan-to-Income Ratio
            0.04   // Average Debt per Credit Line
        };
        
        double totalWeight = 0.0;
        for (int i = 0; i < featureNames.length; i++) {
            double normalizedValue = normalizeFeature(i, featureValues[i]);
            double contribution = weights[i] * normalizedValue;
            importance.put(featureNames[i], contribution);
            totalWeight += contribution;
        }
        
        // Normalize to sum to 1.0
        if (totalWeight > 0) {
            for (String key : importance.keySet()) {
                importance.put(key, importance.get(key) / totalWeight);
            }
        }
        
        return importance;
    }

    private double normalizeFeature(int featureIndex, double value) {
        switch (featureIndex) {
            case 0: // Requested Amount
                return Math.min(value / 100000.0, 1.0);
            case 1: // Annual Income
                return Math.min(value / 200000.0, 1.0);
            case 2: // Credit Score
                return (850.0 - value) / 550.0; // Inverse: lower score = higher risk
            case 3: // Debt-to-Income Ratio
                return Math.min(value / 0.5, 1.0);
            case 4: // Employment Length
                return Math.max(0, 1.0 - (value / 120.0)); // Inverse
            case 5: // Number of Credit Lines
                return Math.min(value / 20.0, 1.0);
            case 6: // Credit Utilization Ratio
                return Math.min(value, 1.0);
            case 7: // Number of Delinquencies
                return Math.min(value / 5.0, 1.0);
            case 8: // Number of Inquiries
                return Math.min(value / 10.0, 1.0);
            case 9: // Total Debt
                return Math.min(value / 100000.0, 1.0);
            case 10: // Loan-to-Income Ratio
                return Math.min(value, 1.0);
            case 11: // Average Debt per Credit Line
                return Math.min(value / 10000.0, 1.0);
            default:
                return 0.5;
        }
    }
}
