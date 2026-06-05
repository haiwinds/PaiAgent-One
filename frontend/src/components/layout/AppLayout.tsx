import React from 'react';
import { Layout } from 'antd';
import Toolbar from './Toolbar';
import NodePalette from '../palette/NodePalette';
import WorkflowCanvas from '../canvas/WorkflowCanvas';
import PropertiesPanel from '../properties/PropertiesPanel';
import DebugDrawer from '../debug/DebugDrawer';
import { usePropertiesStore } from '../../stores/properties-store';

const { Sider, Content } = Layout;

const AppLayout: React.FC = () => {
  const editingNodeId = usePropertiesStore((s) => s.editingNodeId);

  return (
    <Layout style={{ height: '100vh', overflow: 'hidden' }}>
      <Toolbar />
      <Layout>
        <Sider
          width={240}
          style={{
            background: '#fafafa',
            borderRight: '1px solid #f0f0f0',
            overflow: 'auto',
          }}
        >
          <NodePalette />
        </Sider>
        <Content style={{ position: 'relative', background: '#f5f5f5' }}>
          <WorkflowCanvas />
        </Content>
        {editingNodeId && (
          <Sider
            width={360}
            style={{
              background: '#fff',
              borderLeft: '1px solid #f0f0f0',
              overflow: 'auto',
            }}
          >
            <PropertiesPanel />
          </Sider>
        )}
      </Layout>
      <DebugDrawer />
    </Layout>
  );
};

export default AppLayout;
