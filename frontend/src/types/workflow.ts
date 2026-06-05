import type { Node, Edge } from '@xyflow/react';

// ── Node Types ──────────────────────────────────────────────

export type NodeType = 'start' | 'llm' | 'tool' | 'end';

export interface NodeData extends Record<string, unknown> {
  label: string;
  description?: string;
  config: Record<string, unknown>;
  executionState?: 'pending' | 'running' | 'success' | 'error';
  executionOutput?: Record<string, unknown>;
}

export type WorkflowNode = Node<NodeData, NodeType>;
export type WorkflowEdge = Edge;

// ── Workflow ────────────────────────────────────────────────

export interface Workflow {
  id: string;
  name: string;
  description: string;
  nodes: WorkflowNode[];
  edges: WorkflowEdge[];
  viewport: { x: number; y: number; zoom: number };
}

// ── Node Configs ────────────────────────────────────────────

export interface LLMNodeConfig {
  modelConfigId?: number;
  systemPrompt: string;
  userPromptTemplate: string;
  temperature: number;
  maxTokens?: number;
}

export interface ToolNodeConfig {
  toolName: string;
  params: Record<string, unknown>;
}

// ── Variable Reference ──────────────────────────────────────

export interface VariableRef {
  nodeId: string;
  outputName: string;
}

// ── API Types ───────────────────────────────────────────────

export interface ApiResult<T> {
  code: number;
  message: string;
  data: T;
}

export interface WorkflowDTO {
  id: number;
  name: string;
  description: string;
  definition: string;
  version: number;
  status: string;
  createdAt: string;
  updatedAt: string;
}

export interface ExecutionDTO {
  id: number;
  workflowId: number;
  userInput: string;
  status: string;
  finalOutput: string | null;
  nodeDetails: string | null;
  errorMessage: string | null;
  durationMs: number | null;
  startedAt: string | null;
  completedAt: string | null;
  createdAt: string;
}

export interface NodeExecutionDetail {
  nodeId: string;
  status: string;
  durationMs: number;
  outputSnapshot: Record<string, unknown>;
  errorMessage: string | null;
}

export interface ModelInfoDTO {
  id: number;
  provider: string;
  modelName: string;
  displayName: string;
  isActive: boolean;
}
