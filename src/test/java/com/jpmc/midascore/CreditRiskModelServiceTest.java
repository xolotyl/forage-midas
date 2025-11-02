package com.jpmc.midascore;

import com.jpmc.midascore.entity.CreditApplication;
import com.jpmc.midascore.entity.CreditRiskPrediction;
import com.jpmc.midascore.enums.RiskCategory;
import com.jpmc.midascore.model.CreditFeatures;
import com.jpmc.midascore.model.RiskScore;
import com.jpmc.midascore.repository.CreditRiskPredictionRepository;
import com.jpmc.midascore.service.CreditRiskModelService;
import com.jpmc.midascore.service.FeatureExtractor;
import com.jpmc.midascore.xai.ExplanationResult;
import com.jpmc.midascore.xai.FeatureImportanceCalculator;
import com.jpmc.midascore.xai.LIMEExplainer;
import com.jpmc.midascore.xai.SHAPExplainer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

public class CreditRiskModelServiceTest {

    @Mock
    private CreditRiskPredictionRepository predictionRepository;

    private CreditRiskModelService modelService;
    private FeatureExtractor featureExtractor;
    private FeatureImportanceCalculator importanceCalculator;
    private SHAPExplainer shapExplainer;
    private LIMEExplainer limeExplainer;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        featureExtractor = new FeatureExtractor();
        importanceCalculator = new FeatureImportanceCalculator();
        shapExplainer = new SHAPExplainer();
        limeExplainer = new LIMEExplainer();
        
