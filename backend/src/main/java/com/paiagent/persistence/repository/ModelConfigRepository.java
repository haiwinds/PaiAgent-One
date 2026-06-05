package com.paiagent.persistence.repository;

import com.paiagent.persistence.entity.ModelConfig;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ModelConfigRepository extends JpaRepository<ModelConfig, Long> {

    List<ModelConfig> findByIsActiveTrue();

    java.util.Optional<ModelConfig> findByModelNameAndIsActiveTrue(String modelName);
}
