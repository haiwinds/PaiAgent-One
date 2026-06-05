import React from 'react';
import { Input, Select, Slider, Typography } from 'antd';
import type { ToolNodeConfig } from '../../types/workflow';

const { Text } = Typography;

interface Props {
  config: Record<string, unknown>;
  onChange: (config: Record<string, unknown>) => void;
}

const ToolNodeForm: React.FC<Props> = ({ config, onChange }) => {
  const toolConfig = config as Partial<ToolNodeConfig>;
  const params = toolConfig.params || {};

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: 16 }}>
      <div>
        <Text type="secondary" style={{ fontSize: 12 }}>
          Tool
        </Text>
        <Select
          value={toolConfig.toolName}
          onChange={(val) => onChange({ ...config, toolName: val })}
          style={{ width: '100%', marginTop: 4 }}
          options={[
            { label: 'Mock TTS (Dev)', value: 'mock_tts' },
            { label: 'CosyVoice TTS', value: 'cosyvoice_tts' },
          ]}
        />
      </div>

      <div>
        <Text type="secondary" style={{ fontSize: 12 }}>
          Voice
        </Text>
        <Input
          value={(params as any).voice || 'default'}
          onChange={(e) =>
            onChange({
              ...config,
              params: { ...params, voice: e.target.value },
            })
          }
          style={{ marginTop: 4 }}
        />
      </div>

      <div>
        <Text type="secondary" style={{ fontSize: 12 }}>
          Speed: {(params as any).speed ?? 1.0}
        </Text>
        <Slider
          min={0.5}
          max={2.0}
          step={0.1}
          value={(params as any).speed ?? 1.0}
          onChange={(val) =>
            onChange({
              ...config,
              params: { ...params, speed: val },
            })
          }
          style={{ marginTop: 4 }}
        />
      </div>

      <div style={{ padding: '8px 12px', background: '#f5f5f5', borderRadius: 6, fontSize: 12, color: '#8c8c8c' }}>
        Input text is automatically received from the upstream node connection.
      </div>
    </div>
  );
};

export default ToolNodeForm;
