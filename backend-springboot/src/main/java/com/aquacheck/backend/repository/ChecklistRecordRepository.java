package com.aquacheck.backend.repository;

import com.aquacheck.backend.model.ChecklistRecordEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ChecklistRecordRepository extends JpaRepository<ChecklistRecordEntity, Long> {
    List<ChecklistRecordEntity> findByImmersionPlanId(Long immersionPlanId);
    Optional<ChecklistRecordEntity> findByOperationUuid(String operationUuid);
}
