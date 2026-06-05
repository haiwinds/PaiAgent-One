import React from 'react';
import { Typography, Button, Empty } from 'antd';
import { CloseOutlined } from '@ant-design/icons';
import { useWorkflowStore } from '../../stores/workflow-store';
import { usePropertiesStore } from '../../stores/properties-store';
import LLMNodeForm from './LLMNodeForm';
import ToolNodeForm from './ToolNodeForm';
import type { NodeData } from '../../types/workflow';

const { Title, Text } = Typography;

const PropertiesPanel: React.FC = () => {
  const { editingNodeId, closeProperties } = usePropertiesStore();
  const nodes = useWorkflowStore((s) => s.nodes);
  const updateNodeData = useWorkflowStore((s) => s.updateNodeData);

  if (!editingNodeId) return null;

  const node = nodes.find((n) => n.id === editingNodeId);
  if (!node) {
    return (
      <div style={{ padding: 16 }}>
        <Empty description="Node not found" />
      </div>
    );
  }

  const nodeData = node.data as NodeData;

  const handleConfigChange = (newConfig: Record<string, unknown>) => {
    updateNodeData(editingNodeId, { config: newConfig });
  };

  const handleLabelChange = (label: string) => {
    updateNodeData(editingNodeId, { label });
  };

  return (
    <div style={{ padding: 16, height: '100%', overflow: 'auto' }}>
      <div
        style={{
          display: 'flex',
          justifyContent: 'space-between',
          alignItems: 'center',
          marginBottom: 16,
        }}
      >
        <Title level={5} style={{ margin: 0 }}>
          Properties
        </Title>
        <Button
          type="text"
          size="small"
          icon={<CloseOutlined />}
          onClick={closeProperties}
        />
      </div>

      <div style={{ marginBottom: 16 }}>
        <Text type="secondary" style={{ fontSize: 12 }}>
          Node Label
        </Text>
        <input
          value={nodeData.label}
          onChange={(e) => handleLabelChange(e.target.value)}
          style={{
            width: '100%',
            padding: '6px 8px',
            border: '1px solid #d9d9d9',
            borderRadius: 6,
            fontSize: 13,
            marginTop: 4,
          }}
        />
      </div>

      <div
        style={{
          padding: '4px 8px',
          background: '#f5f5f5',
          borderRadius: 4,
          fontSize: 11,
          color: '#8c8c8c',
          marginBottom: 16,
        }}
      >
        Type: {(node.type || 'unknown').toUpperCase()} | ID: {node.id}
      </div>

      {node.type === 'llm' && (
        <LLMNodeForm
          config={nodeData.config}
          onChange={handleConfigChange}
        />
      )}
      {node.type === 'tool' && (
        <ToolNodeForm
          config={nodeData.config}
          onChange={handleConfigChange}
        />
      )}
      {node.type === 'start' && (
        <div style={{ color: '#8c8c8c', fontSize: 13 }}>
          The start node receives user input text and passes it to downstream nodes.
        </div>
      )}
      {node.type === 'end' && (
        <div style={{ color: '#8c8c8c', fontSize: 13 }}>
          The end node collects all upstream outputs as the final workflow result.
        </div>
      )}
    </div>
  );
};

export default PropertiesPanel;
