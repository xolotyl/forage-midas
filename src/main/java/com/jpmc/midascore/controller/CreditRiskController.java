package com.jpmc.midascore.controller;

import com.jpmc.midascore.dto.CreditApplicationRequest;
import com.jpmc.midascore.dto.CreditRiskResponse;
import com.jpmc.midascore.entity.CreditApplication;
import com.jpmc.midascore.entity.CreditRiskPrediction;
import com.jpmc.midascore.model.CreditFeatures;
import com.jpmc.midascore.repository.CreditApplicationRepository;
import com.jpmc.midascore.repository.CreditRiskPredictionRepository;
import com.jpmc.midascore.service.CreditRiskModelService;
import com.jpmc.midascore.service.FeatureExtractor;
import com.jpmc.midascore.xai.ExplanationResult;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@RestController
@RequestMapping("/api/credit-risk")
public class CreditRiskController {

    private final CreditRiskModelService modelService;
    private final CreditApplicationRepository applicationRepository;
    private final CreditRiskPredictionRepository predictionRepository;
    private final FeatureExtractor featureExtractor;

    public CreditRiskController(CreditRiskModelService modelService,
                               CreditApplicationRepository applicationRepository,
                               CreditRiskPredictionRepository predictionRepository,
                               FeatureExtractor featureExtractor) {
        this.modelService = modelService;
        this.applicationRepository = applicationRepository;
        this.predictionRepository = predictionRepository;
        this.featureExtractor = featureExtractor;
    }

    @PostMapping("/apply")
    public ResponseEntity<CreditRiskResponse> submitApplication(
            @Valid @RequestBody CreditApplicationRequest request) {
        
        // Create and save application
        CreditApplication application = new CreditApplication(
            request.getUserId(),
            request.getRequestedAmount(),
            request.getAnnualIncome(),
            request.getCreditScore(),
            request.getDebtToIncomeRatio(),
            request.getEmploymentLengthMonths(),
            request.getNumberOfCreditLines(),
            request.getCreditUtilizationRatio(),
            request.getNumberOfDelinquencies(),
            request.getNumberOfInquiries(),
            request.getTotalDebt(),
            request.getPurpose()
        );
        
        application = applicationRepository.save(application);
        
        // Predict risk
        CreditRiskPrediction prediction = modelService.predictRisk(application);
        
        // Generate detailed explanation
        CreditFeatures features = featureExtractor.extractFeatures(application);
        ExplanationResult explanation = modelService.generateExplanation(
            features, 
            prediction.getRiskScore()
        );
        
        // Build response
        CreditRiskResponse response = new CreditRiskResponse(
            prediction.getId(),
            application.getId(),
            prediction.getRiskScore(),
            prediction.getRiskCategory(),
            prediction.getDefaultProbability(),
            prediction.getApproved(),
            prediction.getExplanation(),
            explanation.getFeatureImportance(),
            explanation.getShapValues(),
            explanation.getLimeWeights(),
            prediction.getPredictionDate()
        );
        
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/prediction/{id}")
    public ResponseEntity<CreditRiskResponse> getPrediction(@PathVariable Long id) {
        CreditRiskPrediction prediction = predictionRepository.findById(id.longValue());
        
        if (prediction == null) {
            return ResponseEntity.notFound().build();
        }
        
        CreditApplication application = applicationRepository.findById(
            prediction.getApplicationId().longValue()
        );
        
        if (application == null) {
            return ResponseEntity.notFound().build();
        }
        
        CreditFeatures features = featureExtractor.extractFeatures(application);
        ExplanationResult explanation = modelService.generateExplanation(
            features, 
            prediction.getRiskScore()
        );
        
        CreditRiskResponse response = new CreditRiskResponse(
            prediction.getId(),
            application.getId(),
            prediction.getRiskScore(),
            prediction.getRiskCategory(),
            prediction.getDefaultProbability(),
            prediction.getApproved(),
            prediction.getExplanation(),
            explanation.getFeatureImportance(),
            explanation.getShapValues(),
            explanation.getLimeWeights(),
            prediction.getPredictionDate()
        );
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/application/{applicationId}/predictions")
    public ResponseEntity<List<CreditRiskPrediction>> getApplicationPredictions(
            @PathVariable Long applicationId) {
        
        List<CreditRiskPrediction> predictions = predictionRepository.findByApplicationId(applicationId);
        return ResponseEntity.ok(predictions);
    }

    @GetMapping("/applications")
    public ResponseEntity<List<CreditApplication>> getAllApplications() {
        List<CreditApplication> applications = StreamSupport
            .stream(applicationRepository.findAll().spliterator(), false)
            .collect(Collectors.toList());
        return ResponseEntity.ok(applications);
    }

    @GetMapping("/predictions")
    public ResponseEntity<List<CreditRiskPrediction>> getAllPredictions() {
        List<CreditRiskPrediction> predictions = StreamSupport
            .stream(predictionRepository.findAll().spliterator(), false)
            .collect(Collectors.toList());
        return ResponseEntity.ok(predictions);
    }

    @GetMapping("/explain/{applicationId}")
    public ResponseEntity<Map<String, Object>> explainPrediction(@PathVariable Long applicationId) {
        CreditApplication application = applicationRepository.findById(applicationId.longValue());
        
        if (application == null) {
            return ResponseEntity.notFound().build();
        }
        
        CreditFeatures features = featureExtractor.extractFeatures(application);
        double riskScore = modelService.calculateRiskScore(features).getScore();
        ExplanationResult explanation = modelService.generateExplanation(features, riskScore);
        
        Map<String, Object> response = new HashMap<>();
        response.put("applicationId", applicationId);
        response.put("riskScore", riskScore);
        response.put("textExplanation", explanation.getTextExplanation());
        response.put("featureImportance", explanation.getFeatureImportance());
        response.put("shapValues", explanation.getShapValues());
        response.put("limeWeights", explanation.getLimeWeights());
        response.put("baseValue", explanation.getBaseValue());
        response.put("predictedValue", explanation.getPredictedValue());
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> healthCheck() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");
        response.put("service", "Credit Risk Prediction with XAI");
        return ResponseEntity.ok(response);
    }
}
