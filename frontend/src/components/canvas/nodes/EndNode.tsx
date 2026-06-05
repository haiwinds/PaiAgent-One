import React, { memo } from 'react';
import { Handle, Position } from '@xyflow/react';
import type { NodeProps } from '@xyflow/react';
import type { NodeData } from '../../../types/workflow';
import { StopOutlined } from '@ant-design/icons';

const EndNode: React.FC<NodeProps> = ({ data, selected }) => {
  const nodeData = data as unknown as NodeData;

  return (
    <div
      style={{
        padding: '12px 16px',
        borderRadius: 10,
        border: `2px solid ${selected ? '#595959' : '#d9d9d9'}`,
        background: selected ? '#fafafa' : '#fff',
        minWidth: 160,
        boxShadow: selected
          ? '0 0 0 2px rgba(0,0,0,0.08)'
          : '0 1px 4px rgba(0,0,0,0.08)',
        transition: 'all 0.2s',
      }}
    >
      <Handle
        type="target"
        position={Position.Left}
        style={{ background: '#8c8c8c', width: 10, height: 10 }}
      />

      <div style={{ display: 'flex', alignItems: 'center', gap: 8, marginBottom: 4 }}>
        <div
          style={{
            width: 28,
            height: 28,
            borderRadius: 6,
            background: '#fafafa',
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'center',
          }}
        >
          <StopOutlined style={{ color: '#8c8c8c', fontSize: 14 }} />
        </div>
        <span style={{ fontWeight: 600, fontSize: 13 }}>{nodeData.label}</span>
      </div>

      <div style={{ fontSize: 11, color: '#8c8c8c' }}>Workflow output</div>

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
    </div>
  );
};

export default memo(EndNode);
