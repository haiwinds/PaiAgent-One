package com.paiagent.persistence.repository;

import com.paiagent.persistence.entity.ExecutionRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExecutionRecordRepository extends JpaRepository<ExecutionRecord, Long> {

    List<ExecutionRecord> findByWorkflowIdOrderByCreatedAtDesc(Long workflowId);
}
