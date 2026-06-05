package com.paiagent.engine.dag;

import java.util.*;

/**
 * Topological sort using Kahn's algorithm (BFS in-degree method).
 * Returns layered results where nodes in the same layer can execute in parallel.
 */
public class TopologicalSorter {

    /**
     * Sort DAG nodes into layers. Same-layer nodes have no dependencies on each other.
     *
     * @return List of layers, each layer is a list of node IDs
     * @throws IllegalStateException if the graph contains a cycle
     */
    public static List<List<String>> sort(DAG dag) {
        // Copy in-degrees to avoid mutating the original graph
        Map<String, Integer> inDegrees = new HashMap<>();
        for (DAGNode node : dag.getAllNodes()) {
            inDegrees.put(node.getId(), node.getInDegree());
        }

        // Seed queue with all zero in-degree nodes
        Queue<String> queue = new LinkedList<>();
        for (Map.Entry<String, Integer> entry : inDegrees.entrySet()) {
            if (entry.getValue() == 0) {
                queue.add(entry.getKey());
            }
        }

        List<List<String>> layers = new ArrayList<>();
        int processedCount = 0;

        while (!queue.isEmpty()) {
            List<String> currentLayer = new ArrayList<>();
            int layerSize = queue.size();

            for (int i = 0; i < layerSize; i++) {
                String nodeId = queue.poll();
                currentLayer.add(nodeId);
                processedCount++;

                for (String successor : dag.getSuccessors(nodeId)) {
                    int newDegree = inDegrees.get(successor) - 1;
                    inDegrees.put(successor, newDegree);
                    if (newDegree == 0) {
                        queue.add(successor);
                    }
                }
            }

            layers.add(currentLayer);
        }

        // Cycle detection: if we didn't process all nodes, there's a cycle
        if (processedCount < dag.size()) {
            throw new IllegalStateException(
                    "Workflow contains a cycle. Only " + processedCount +
                    " of " + dag.size() + " nodes could be sorted.");
        }

        return layers;
    }
}
