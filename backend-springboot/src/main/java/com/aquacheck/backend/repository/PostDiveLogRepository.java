package com.aquacheck.backend.repository;

import com.aquacheck.backend.model.PostDiveLogEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface PostDiveLogRepository extends JpaRepository<PostDiveLogEntity, Long> {
    List<PostDiveLogEntity> findByImmersionPlanId(Long immersionPlanId);
    Optional<PostDiveLogEntity> findByOperationUuid(String operationUuid);
}
