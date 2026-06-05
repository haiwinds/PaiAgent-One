package com.paiagent.engine.node.executor;

import com.paiagent.adapter.tool.ToolProvider;
import com.paiagent.adapter.tool.ToolRegistry;
import com.paiagent.engine.context.ExecutionContext;
import com.paiagent.engine.context.VariableResolver;
import com.paiagent.engine.node.NodeDefinition;
import com.paiagent.engine.node.NodeExecutor;
import com.paiagent.engine.node.NodeResult;
import com.paiagent.engine.node.NodeType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class ToolNodeExecutor implements NodeExecutor {

    private final ToolRegistry toolRegistry;

    @Override
    public NodeResult execute(NodeDefinition definition, ExecutionContext context) {
        Instant startTime = Instant.now();
        Map<String, Object> config = definition.getConfig();

        try {
            String toolName = config.get("toolName").toString();
            ToolProvider tool = toolRegistry.getTool(toolName);

            // Resolve tool parameters from input mappings
            Map<String, Object> params = new HashMap<>(config);
            if (!definition.getInputMappings().isEmpty()) {
                Map<String, Object> resolved = VariableResolver.resolveMappings(
                        definition.getInputMappings(), context);
                params.putAll(resolved);
            }

            log.info("Calling tool: {}", toolName);
            Map<String, Object> result = tool.execute(params, context);

            context.setNodeOutput(definition.getId(), result);
            return NodeResult.success(definition.getId(), result, startTime);

        } catch (Exception e) {
            log.error("Tool node execution failed: {}", e.getMessage(), e);
            return NodeResult.error(definition.getId(), e.getMessage(), startTime);
        }
    }

    @Override
    public NodeType supportedType() {
        return NodeType.TOOL;
    }
}