        modelService = new CreditRiskModelService(
            featureExtractor,
            importanceCalculator,
            shapExplainer,
            limeExplainer,
            predictionRepository
        );
    }

    @Test
    public void testLowRiskApplication() {
        // Create a low-risk application
        CreditApplication application = new CreditApplication(
            1L, 25000.0, 100000.0, 780, 0.20, 60, 4, 0.25, 0, 1, 20000.0, "Debt Consolidation"
        );
        application.setId(1L);

        CreditFeatures features = featureExtractor.extractFeatures(application);
        RiskScore riskScore = modelService.calculateRiskScore(features);

        // Assertions
        assertNotNull(riskScore);
        assertTrue(riskScore.getScore() < 50, "Risk score should be less than 50 for low-risk applicant");
        assertEquals(RiskCategory.LOW, riskScore.getCategory(), "Should be categorized as LOW risk");
        assertTrue(riskScore.isApproved(), "Application should be approved");
        assertTrue(riskScore.getDefaultProbability() < 0.5, "Default probability should be low");
    }

    @Test
    public void testHighRiskApplication() {
        // Create a high-risk application
        CreditApplication application = new CreditApplication(
            2L, 75000.0, 45000.0, 580, 0.65, 12, 8, 0.85, 3, 6, 29250.0, "Personal Loan"
        );
        application.setId(2L);

        CreditFeatures features = featureExtractor.extractFeatures(application);
        RiskScore riskScore = modelService.calculateRiskScore(features);

        // Assertions
        assertNotNull(riskScore);
        assertTrue(riskScore.getScore() > 50, "Risk score should be greater than 50 for high-risk applicant");
        assertTrue(riskScore.getCategory() == RiskCategory.HIGH || 
                  riskScore.getCategory() == RiskCategory.VERY_HIGH, 
                  "Should be categorized as HIGH or VERY_HIGH risk");
        assertFalse(riskScore.isApproved(), "Application should be rejected");
        assertTrue(riskScore.getDefaultProbability() > 0.5, "Default probability should be high");
    }

    @Test
    public void testMediumRiskApplication() {
        // Create a medium-risk application
        CreditApplication application = new CreditApplication(
            3L, 50000.0, 75000.0, 680, 0.40, 36, 6, 0.50, 1, 3, 30000.0, "Home Improvement"
        );
        application.setId(3L);

        CreditFeatures features = featureExtractor.extractFeatures(application);
        RiskScore riskScore = modelService.calculateRiskScore(features);

        // Assertions
        assertNotNull(riskScore);
        assertTrue(riskScore.getScore() >= 25 && riskScore.getScore() < 75, 
                  "Risk score should be in medium range");
        assertTrue(riskScore.getCategory() == RiskCategory.MEDIUM || 
                  riskScore.getCategory() == RiskCategory.HIGH,
                  "Should be categorized as MEDIUM or HIGH risk");
    }

    @Test
    public void testFeatureExtraction() {
        CreditApplication application = new CreditApplication(
            1L, 50000.0, 100000.0, 720, 0.35, 48, 5, 0.45, 0, 2, 35000.0, "Auto Loan"
        );

        CreditFeatures features = featureExtractor.extractFeatures(application);

        // Verify basic features
        assertEquals(50000.0, features.getRequestedAmount());
        assertEquals(100000.0, features.getAnnualIncome());
        assertEquals(720, features.getCreditScore());
        assertEquals(0.35, features.getDebtToIncomeRatio());

        // Verify derived features
        assertEquals(0.5, features.getLoanToIncomeRatio(), 0.01);
        assertEquals(7000.0, features.getAverageDebtPerCreditLine(), 0.01);
    }

    @Test
    public void testExplanationGeneration() {
        CreditApplication application = new CreditApplication(
            1L, 50000.0, 75000.0, 720, 0.35, 48, 5, 0.45, 0, 2, 26250.0, "Home Improvement"
        );

        CreditFeatures features = featureExtractor.extractFeatures(application);
        double riskScore = modelService.calculateRiskScore(features).getScore();
        ExplanationResult explanation = modelService.generateExplanation(features, riskScore);

        // Verify explanation components
        assertNotNull(explanation);
        assertNotNull(explanation.getFeatureImportance());
        assertNotNull(explanation.getShapValues());
        assertNotNull(explanation.getLimeWeights());
        assertNotNull(explanation.getTextExplanation());

        // Verify feature importance
        Map<String, Double> importance = explanation.getFeatureImportance();
        assertTrue(importance.size() > 0, "Feature importance should not be empty");
        
        // Credit Score should be among the most important features
        assertTrue(importance.containsKey("Credit Score"), "Should include Credit Score");
        
        // Sum of importances should be approximately 1.0
        double sum = importance.values().stream().mapToDouble(Double::doubleValue).sum();
        assertEquals(1.0, sum, 0.01, "Feature importances should sum to 1.0");
    }

    @Test
    public void testSHAPValues() {
        CreditFeatures features = new CreditFeatures(
            50000.0, 75000.0, 720, 0.35, 48, 5, 0.45, 0, 2, 26250.0, 0.67, 5250.0
        );

        Map<String, Double> shapValues = shapExplainer.calculateSHAPValues(features, 45.0, 50.0);

        assertNotNull(shapValues);
        assertTrue(shapValues.size() > 0, "SHAP values should not be empty");
        assertTrue(shapValues.containsKey("Credit Score"), "Should include Credit Score SHAP value");
    }

    @Test
    public void testLIMEExplanation() {
        CreditFeatures features = new CreditFeatures(
            50000.0, 75000.0, 720, 0.35, 48, 5, 0.45, 0, 2, 26250.0, 0.67, 5250.0
        );

        Map<String, Double> limeWeights = limeExplainer.explainPrediction(features, 45.0);

        assertNotNull(limeWeights);
        assertTrue(limeWeights.size() > 0, "LIME weights should not be empty");
    }

    @Test
    public void testFeatureImportanceCalculation() {
        CreditFeatures features = new CreditFeatures(
            50000.0, 75000.0, 720, 0.35, 48, 5, 0.45, 0, 2, 26250.0, 0.67, 5250.0
        );

        Map<String, Double> importance = importanceCalculator.calculateImportance(features);

        assertNotNull(importance);
        assertEquals(12, importance.size(), "Should have 12 features");
        
        // Verify normalization
        double sum = importance.values().stream().mapToDouble(Double::doubleValue).sum();
        assertEquals(1.0, sum, 0.01, "Importances should sum to 1.0");
    }

    @Test
    public void testRiskScoreBounds() {
        // Test with extreme values
        CreditFeatures extremeHighRisk = new CreditFeatures(
            200000.0, 20000.0, 300, 0.99, 1, 20, 0.99, 10, 15, 150000.0, 10.0, 7500.0
        );

        RiskScore highRisk = modelService.calculateRiskScore(extremeHighRisk);
        assertTrue(highRisk.getScore() >= 0 && highRisk.getScore() <= 100, 
                  "Risk score should be between 0 and 100");

        CreditFeatures extremeLowRisk = new CreditFeatures(
            10000.0, 200000.0, 850, 0.05, 120, 3, 0.10, 0, 0, 10000.0, 0.05, 3333.0
        );

        RiskScore lowRisk = modelService.calculateRiskScore(extremeLowRisk);
        assertTrue(lowRisk.getScore() >= 0 && lowRisk.getScore() <= 100, 
                  "Risk score should be between 0 and 100");
    }

    @Test
    public void testCreditScoreImpact() {
        // Test that higher credit scores result in lower risk
        CreditFeatures goodCredit = new CreditFeatures(
            50000.0, 75000.0, 800, 0.35, 48, 5, 0.45, 0, 2, 26250.0, 0.67, 5250.0
        );

        CreditFeatures poorCredit = new CreditFeatures(
            50000.0, 75000.0, 600, 0.35, 48, 5, 0.45, 0, 2, 26250.0, 0.67, 5250.0
        );

        RiskScore goodScore = modelService.calculateRiskScore(goodCredit);
        RiskScore poorScore = modelService.calculateRiskScore(poorCredit);

        assertTrue(goodScore.getScore() < poorScore.getScore(), 
                  "Higher credit score should result in lower risk score");
    }

    @Test
    public void testDebtToIncomeImpact() {
        // Test that higher DTI results in higher risk
        CreditFeatures lowDTI = new CreditFeatures(
            50000.0, 75000.0, 720, 0.20, 48, 5, 0.45, 0, 2, 15000.0, 0.67, 3000.0
        );

        CreditFeatures highDTI = new CreditFeatures(
            50000.0, 75000.0, 720, 0.60, 48, 5, 0.45, 0, 2, 45000.0, 0.67, 9000.0
        );

        RiskScore lowDTIScore = modelService.calculateRiskScore(lowDTI);
        RiskScore highDTIScore = modelService.calculateRiskScore(highDTI);

        assertTrue(lowDTIScore.getScore() < highDTIScore.getScore(), 
                  "Lower DTI should result in lower risk score");
    }
}
