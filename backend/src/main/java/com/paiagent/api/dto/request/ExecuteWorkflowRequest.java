package com.paiagent.api.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.Map;

@Data
public class ExecuteWorkflowRequest {
    @NotBlank(message = "User input is required")
    private String userInput;
    private Map<String, Object> variables;
}
