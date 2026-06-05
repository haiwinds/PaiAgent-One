package com.paiagent.api.dto.response;

import com.paiagent.persistence.entity.WorkflowConfig;
import lombok.Data;

import java.time.Instant;

@Data
public class WorkflowResponse {
    private Long id;
    private String name;
    private String description;
    private String definition;
    private Integer version;
    private String status;
    private Instant createdAt;
    private Instant updatedAt;

    public static WorkflowResponse from(WorkflowConfig config) {
        WorkflowResponse resp = new WorkflowResponse();
        resp.setId(config.getId());
        resp.setName(config.getName());
        resp.setDescription(config.getDescription());
        resp.setDefinition(config.getDefinition());
        resp.setVersion(config.getVersion());
        resp.setStatus(config.getStatus());
        resp.setCreatedAt(config.getCreatedAt());
        resp.setUpdatedAt(config.getUpdatedAt());
        return resp;
    }
}
