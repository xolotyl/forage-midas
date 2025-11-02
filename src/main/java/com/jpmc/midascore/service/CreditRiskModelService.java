package com.jpmc.midascore.service;

import com.jpmc.midascore.entity.CreditApplication;
import com.jpmc.midascore.entity.CreditRiskPrediction;
import com.jpmc.midascore.enums.RiskCategory;
import com.jpmc.midascore.model.CreditFeatures;
import com.jpmc.midascore.model.RiskScore;
import com.jpmc.midascore.repository.CreditRiskPredictionRepository;
import com.jpmc.midascore.xai.ExplanationResult;
import com.jpmc.midascore.xai.FeatureImportanceCalculator;
import com.jpmc.midascore.xai.LIMEExplainer;
import com.jpmc.midascore.xai.SHAPExplainer;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class CreditRiskModelService {

    private final FeatureExtractor featureExtractor;
    private final FeatureImportanceCalculator importanceCalculator;
    private final SHAPExplainer shapExplainer;
    private final LIMEExplainer limeExplainer;
    private final CreditRiskPredictionRepository predictionRepository;

    public CreditRiskModelService(FeatureExtractor featureExtractor,
                                 FeatureImportanceCalculator importanceCalculator,
                                 SHAPExplainer shapExplainer,
                                 LIMEExplainer limeExplainer,
                                 CreditRiskPredictionRepository predictionRepository) {
        this.featureExtractor = featureExtractor;
        this.importanceCalculator = importanceCalculator;
        this.shapExplainer = shapExplainer;
        this.limeExplainer = limeExplainer;
        this.predictionRepository = predictionRepository;
    }

    public CreditRiskPrediction predictRisk(CreditApplication application) {
        // Extract features
        CreditFeatures features = featureExtractor.extractFeatures(application);
        
        // Calculate risk score
        RiskScore riskScore = calculateRiskScore(features);
        
        // Generate explanations
        ExplanationResult explanation = generateExplanation(features, riskScore.getScore());
        
        // Create and save prediction
        CreditRiskPrediction prediction = new CreditRiskPrediction(
            application.getId(),
            riskScore.getScore(),
            riskScore.getCategory(),
            riskScore.getDefaultProbability(),
            riskScore.isApproved(),
            explanation.generateTextExplanation(),
            serializeFeatureImportance(explanation.getFeatureImportance())
        );
        
        return predictionRepository.save(prediction);
    }

    public RiskScore calculateRiskScore(CreditFeatures features) {
        double score = 50.0; // Base score
        
        // Credit Score (20% weight) - Most important factor
        double creditScoreImpact = ((850.0 - features.getCreditScore()) / 550.0) * 15.0;
        score += creditScoreImpact;
        
        // Debt-to-Income Ratio (15% weight)
        double dtiImpact = features.getDebtToIncomeRatio() * 12.0;
        score += dtiImpact;
        
        // Credit Utilization (12% weight)
        double utilizationImpact = features.getCreditUtilizationRatio() * 10.0;
        score += utilizationImpact;
        
        // Number of Delinquencies (10% weight)
        double delinquencyImpact = features.getNumberOfDelinquencies() * 8.0;
        score += delinquencyImpact;
        
        // Annual Income (10% weight) - Negative impact on risk
        double incomeImpact = -(features.getAnnualIncome() / 200000.0) * 8.0;
        score += incomeImpact;
        
        // Requested Amount (8% weight)
        double amountImpact = (features.getRequestedAmount() / 100000.0) * 5.0;
        score += amountImpact;
        
        // Total Debt (8% weight)
        double debtImpact = (features.getTotalDebt() / 100000.0) * 6.0;
        score += debtImpact;
        
        // Loan-to-Income Ratio (7% weight)
        double ltiImpact = features.getLoanToIncomeRatio() * 7.0;
        score += ltiImpact;
        
        // Number of Credit Lines (7% weight)
        double creditLinesImpact = (features.getNumberOfCreditLines() / 20.0) * 3.0;
        score += creditLinesImpact;
        
        // Number of Inquiries (5% weight)
        double inquiriesImpact = (features.getNumberOfInquiries() / 10.0) * 4.0;
        score += inquiriesImpact;
        
        // Employment Length (5% weight) - Negative impact on risk
        double employmentImpact = -(features.getEmploymentLengthMonths() / 120.0) * 4.0;
        score += employmentImpact;
        
        // Average Debt per Credit Line (3% weight)
        double avgDebtImpact = (features.getAverageDebtPerCreditLine() / 10000.0) * 3.0;
        score += avgDebtImpact;
        
        // Ensure score is within bounds
        score = Math.max(0, Math.min(100, score));
        
        // Calculate default probability (sigmoid transformation)
        double defaultProbability = 1.0 / (1.0 + Math.exp(-(score - 50.0) / 10.0));
        
        return new RiskScore(score, defaultProbability);
    }

    public ExplanationResult generateExplanation(CreditFeatures features, double prediction) {
        ExplanationResult result = new ExplanationResult();
        
        // Calculate feature importance
        Map<String, Double> importance = importanceCalculator.calculateImportance(features);
        result.setFeatureImportance(importance);
        
        // Calculate SHAP values
        double baseline = 50.0;
        Map<String, Double> shapValues = shapExplainer.calculateSHAPValues(features, prediction, baseline);
        result.setShapValues(shapValues);
        
        // Calculate LIME weights
        Map<String, Double> limeWeights = limeExplainer.explainPrediction(features, prediction);
        result.setLimeWeights(limeWeights);
        
        result.setBaseValue(baseline);
        result.setPredictedValue(prediction);
        result.generateTextExplanation();
        
        return result;
    }

    private String serializeFeatureImportance(Map<String, Double> importance) {
        StringBuilder sb = new StringBuilder();
        importance.entrySet().stream()
            .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
            .forEach(entry -> {
                sb.append(entry.getKey())
                  .append(":")
                  .append(String.format("%.4f", entry.getValue()))
                  .append(";");
            });
        return sb.toString();
    }
}
