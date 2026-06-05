package com.paiagent.adapter.tool;

import com.paiagent.engine.context.ExecutionContext;

import java.util.Map;

/**
 * Unified interface for tool providers.
 */
public interface ToolProvider {

    Map<String, Object> execute(Map<String, Object> params, ExecutionContext context);

    String toolName();

    String description();
}
