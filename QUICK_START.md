# Credit Risk Prediction with XAI - Quick Start Guide

## 🚀 Quick Start (5 Minutes)

### Step 1: Build the Project
```bash
cd /vercel/sandbox
./mvnw clean install
```

### Step 2: Run the Application
```bash
./mvnw spring-boot:run
```

The application will start on **http://localhost:8080**

### Step 3: Test the API

#### Health Check
```bash
curl http://localhost:8080/api/credit-risk/health
```

Expected response:
```json
{
  "status": "UP",
  "service": "Credit Risk Prediction with XAI"
}
```

#### Submit a Credit Application
```bash
curl -X POST http://localhost:8080/api/credit-risk/apply \
  -H "Content-Type: application/json" \
  -d '{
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
  }'
```

You'll receive a response with:
- Risk score (0-100)
- Risk category (LOW, MEDIUM, HIGH, VERY_HIGH)
- Approval decision
- Feature importance
- SHAP values
- LIME weights
- Text explanation

#### Get Explanation
```bash
curl http://localhost:8080/api/credit-risk/explain/1
```

---

## 📊 Understanding the Response

### Risk Score
- **0-25**: LOW risk → ✅ Approved
- **25-50**: MEDIUM risk → ✅ Approved
- **50-75**: HIGH risk → ❌ Rejected
- **75-100**: VERY HIGH risk → ❌ Rejected

### Feature Importance
Shows which features matter most globally:
```json
{
  "Credit Score": 0.20,        // 20% importance
  "Debt-to-Income Ratio": 0.15 // 15% importance
}
```

### SHAP Values
Shows how each feature affects THIS prediction:
```json
{
  "Credit Score": -3.27,        // Reduces risk by 3.27 points ✅
  "Credit Utilization": 4.50    // Increases risk by 4.50 points ⚠️
}
```
- **Negative** = Good (reduces risk)
- **Positive** = Bad (increases risk)

### LIME Weights
Local linear model coefficients:
```json
{
  "Credit Score": -0.152,       // Negative coefficient (good)
  "DTI Ratio": 0.145           // Positive coefficient (bad)
}
```

---

## 🧪 Test Scenarios

### Low Risk (Should be Approved)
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

### High Risk (Should be Rejected)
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

---

## 🔍 All Available Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/credit-risk/apply` | Submit application |
| GET | `/api/credit-risk/prediction/{id}` | Get prediction by ID |
| GET | `/api/credit-risk/application/{id}/predictions` | Get app predictions |
| GET | `/api/credit-risk/applications` | List all applications |
| GET | `/api/credit-risk/predictions` | List all predictions |
| GET | `/api/credit-risk/explain/{id}` | Get detailed explanation |
| GET | `/api/credit-risk/health` | Health check |

---

## 🗄️ Database Access

Access H2 Console: **http://localhost:8080/h2-console**

**Connection Settings:**
- JDBC URL: `jdbc:h2:mem:midasdb`
- Username: `sa`
- Password: (leave empty)

**Tables:**
- `credit_application` - All applications
- `credit_risk_prediction` - All predictions

---

## 📈 Key Features

### 12 Risk Factors Analyzed
1. ⭐ **Credit Score** (20% weight) - Most important
2. 💰 **Debt-to-Income Ratio** (15%)
3. 💳 **Credit Utilization** (12%)
4. ⚠️ **Delinquencies** (10%)
5. 💵 **Annual Income** (10%)
6. 📊 **Requested Amount** (8%)
7. 💸 **Total Debt** (8%)
8. 📉 **Loan-to-Income Ratio** (7%)
9. 🏦 **Credit Lines** (7%)
10. 🔍 **Inquiries** (5%)
11. 👔 **Employment Length** (5%)
12. 📋 **Avg Debt per Line** (3%)

### 3 XAI Methods
1. **SHAP** - Game theory-based feature attribution
2. **LIME** - Local linear approximations
3. **Feature Importance** - Global importance rankings

---

## 🧪 Run Unit Tests

```bash
./mvnw test
```

Tests include:
- Low risk application testing
- High risk application testing
- Medium risk application testing
- Feature extraction validation
- XAI explanation generation
- SHAP values calculation
- LIME weights calculation
- Risk score bounds testing

---

## 📚 Documentation Files

- **CREDIT_RISK_XAI_README.md** - Complete project documentation
- **API_DOCUMENTATION.md** - Detailed API reference
- **TEST_SCENARIOS.md** - 6 comprehensive test scenarios
- **IMPLEMENTATION_SUMMARY.md** - Technical implementation details
- **QUICK_START.md** - This file

---

## 🎯 What Makes This Special?

### ✅ Explainable AI
Every prediction comes with:
- Feature importance rankings
- SHAP values showing feature contributions
- LIME weights for local interpretability
- Human-readable text explanations

### ✅ Production-Ready
- Input validation
- Error handling
- Database persistence
- RESTful API design
- Comprehensive logging

### ✅ Well-Tested
- Unit tests with 10+ test cases
- 6 documented test scenarios
- Edge case handling

### ✅ Transparent
- Multiple explanation methods
- Clear risk categories
- Audit trail via database

---

## 🚨 Common Issues

### Issue: Java not found
**Solution**: Install Java 17 or higher
```bash
java -version  # Should show Java 17+
```

### Issue: Port 8080 already in use
**Solution**: Stop other services or change port in `application.properties`
```properties
server.port=8081
```

### Issue: Maven not found
**Solution**: Use the Maven wrapper
```bash
./mvnw clean install
```

---

## 💡 Tips

1. **Start Simple**: Use the health check endpoint first
2. **Test Both Extremes**: Try low-risk and high-risk applications
3. **Explore Explanations**: Use the `/explain` endpoint for detailed insights
4. **Check Database**: Use H2 console to see stored data
5. **Read Logs**: Check console output for detailed information

---

## 🎓 Learning Resources

### Understanding XAI
- **SHAP**: Explains predictions using game theory (Shapley values)
- **LIME**: Creates local linear models around predictions
- **Feature Importance**: Shows global feature influence

### Credit Risk Factors
- **Credit Score**: FICO score (300-850), higher is better
- **DTI Ratio**: Total debt / Annual income, lower is better
- **Credit Utilization**: Used credit / Available credit, lower is better
- **Delinquencies**: Late payments, fewer is better

---

## 🔗 Next Steps

1. ✅ Run the application
2. ✅ Test with sample data
3. ✅ Explore the explanations
4. ✅ Check the database
5. ✅ Read the full documentation
6. ✅ Run the unit tests
7. ✅ Try custom scenarios

---

## 📞 Need Help?

1. Check **CREDIT_RISK_XAI_README.md** for detailed documentation
2. Review **API_DOCUMENTATION.md** for API details
3. See **TEST_SCENARIOS.md** for example data
4. Read **IMPLEMENTATION_SUMMARY.md** for technical details

---

**Happy Testing! 🎉**

The system is ready to predict credit risk with full explainability!
