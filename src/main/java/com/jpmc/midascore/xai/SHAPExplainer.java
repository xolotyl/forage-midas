package com.jpmc.midascore.xai;

import com.jpmc.midascore.model.CreditFeatures;
import org.apache.commons.math3.util.CombinatoricsUtils;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class SHAPExplainer {

    private static final int MAX_SAMPLES = 100;
    private static final Random random = new Random(42);

    public Map<String, Double> calculateSHAPValues(CreditFeatures features, 
                                                   double prediction,
                                                   double baselinePrediction) {
        Map<String, Double> shapValues = new HashMap<>();
        String[] featureNames = CreditFeatures.getFeatureNames();
        double[] featureArray = features.toArray();
        
        // Calculate SHAP values using Kernel SHAP approximation
        for (int i = 0; i < featureNames.length; i++) {
            double shapValue = calculateFeatureSHAP(i, featureArray, prediction, baselinePrediction);
            shapValues.put(featureNames[i], shapValue);
        }
        
        return shapValues;
    }

    private double calculateFeatureSHAP(int featureIndex, double[] features, 
                                       double prediction, double baseline) {
        double totalContribution = 0.0;
        int numSamples = Math.min(MAX_SAMPLES, (int) Math.pow(2, features.length - 1));
        
        // Sample different coalitions of features
        for (int sample = 0; sample < numSamples; sample++) {
            boolean[] coalition = generateRandomCoalition(features.length, featureIndex);
            
            // Calculate marginal contribution
            double withFeature = predictWithCoalition(features, coalition, true, featureIndex);
            double withoutFeature = predictWithCoalition(features, coalition, false, featureIndex);
            
            totalContribution += (withFeature - withoutFeature);
        }
        
        return totalContribution / numSamples;
    }

    private boolean[] generateRandomCoalition(int numFeatures, int targetFeature) {
        boolean[] coalition = new boolean[numFeatures];
        for (int i = 0; i < numFeatures; i++) {
            if (i != targetFeature) {
                coalition[i] = random.nextBoolean();
            }
        }
        return coalition;
    }

    private double predictWithCoalition(double[] features, boolean[] coalition, 
                                       boolean includeTarget, int targetIndex) {
        double score = 50.0; // Base score
        
        for (int i = 0; i < features.length; i++) {
            if (i == targetIndex) {
                if (includeTarget) {
                    score += getFeatureContribution(i, features[i]);
                }
            } else if (coalition[i]) {
                score += getFeatureContribution(i, features[i]);
            }
        }
        
        return Math.max(0, Math.min(100, score));
    }

    private double getFeatureContribution(int featureIndex, double value) {
        switch (featureIndex) {
            case 0: // Requested Amount
                return (value / 100000.0) * 5.0;
            case 1: // Annual Income
                return -(value / 200000.0) * 8.0;
            case 2: // Credit Score
                return ((850.0 - value) / 550.0) * 15.0;
            case 3: // Debt-to-Income Ratio
                return value * 12.0;
            case 4: // Employment Length
                return -(value / 120.0) * 4.0;
            case 5: // Number of Credit Lines
                return (value / 20.0) * 3.0;
            case 6: // Credit Utilization Ratio
                return value * 10.0;
            case 7: // Number of Delinquencies
                return value * 8.0;
            case 8: // Number of Inquiries
                return (value / 10.0) * 4.0;
            case 9: // Total Debt
                return (value / 100000.0) * 6.0;
            case 10: // Loan-to-Income Ratio
                return value * 7.0;
            case 11: // Average Debt per Credit Line
                return (value / 10000.0) * 3.0;
            default:
                return 0.0;
        }
    }
}
