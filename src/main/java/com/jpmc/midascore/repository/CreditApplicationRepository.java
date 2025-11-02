package com.jpmc.midascore.repository;

import com.jpmc.midascore.entity.CreditApplication;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CreditApplicationRepository extends CrudRepository<CreditApplication, Long> {
    CreditApplication findById(long id);
    List<CreditApplication> findByUserId(Long userId);
}
