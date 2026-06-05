package com.paiagent.engine.node;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NodeResult {

    private String nodeId;
    private String status; // "success" | "error"
    @Builder.Default
    private Map<String, Object> output = new HashMap<>();
    private String errorMessage;
    private Instant startTime;
    private Instant endTime;
    private long durationMs;

    public static NodeResult success(String nodeId, Map<String, Object> output, Instant startTime) {
        Instant endTime = Instant.now();
        return NodeResult.builder()
                .nodeId(nodeId)
                .status("success")
                .output(output)
                .startTime(startTime)
                .endTime(endTime)
                .durationMs(endTime.toEpochMilli() - startTime.toEpochMilli())
                .build();
    }

    public static NodeResult error(String nodeId, String errorMessage, Instant startTime) {
        Instant endTime = Instant.now();
        return NodeResult.builder()
                .nodeId(nodeId)
                .status("error")
                .errorMessage(errorMessage)
                .startTime(startTime)
                .endTime(endTime)
                .durationMs(endTime.toEpochMilli() - startTime.toEpochMilli())
                .build();
    }
}
