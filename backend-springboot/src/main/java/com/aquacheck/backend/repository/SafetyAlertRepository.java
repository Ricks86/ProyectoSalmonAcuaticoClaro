package com.aquacheck.backend.repository;

import com.aquacheck.backend.model.SafetyAlertEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface SafetyAlertRepository extends JpaRepository<SafetyAlertEntity, Long> {
    List<SafetyAlertEntity> findByReviewStatus(String reviewStatus);
    Optional<SafetyAlertEntity> findByOperationUuid(String operationUuid);
}
