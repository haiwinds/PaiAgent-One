import type { WorkflowNode, WorkflowEdge } from '../types/workflow';

/**
 * Topological sort using Kahn's algorithm for frontend validation.
 */
export function topologicalSort(
  nodes: WorkflowNode[],
  edges: WorkflowEdge[],
): string[][] | null {
  const nodeIds = new Set(nodes.map((n) => n.id));
  const adjacency: Record<string, string[]> = {};
  const inDegree: Record<string, number> = {};

  for (const id of nodeIds) {
    adjacency[id] = [];
    inDegree[id] = 0;
  }

  for (const edge of edges) {
    if (nodeIds.has(edge.source) && nodeIds.has(edge.target)) {
      adjacency[edge.source].push(edge.target);
      inDegree[edge.target]++;
    }
  }

  const queue: string[] = [];
  for (const [id, deg] of Object.entries(inDegree)) {
    if (deg === 0) queue.push(id);
  }

  const layers: string[][] = [];
  let processed = 0;

  while (queue.length > 0) {
    const layer = [...queue];
    layers.push(layer);
    queue.length = 0;

    for (const nodeId of layer) {
      processed++;
      for (const next of adjacency[nodeId]) {
        inDegree[next]--;
        if (inDegree[next] === 0) {
          queue.push(next);
        }
      }
    }
  }

  return processed === nodeIds.size ? layers : null; // null = cycle detected
}

/**
 * Get all upstream node IDs for a given node (BFS on reverse edges).
 */
export function getUpstreamNodes(nodeId: string, edges: WorkflowEdge[]): string[] {
  const reverseAdj: Record<string, string[]> = {};
  for (const edge of edges) {
    if (!reverseAdj[edge.target]) reverseAdj[edge.target] = [];
    reverseAdj[edge.target].push(edge.source);
  }

  const visited = new Set<string>();
  const queue = [nodeId];

  while (queue.length > 0) {
    const current = queue.shift()!;
    for (const prev of reverseAdj[current] || []) {
      if (!visited.has(prev)) {
        visited.add(prev);
        queue.push(prev);
      }
    }
  }

  return Array.from(visited);
}
