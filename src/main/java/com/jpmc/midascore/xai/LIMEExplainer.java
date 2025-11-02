package com.jpmc.midascore.xai;

import com.jpmc.midascore.model.CreditFeatures;
import org.apache.commons.math3.linear.*;
import org.apache.commons.math3.stat.regression.OLSMultipleLinearRegression;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class LIMEExplainer {

    private static final int NUM_SAMPLES = 500;
    private static final double KERNEL_WIDTH = 0.75;
    private static final Random random = new Random(42);

    public Map<String, Double> explainPrediction(CreditFeatures features, double prediction) {
        Map<String, Double> limeWeights = new HashMap<>();
        String[] featureNames = CreditFeatures.getFeatureNames();
        double[] originalFeatures = features.toArray();
        
        // Generate perturbed samples around the instance
        List<double[]> samples = generatePerturbedSamples(originalFeatures);
        List<Double> predictions = new ArrayList<>();
        List<Double> weights = new ArrayList<>();
        
        // Get predictions and calculate weights for each sample
        for (double[] sample : samples) {
            double samplePrediction = predictForSample(sample);
            predictions.add(samplePrediction);
            
            double distance = calculateDistance(originalFeatures, sample);
            double weight = kernelFunction(distance);
            weights.add(weight);
        }
        
        // Fit weighted linear regression
        try {
            double[] coefficients = fitWeightedLinearModel(samples, predictions, weights);
            
            for (int i = 0; i < featureNames.length && i < coefficients.length; i++) {
                limeWeights.put(featureNames[i], coefficients[i]);
            }
        } catch (Exception e) {
            // Fallback to simple importance if regression fails
            for (int i = 0; i < featureNames.length; i++) {
                limeWeights.put(featureNames[i], 0.0);
            }
        }
        
        return limeWeights;
    }

    private List<double[]> generatePerturbedSamples(double[] original) {
        List<double[]> samples = new ArrayList<>();
        
        for (int i = 0; i < NUM_SAMPLES; i++) {
            double[] sample = new double[original.length];
            for (int j = 0; j < original.length; j++) {
                // Add Gaussian noise
                double noise = random.nextGaussian() * getFeatureStdDev(j);
                sample[j] = Math.max(0, original[j] + noise);
            }
            samples.add(sample);
        }
        
        return samples;
    }

    private double getFeatureStdDev(int featureIndex) {
        switch (featureIndex) {
            case 0: return 10000.0;  // Requested Amount
            case 1: return 20000.0;  // Annual Income
            case 2: return 50.0;     // Credit Score
            case 3: return 0.1;      // Debt-to-Income Ratio
            case 4: return 12.0;     // Employment Length
            case 5: return 2.0;      // Number of Credit Lines
            case 6: return 0.15;     // Credit Utilization Ratio
            case 7: return 1.0;      // Number of Delinquencies
            case 8: return 2.0;      // Number of Inquiries
            case 9: return 10000.0;  // Total Debt
            case 10: return 0.1;     // Loan-to-Income Ratio
            case 11: return 1000.0;  // Average Debt per Credit Line
            default: return 1.0;
        }
    }

    private double predictForSample(double[] features) {
        double score = 50.0;
        
        // Credit Score impact (most important)
        score += ((850.0 - features[2]) / 550.0) * 15.0;
        
        // Debt-to-Income Ratio
        score += features[3] * 12.0;
        
        // Credit Utilization
        score += features[6] * 10.0;
        
        // Delinquencies
        score += features[7] * 8.0;
        
        // Annual Income (negative impact on risk)
        score -= (features[1] / 200000.0) * 8.0;
        
        // Other factors
        score += (features[0] / 100000.0) * 5.0;  // Requested Amount
        score += (features[9] / 100000.0) * 6.0;  // Total Debt
        score += features[10] * 7.0;              // Loan-to-Income Ratio
        
        return Math.max(0, Math.min(100, score));
    }

    private double calculateDistance(double[] x1, double[] x2) {
        double sum = 0.0;
        for (int i = 0; i < x1.length; i++) {
            double normalized1 = normalizeFeature(i, x1[i]);
            double normalized2 = normalizeFeature(i, x2[i]);
            sum += Math.pow(normalized1 - normalized2, 2);
        }
        return Math.sqrt(sum);
    }

    private double normalizeFeature(int index, double value) {
        switch (index) {
            case 0: return value / 100000.0;
            case 1: return value / 200000.0;
            case 2: return value / 850.0;
            case 3: return value;
            case 4: return value / 120.0;
            case 5: return value / 20.0;
            case 6: return value;
            case 7: return value / 5.0;
            case 8: return value / 10.0;
            case 9: return value / 100000.0;
            case 10: return value;
            case 11: return value / 10000.0;
            default: return value;
        }
    }

    private double kernelFunction(double distance) {
        return Math.exp(-Math.pow(distance, 2) / (2 * Math.pow(KERNEL_WIDTH, 2)));
    }

    private double[] fitWeightedLinearModel(List<double[]> samples, 
                                           List<Double> predictions, 
                                           List<Double> weights) {
        int n = samples.size();
        int p = samples.get(0).length;
        
        double[][] X = new double[n][p];
        double[] y = new double[n];
        double[] w = new double[n];
        
        for (int i = 0; i < n; i++) {
            X[i] = samples.get(i);
            y[i] = predictions.get(i);
            w[i] = weights.get(i);
        }
        
        try {
            OLSMultipleLinearRegression regression = new OLSMultipleLinearRegression();
            
            // Apply weights by scaling
            for (int i = 0; i < n; i++) {
                double sqrtWeight = Math.sqrt(w[i]);
                y[i] *= sqrtWeight;
                for (int j = 0; j < p; j++) {
                    X[i][j] *= sqrtWeight;
                }
            }
            
            regression.newSampleData(y, X);
            return regression.estimateRegressionParameters();
        } catch (Exception e) {
            return new double[p];
        }
    }
}
