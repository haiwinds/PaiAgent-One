import React from 'react';
import { Input, Button, Typography, Divider, Tag, Alert } from 'antd';
import {
  PlayCircleOutlined,
  LoadingOutlined,
  CheckCircleOutlined,
  CloseCircleOutlined,
  SoundOutlined,
} from '@ant-design/icons';
import { useExecutionStore } from '../../stores/execution-store';
import { useExecution } from '../../hooks/use-execution';
import { message } from 'antd';
import ExecutionTimeline from './ExecutionTimeline';
import AudioPlayer from './AudioPlayer';

const { Title, Text } = Typography;

const DebugDrawer: React.FC = () => {
  const {
    debugInput,
    setDebugInput,
    isDrawerOpen,
    toggleDrawer,
    status,
    nodeResults,
    finalOutput,
    errorMessage,
    durationMs,
    resetExecution,
  } = useExecutionStore();

  const { runWorkflow } = useExecution();
  const [messageApi, contextHolder] = message.useMessage();

  const handleRun = async () => {
    if (!debugInput.trim()) {
      messageApi.warning('Please enter test text');
      return;
    }
    try {
      await runWorkflow(debugInput);
    } catch (e: any) {
      messageApi.error(e.message || 'Execution failed');
    }
  };

  return (
    <>
      {contextHolder}
      <div
        style={{
          position: 'fixed',
          bottom: 0,
          left: 0,
          right: 0,
          background: '#fff',
          borderTop: '1px solid #f0f0f0',
          boxShadow: '0 -2px 8px rgba(0,0,0,0.06)',
          transition: 'transform 0.3s ease',
          transform: isDrawerOpen ? 'translateY(0)' : 'translateY(calc(100% - 40px))',
          zIndex: 100,
        }}
      >
        {/* Drawer handle */}
        <div
          onClick={toggleDrawer}
          style={{
            height: 40,
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'center',
            cursor: 'pointer',
            borderBottom: '1px solid #f5f5f5',
          }}
        >
          <div
            style={{
              width: 40,
              height: 4,
              borderRadius: 2,
              background: '#d9d9d9',
            }}
          />
          <Text
            style={{
              position: 'absolute',
              left: 16,
              fontSize: 13,
              fontWeight: 600,
            }}
          >
            Debug Console
          </Text>
          {status !== 'idle' && (
            <Tag
              color={
                status === 'running'
                  ? 'processing'
                  : status === 'completed'
                    ? 'success'
                    : 'error'
              }
              style={{ position: 'absolute', right: 16 }}
            >
              {status.toUpperCase()}
            </Tag>
          )}
        </div>

        {/* Drawer content */}
        <div
          style={{
            maxHeight: 400,
            overflow: 'auto',
            padding: 16,
            display: 'flex',
            gap: 16,
          }}
        >
          {/* Left: Input */}
          <div style={{ flex: 1, minWidth: 300 }}>
            <Text type="secondary" style={{ fontSize: 12, marginBottom: 8, display: 'block' }}>
              Test Input
            </Text>
            <Input.TextArea
              value={debugInput}
              onChange={(e) => setDebugInput(e.target.value)}
              placeholder="Enter text to test the workflow..."
              rows={3}
              disabled={status === 'running'}
              onPressEnter={(e) => {
                if (e.ctrlKey || e.metaKey) handleRun();
              }}
            />
            <div style={{ marginTop: 8, display: 'flex', gap: 8 }}>
              <Button
                type="primary"
                icon={
                  status === 'running' ? (
                    <LoadingOutlined />
                  ) : (
                    <PlayCircleOutlined />
                  )
                }
                onClick={handleRun}
                loading={status === 'running'}
              >
                {status === 'running' ? 'Running...' : 'Run Workflow'}
              </Button>
              {(status === 'completed' || status === 'failed') && (
                <Button onClick={resetExecution}>Reset</Button>
              )}
            </div>
            {errorMessage && (
              <Alert
                type="error"
                message={errorMessage}
                style={{ marginTop: 8 }}
                showIcon
              />
            )}
            {durationMs != null && status === 'completed' && (
              <Text type="secondary" style={{ fontSize: 11, marginTop: 8, display: 'block' }}>
                Total: {durationMs}ms
              </Text>
            )}
          </div>

          <Divider type="vertical" style={{ height: 'auto' }} />

          {/* Middle: Execution timeline */}
          <div style={{ flex: 1, minWidth: 250 }}>
            <Text type="secondary" style={{ fontSize: 12, marginBottom: 8, display: 'block' }}>
              Execution Timeline
            </Text>
            <ExecutionTimeline nodeResults={nodeResults} />
          </div>

          {/* Right: Output */}
          {finalOutput && (
            <>
              <Divider type="vertical" style={{ height: 'auto' }} />
              <div style={{ flex: 1, minWidth: 300 }}>
                <Text type="secondary" style={{ fontSize: 12, marginBottom: 8, display: 'block' }}>
                  Output
                </Text>

                {/* Audio output */}
                {!!finalOutput.audioBase64 && (
                  <AudioPlayer
                    audioBase64={finalOutput.audioBase64 as string}
                    format={(finalOutput.audioFormat as string) || 'wav'}
                  />
                )}
                {!!finalOutput.audioUrl && (
                  <AudioPlayer
                    audioUrl={finalOutput.audioUrl as string}
                  />
                )}

                {/* Text output */}
                {!!finalOutput.response && (
                  <div
                    style={{
                      marginTop: 8,
                      padding: 12,
                      background: '#f5f5f5',
                      borderRadius: 6,
                      fontSize: 13,
                      maxHeight: 120,
                      overflow: 'auto',
                    }}
                  >
                    {String(finalOutput.response)}
                  </div>
                )}
              </div>
            </>
          )}
        </div>
      </div>
    </>
  );
};

export default DebugDrawer;
