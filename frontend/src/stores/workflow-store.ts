import { create } from 'zustand';
import { immer } from 'zustand/middleware/immer';
import { temporal } from 'zundo';
import {
  type WorkflowNode,
  type WorkflowEdge,
  type NodeData,
} from '../types/workflow';
import type { Viewport, OnNodesChange, OnEdgesChange, Connection } from '@xyflow/react';

interface WorkflowState {
  nodes: WorkflowNode[];
  edges: WorkflowEdge[];
  selectedNodeId: string | null;
  viewport: Viewport;
  workflowMeta: { id: string | null; name: string; description: string };

  // Node operations
  addNode: (node: WorkflowNode) => void;
  removeNode: (nodeId: string) => void;
  updateNodeData: (nodeId: string, data: Partial<NodeData>) => void;

  // Edge operations
  addEdge: (edge: WorkflowEdge) => void;
  removeEdge: (edgeId: string) => void;

  // Selection
  selectNode: (nodeId: string | null) => void;

  // React Flow callbacks
  onNodesChange: OnNodesChange;
  onEdgesChange: OnEdgesChange;
  onConnect: (connection: Connection) => void;

  // Viewport
  setViewport: (viewport: Viewport) => void;

  // Bulk operations
  setNodes: (nodes: WorkflowNode[]) => void;
  setEdges: (edges: WorkflowEdge[]) => void;
  setWorkflowMeta: (meta: { id: string | null; name: string; description: string }) => void;
  resetWorkflow: () => void;

  // Execution state overlay
  setNodeExecutionState: (nodeId: string, state: NodeData['executionState'], output?: Record<string, unknown>) => void;
  clearExecutionStates: () => void;
}

export const useWorkflowStore = create<WorkflowState>()(
  temporal(
    immer((set) => ({
      nodes: [],
      edges: [],
      selectedNodeId: null,
      viewport: { x: 0, y: 0, zoom: 1 },
      workflowMeta: { id: null, name: 'Untitled Workflow', description: '' },

      addNode: (node) =>
        set((state) => {
          state.nodes.push(node);
        }),

      removeNode: (nodeId) =>
        set((state) => {
          state.nodes = state.nodes.filter((n) => n.id !== nodeId);
          state.edges = state.edges.filter(
            (e) => e.source !== nodeId && e.target !== nodeId,
          );
          if (state.selectedNodeId === nodeId) {
            state.selectedNodeId = null;
          }
        }),

      updateNodeData: (nodeId, data) =>
        set((state) => {
          const node = state.nodes.find((n) => n.id === nodeId);
          if (node) {
            node.data = { ...node.data, ...data };
          }
        }),

      addEdge: (edge) =>
        set((state) => {
          state.edges.push(edge);
        }),

      removeEdge: (edgeId) =>
        set((state) => {
          state.edges = state.edges.filter((e) => e.id !== edgeId);
        }),

      selectNode: (nodeId) =>
        set((state) => {
          state.selectedNodeId = nodeId;
        }),

      onNodesChange: (changes) =>
        set((state) => {
          for (const change of changes) {
            if (change.type === 'remove') {
              state.nodes = state.nodes.filter((n) => n.id !== change.id);
              state.edges = state.edges.filter(
                (e) => e.source !== change.id && e.target !== change.id,
              );
            } else if (change.type === 'position' && change.position) {
              const node = state.nodes.find((n) => n.id === change.id);
              if (node) node.position = change.position;
            } else if (change.type === 'select') {
              const node = state.nodes.find((n) => n.id === change.id);
              if (node) {
                (node as any).selected = change.selected;
              }
            }
          }
        }),

      onEdgesChange: (changes) =>
        set((state) => {
          for (const change of changes) {
            if (change.type === 'remove') {
              state.edges = state.edges.filter((e) => e.id !== change.id);
            }
          }
        }),

      onConnect: (connection) =>
        set((state) => {
          if (connection.source && connection.target) {
            const edgeId = `e-${connection.source}-${connection.target}`;
            const exists = state.edges.some((e) => e.id === edgeId);
            if (!exists) {
              state.edges.push({
                id: edgeId,
                source: connection.source,
                target: connection.target,
                sourceHandle: connection.sourceHandle,
                targetHandle: connection.targetHandle,
                type: 'smoothstep',
                animated: false,
              });
            }
          }
        }),

      setViewport: (viewport) =>
        set((state) => {
          state.viewport = viewport;
        }),

      setNodes: (nodes) =>
        set((state) => {
          state.nodes = nodes;
        }),

      setEdges: (edges) =>
        set((state) => {
          state.edges = edges;
        }),

      setWorkflowMeta: (meta) =>
        set((state) => {
          state.workflowMeta = meta;
        }),

      resetWorkflow: () =>
        set((state) => {
          state.nodes = [];
          state.edges = [];
          state.selectedNodeId = null;
          state.viewport = { x: 0, y: 0, zoom: 1 };
          state.workflowMeta = { id: null, name: 'Untitled Workflow', description: '' };
        }),

      setNodeExecutionState: (nodeId, execState, output) =>
        set((state) => {
          const node = state.nodes.find((n) => n.id === nodeId);
          if (node) {
            node.data.executionState = execState;
            if (output) node.data.executionOutput = output;
          }
          // Animate edges connected to this node
          if (execState === 'running') {
            state.edges.forEach((e) => {
              if (e.source === nodeId) e.animated = true;
            });
          } else if (execState === 'success' || execState === 'error') {
            state.edges.forEach((e) => {
              if (e.source === nodeId) e.animated = false;
            });
          }
        }),

      clearExecutionStates: () =>
        set((state) => {
          state.nodes.forEach((n) => {
            n.data.executionState = undefined;
            n.data.executionOutput = undefined;
          });
          state.edges.forEach((e) => {
            e.animated = false;
          });
        }),
    })),
    {
      // zundo: don't track execution state changes
      partialize: (state) => {
        const { selectedNodeId, ...rest } = state as any;
        return rest;
      },
    },
  ),
);
