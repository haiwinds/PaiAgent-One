package com.paiagent.engine;

import com.paiagent.engine.context.ExecutionContext;
import com.paiagent.engine.dag.*;
import com.paiagent.engine.node.NodeDefinition;
import com.paiagent.engine.node.NodeExecutor;
import com.paiagent.engine.node.NodeResult;
import com.paiagent.engine.node.NodeType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

/**
 * Main entry point for the DAG workflow engine.
 * Orchestrates: build DAG → validate → topological sort → execute layer by layer.
 */
@Slf4j
@Component
public class WorkflowEngine {

    private final Map<NodeType, NodeExecutor> executorMap;
    private final Executor asyncExecutor;

    public WorkflowEngine(List<NodeExecutor> executors, Executor workflowExecutor) {
        this.executorMap = new EnumMap<>(NodeType.class);
        for (NodeExecutor executor : executors) {
            executorMap.put(executor.supportedType(), executor);
        }
        this.asyncExecutor = workflowExecutor;
    }

    /**
     * Execute a workflow definition with the given user input.
     *
     * @param jsonDefinition JSON string containing nodes and edges
     * @param userInput      the user's input text
     * @return execution result with final output and per-node details
     */
    public ExecutionResult execute(String jsonDefinition, String userInput) {
        String executionId = UUID.randomUUID().toString();
        log.info("Starting workflow execution: {}", executionId);

        long totalStart = System.currentTimeMillis();

        // 1. Build DAG
        DAG dag = DAGBuilder.build(jsonDefinition);

        // 2. Validate
        DAGValidator.validate(dag);

        // 3. Topological sort
        List<List<String>> layers = TopologicalSorter.sort(dag);
        log.info("Execution plan ({} layers): {}", layers.size(), layers);

        // 4. Create execution context
        ExecutionContext context = new ExecutionContext(executionId, userInput);

        // 5. Execute layer by layer
        List<NodeResult> allResults = new ArrayList<>();

        for (int i = 0; i < layers.size(); i++) {
            List<String> layer = layers.get(i);
            log.debug("Executing layer {}: {}", i, layer);

            if (layer.size() == 1) {
                // Single node - execute directly
                NodeResult result = executeNode(layer.get(0), dag, context);
                allResults.add(result);
                if ("error".equals(result.getStatus())) {
                    long totalDuration = System.currentTimeMillis() - totalStart;
                    log.error("Execution failed at node: {}", layer.get(0));
                    return ExecutionResult.builder()
                            .executionId(executionId)
                            .status("FAILED")
                            .errorMessage(result.getErrorMessage())
                            .nodeResults(allResults)
                            .durationMs(totalDuration)
                            .build();
                }
            } else {
                // Multiple nodes - execute in parallel
                List<CompletableFuture<NodeResult>> futures = new ArrayList<>();
                for (String nodeId : layer) {
                    futures.add(CompletableFuture.supplyAsync(
                            () -> executeNode(nodeId, dag, context), asyncExecutor));
                }

                // Wait for all in this layer
                CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

                for (CompletableFuture<NodeResult> future : futures) {
                    try {
                        NodeResult result = future.get();
                        allResults.add(result);
                        if ("error".equals(result.getStatus())) {
                            long totalDuration = System.currentTimeMillis() - totalStart;
                            return ExecutionResult.builder()
                                    .executionId(executionId)
                                    .status("FAILED")
                                    .errorMessage(result.getErrorMessage())
                                    .nodeResults(allResults)
                                    .durationMs(totalDuration)
                                    .build();
                        }
                    } catch (Exception e) {
                        long totalDuration = System.currentTimeMillis() - totalStart;
                        return ExecutionResult.builder()
                                .executionId(executionId)
                                .status("FAILED")
                                .errorMessage("Parallel execution error: " + e.getMessage())
                                .nodeResults(allResults)
                                .durationMs(totalDuration)
                                .build();
                    }
                }
            }
        }

        // 6. Extract final output from end node
        Map<String, Object> finalOutput = Collections.emptyMap();
        for (DAGNode node : dag.getAllNodes()) {
            if (node.getDefinition().getType() == NodeType.END) {
                finalOutput = context.getNodeOutput(node.getId());
                break;
            }
        }

        long totalDuration = System.currentTimeMillis() - totalStart;
        log.info("Workflow execution completed in {}ms", totalDuration);

        return ExecutionResult.builder()
                .executionId(executionId)
                .status("COMPLETED")
                .finalOutput(finalOutput)
                .nodeResults(allResults)
                .durationMs(totalDuration)
                .build();
    }

    private NodeResult executeNode(String nodeId, DAG dag, ExecutionContext context) {
        DAGNode dagNode = dag.getNode(nodeId);
        NodeDefinition definition = dagNode.getDefinition();
        NodeExecutor executor = executorMap.get(definition.getType());

        if (executor == null) {
            return NodeResult.error(nodeId, "No executor found for node type: " + definition.getType(),
                    java.time.Instant.now());
        }

        log.debug("Executing node: {} (type: {})", definition.getName(), definition.getType());
        return executor.execute(definition, context);
    }
}
