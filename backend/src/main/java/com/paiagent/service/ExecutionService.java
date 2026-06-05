package com.paiagent.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.paiagent.engine.ExecutionResult;
import com.paiagent.engine.WorkflowEngine;
import com.paiagent.engine.node.NodeResult;
import com.paiagent.persistence.entity.ExecutionRecord;
import com.paiagent.persistence.entity.WorkflowConfig;
import com.paiagent.persistence.repository.ExecutionRecordRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExecutionService {

    private final WorkflowEngine workflowEngine;
    private final WorkflowService workflowService;
    private final ExecutionRecordRepository executionRecordRepository;
    private final ObjectMapper objectMapper;

    public ExecutionRecord submitExecution(Long workflowId, String userInput) {
        WorkflowConfig workflow = workflowService.getById(workflowId);

        // Create pending record
        ExecutionRecord record = ExecutionRecord.builder()
                .workflowId(workflowId)
                .userInput(userInput)
                .status("PENDING")
                .startedAt(Instant.now())
                .build();
        record = executionRecordRepository.save(record);

        // Execute asynchronously
        executeAsync(record.getId(), workflow.getDefinition(), userInput);

        return record;
    }

    @Async("workflowExecutor")
    public void executeAsync(Long recordId, String definition, String userInput) {
        ExecutionRecord record = executionRecordRepository.findById(recordId).orElse(null);
        if (record == null) return;

        record.setStatus("RUNNING");
        executionRecordRepository.save(record);

        try {
            ExecutionResult result = workflowEngine.execute(definition, userInput);

            record.setStatus(result.getStatus());
            record.setCompletedAt(Instant.now());
            record.setDurationMs(result.getDurationMs());

            if (result.getFinalOutput() != null) {
                record.setFinalOutput(objectMapper.writeValueAsString(result.getFinalOutput()));
            }

            // Serialize node details
            List<Map<String, Object>> nodeDetails = new ArrayList<>();
            for (NodeResult nr : result.getNodeResults()) {
                Map<String, Object> detail = new HashMap<>();
                detail.put("nodeId", nr.getNodeId());
                detail.put("status", nr.getStatus());
                detail.put("durationMs", nr.getDurationMs());
                detail.put("outputSnapshot", nr.getOutput());
                detail.put("errorMessage", nr.getErrorMessage());
                nodeDetails.add(detail);
            }
            record.setNodeDetails(objectMapper.writeValueAsString(nodeDetails));
            record.setErrorMessage(result.getErrorMessage());

        } catch (Exception e) {
            log.error("Workflow execution failed for record {}: {}", recordId, e.getMessage(), e);
            record.setStatus("FAILED");
            record.setErrorMessage(e.getMessage());
            record.setCompletedAt(Instant.now());
        }

        executionRecordRepository.save(record);
    }

    public ExecutionRecord getById(Long id) {
        return executionRecordRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Execution record not found: " + id));
    }

    public List<ExecutionRecord> getByWorkflowId(Long workflowId) {
        return executionRecordRepository.findByWorkflowIdOrderByCreatedAtDesc(workflowId);
    }
}
