import { useCallback, useRef } from 'react';
import { useReactFlow } from '@xyflow/react';
import { useWorkflowStore } from '../stores/workflow-store';
import { createNode } from '../utils/node-factory';
import type { NodeType } from '../types/workflow';

export function useDragAndDrop() {
  const reactFlowInstance = useReactFlow();
  const reactFlowWrapper = useRef<HTMLDivElement>(null);
  const addNode = useWorkflowStore((s) => s.addNode);

  const onDragOver = useCallback((event: React.DragEvent) => {
    event.preventDefault();
    event.dataTransfer.dropEffect = 'move';
  }, []);

  const onDrop = useCallback(
    (event: React.DragEvent) => {
      event.preventDefault();

      const type = event.dataTransfer.getData('application/node-type') as NodeType;
      if (!type) return;

      const position = reactFlowInstance.screenToFlowPosition({
        x: event.clientX,
        y: event.clientY,
      });

      const node = createNode(type, position);
      addNode(node);
    },
    [reactFlowInstance, addNode],
  );

  return { onDragOver, onDrop, reactFlowWrapper };
}
