package com.paiagent.engine.node.executor;

import com.paiagent.engine.context.ExecutionContext;
import com.paiagent.engine.context.VariableResolver;
import com.paiagent.engine.node.NodeDefinition;
import com.paiagent.engine.node.NodeExecutor;
import com.paiagent.engine.node.NodeResult;
import com.paiagent.engine.node.NodeType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/**
 * End node: collects outputs from upstream nodes as the final workflow result.
 */
@Slf4j
@Component
public class EndNodeExecutor implements NodeExecutor {

    @Override
    public NodeResult execute(NodeDefinition definition, ExecutionContext context) {
        Instant startTime = Instant.now();

        try {
            Map<String, Object> finalOutput;
            if (!definition.getInputMappings().isEmpty()) {
                finalOutput = VariableResolver.resolveMappings(
                        definition.getInputMappings(), context);
            } else {
                // Default: collect all upstream outputs into a flat map
                finalOutput = new HashMap<>();
                for (Map.Entry<String, Map<String, Object>> entry : context.getAllNodeOutputs().entrySet()) {
                    for (Map.Entry<String, Object> field : entry.getValue().entrySet()) {
                        finalOutput.put(entry.getKey() + "." + field.getKey(), field.getValue());
                    }
                }
            }

            context.setNodeOutput(definition.getId(), finalOutput);
            return NodeResult.success(definition.getId(), finalOutput, startTime);

        } catch (Exception e) {
            log.error("End node execution failed: {}", e.getMessage(), e);
            return NodeResult.error(definition.getId(), e.getMessage(), startTime);
        }
    }

    @Override
    public NodeType supportedType() {
        return NodeType.END;
    }
}
