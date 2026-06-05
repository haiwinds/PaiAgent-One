package com.paiagent.engine.dag;

import java.util.*;

/**
 * Directed Acyclic Graph data structure for workflow execution.
 */
public class DAG {

    private final Map<String, DAGNode> nodes = new LinkedHashMap<>();
    private final Map<String, List<String>> adjacencyList = new HashMap<>();
    private final Map<String, List<String>> reverseAdjacencyList = new HashMap<>();

    public void addNode(DAGNode node) {
        nodes.put(node.getId(), node);
        adjacencyList.putIfAbsent(node.getId(), new ArrayList<>());
        reverseAdjacencyList.putIfAbsent(node.getId(), new ArrayList<>());
    }

    public void addEdge(String sourceId, String targetId) {
        adjacencyList.computeIfAbsent(sourceId, k -> new ArrayList<>()).add(targetId);
        reverseAdjacencyList.computeIfAbsent(targetId, k -> new ArrayList<>()).add(sourceId);

        DAGNode source = nodes.get(sourceId);
        DAGNode target = nodes.get(targetId);
        if (source != null) {
            source.getSuccessors().add(targetId);
        }
        if (target != null) {
            target.getPredecessors().add(sourceId);
            target.setInDegree(target.getInDegree() + 1);
        }
    }

    public DAGNode getNode(String id) {
        return nodes.get(id);
    }

    public Collection<DAGNode> getAllNodes() {
        return nodes.values();
    }

    public int size() {
        return nodes.size();
    }

    public List<String> getSuccessors(String nodeId) {
        return adjacencyList.getOrDefault(nodeId, Collections.emptyList());
    }

    public List<String> getPredecessors(String nodeId) {
        return reverseAdjacencyList.getOrDefault(nodeId, Collections.emptyList());
    }

    /**
     * BFS reachability check: can we reach 'target' from 'source'?
     */
    public boolean isReachable(String sourceId, String targetId) {
        Set<String> visited = new HashSet<>();
        Queue<String> queue = new LinkedList<>();
        queue.add(sourceId);
        visited.add(sourceId);

        while (!queue.isEmpty()) {
            String current = queue.poll();
            if (current.equals(targetId)) {
                return true;
            }
            for (String next : getSuccessors(current)) {
                if (visited.add(next)) {
                    queue.add(next);
                }
            }
        }
        return false;
    }
}
