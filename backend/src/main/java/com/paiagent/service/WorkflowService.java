package com.paiagent.service;

import com.paiagent.persistence.entity.WorkflowConfig;
import com.paiagent.persistence.repository.WorkflowConfigRepository;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WorkflowService {

    private final WorkflowConfigRepository repository;

    public WorkflowConfig create(String name, String description, String definition) {
        WorkflowConfig config = WorkflowConfig.builder()
                .name(name)
                .description(description)
                .definition(definition)
                .build();
        return repository.save(config);
    }

    public List<WorkflowConfig> listAll() {
        return repository.findByStatusOrderByUpdatedAtDesc("ACTIVE");
    }

    public WorkflowConfig getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Workflow not found: " + id));
    }

    public WorkflowConfig update(Long id, String name, String description, String definition) {
        WorkflowConfig existing = getById(id);
        existing.setName(name);
        existing.setDescription(description);
        existing.setDefinition(definition);
        return repository.save(existing);
    }

    public void delete(Long id) {
        WorkflowConfig existing = getById(id);
        existing.setStatus("ARCHIVED");
        repository.save(existing);
    }
}
