import { useCallback, useRef, useEffect } from 'react';
import { executeWorkflow, getExecution } from '../api/execution-api';
import { useExecutionStore } from '../stores/execution-store';
import { useWorkflowStore } from '../stores/workflow-store';
import type { NodeExecutionDetail } from '../types/workflow';

export function useExecution() {
  const pollingRef = useRef<ReturnType<typeof setInterval> | null>(null);
  const {
    executionId,
    status,
    startExecution,
    updateFromPolling,
    resetExecution,
  } = useExecutionStore();

  const { setNodeExecutionState, clearExecutionStates, workflowMeta } =
    useWorkflowStore();

  const stopPolling = useCallback(() => {
    if (pollingRef.current) {
      clearInterval(pollingRef.current);
      pollingRef.current = null;
    }
  }, []);

  const runWorkflow = useCallback(
    async (userInput: string) => {
      if (!workflowMeta.id) {
        throw new Error('Please save the workflow first');
      }

      clearExecutionStates();
      stopPolling();

      // Submit execution
      const record = await executeWorkflow(Number(workflowMeta.id), userInput);
      startExecution(record.id);

      // Start polling
      pollingRef.current = setInterval(async () => {
        try {
          const result = await getExecution(record.id);
          updateFromPolling(result);

          // Update node execution states on the canvas
          if (result.nodeDetails) {
            try {
              const details: NodeExecutionDetail[] = JSON.parse(result.nodeDetails);
              for (const detail of details) {
                const state =
                  detail.status === 'COMPLETED'
                    ? 'success'
                    : detail.status === 'FAILED'
                      ? 'error'
                      : 'running';
                setNodeExecutionState(
                  detail.nodeId,
                  state as any,
                  detail.outputSnapshot,
                );
              }
            } catch {
              /* ignore */
            }
          }

          // Stop polling when done
          if (
            result.status === 'COMPLETED' ||
            result.status === 'FAILED'
          ) {
            stopPolling();
          }
        } catch {
          stopPolling();
        }
      }, 1000);
    },
    [workflowMeta.id, clearExecutionStates, startExecution, updateFromPolling, setNodeExecutionState, stopPolling],
  );

  // Cleanup on unmount
  useEffect(() => {
    return () => stopPolling();
  }, [stopPolling]);

  return {
    runWorkflow,
    stopPolling,
    status,
    executionId,
    resetExecution,
  };
}
