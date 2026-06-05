import { create } from 'zustand';
import type { NodeExecutionDetail } from '../types/workflow';

interface ExecutionState {
  status: 'idle' | 'running' | 'completed' | 'failed';
  executionId: number | null;
  nodeResults: NodeExecutionDetail[];
  finalOutput: Record<string, unknown> | null;
  errorMessage: string | null;
  durationMs: number | null;

  debugInput: string;
  isDrawerOpen: boolean;

  // Actions
  setDebugInput: (text: string) => void;
  openDrawer: () => void;
  closeDrawer: () => void;
  toggleDrawer: () => void;

  startExecution: (executionId: number) => void;
  updateFromPolling: (data: {
    status: string;
    finalOutput: string | null;
    nodeDetails: string | null;
    errorMessage: string | null;
    durationMs: number | null;
  }) => void;
  resetExecution: () => void;
}

export const useExecutionStore = create<ExecutionState>((set) => ({
  status: 'idle',
  executionId: null,
  nodeResults: [],
  finalOutput: null,
  errorMessage: null,
  durationMs: null,

  debugInput: '',
  isDrawerOpen: false,

  setDebugInput: (text) => set({ debugInput: text }),
  openDrawer: () => set({ isDrawerOpen: true }),
  closeDrawer: () => set({ isDrawerOpen: false }),
  toggleDrawer: () => set((s) => ({ isDrawerOpen: !s.isDrawerOpen })),

  startExecution: (executionId) =>
    set({
      status: 'running',
      executionId,
      nodeResults: [],
      finalOutput: null,
      errorMessage: null,
      durationMs: null,
    }),

  updateFromPolling: (data) => {
    let nodeResults: NodeExecutionDetail[] = [];
    if (data.nodeDetails) {
      try {
        nodeResults = JSON.parse(data.nodeDetails);
      } catch {
        /* ignore parse error */
      }
    }

    let finalOutput: Record<string, unknown> | null = null;
    if (data.finalOutput) {
      try {
        finalOutput = JSON.parse(data.finalOutput);
      } catch {
        /* ignore */
      }
    }

    const status =
      data.status === 'COMPLETED'
        ? 'completed'
        : data.status === 'FAILED'
          ? 'failed'
          : 'running';

    set({
      status,
      nodeResults,
      finalOutput,
      errorMessage: data.errorMessage,
      durationMs: data.durationMs,
    });
  },

  resetExecution: () =>
    set({
      status: 'idle',
      executionId: null,
      nodeResults: [],
      finalOutput: null,
      errorMessage: null,
      durationMs: null,
    }),
}));
