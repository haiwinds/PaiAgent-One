import React, { memo } from 'react';
import { Handle, Position } from '@xyflow/react';
import type { NodeProps } from '@xyflow/react';
import type { NodeData } from '../../../types/workflow';
import { ThunderboltOutlined } from '@ant-design/icons';

const StartNode: React.FC<NodeProps> = ({ data, selected }) => {
  const nodeData = data as unknown as NodeData;

  return (
    <div
      style={{
        padding: '12px 16px',
        borderRadius: 10,
        border: `2px solid ${selected ? '#52c41a' : '#b7eb8f'}`,
        background: selected ? '#f6ffed' : '#fff',
        minWidth: 180,
        boxShadow: selected
          ? '0 0 0 2px rgba(82,196,26,0.2)'
          : '0 1px 4px rgba(0,0,0,0.08)',
        transition: 'all 0.2s',
      }}
    >
      <div style={{ display: 'flex', alignItems: 'center', gap: 8, marginBottom: 4 }}>
        <div
          style={{
            width: 28,
            height: 28,
            borderRadius: 6,
            background: '#f6ffed',
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'center',
          }}
        >
          <ThunderboltOutlined style={{ color: '#52c41a', fontSize: 14 }} />
        </div>
        <span style={{ fontWeight: 600, fontSize: 13 }}>{nodeData.label}</span>
      </div>
      <div style={{ fontSize: 11, color: '#8c8c8c' }}>User input entry</div>

      {/* Execution state overlay */}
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
                  : nodeData.executionState === 'running'
                    ? '#e6f4ff'
                    : '#fafafa',
            color:
              nodeData.executionState === 'success'
                ? '#52c41a'
                : nodeData.executionState === 'error'
                  ? '#ff4d4f'
                  : nodeData.executionState === 'running'
                    ? '#1677ff'
                    : '#8c8c8c',
          }}
        >
          {nodeData.executionState === 'running'
            ? 'Running...'
            : nodeData.executionState === 'success'
              ? 'Completed'
              : nodeData.executionState === 'error'
                ? 'Failed'
                : 'Pending'}
        </div>
      )}

      <Handle
        type="source"
        position={Position.Right}
        style={{ background: '#52c41a', width: 10, height: 10 }}
      />
    </div>
  );
};

export default memo(StartNode);
