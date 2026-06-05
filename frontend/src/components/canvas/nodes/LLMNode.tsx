import React, { memo } from 'react';
import { Handle, Position } from '@xyflow/react';
import type { NodeProps } from '@xyflow/react';
import type { NodeData, LLMNodeConfig } from '../../../types/workflow';
import { RobotOutlined } from '@ant-design/icons';

const LLMNode: React.FC<NodeProps> = ({ data, selected }) => {
  const nodeData = data as unknown as NodeData;
  const config = nodeData.config as Partial<LLMNodeConfig>;

  return (
    <div
      style={{
        padding: '12px 16px',
        borderRadius: 10,
        border: `2px solid ${selected ? '#722ed1' : '#d3adf7'}`,
        background: selected ? '#f9f0ff' : '#fff',
        minWidth: 200,
        boxShadow: selected
          ? '0 0 0 2px rgba(114,46,209,0.2)'
          : '0 1px 4px rgba(0,0,0,0.08)',
        transition: 'all 0.2s',
      }}
    >
      <Handle
        type="target"
        position={Position.Left}
        style={{ background: '#722ed1', width: 10, height: 10 }}
      />

      <div style={{ display: 'flex', alignItems: 'center', gap: 8, marginBottom: 4 }}>
        <div
          style={{
            width: 28,
            height: 28,
            borderRadius: 6,
            background: '#f9f0ff',
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'center',
          }}
        >
          <RobotOutlined style={{ color: '#722ed1', fontSize: 14 }} />
        </div>
        <span style={{ fontWeight: 600, fontSize: 13 }}>{nodeData.label}</span>
      </div>

      <div style={{ fontSize: 11, color: '#8c8c8c', lineHeight: 1.5 }}>
        {config.systemPrompt
          ? config.systemPrompt.length > 40
            ? config.systemPrompt.slice(0, 40) + '...'
            : config.systemPrompt
          : 'No system prompt'}
      </div>
      <div style={{ fontSize: 11, color: '#bfbfbf', marginTop: 2 }}>
        temp: {config.temperature ?? 0.7}
      </div>

      {nodeData.executionState && (
        <div
          style={{
            marginTop: 6,
            padding: '2px 8px',
            borderRadius: 4,
            fontSize: 11,
            fontWeight: 500,
            background:
              nodeData.executionState === 'success'
                ? '#f6ffed'
                : nodeData.executionState === 'error'
                  ? '#fff2f0'
                  : '#e6f4ff',
            color:
              nodeData.executionState === 'success'
                ? '#52c41a'
                : nodeData.executionState === 'error'
                  ? '#ff4d4f'
                  : '#1677ff',
          }}
        >
          {nodeData.executionState === 'running'
            ? 'Running...'
            : nodeData.executionState === 'success'
              ? 'Completed'
              : 'Failed'}
        </div>
      )}

      <Handle
        type="source"
        position={Position.Right}
        style={{ background: '#722ed1', width: 10, height: 10 }}
      />
    </div>
  );
};

export default memo(LLMNode);
