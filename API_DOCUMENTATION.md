# Credit Risk Prediction API Documentation

## Base URL
```
http://localhost:8080/api/credit-risk
```

## Endpoints

### 1. Submit Credit Application

**Endpoint:** `POST /api/credit-risk/apply`

**Description:** Submit a new credit application and receive risk prediction with XAI explanations.

**Request Headers:**
```
Content-Type: application/json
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

**Validation Rules:**
- `userId`: Required, not null
- `requestedAmount`: Required, positive number
- `annualIncome`: Required, positive number
- `creditScore`: Required, 300-850
- `debtToIncomeRatio`: Required, 0.0-1.0
- `employmentLengthMonths`: Required, >= 0
- `numberOfCreditLines`: Required, >= 0
- `creditUtilizationRatio`: Required, 0.0-1.0
- `numberOfDelinquencies`: Required, >= 0
- `numberOfInquiries`: Required, >= 0
- `totalDebt`: Required, >= 0
- `purpose`: Optional, string

**Response:** `201 Created`
```json
{
  "predictionId": 1,
  "applicationId": 1,
  "riskScore": 42.5,
  "riskCategory": "MEDIUM",
  "defaultProbability": 0.38,
  "approved": true,
  "explanation": "Credit Risk Analysis:\n\nTop Risk Factors:\n- Credit Score: 20.00% importance\n- Debt-to-Income Ratio: 15.00% importance\n- Credit Utilization Ratio: 12.00% importance\n- Number of Delinquencies: 10.00% importance\n- Annual Income: 10.00% importance\n\nSHAP Value Analysis:\n- Credit Score decreases risk by 3.27 points\n- Annual Income decreases risk by 3.00 points\n- Credit Utilization Ratio increases risk by 4.50 points\n- Debt-to-Income Ratio increases risk by 4.20 points\n- Number of Delinquencies increases risk by 0.00 points\n",
  "featureImportance": {
    "Credit Score": 0.2045,
    "Debt-to-Income Ratio": 0.1523,
    "Credit Utilization Ratio": 0.1234,
    "Number of Delinquencies": 0.1012,
    "Annual Income": 0.0987,
    "Requested Amount": 0.0823,
    "Total Debt": 0.0789,
    "Loan-to-Income Ratio": 0.0645,
    "Number of Credit Lines": 0.0567,
    "Number of Inquiries": 0.0456,
    "Employment Length (Months)": 0.0389,
    "Average Debt per Credit Line": 0.0330
  },
  "shapValues": {
    "Credit Score": -3.27,
    "Annual Income": -3.00,
    "Credit Utilization Ratio": 4.50,
    "Debt-to-Income Ratio": 4.20,
    "Number of Delinquencies": 0.00,
    "Requested Amount": 2.50,
    "Total Debt": 1.58,
    "Loan-to-Income Ratio": 4.69,
    "Number of Credit Lines": 0.75,
    "Number of Inquiries": 0.80,
    "Employment Length (Months)": -1.60,
    "Average Debt per Credit Line": 1.58
  },
  "limeWeights": {
    "Credit Score": -0.152,
    "Annual Income": -0.089,
    "Credit Utilization Ratio": 0.134,
    "Debt-to-Income Ratio": 0.145,
    "Number of Delinquencies": 0.023,
    "Requested Amount": 0.067,
    "Total Debt": 0.045,
    "Loan-to-Income Ratio": 0.098,
    "Number of Credit Lines": 0.034,
    "Number of Inquiries": 0.028,
    "Employment Length (Months)": -0.042,
    "Average Debt per Credit Line": 0.031
  },
  "predictionDate": "2025-11-02T10:30:00"
}
```

**Error Responses:**

`400 Bad Request` - Validation error
```json
{
  "timestamp": "2025-11-02T10:30:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Credit score must be between 300 and 850",
  "path": "/api/credit-risk/apply"
}
```

---

### 2. Get Prediction by ID

**Endpoint:** `GET /api/credit-risk/prediction/{id}`

**Description:** Retrieve a specific prediction by its ID.

**Path Parameters:**
- `id` (Long): Prediction ID

**Response:** `200 OK`
```json
{
  "predictionId": 1,
  "applicationId": 1,
  "riskScore": 42.5,
  "riskCategory": "MEDIUM",
  "defaultProbability": 0.38,
  "approved": true,
  "explanation": "...",
  "featureImportance": {...},
  "shapValues": {...},
  "limeWeights": {...},
  "predictionDate": "2025-11-02T10:30:00"
}
```

**Error Responses:**

`404 Not Found` - Prediction not found
```json
{
  "timestamp": "2025-11-02T10:30:00",
  "status": 404,
  "error": "Not Found",
  "message": "Prediction not found",
  "path": "/api/credit-risk/prediction/999"
}
```

---

### 3. Get Application Predictions

**Endpoint:** `GET /api/credit-risk/application/{applicationId}/predictions`

**Description:** Retrieve all predictions for a specific application.

**Path Parameters:**
- `applicationId` (Long): Application ID

**Response:** `200 OK`
```json
[
  {
    "id": 1,
    "applicationId": 1,
    "riskScore": 42.5,
    "riskCategory": "MEDIUM",
    "defaultProbability": 0.38,
    "approved": true,
    "predictionDate": "2025-11-02T10:30:00",
    "explanation": "...",
    "featureImportance": "..."
  }
]
```

---

### 4. Get All Applications

**Endpoint:** `GET /api/credit-risk/applications`

**Description:** Retrieve all credit applications.

**Response:** `200 OK`
```json
[
  {
    "id": 1,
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
    "applicationDate": "2025-11-02T10:30:00",
    "purpose": "Home Improvement"
  }
]
```

---

### 5. Get All Predictions

**Endpoint:** `GET /api/credit-risk/predictions`

**Description:** Retrieve all credit risk predictions.

**Response:** `200 OK`
```json
[
  {
    "id": 1,
    "applicationId": 1,
    "riskScore": 42.5,
    "riskCategory": "MEDIUM",
    "defaultProbability": 0.38,
    "approved": true,
    "predictionDate": "2025-11-02T10:30:00",
    "explanation": "...",
    "featureImportance": "..."
  }
]
```

---

### 6. Explain Prediction

**Endpoint:** `GET /api/credit-risk/explain/{applicationId}`

**Description:** Get detailed XAI explanation for an application.

**Path Parameters:**
- `applicationId` (Long): Application ID

**Response:** `200 OK`
```json
{
  "applicationId": 1,
  "riskScore": 42.5,
  "textExplanation": "Credit Risk Analysis:\n\nTop Risk Factors:\n- Credit Score: 20.00% importance\n...",
  "featureImportance": {
    "Credit Score": 0.2045,
    "Debt-to-Income Ratio": 0.1523,
    ...
  },
  "shapValues": {
    "Credit Score": -3.27,
    "Annual Income": -3.00,
    ...
  },
  "limeWeights": {
    "Credit Score": -0.152,
    "Annual Income": -0.089,
    ...
  },
  "baseValue": 50.0,
  "predictedValue": 42.5
}
```

**Error Responses:**

`404 Not Found` - Application not found

---

### 7. Health Check

**Endpoint:** `GET /api/credit-risk/health`

**Description:** Check if the service is running.

**Response:** `200 OK`
```json
{
  "status": "UP",
  "service": "Credit Risk Prediction with XAI"
}
```

---

## Risk Categories

| Category | Score Range | Description | Approval |
|----------|-------------|-------------|----------|
| LOW | 0-25 | Excellent creditworthiness | ✅ Approved |
| MEDIUM | 25-50 | Good creditworthiness with minor concerns | ✅ Approved |
| HIGH | 50-75 | Significant credit concerns | ❌ Rejected |
| VERY_HIGH | 75-100 | Poor creditworthiness | ❌ Rejected |

---

## Feature Descriptions

| Feature | Description | Weight |
|---------|-------------|--------|
| Credit Score | FICO score (300-850) | 20% |
| Debt-to-Income Ratio | Total debt / Annual income | 15% |
| Credit Utilization Ratio | Used credit / Available credit | 12% |
| Number of Delinquencies | Count of late payments | 10% |
| Annual Income | Yearly income in dollars | 10% |
| Requested Amount | Loan amount requested | 8% |
| Total Debt | Sum of all debts | 8% |
| Loan-to-Income Ratio | Requested amount / Annual income | 7% |
| Number of Credit Lines | Count of credit accounts | 7% |
| Number of Inquiries | Recent credit inquiries | 5% |
| Employment Length | Months at current job | 5% |
| Average Debt per Credit Line | Total debt / Number of lines | 3% |

---

## XAI Explanation Components

### Feature Importance
- Global measure of feature influence
- Values sum to 1.0
- Higher values = more important features
- Independent of specific prediction

### SHAP Values
- Local feature contributions
- Positive = increases risk
- Negative = decreases risk
- Sum of SHAP values + base value = prediction

### LIME Weights
- Local linear approximation
- Coefficients of linear model
- Positive = increases risk
- Negative = decreases risk

---

## Example Usage (JavaScript)

```javascript
// Submit application
const application = {
  userId: 1,
  requestedAmount: 50000.0,
  annualIncome: 75000.0,
  creditScore: 720,
  debtToIncomeRatio: 0.35,
  employmentLengthMonths: 48,
  numberOfCreditLines: 5,
  creditUtilizationRatio: 0.45,
  numberOfDelinquencies: 0,
  numberOfInquiries: 2,
  totalDebt: 26250.0,
  purpose: "Home Improvement"
};

const response = await fetch('http://localhost:8080/api/credit-risk/apply', {
  method: 'POST',
  headers: {
    'Content-Type': 'application/json'
  },
  body: JSON.stringify(application)
});

const prediction = await response.json();
console.log('Risk Score:', prediction.riskScore);
console.log('Approved:', prediction.approved);
console.log('Explanation:', prediction.explanation);
```

---

## Example Usage (Python)

```python
import requests

# Submit application
application = {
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

response = requests.post(
    'http://localhost:8080/api/credit-risk/apply',
    json=application
)

prediction = response.json()
print(f"Risk Score: {prediction['riskScore']}")
print(f"Approved: {prediction['approved']}")
print(f"Explanation: {prediction['explanation']}")
```

---

## Rate Limiting

Currently no rate limiting is implemented. For production use, consider:
- 100 requests per minute per IP
- 1000 requests per hour per user
- Implement exponential backoff for retries

---

## Security Considerations

For production deployment:
- Enable HTTPS/TLS
- Implement authentication (OAuth2, JWT)
- Add authorization checks
- Sanitize all inputs
- Implement audit logging
- Add request signing
- Enable CORS appropriately
