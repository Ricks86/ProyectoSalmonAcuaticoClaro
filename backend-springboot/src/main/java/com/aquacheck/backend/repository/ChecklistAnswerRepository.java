package com.aquacheck.backend.repository;

import com.aquacheck.backend.model.ChecklistAnswerEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ChecklistAnswerRepository extends JpaRepository<ChecklistAnswerEntity, Long> {
    List<ChecklistAnswerEntity> findByRecordId(Long recordId);
}
