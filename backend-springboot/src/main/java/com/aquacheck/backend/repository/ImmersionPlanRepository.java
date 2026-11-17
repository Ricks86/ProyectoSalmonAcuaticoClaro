package com.aquacheck.backend.repository;

import com.aquacheck.backend.model.ImmersionPlanEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ImmersionPlanRepository extends JpaRepository<ImmersionPlanEntity, Long> {
    List<ImmersionPlanEntity> findByStatus(String status);
    Optional<ImmersionPlanEntity> findByOperationUuid(String operationUuid);
}
