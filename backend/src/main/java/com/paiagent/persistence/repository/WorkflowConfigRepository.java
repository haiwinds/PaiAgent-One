package com.paiagent.persistence.repository;

import com.paiagent.persistence.entity.WorkflowConfig;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WorkflowConfigRepository extends JpaRepository<WorkflowConfig, Long> {

    List<WorkflowConfig> findByStatusOrderByUpdatedAtDesc(String status);
}
