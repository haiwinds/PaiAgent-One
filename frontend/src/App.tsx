import React, { useEffect } from 'react';
import { ConfigProvider } from 'antd';
import { ReactFlowProvider } from '@xyflow/react';
import AppLayout from './components/layout/AppLayout';
import { useWorkflowStore } from './stores/workflow-store';
import { createNode } from './utils/node-factory';

const App: React.FC = () => {
  const { nodes, addNode, addEdge } = useWorkflowStore();

  // Load default demo workflow on first mount
  useEffect(() => {
    if (nodes.length === 0) {
      loadDefaultWorkflow();
    }
  }, []);

  const loadDefaultWorkflow = () => {
    const startNode = createNode('start', { x: 100, y: 250 });
    startNode.data.label = 'User Input';

    const llmNode = createNode('llm', { x: 400, y: 250 });
    llmNode.data.label = 'AI Script Writer';
    llmNode.data.config = {
      systemPrompt: 'You are a professional podcast script writer. Transform the given topic into an engaging, conversational podcast script. Write naturally as if speaking to a friend.',
      userPromptTemplate: '{{' + startNode.id + '.userInput}}',
      temperature: 0.8,
      maxTokens: 2048,
    };

    const toolNode = createNode('tool', { x: 700, y: 250 });
    toolNode.data.label = 'Voice Synthesis';
    toolNode.data.config = {
      toolName: 'mock_tts',
      params: { voice: 'default', speed: 1.0 },
    };

    const endNode = createNode('end', { x: 1000, y: 250 });
    endNode.data.label = 'Podcast Output';
    endNode.data.config = {};

    addNode(startNode);
    addNode(llmNode);
    addNode(toolNode);
    addNode(endNode);

    // Connect nodes
    addEdge({
      id: 'e1',
      source: startNode.id,
      target: llmNode.id,
      type: 'smoothstep',
    });
    addEdge({
      id: 'e2',
      source: llmNode.id,
      target: toolNode.id,
      type: 'smoothstep',
    });
    addEdge({
      id: 'e3',
      source: toolNode.id,
      target: endNode.id,
      type: 'smoothstep',
    });

    useWorkflowStore.getState().setWorkflowMeta({
      id: null,
      name: 'AI Podcast Generator',
      description: 'Generate podcast audio from user input using LLM + TTS',
    });
  };

  return (
    <ConfigProvider
      theme={{
        token: {
          colorPrimary: '#1677ff',
          borderRadius: 6,
        },
      }}
    >
      <ReactFlowProvider>
        <AppLayout />
      </ReactFlowProvider>
    </ConfigProvider>
  );
};

export default App;
