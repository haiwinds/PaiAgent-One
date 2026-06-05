package com.paiagent.api.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UpdateWorkflowRequest {
    @NotBlank(message = "Workflow name is required")
    private String name;
    private String description;
    @NotBlank(message = "Workflow definition is required")
    private String definition;
}
