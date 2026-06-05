import React, { useCallback, useMemo } from 'react';
import {
  ReactFlow,
  Background,
  Controls,
  MiniMap,
  BackgroundVariant,
} from '@xyflow/react';
import '@xyflow/react/dist/style.css';

import { useWorkflowStore } from '../../stores/workflow-store';
import { usePropertiesStore } from '../../stores/properties-store';
import { useDragAndDrop } from '../../hooks/use-drag-and-drop';
import StartNode from './nodes/StartNode';
import LLMNode from './nodes/LLMNode';
import ToolNode from './nodes/ToolNode';
import EndNode from './nodes/EndNode';

const nodeTypes = {
  start: StartNode,
  llm: LLMNode,
  tool: ToolNode,
  end: EndNode,
};

const WorkflowCanvas: React.FC = () => {
  const {
    nodes,
    edges,
    onNodesChange,
    onEdgesChange,
    onConnect,
    selectNode,
    setViewport,
  } = useWorkflowStore();

  const openProperties = usePropertiesStore((s) => s.openProperties);
  const { onDragOver, onDrop } = useDragAndDrop();

  const onNodeClick = useCallback(
    (_: React.MouseEvent, node: any) => {
      selectNode(node.id);
      openProperties(node.id);
    },
    [selectNode, openProperties],
  );

  const onPaneClick = useCallback(() => {
    selectNode(null);
    usePropertiesStore.getState().closeProperties();
  }, [selectNode]);

  const onMoveEnd = useCallback(
    (_: any, viewport: any) => {
      setViewport(viewport);
    },
    [setViewport],
  );

  return (
    <div style={{ width: '100%', height: '100%' }}>
      <ReactFlow
        nodes={nodes}
        edges={edges}
        onNodesChange={onNodesChange}
        onEdgesChange={onEdgesChange}
        onConnect={onConnect}
        onNodeClick={onNodeClick}
        onPaneClick={onPaneClick}
        onMoveEnd={onMoveEnd}
        onDragOver={onDragOver}
        onDrop={onDrop}
        nodeTypes={nodeTypes}
        fitView
        snapToGrid
        snapGrid={[15, 15]}
        deleteKeyCode="Delete"
        style={{ background: '#fafafa' }}
      >
        <Background variant={BackgroundVariant.Dots} gap={20} size={1} color="#d9d9d9" />
        <Controls position="bottom-left" />
        <MiniMap
          position="bottom-right"
          nodeColor={(n) => {
            switch (n.type) {
              case 'start': return '#52c41a';
              case 'llm': return '#722ed1';
              case 'tool': return '#1677ff';
              case 'end': return '#8c8c8c';
              default: return '#d9d9d9';
            }
          }}
          maskColor="rgba(0,0,0,0.08)"
          style={{ borderRadius: 8 }}
        />
      </ReactFlow>
    </div>
  );
};

export default WorkflowCanvas;
