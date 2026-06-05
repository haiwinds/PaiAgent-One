import React from 'react';
import { Typography } from 'antd';
import {
  ThunderboltOutlined,
  RobotOutlined,
  ToolOutlined,
  StopOutlined,
} from '@ant-design/icons';
import PaletteItem from './PaletteItem';

const { Title } = Typography;

const NODE_TYPES = [
  {
    type: 'start' as const,
    label: 'User Input',
    description: 'Workflow entry point',
    icon: <ThunderboltOutlined style={{ color: '#52c41a' }} />,
    color: '#52c41a',
  },
  {
    type: 'llm' as const,
    label: 'LLM Node',
    description: 'Large language model',
    icon: <RobotOutlined style={{ color: '#722ed1' }} />,
    color: '#722ed1',
  },
  {
    type: 'tool' as const,
    label: 'Tool Node',
    description: 'Audio synthesis tool',
    icon: <ToolOutlined style={{ color: '#1677ff' }} />,
    color: '#1677ff',
  },
  {
    type: 'end' as const,
    label: 'End Node',
    description: 'Workflow output',
    icon: <StopOutlined style={{ color: '#8c8c8c' }} />,
    color: '#8c8c8c',
  },
];

const NodePalette: React.FC = () => {
  return (
    <div style={{ padding: '16px 12px' }}>
      <Title level={5} style={{ marginBottom: 16, color: '#595959' }}>
        Nodes
      </Title>
      <div style={{ display: 'flex', flexDirection: 'column', gap: 8 }}>
        {NODE_TYPES.map((item) => (
          <PaletteItem key={item.type} {...item} />
        ))}
      </div>
    </div>
  );
};

export default NodePalette;
