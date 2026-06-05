package com.paiagent.engine.node.executor;

import com.paiagent.adapter.llm.LLMAdapterFactory;
import com.paiagent.adapter.llm.LLMProvider;
import com.paiagent.adapter.llm.LLMRequest;
import com.paiagent.adapter.llm.LLMResponse;
import com.paiagent.engine.context.ExecutionContext;
import com.paiagent.engine.context.VariableResolver;
import com.paiagent.engine.node.NodeDefinition;
import com.paiagent.engine.node.NodeExecutor;
import com.paiagent.engine.node.NodeResult;
import com.paiagent.engine.node.NodeType;
import com.paiagent.persistence.entity.ModelConfig;
import com.paiagent.service.ModelConfigService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class LLMNodeExecutor implements NodeExecutor {

    private final LLMAdapterFactory adapterFactory;
    private final ModelConfigService modelConfigService;

    @Override
    public NodeResult execute(NodeDefinition definition, ExecutionContext context) {
        Instant startTime = Instant.now();
        Map<String, Object> config = definition.getConfig();

        try {
            // Get model config - support both modelConfigId and model name
            ModelConfig modelConfig;
            if (config.get("modelConfigId") != null) {
                Long modelConfigId = Long.valueOf(config.get("modelConfigId").toString());
                modelConfig = modelConfigService.getConfig(modelConfigId);
            } else if (config.get("model") != null) {
                String modelName = config.get("model").toString();
                modelConfig = modelConfigService.findByModelName(modelName)
                        .orElseThrow(() -> new IllegalArgumentException(
                                "No active model config found for model: " + modelName
                                + ". Please add it via the model settings first."));
            } else {
                throw new IllegalArgumentException("LLM node requires either 'modelConfigId' or 'model' in config");
            }

            // Resolve prompt templates with variables
            String systemPrompt = config.containsKey("systemPrompt")
                    ? VariableResolver.resolve(config.get("systemPrompt").toString(), context)
                    : "";
            String userPromptTemplate = config.containsKey("userPromptTemplate")
                    ? config.get("userPromptTemplate").toString()
                    : "{{start-1.userInput}}";
            String userPrompt = VariableResolver.resolve(userPromptTemplate, context);

            // Build messages
            List<LLMRequest.ChatMessage> messages = new ArrayList<>();
            if (!systemPrompt.isEmpty()) {
                messages.add(new LLMRequest.ChatMessage("system", systemPrompt));
            }
            messages.add(new LLMRequest.ChatMessage("user", userPrompt));

            // Build request
            Double temperature = config.containsKey("temperature")
                    ? Double.valueOf(config.get("temperature").toString())
                    : 0.7;
            Integer maxTokens = config.containsKey("maxTokens")
                    ? Integer.valueOf(config.get("maxTokens").toString())
                    : null;

            LLMRequest request = LLMRequest.builder()
                    .model(modelConfig.getModelName())
                    .messages(messages)
                    .temperature(temperature)
                    .maxTokens(maxTokens)
                    .build();

            // Call LLM
            LLMProvider provider = adapterFactory.getAdapter(modelConfig.getProvider());
            provider.setApiKey(modelConfig.getApiKey());
            if (modelConfig.getBaseUrl() != null && !modelConfig.getBaseUrl().isEmpty()) {
                provider.setBaseUrl(modelConfig.getBaseUrl());
            }

            log.info("Calling LLM: provider={}, model={}", modelConfig.getProvider(), modelConfig.getModelName());
            LLMResponse response = provider.chat(request);

            Map<String, Object> output = Map.of(
                    "content", response.getContent(),
                    "model", response.getModel()
            );
            context.setNodeOutput(definition.getId(), output);

            return NodeResult.success(definition.getId(), output, startTime);

        } catch (Exception e) {
            log.error("LLM node execution failed: {}", e.getMessage(), e);
            return NodeResult.error(definition.getId(), e.getMessage(), startTime);
        }
    }

    @Override
    public NodeType supportedType() {
        return NodeType.LLM;
    }
}
