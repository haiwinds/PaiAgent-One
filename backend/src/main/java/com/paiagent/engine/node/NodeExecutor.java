package com.paiagent.engine.node;

import com.paiagent.engine.context.ExecutionContext;

/**
 * Strategy interface for node execution.
 * Each node type (START, LLM, TOOL, END) has its own executor implementation.
 */
public interface NodeExecutor {

    NodeResult execute(NodeDefinition definition, ExecutionContext context);

    NodeType supportedType();
}
