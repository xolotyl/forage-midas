package com.jpmc.midascore.repository;

import com.jpmc.midascore.entity.CreditRiskPrediction;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CreditRiskPredictionRepository extends CrudRepository<CreditRiskPrediction, Long> {
    CreditRiskPrediction findById(long id);
    List<CreditRiskPrediction> findByApplicationId(Long applicationId);
}
