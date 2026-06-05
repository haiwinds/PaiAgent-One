package com.paiagent.engine.context;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Execution context that carries data between nodes during workflow execution.
 * Each node writes its output to this context; downstream nodes read from it.
 */
public class ExecutionContext {

    private final String executionId;
    private final String userInput;
    private final ConcurrentHashMap<String, Map<String, Object>> nodeOutputs = new ConcurrentHashMap<>();

    public ExecutionContext(String executionId, String userInput) {
        this.executionId = executionId;
        this.userInput = userInput;
    }

    public String getExecutionId() {
        return executionId;
    }

    public String getUserInput() {
        return userInput;
    }

    /**
     * Store a node's output data.
     */
    public void setNodeOutput(String nodeId, Map<String, Object> output) {
        nodeOutputs.put(nodeId, output);
    }

    /**
     * Get a specific field from a node's output.
     */
    public Object getNodeOutputField(String nodeId, String fieldName) {
        Map<String, Object> output = nodeOutputs.get(nodeId);
        if (output == null) {
            return null;
        }
        return output.get(fieldName);
    }

    /**
     * Get all output from a specific node.
     */
    public Map<String, Object> getNodeOutput(String nodeId) {
        return nodeOutputs.getOrDefault(nodeId, new HashMap<>());
    }

    /**
     * Get all node outputs.
     */
    public Map<String, Map<String, Object>> getAllNodeOutputs() {
        return new HashMap<>(nodeOutputs);
    }
}
