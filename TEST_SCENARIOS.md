# Credit Risk Prediction - Test Scenarios

## Test Scenario 1: Low Risk Applicant (Excellent Credit)

### Profile
- **Name**: Sarah Johnson
- **Annual Income**: $100,000
- **Credit Score**: 780
- **Employment**: 5 years (60 months)
- **Requested Amount**: $25,000
- **Purpose**: Debt Consolidation

### Financial Details
```json
{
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
}
```

### Expected Results
- **Risk Score**: < 25 (LOW)
- **Risk Category**: LOW
- **Approval**: APPROVED
- **Default Probability**: < 0.30

### Key Factors (Positive)
- Excellent credit score (780)
- Low debt-to-income ratio (20%)
- Low credit utilization (25%)
- No delinquencies
- Stable employment (5 years)
- High income relative to debt

---

## Test Scenario 2: Medium Risk Applicant (Good Credit with Concerns)

### Profile
- **Name**: Michael Chen
- **Annual Income**: $75,000
- **Credit Score**: 680
- **Employment**: 3 years (36 months)
- **Requested Amount**: $50,000
- **Purpose**: Home Improvement

### Financial Details
```json
{
  "userId": 2,
  "requestedAmount": 50000.0,
  "annualIncome": 75000.0,
  "creditScore": 680,
  "debtToIncomeRatio": 0.40,
  "employmentLengthMonths": 36,
  "numberOfCreditLines": 6,
  "creditUtilizationRatio": 0.50,
  "numberOfDelinquencies": 1,
  "numberOfInquiries": 3,
  "totalDebt": 30000.0,
  "purpose": "Home Improvement"
}
```

### Expected Results
- **Risk Score**: 25-50 (MEDIUM)
- **Risk Category**: MEDIUM
- **Approval**: APPROVED (with conditions)
- **Default Probability**: 0.30-0.50

### Key Factors
- **Positive**: Decent credit score, stable employment
- **Concerns**: Moderate DTI (40%), 50% credit utilization, 1 delinquency

---

## Test Scenario 3: High Risk Applicant (Poor Credit)

### Profile
- **Name**: David Martinez
- **Annual Income**: $45,000
- **Credit Score**: 580
- **Employment**: 1 year (12 months)
- **Requested Amount**: $75,000
- **Purpose**: Personal Loan

### Financial Details
```json
{
  "userId": 3,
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
}
```

### Expected Results
- **Risk Score**: 50-75 (HIGH)
- **Risk Category**: HIGH
- **Approval**: REJECTED
- **Default Probability**: > 0.60

### Key Factors (Negative)
- Poor credit score (580)
- High debt-to-income ratio (65%)
- Very high credit utilization (85%)
- Multiple delinquencies (3)
- Many recent inquiries (6)
- Short employment history
- Requesting amount much higher than income

---

## Test Scenario 4: Very High Risk Applicant (Critical Issues)

### Profile
- **Name**: Jennifer Williams
- **Annual Income**: $35,000
- **Credit Score**: 520
- **Employment**: 6 months
- **Requested Amount**: $100,000
- **Purpose**: Business Venture

### Financial Details
```json
{
  "userId": 4,
  "requestedAmount": 100000.0,
  "annualIncome": 35000.0,
  "creditScore": 520,
  "debtToIncomeRatio": 0.75,
  "employmentLengthMonths": 6,
  "numberOfCreditLines": 12,
  "creditUtilizationRatio": 0.95,
  "numberOfDelinquencies": 5,
  "numberOfInquiries": 10,
  "totalDebt": 26250.0,
  "purpose": "Business Venture"
}
```

### Expected Results
- **Risk Score**: 75-100 (VERY_HIGH)
- **Risk Category**: VERY_HIGH
- **Approval**: REJECTED
- **Default Probability**: > 0.80

### Key Factors (Critical)
- Very poor credit score (520)
- Extremely high DTI (75%)
- Maxed out credit utilization (95%)
- Multiple delinquencies (5)
- Excessive inquiries (10)
- Very short employment (6 months)
- Requesting nearly 3x annual income
- Too many credit lines (12)

---

## Test Scenario 5: Borderline Case (Edge of Approval)

### Profile
- **Name**: Robert Taylor
- **Annual Income**: $65,000
- **Credit Score**: 700
- **Employment**: 2 years (24 months)
- **Requested Amount**: $40,000
- **Purpose**: Auto Loan

### Financial Details
```json
{
  "userId": 5,
  "requestedAmount": 40000.0,
  "annualIncome": 65000.0,
  "creditScore": 700,
  "debtToIncomeRatio": 0.45,
  "employmentLengthMonths": 24,
  "numberOfCreditLines": 5,
  "creditUtilizationRatio": 0.55,
  "numberOfDelinquencies": 1,
  "numberOfInquiries": 4,
  "totalDebt": 29250.0,
  "purpose": "Auto Loan"
}
```

