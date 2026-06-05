package com.paiagent.service;

import com.paiagent.persistence.entity.ModelConfig;
import com.paiagent.persistence.repository.ModelConfigRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ModelConfigService {

    private final ModelConfigRepository repository;

    @Cacheable(value = "modelConfig", key = "#id")
    public ModelConfig getConfig(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Model config not found: " + id));
    }

    public List<ModelConfig> listActive() {
        return repository.findByIsActiveTrue();
    }

    public Optional<ModelConfig> findByModelName(String modelName) {
        return repository.findByModelNameAndIsActiveTrue(modelName);
    }

    public List<ModelConfig> listAll() {
        return repository.findAll();
    }

    @CacheEvict(value = "modelConfig", allEntries = true)
    public ModelConfig create(ModelConfig config) {
        config.setId(null);
        return repository.save(config);
    }

    @CacheEvict(value = "modelConfig", key = "#id")
    public ModelConfig update(Long id, ModelConfig update) {
        ModelConfig existing = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Model config not found: " + id));
        existing.setProvider(update.getProvider());
        existing.setModelName(update.getModelName());
        existing.setDisplayName(update.getDisplayName());
        existing.setApiKey(update.getApiKey());
        existing.setBaseUrl(update.getBaseUrl());
        existing.setIsActive(update.getIsActive());
        return repository.save(existing);
    }

    @CacheEvict(value = "modelConfig", key = "#id")
    public void delete(Long id) {
        repository.deleteById(id);
    }
}
