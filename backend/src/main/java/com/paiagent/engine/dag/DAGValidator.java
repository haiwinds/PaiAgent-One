package com.paiagent.engine.dag;

import com.paiagent.engine.node.NodeType;

/**
 * Validates DAG structure before execution.
 */
public class DAGValidator {

    public static void validate(DAG dag) {
        if (dag.size() == 0) {
            throw new IllegalArgumentException("Workflow is empty. Add at least a start and end node.");
        }

        // Check exactly one START node
        long startCount = dag.getAllNodes().stream()
                .filter(n -> n.getDefinition().getType() == NodeType.START)
                .count();
        if (startCount != 1) {
            throw new IllegalArgumentException(
                    "Workflow must have exactly one start node. Found: " + startCount);
        }

        // Check exactly one END node
        long endCount = dag.getAllNodes().stream()
                .filter(n -> n.getDefinition().getType() == NodeType.END)
                .count();
        if (endCount != 1) {
            throw new IllegalArgumentException(
                    "Workflow must have exactly one end node. Found: " + endCount);
        }

        // Find start and end node IDs
        String startId = dag.getAllNodes().stream()
                .filter(n -> n.getDefinition().getType() == NodeType.START)
                .findFirst().orElseThrow().getId();
        String endId = dag.getAllNodes().stream()
                .filter(n -> n.getDefinition().getType() == NodeType.END)
                .findFirst().orElseThrow().getId();

        // Check connectivity: End must be reachable from Start
        if (!dag.isReachable(startId, endId)) {
            throw new IllegalArgumentException(
                    "End node is not reachable from start node. Check your workflow connections.");
        }

        // Cycle detection via topological sort (throws if cycle exists)
        TopologicalSorter.sort(dag);
    }
}
