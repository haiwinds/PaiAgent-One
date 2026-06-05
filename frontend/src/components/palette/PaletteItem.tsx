import React from 'react';
import type { NodeType } from '../../types/workflow';

interface PaletteItemProps {
  type: NodeType;
  label: string;
  description: string;
  icon: React.ReactNode;
  color: string;
}

const PaletteItem: React.FC<PaletteItemProps> = ({
  type,
  label,
  description,
  icon,
  color,
}) => {
  const onDragStart = (event: React.DragEvent) => {
    event.dataTransfer.setData('application/node-type', type);
    event.dataTransfer.effectAllowed = 'move';
  };

  return (
    <div
      draggable
      onDragStart={onDragStart}
      style={{
        display: 'flex',
        alignItems: 'center',
        gap: 10,
        padding: '10px 12px',
        background: '#fff',
        borderRadius: 8,
        border: `1px solid #f0f0f0`,
        cursor: 'grab',
        transition: 'all 0.2s',
        borderLeft: `3px solid ${color}`,
      }}
      onMouseEnter={(e) => {
        (e.currentTarget as HTMLDivElement).style.boxShadow =
          '0 2px 8px rgba(0,0,0,0.08)';
      }}
      onMouseLeave={(e) => {
        (e.currentTarget as HTMLDivElement).style.boxShadow = 'none';
      }}
    >
      <div
        style={{
          width: 32,
          height: 32,
          borderRadius: 6,
          background: `${color}15`,
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'center',
          fontSize: 16,
          flexShrink: 0,
        }}
      >
        {icon}
      </div>
      <div style={{ minWidth: 0 }}>
        <div style={{ fontWeight: 600, fontSize: 13 }}>{label}</div>
        <div style={{ fontSize: 11, color: '#8c8c8c' }}>{description}</div>
      </div>
    </div>
  );
};

export default PaletteItem;
