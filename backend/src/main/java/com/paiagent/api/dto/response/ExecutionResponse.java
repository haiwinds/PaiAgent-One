package com.paiagent.api.dto.response;

import com.paiagent.persistence.entity.ExecutionRecord;
import lombok.Data;

import java.time.Instant;

@Data
public class ExecutionResponse {
    private Long id;
    private Long workflowId;
    private String userInput;
    private String status;
    private String finalOutput;
    private String nodeDetails;
    private String errorMessage;
    private Long durationMs;
    private Instant startedAt;
    private Instant completedAt;
    private Instant createdAt;

    public static ExecutionResponse from(ExecutionRecord record) {
        ExecutionResponse resp = new ExecutionResponse();
        resp.setId(record.getId());
        resp.setWorkflowId(record.getWorkflowId());
        resp.setUserInput(record.getUserInput());
        resp.setStatus(record.getStatus());
        resp.setFinalOutput(record.getFinalOutput());
        resp.setNodeDetails(record.getNodeDetails());
        resp.setErrorMessage(record.getErrorMessage());
        resp.setDurationMs(record.getDurationMs());
        resp.setStartedAt(record.getStartedAt());
        resp.setCompletedAt(record.getCompletedAt());
        resp.setCreatedAt(record.getCreatedAt());
        return resp;
    }
}
