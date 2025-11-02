# Credit Risk Prediction using Explainable AI (XAI)

## Overview

This project implements a comprehensive Credit Risk Prediction system with Explainable AI (XAI) capabilities for the JPMC Midas Core application. The system uses advanced machine learning techniques combined with multiple explainability methods to provide transparent and interpretable credit risk assessments.

## Features

### 1. Credit Risk Prediction
- **Risk Scoring**: Calculates a risk score (0-100) based on multiple financial factors
- **Risk Categories**: Classifies applications into LOW, MEDIUM, HIGH, or VERY_HIGH risk
- **Default Probability**: Estimates the probability of default using sigmoid transformation
- **Approval Decision**: Automatically approves or rejects applications based on risk thresholds

### 2. Explainable AI (XAI) Components

#### SHAP (SHapley Additive exPlanations)
- Calculates feature contributions using game theory principles
- Provides both global and local explanations
- Shows how each feature impacts the final prediction
- Implements Kernel SHAP approximation for efficiency

#### LIME (Local Interpretable Model-agnostic Explanations)
- Generates local explanations around specific predictions
- Creates interpretable linear models for individual instances
- Uses weighted linear regression with perturbed samples
- Provides feature weights showing local importance

#### Feature Importance Calculator
- Calculates normalized importance scores for all features
- Weights based on typical credit risk modeling practices
- Provides global understanding of model behavior
- Ranks features by their contribution to risk assessment

### 3. Feature Engineering

The system analyzes 12 key features:

1. **Requested Amount** (8% weight)
2. **Annual Income** (10% weight)
3. **Credit Score** (20% weight) - Most important
4. **Debt-to-Income Ratio** (15% weight)
5. **Employment Length** (5% weight)
6. **Number of Credit Lines** (7% weight)
7. **Credit Utilization Ratio** (12% weight)
8. **Number of Delinquencies** (10% weight)
9. **Number of Inquiries** (5% weight)
10. **Total Debt** (8% weight)
11. **Loan-to-Income Ratio** (6% weight) - Derived
12. **Average Debt per Credit Line** (4% weight) - Derived

## Architecture

### Domain Models
- **CreditApplication**: Stores credit application data
- **CreditRiskPrediction**: Stores prediction results and explanations
- **CreditFeatures**: Feature engineering and transformation
- **RiskScore**: Risk scoring model with categories

### XAI Components
- **SHAPExplainer**: Implements SHAP value calculations
- **LIMEExplainer**: Implements LIME explanations
- **FeatureImportanceCalculator**: Calculates feature importance
- **ExplanationResult**: Aggregates all explanation data

### Services
- **CreditRiskModelService**: Core prediction and explanation service
- **FeatureExtractor**: Extracts and engineers features from applications

### REST API Endpoints

#### 1. Submit Credit Application
```
POST /api/credit-risk/apply
```
**Request Body:**
```json
{
  "userId": 1,
  "requestedAmount": 50000.0,
  "annualIncome": 75000.0,
  "creditScore": 720,
  "debtToIncomeRatio": 0.35,
  "employmentLengthMonths": 48,
  "numberOfCreditLines": 5,
  "creditUtilizationRatio": 0.45,
  "numberOfDelinquencies": 0,
  "numberOfInquiries": 2,
  "totalDebt": 26250.0,
  "purpose": "Home Improvement"
}
```

**Response:**
```json
{
  "predictionId": 1,
  "applicationId": 1,
  "riskScore": 42.5,
  "riskCategory": "MEDIUM",
  "defaultProbability": 0.38,
  "approved": true,
  "explanation": "Credit Risk Analysis:\n\nTop Risk Factors:\n- Credit Score: 20.00% importance\n...",
  "featureImportance": {
    "Credit Score": 0.20,
    "Debt-to-Income Ratio": 0.15,
    "Credit Utilization Ratio": 0.12,
    ...
  },
  "shapValues": {
    "Credit Score": -3.27,
    "Annual Income": -3.00,
    "Credit Utilization Ratio": 4.50,
    ...
  },
  "limeWeights": {
    "Credit Score": -0.15,
    "Debt-to-Income Ratio": 0.12,
    ...
  },
  "predictionDate": "2025-11-02T10:30:00"
}
```

#### 2. Get Prediction by ID
```
GET /api/credit-risk/prediction/{id}
```

#### 3. Get Application Predictions
```
GET /api/credit-risk/application/{applicationId}/predictions
```

#### 4. Get All Applications
```
GET /api/credit-risk/applications
```

#### 5. Get All Predictions
```
GET /api/credit-risk/predictions
```

#### 6. Explain Prediction
```
GET /api/credit-risk/explain/{applicationId}
```

#### 7. Health Check
```
GET /api/credit-risk/health
```

## Risk Scoring Algorithm

The risk score is calculated using a weighted combination of features:

```
Base Score = 50.0

Risk Score = Base Score
  + (Credit Score Impact × 15.0)          [20% weight]
  + (DTI Ratio × 12.0)                    [15% weight]
  + (Credit Utilization × 10.0)           [12% weight]
  + (Delinquencies × 8.0)                 [10% weight]
  - (Income Impact × 8.0)                 [10% weight]
  + (Requested Amount Impact × 5.0)       [8% weight]
  + (Total Debt Impact × 6.0)             [8% weight]
  + (Loan-to-Income Ratio × 7.0)          [7% weight]
  + (Credit Lines Impact × 3.0)           [7% weight]
  + (Inquiries Impact × 4.0)              [5% weight]
  - (Employment Impact × 4.0)             [5% weight]
  + (Avg Debt per Line Impact × 3.0)      [3% weight]

Final Score = clamp(Risk Score, 0, 100)
```

