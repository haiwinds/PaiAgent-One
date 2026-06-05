import React from 'react';
import {
  CheckCircleOutlined,
  CloseCircleOutlined,
  LoadingOutlined,
  ClockCircleOutlined,
} from '@ant-design/icons';
import type { NodeExecutionDetail } from '../../types/workflow';

interface Props {
  nodeResults: NodeExecutionDetail[];
}

const ExecutionTimeline: React.FC<Props> = ({ nodeResults }) => {
  if (nodeResults.length === 0) {
    return (
      <div style={{ color: '#bfbfbf', fontSize: 13 }}>
        No execution data yet. Run the workflow to see results.
      </div>
    );
  }

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: 6 }}>
      {nodeResults.map((detail, index) => {
        const icon =
          detail.status === 'COMPLETED' ? (
            <CheckCircleOutlined style={{ color: '#52c41a' }} />
          ) : detail.status === 'FAILED' ? (
            <CloseCircleOutlined style={{ color: '#ff4d4f' }} />
          ) : detail.status === 'RUNNING' ? (
            <LoadingOutlined style={{ color: '#1677ff' }} />
          ) : (
            <ClockCircleOutlined style={{ color: '#d9d9d9' }} />
          );

        return (
          <div
            key={detail.nodeId + index}
            style={{
              display: 'flex',
              alignItems: 'center',
              gap: 8,
              padding: '6px 10px',
              background:
                detail.status === 'COMPLETED'
                  ? '#f6ffed'
                  : detail.status === 'FAILED'
                    ? '#fff2f0'
                    : '#fafafa',
              borderRadius: 6,
              fontSize: 12,
            }}
          >
            {icon}
            <span style={{ fontWeight: 500, flex: 1 }}>{detail.nodeId}</span>
            <span style={{ color: '#8c8c8c' }}>
              {detail.durationMs != null ? `${detail.durationMs}ms` : '-'}
            </span>
          </div>
        );
      })}
    </div>
  );
};

export default ExecutionTimeline;
