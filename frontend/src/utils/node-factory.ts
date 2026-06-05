import type { WorkflowNode } from '../types/workflow';

let nodeCounter = 0;

export function createNode(
  type: WorkflowNode['type'],
  position: { x: number; y: number },
): WorkflowNode {
  nodeCounter++;
  const id = `${type}_${Date.now()}_${nodeCounter}`;

  const defaults: Record<WorkflowNode['type'], { label: string; config: Record<string, unknown> }> = {
    start: {
      label: 'User Input',
      config: { inputPlaceholder: 'Please enter text...' },
    },
    llm: {
      label: 'LLM',
      config: {
        systemPrompt: '',
        userPromptTemplate: '{{start_1.userInput}}',
        temperature: 0.7,
        maxTokens: 2048,
      },
    },
    tool: {
      label: 'TTS Synthesis',
      config: {
        toolName: 'mock_tts',
        params: { voice: 'default', speed: 1.0 },
      },
    },
    end: {
      label: 'End',
      config: {},
    },
  };

  const def = defaults[type];
  return {
    id,
    type,
    position,
    data: {
      label: def.label,
      config: def.config,
    },
  };
}