### Risk Categories
- **LOW (0-25)**: Excellent creditworthiness - Approved
- **MEDIUM (25-50)**: Good creditworthiness with minor concerns - Approved
- **HIGH (50-75)**: Significant credit concerns - Rejected
- **VERY_HIGH (75-100)**: Poor creditworthiness - Rejected

## Technology Stack

- **Framework**: Spring Boot 3.2.5
- **Java Version**: 17
- **Database**: H2 (in-memory)
- **ML Libraries**: Deep Java Library (DJL), Apache Commons Math
- **Build Tool**: Maven
- **Additional**: Lombok, Jackson, Spring Data JPA

## Setup and Running

### Prerequisites
- Java 17 or higher
- Maven 3.6+ or use included Maven wrapper

### Build the Project
```bash
./mvnw clean install
```

### Run the Application
```bash
./mvnw spring-boot:run
```

The application will start on `http://localhost:8080`

### Access H2 Console
Navigate to `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:midasdb`
- Username: `sa`
- Password: (leave empty)

## Testing Examples

### Example 1: Low Risk Application
```bash
curl -X POST http://localhost:8080/api/credit-risk/apply \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 1,
    "requestedAmount": 25000.0,
    "annualIncome": 100000.0,
    "creditScore": 780,
    "debtToIncomeRatio": 0.20,
    "employmentLengthMonths": 60,
    "numberOfCreditLines": 4,
    "creditUtilizationRatio": 0.25,
    "numberOfDelinquencies": 0,
    "numberOfInquiries": 1,
    "totalDebt": 20000.0,
    "purpose": "Debt Consolidation"
  }'
```

### Example 2: High Risk Application
```bash
curl -X POST http://localhost:8080/api/credit-risk/apply \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 2,
    "requestedAmount": 75000.0,
    "annualIncome": 45000.0,
    "creditScore": 580,
    "debtToIncomeRatio": 0.65,
    "employmentLengthMonths": 12,
    "numberOfCreditLines": 8,
    "creditUtilizationRatio": 0.85,
    "numberOfDelinquencies": 3,
    "numberOfInquiries": 6,
    "totalDebt": 29250.0,
    "purpose": "Personal Loan"
  }'
```

### Get Explanation
```bash
curl http://localhost:8080/api/credit-risk/explain/1
```

## XAI Interpretation Guide

### SHAP Values
- **Positive values**: Increase risk score (negative for approval)
- **Negative values**: Decrease risk score (positive for approval)
- **Magnitude**: Shows strength of impact

Example:
```
"Credit Score": -3.27  → Reduces risk by 3.27 points (good)
"Credit Utilization": 4.50 → Increases risk by 4.50 points (bad)
```

### Feature Importance
- Shows global importance of each feature (0-1 scale)
- Sum of all importances = 1.0
- Higher values = more influential in decisions

### LIME Weights
- Local linear approximation coefficients
- Positive = increases risk, Negative = decreases risk
- Specific to the individual prediction

## Model Performance Considerations

### Strengths
- Transparent and interpretable predictions
- Multiple explanation methods for validation
- Based on established credit risk factors
- Real-time predictions with explanations

### Limitations
- Rule-based model (not trained on historical data)
- Weights are predefined based on domain knowledge
- No dynamic learning from new data
- Simplified compared to production credit models

### Future Enhancements
- Train on historical credit data
- Implement ensemble methods (Random Forest, XGBoost)
- Add temporal features (payment history trends)
- Include external data sources (market conditions)
- Implement model monitoring and drift detection
- Add fairness and bias detection

## Database Schema

### CreditApplication Table
```sql
CREATE TABLE credit_application (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  requested_amount DOUBLE NOT NULL,
  annual_income DOUBLE NOT NULL,
  credit_score INTEGER NOT NULL,
  debt_to_income_ratio DOUBLE NOT NULL,
  employment_length_months INTEGER NOT NULL,
  number_of_credit_lines INTEGER NOT NULL,
  credit_utilization_ratio DOUBLE NOT NULL,
  number_of_delinquencies INTEGER NOT NULL,
  number_of_inquiries INTEGER NOT NULL,
  total_debt DOUBLE NOT NULL,
  application_date TIMESTAMP NOT NULL,
  purpose VARCHAR(255)
);
```

### CreditRiskPrediction Table
```sql
CREATE TABLE credit_risk_prediction (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  application_id BIGINT NOT NULL,
  risk_score DOUBLE NOT NULL,
  risk_category VARCHAR(20) NOT NULL,
  default_probability DOUBLE NOT NULL,
  approved BOOLEAN NOT NULL,
  prediction_date TIMESTAMP NOT NULL,
  explanation VARCHAR(2000),
  feature_importance VARCHAR(5000)
);
```

## Contributing

This project is part of the JPMC Advanced Software Engineering Forage program. For questions or contributions, please follow the standard Git workflow.

## License

Copyright © 2025 JPMorgan Chase & Co. All rights reserved.
