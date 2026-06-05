package com.paiagent.engine;

import com.paiagent.engine.node.NodeResult;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExecutionResult {

    private String executionId;
    private String status; // "COMPLETED" | "FAILED"
    @Builder.Default
    private Map<String, Object> finalOutput = Map.of();
    @Builder.Default
    private List<NodeResult> nodeResults = new ArrayList<>();
    private String errorMessage;
    private long durationMs;
}