### Expected Results
- **Risk Score**: ~48-52 (Borderline MEDIUM/HIGH)
- **Risk Category**: MEDIUM or HIGH
- **Approval**: CONDITIONAL or REJECTED
- **Default Probability**: ~0.50

### Key Factors
- **Positive**: Good credit score (700), reasonable income
- **Negative**: Moderate-high DTI (45%), above-average utilization (55%)
- **Neutral**: 1 delinquency, 4 inquiries

---

## Test Scenario 6: Young Professional (Limited History)

### Profile
- **Name**: Emily Anderson
- **Annual Income**: $55,000
- **Credit Score**: 720
- **Employment**: 18 months
- **Requested Amount**: $15,000
- **Purpose**: Education

### Financial Details
```json
{
  "userId": 6,
  "requestedAmount": 15000.0,
  "annualIncome": 55000.0,
  "creditScore": 720,
  "debtToIncomeRatio": 0.25,
  "employmentLengthMonths": 18,
  "numberOfCreditLines": 2,
  "creditUtilizationRatio": 0.30,
  "numberOfDelinquencies": 0,
  "numberOfInquiries": 2,
  "totalDebt": 13750.0,
  "purpose": "Education"
}
```

### Expected Results
- **Risk Score**: 25-35 (LOW to MEDIUM)
- **Risk Category**: LOW or MEDIUM
- **Approval**: APPROVED
- **Default Probability**: 0.30-0.40

### Key Factors
- **Positive**: Good credit score, low DTI, no delinquencies
- **Concerns**: Limited credit history (only 2 lines), shorter employment
- **Mitigating**: Reasonable loan amount relative to income

---

## XAI Explanation Examples

### Example 1: Low Risk Explanation
```
Credit Risk Analysis:

Top Risk Factors:
- Credit Score: 20.00% importance
- Debt-to-Income Ratio: 15.00% importance
- Credit Utilization Ratio: 12.00% importance
- Number of Delinquencies: 10.00% importance
- Annual Income: 10.00% importance

SHAP Value Analysis:
- Credit Score decreases risk by 4.36 points
- Annual Income decreases risk by 4.00 points
- Debt-to-Income Ratio increases risk by 2.40 points
- Credit Utilization Ratio increases risk by 2.50 points
- Number of Delinquencies increases risk by 0.00 points

Recommendation: APPROVED
Reason: Excellent credit profile with strong income and low debt burden.
```

### Example 2: High Risk Explanation
```
Credit Risk Analysis:

Top Risk Factors:
- Credit Score: 20.00% importance
- Debt-to-Income Ratio: 15.00% importance
- Credit Utilization Ratio: 12.00% importance
- Number of Delinquencies: 10.00% importance
- Annual Income: 10.00% importance

SHAP Value Analysis:
- Credit Score increases risk by 7.36 points
- Debt-to-Income Ratio increases risk by 7.80 points
- Credit Utilization Ratio increases risk by 8.50 points
- Number of Delinquencies increases risk by 24.00 points
- Annual Income decreases risk by 1.80 points

Recommendation: REJECTED
Reason: Multiple high-risk factors including poor credit score, high debt burden,
and history of delinquencies indicate significant default risk.
```

---

## Testing Commands

### Submit Application (curl)
```bash
curl -X POST http://localhost:8080/api/credit-risk/apply \
  -H "Content-Type: application/json" \
  -d @test_scenario_1.json
```

### Get Prediction
```bash
curl http://localhost:8080/api/credit-risk/prediction/1
```

### Get Explanation
```bash
curl http://localhost:8080/api/credit-risk/explain/1
```

### Health Check
```bash
curl http://localhost:8080/api/credit-risk/health
```

---

## Validation Checklist

For each test scenario, verify:

- [ ] Risk score is within 0-100 range
- [ ] Risk category matches score range
- [ ] Approval decision aligns with risk category
- [ ] Default probability is between 0 and 1
- [ ] Feature importance sums to 1.0
- [ ] SHAP values are present for all features
- [ ] LIME weights are calculated
- [ ] Text explanation is generated
- [ ] Prediction is saved to database
- [ ] All required fields are populated

---

## Performance Benchmarks

Expected response times:
- **Prediction**: < 500ms
- **Explanation**: < 1000ms
- **SHAP calculation**: < 800ms
- **LIME calculation**: < 1500ms

Memory usage:
- **Per prediction**: < 10MB
- **Concurrent requests**: Support 100+ simultaneous predictions
