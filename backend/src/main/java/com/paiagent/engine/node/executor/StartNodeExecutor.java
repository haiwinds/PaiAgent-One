package com.paiagent.engine.node.executor;

import com.paiagent.engine.context.ExecutionContext;
import com.paiagent.engine.node.NodeDefinition;
import com.paiagent.engine.node.NodeExecutor;
import com.paiagent.engine.node.NodeResult;
import com.paiagent.engine.node.NodeType;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;

/**
 * Handles the start node: passes the user input into the execution context.
 */
@Component
public class StartNodeExecutor implements NodeExecutor {

    @Override
    public NodeResult execute(NodeDefinition definition, ExecutionContext context) {
        Instant startTime = Instant.now();

        Map<String, Object> output = Map.of(
                "userInput", context.getUserInput()
        );
        context.setNodeOutput(definition.getId(), output);

        return NodeResult.success(definition.getId(), output, startTime);
    }

    @Override
    public NodeType supportedType() {
        return NodeType.START;
    }
}
