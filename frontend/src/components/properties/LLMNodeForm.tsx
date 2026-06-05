import React from 'react';
import { Input, Slider, Typography, Select } from 'antd';
import type { LLMNodeConfig } from '../../types/workflow';
import { useQuery } from '@tanstack/react-query';
import { getModels } from '../../api/execution-api';

const { Text } = Typography;

interface Props {
  config: Record<string, unknown>;
  onChange: (config: Record<string, unknown>) => void;
}

const LLMNodeForm: React.FC<Props> = ({ config, onChange }) => {
  const { data: models } = useQuery({
    queryKey: ['models'],
    queryFn: getModels,
    staleTime: 60000,
  });

  const llmConfig = config as Partial<LLMNodeConfig>;

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: 16 }}>
      <div>
        <Text type="secondary" style={{ fontSize: 12 }}>
          Model
        </Text>
        <Select
          value={llmConfig.modelConfigId}
          onChange={(val) => onChange({ ...config, modelConfigId: val })}
          placeholder="Select a model"
          style={{ width: '100%', marginTop: 4 }}
          options={models?.map((m) => ({
            label: `${m.displayName || m.modelName} (${m.provider})`,
            value: m.id,
          }))}
        />
      </div>

      <div>
        <Text type="secondary" style={{ fontSize: 12 }}>
          System Prompt
        </Text>
        <Input.TextArea
          value={llmConfig.systemPrompt || ''}
          onChange={(e) =>
            onChange({ ...config, systemPrompt: e.target.value })
          }
          placeholder="You are a helpful assistant..."
          rows={3}
          style={{ marginTop: 4 }}
        />
      </div>

      <div>
        <Text type="secondary" style={{ fontSize: 12 }}>
          User Prompt Template
        </Text>
        <Input.TextArea
          value={llmConfig.userPromptTemplate || ''}
          onChange={(e) =>
            onChange({ ...config, userPromptTemplate: e.target.value })
          }
          placeholder="Use {{nodeId.field}} to reference upstream output"
          rows={4}
          style={{ marginTop: 4, fontFamily: 'monospace', fontSize: 12 }}
        />
        <Text type="secondary" style={{ fontSize: 11 }}>
          Use {'{{nodeId.field}}'} syntax to reference upstream node outputs
        </Text>
      </div>

      <div>
        <Text type="secondary" style={{ fontSize: 12 }}>
          Temperature: {llmConfig.temperature ?? 0.7}
        </Text>
        <Slider
          min={0}
          max={2}
          step={0.1}
          value={llmConfig.temperature ?? 0.7}
          onChange={(val) => onChange({ ...config, temperature: val })}
          style={{ marginTop: 4 }}
        />
      </div>

      <div>
        <Text type="secondary" style={{ fontSize: 12 }}>
          Max Tokens
        </Text>
        <Input
          type="number"
          value={llmConfig.maxTokens ?? 2048}
          onChange={(e) =>
            onChange({ ...config, maxTokens: parseInt(e.target.value) || 2048 })
          }
          style={{ marginTop: 4 }}
        />
      </div>
    </div>
  );
};

export default LLMNodeForm;
