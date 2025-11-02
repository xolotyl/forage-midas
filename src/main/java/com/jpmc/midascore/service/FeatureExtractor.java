package com.jpmc.midascore.service;

import com.jpmc.midascore.entity.CreditApplication;
import com.jpmc.midascore.model.CreditFeatures;
import org.springframework.stereotype.Service;

@Service
public class FeatureExtractor {

    public CreditFeatures extractFeatures(CreditApplication application) {
        CreditFeatures features = new CreditFeatures();
        
        features.setRequestedAmount(application.getRequestedAmount());
        features.setAnnualIncome(application.getAnnualIncome());
        features.setCreditScore(application.getCreditScore());
        features.setDebtToIncomeRatio(application.getDebtToIncomeRatio());
        features.setEmploymentLengthMonths(application.getEmploymentLengthMonths());
        features.setNumberOfCreditLines(application.getNumberOfCreditLines());
        features.setCreditUtilizationRatio(application.getCreditUtilizationRatio());
        features.setNumberOfDelinquencies(application.getNumberOfDelinquencies());
        features.setNumberOfInquiries(application.getNumberOfInquiries());
        features.setTotalDebt(application.getTotalDebt());
        
        // Calculate derived features
        double loanToIncomeRatio = application.getRequestedAmount() / 
                                  Math.max(application.getAnnualIncome(), 1.0);
        features.setLoanToIncomeRatio(loanToIncomeRatio);
        
        double avgDebtPerCreditLine = application.getTotalDebt() / 
                                     Math.max(application.getNumberOfCreditLines(), 1.0);
        features.setAverageDebtPerCreditLine(avgDebtPerCreditLine);
        
        return features;
    }

    public double[] extractFeatureArray(CreditApplication application) {
        return extractFeatures(application).toArray();
    }
}
