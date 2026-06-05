import React, { useState, useRef } from 'react';
import { Button, Space, Input, message, Modal, Tooltip } from 'antd';
import {
  SaveOutlined,
  PlayCircleOutlined,
  UndoOutlined,
  RedoOutlined,
  BugOutlined,
  FolderOpenOutlined,
} from '@ant-design/icons';
import { useWorkflowStore } from '../../stores/workflow-store';
import { useExecutionStore } from '../../stores/execution-store';
import { useExecution } from '../../hooks/use-execution';
import { createWorkflow, updateWorkflow } from '../../api/workflow-api';

const Toolbar: React.FC = () => {
  const { nodes, edges, viewport, workflowMeta, setWorkflowMeta } =
    useWorkflowStore();
  const { toggleDrawer } = useExecutionStore();
  const { runWorkflow, status } = useExecution();
  const [saving, setSaving] = useState(false);
  const [nameModalOpen, setNameModalOpen] = useState(false);
  const [tempName, setTempName] = useState('');
  const [tempDesc, setTempDesc] = useState('');
  const messageApi = message.useMessage();

  const handleSave = async () => {
    if (!workflowMeta.id) {
      setTempName(workflowMeta.name);
      setTempDesc(workflowMeta.description);
      setNameModalOpen(true);
      return;
    }
    await doSave();
  };

  const doSave = async () => {
    setSaving(true);
    try {
      const definition = JSON.stringify({
        nodes: nodes.map((n) => ({
          id: n.id,
          name: n.data.label,
          type: (n.type || 'start').toString().toUpperCase(),
          config: n.data.config,
          inputMappings: {},
          position: n.position,
        })),
        edges: edges.map((e) => ({
          id: e.id,
          source: e.source,
          target: e.target,
        })),
      });

      if (workflowMeta.id) {
        await updateWorkflow(Number(workflowMeta.id), {
          name: workflowMeta.name,
          description: workflowMeta.description,
          definition,
        });
        messageApi.success('Workflow saved');
      }
    } catch (e: any) {
      messageApi.error('Save failed: ' + (e.message || 'Unknown error'));
    } finally {
      setSaving(false);
    }
  };

  const handleCreateNew = async () => {
    setSaving(true);
    try {
      const definition = JSON.stringify({
        nodes: nodes.map((n) => ({
          id: n.id,
          name: n.data.label,
          type: (n.type || 'start').toString().toUpperCase(),
          config: n.data.config,
          inputMappings: {},
          position: n.position,
        })),
        edges: edges.map((e) => ({
          id: e.id,
          source: e.source,
          target: e.target,
        })),
      });

      const result = await createWorkflow({
        name: tempName,
        description: tempDesc,
        definition,
      });
      setWorkflowMeta({
        id: String(result.id),
        name: result.name,
        description: result.description,
      });
      setNameModalOpen(false);
      messageApi.success('Workflow created');
    } catch (e: any) {
      messageApi.error('Create failed: ' + (e.message || 'Unknown error'));
    } finally {
      setSaving(false);
    }
  };

  const handleRun = () => {
    toggleDrawer();
  };

  const handleUndo = () => {
    useWorkflowStore.temporal.getState().undo();
  };

  const handleRedo = () => {
    useWorkflowStore.temporal.getState().redo();
  };

  return (
    <>
      <div
        style={{
          height: 48,
          background: '#fff',
          borderBottom: '1px solid #f0f0f0',
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'space-between',
          padding: '0 16px',
        }}
      >
        <div style={{ display: 'flex', alignItems: 'center', gap: 12 }}>
          <span style={{ fontWeight: 700, fontSize: 16 }}>PaiAgent One</span>
          <span
            style={{ color: '#8c8c8c', fontSize: 13, marginLeft: 8 }}
          >
            {workflowMeta.name}
          </span>
        </div>

        <Space size={8}>
          <Tooltip title="Undo">
            <Button icon={<UndoOutlined />} onClick={handleUndo} size="small" />
          </Tooltip>
          <Tooltip title="Redo">
            <Button icon={<RedoOutlined />} onClick={handleRedo} size="small" />
          </Tooltip>
          <Button
            icon={<SaveOutlined />}
            onClick={handleSave}
            loading={saving}
            size="small"
          >
            Save
          </Button>
          <Button
            icon={<BugOutlined />}
            onClick={handleRun}
            type="primary"
            ghost
            size="small"
          >
            Debug
          </Button>
          <Button
            icon={<PlayCircleOutlined />}
            onClick={handleRun}
            type="primary"
            size="small"
            loading={status === 'running'}
          >
            Run
          </Button>
        </Space>
      </div>

      <Modal
        title="Save Workflow"
        open={nameModalOpen}
        onOk={handleCreateNew}
        onCancel={() => setNameModalOpen(false)}
        confirmLoading={saving}
      >
        <Input
          placeholder="Workflow name"
          value={tempName}
          onChange={(e) => setTempName(e.target.value)}
          style={{ marginBottom: 8 }}
        />
        <Input.TextArea
          placeholder="Description (optional)"
          value={tempDesc}
          onChange={(e) => setTempDesc(e.target.value)}
          rows={2}
        />
      </Modal>
    </>
  );
};

export default Toolbar;
